package com.faculty.workload.service.impl;

import com.faculty.workload.dao.AllocationDao;
import com.faculty.workload.dao.SubjectDao;
import com.faculty.workload.dto.FacultyWorkloadSnapshot;
import com.faculty.workload.dto.FacultyWorkloadSummaryDto;
import com.faculty.workload.dto.WorkloadProjectionDto;
import com.faculty.workload.exception.ResourceNotFoundException;
import com.faculty.workload.model.Subject;
import com.faculty.workload.model.WorkloadStatus;
import com.faculty.workload.service.WorkloadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Single source of truth implementation of {@link WorkloadService}.
 * All modules (Guided Allocation, Faculty Profile, Reports, Dashboard) evaluate thresholds here.
 */
@Service
@Transactional(readOnly = true)
public class WorkloadServiceImpl implements WorkloadService {

    private final AllocationDao allocationDao;
    private final SubjectDao subjectDao;
    private final double underLoadedThreshold;
    private final double optimalMaxThreshold;
    private final boolean blockOverAllocation;
    private final String defaultAcademicYear;

    public WorkloadServiceImpl(
            AllocationDao allocationDao,
            SubjectDao subjectDao,
            @Value("${workload.underLoadedThreshold:70.0}") double underLoadedThreshold,
            @Value("${workload.optimalMaxThreshold:100.0}") double optimalMaxThreshold,
            @Value("${workload.blockOverAllocation:true}") boolean blockOverAllocation,
            @Value("${app.defaultAcademicYear:2025-2026}") String defaultAcademicYear) {
        this.allocationDao = allocationDao;
        this.subjectDao = subjectDao;
        this.underLoadedThreshold = underLoadedThreshold;
        this.optimalMaxThreshold = optimalMaxThreshold;
        this.blockOverAllocation = blockOverAllocation;
        this.defaultAcademicYear = defaultAcademicYear;
    }

    @Override
    public double calculateUtilizationPct(int assignedHours, int maxWeeklyHours) {
        if (maxWeeklyHours <= 0) {
            return 0.0;
        }
        return Math.round((assignedHours * 1000.0) / maxWeeklyHours) / 10.0;
    }

    @Override
    public WorkloadStatus evaluateStatus(double utilizationPct) {
        if (utilizationPct < underLoadedThreshold) {
            return WorkloadStatus.UNDER_LOADED;
        }
        if (utilizationPct <= optimalMaxThreshold) {
            return WorkloadStatus.OPTIMAL;
        }
        return WorkloadStatus.OVERLOADED;
    }

    @Override
    public WorkloadStatus evaluateStatus(int assignedHours, int maxWeeklyHours) {
        return evaluateStatus(calculateUtilizationPct(assignedHours, maxWeeklyHours));
    }

    @Override
    public FacultyWorkloadSummaryDto toSummaryDto(FacultyWorkloadSnapshot snapshot) {
        int assignedHours = snapshot.getAssignedHours();
        double utilization = calculateUtilizationPct(assignedHours, snapshot.getMaxWeeklyHours());
        WorkloadStatus status = evaluateStatus(utilization);
        return new FacultyWorkloadSummaryDto(
                snapshot.getFacultyId(),
                snapshot.getEmployeeCode(),
                snapshot.getFullName(),
                snapshot.getDesignation(),
                snapshot.getDepartmentId(),
                snapshot.getDepartmentCode(),
                snapshot.getDepartmentName(),
                snapshot.getFacultyStatus(),
                snapshot.getAcademicYear(),
                snapshot.getSubjectsCount(),
                snapshot.getLectureHours(),
                snapshot.getTutorialHours(),
                snapshot.getPracticalHours(),
                assignedHours,
                snapshot.getMaxWeeklyHours(),
                utilization,
                status
        );
    }

    @Override
    public FacultyWorkloadSummaryDto getFacultyWorkload(Long facultyId, String academicYear) {
        String effectiveYear = resolveYear(academicYear);
        FacultyWorkloadSnapshot snapshot = allocationDao.findFacultyWorkloadSnapshot(facultyId, effectiveYear)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty member with ID " + facultyId + " was not found."));
        return toSummaryDto(snapshot);
    }

    @Override
    public List<FacultyWorkloadSummaryDto> listActiveDepartmentWorkloads(Long departmentId, String academicYear) {
        String effectiveYear = resolveYear(academicYear);
        return allocationDao.findActiveFacultyWorkloadsByDepartment(departmentId, effectiveYear)
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Override
    public List<FacultyWorkloadSummaryDto> listAllActiveFacultyWorkloads(String academicYear) {
        String effectiveYear = resolveYear(academicYear);
        return allocationDao.findAllActiveFacultyWorkloads(effectiveYear)
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Override
    public WorkloadProjectionDto projectWorkload(Long facultyId, Long subjectId, String academicYear) {
        FacultyWorkloadSummaryDto current = getFacultyWorkload(facultyId, academicYear);
        Subject subject = subjectDao.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject with ID " + subjectId + " was not found."));

        int addedHours = subject.getTotalWeeklyHours();
        int projectedHours = current.getAssignedHours() + addedHours;
        double projectedPct = calculateUtilizationPct(projectedHours, current.getMaxWeeklyHours());
        WorkloadStatus projectedStatus = evaluateStatus(projectedPct);
        boolean exceedsCap = projectedHours > current.getMaxWeeklyHours();

        return new WorkloadProjectionDto(
                facultyId,
                subjectId,
                subject.getSubjectCode(),
                subject.getSubjectName(),
                current.getAssignedHours(),
                addedHours,
                projectedHours,
                current.getMaxWeeklyHours(),
                current.getUtilizationPct(),
                projectedPct,
                current.getWorkloadStatus(),
                projectedStatus,
                exceedsCap,
                blockOverAllocation && exceedsCap
        );
    }

    @Override
    public boolean isOverAllocationBlocked() {
        return blockOverAllocation;
    }

    @Override
    public double getUnderLoadedThreshold() {
        return underLoadedThreshold;
    }

    @Override
    public double getOptimalMaxThreshold() {
        return optimalMaxThreshold;
    }

    @Override
    public String getDefaultAcademicYear() {
        return defaultAcademicYear;
    }

    private String resolveYear(String academicYear) {
        return (academicYear == null || academicYear.isBlank()) ? defaultAcademicYear : academicYear.trim();
    }
}
