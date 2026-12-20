package com.faculty.workload.service.impl;

import com.faculty.workload.dao.AllocationDao;
import com.faculty.workload.dao.FacultyDao;
import com.faculty.workload.dao.SubjectDao;
import com.faculty.workload.dto.AllocationListItemDto;
import com.faculty.workload.dto.AllocationSearchCriteria;
import com.faculty.workload.dto.AvailableSubjectOptionDto;
import com.faculty.workload.dto.FacultyAllocatedSubjectDto;
import com.faculty.workload.dto.FacultyWorkloadSummaryDto;
import com.faculty.workload.dto.GuidedAllocationForm;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.exception.AllocationConflictException;
import com.faculty.workload.exception.ResourceNotFoundException;
import com.faculty.workload.exception.WorkloadLimitExceededException;
import com.faculty.workload.model.Allocation;
import com.faculty.workload.model.Faculty;
import com.faculty.workload.model.FacultyStatus;
import com.faculty.workload.model.Subject;
import com.faculty.workload.model.WorkloadStatus;
import com.faculty.workload.service.AllocationService;
import com.faculty.workload.service.WorkloadService;
import com.faculty.workload.util.PaginationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Transactional business logic implementation for {@link AllocationService}, delegating
 * workload math and over-capacity thresholds strictly to {@link WorkloadService}.
 */
@Service
@Transactional(readOnly = true)
public class AllocationServiceImpl implements AllocationService {

    private static final Logger log = LoggerFactory.getLogger(AllocationServiceImpl.class);

    private final AllocationDao allocationDao;
    private final FacultyDao facultyDao;
    private final SubjectDao subjectDao;
    private final WorkloadService workloadService;
    private final int defaultPageSize;
    private final int maxPageSize;

    public AllocationServiceImpl(
            AllocationDao allocationDao,
            FacultyDao facultyDao,
            SubjectDao subjectDao,
            WorkloadService workloadService,
            @Value("${pagination.defaultPageSize:10}") int defaultPageSize,
            @Value("${pagination.maxPageSize:50}") int maxPageSize) {
        this.allocationDao = allocationDao;
        this.facultyDao = facultyDao;
        this.subjectDao = subjectDao;
        this.workloadService = workloadService;
        this.defaultPageSize = defaultPageSize;
        this.maxPageSize = maxPageSize;
    }

    @Override
    public PagedResult<AllocationListItemDto> searchAllocations(AllocationSearchCriteria criteria) {
        AllocationSearchCriteria sanitized = criteria == null ? new AllocationSearchCriteria() : criteria;
        sanitized.setSize(PaginationUtil.normalizePageSize(sanitized.getSize(), defaultPageSize, maxPageSize));
        PagedResult<AllocationDao.RawAllocationRow> rawPage = allocationDao.findPage(sanitized);

        List<AllocationListItemDto> items = rawPage.getItems().stream()
                .map(raw -> {
                    double pct = workloadService.calculateUtilizationPct(
                            raw.facultyAssignedHours(), raw.facultyMaxHours());
                    WorkloadStatus status = workloadService.evaluateStatus(pct);
                    return new AllocationListItemDto(
                            raw.id(),
                            raw.facultyId(),
                            raw.employeeCode(),
                            raw.facultyName(),
                            raw.facultyAssignedHours(),
                            raw.facultyMaxHours(),
                            pct,
                            status,
                            raw.subjectId(),
                            raw.subjectCode(),
                            raw.subjectName(),
                            raw.departmentId(),
                            raw.departmentCode(),
                            raw.departmentName(),
                            raw.lectureHours(),
                            raw.tutorialHours(),
                            raw.practicalHours(),
                            raw.lectureHours() + raw.tutorialHours() + raw.practicalHours(),
                            raw.academicYear(),
                            raw.section(),
                            raw.allocatedOn()
                    );
                })
                .toList();

        return new PagedResult<>(items, rawPage.getPage(), rawPage.getSize(), rawPage.getTotalItems());
    }

    @Override
    public List<FacultyAllocatedSubjectDto> listFacultyAllocations(Long facultyId, String academicYear) {
        String effectiveYear = resolveYear(academicYear);
        return allocationDao.findAllocatedSubjectsByFaculty(facultyId, effectiveYear);
    }

    @Override
    public List<AvailableSubjectOptionDto> listGuidedSubjectOptions(
            Long departmentId,
            String academicYear,
            String section,
            Long facultyId) {
        if (departmentId == null) {
            return List.of();
        }
        String effectiveYear = resolveYear(academicYear);
        String effectiveSection = (section == null || section.isBlank()) ? "A" : section.trim().toUpperCase();

        int currentHours = 0;
        int maxHours = Integer.MAX_VALUE;
        if (facultyId != null) {
            FacultyWorkloadSummaryDto summary = workloadService.getFacultyWorkload(facultyId, effectiveYear);
            currentHours = summary.getAssignedHours();
            maxHours = summary.getMaxWeeklyHours();
        }
        return allocationDao.findGuidedSubjectOptions(departmentId, effectiveYear, effectiveSection, currentHours, maxHours);
    }

    @Override
    public List<String> listAcademicYearOptions() {
        Set<String> years = new LinkedHashSet<>(allocationDao.findDistinctAcademicYears());
        String defaultYear = workloadService.getDefaultAcademicYear();
        years.add(defaultYear);
        if (defaultYear.matches("^\\d{4}-\\d{4}$")) {
            int start = Integer.parseInt(defaultYear.substring(0, 4));
            years.add((start - 1) + "-" + start);
            years.add((start + 1) + "-" + (start + 2));
        }
        return years.stream()
                .sorted(Comparator.reverseOrder())
                .toList();
    }

    @Override
    @Transactional
    public Long assignSubject(GuidedAllocationForm form) {
        String academicYear = resolveYear(form.getAcademicYear());
        String section = form.getSection() == null ? "A" : form.getSection().trim().toUpperCase();

        if (!allocationDao.lockFacultyForUpdate(form.getFacultyId())) {
            throw new ResourceNotFoundException("Faculty member with ID " + form.getFacultyId() + " was not found.");
        }
        Faculty faculty = facultyDao.findById(form.getFacultyId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty member was not found."));
        ensureFacultyActive(faculty);

        Subject subject = subjectDao.findById(form.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject with ID " + form.getSubjectId() + " was not found."));

        Optional<String> existingHolder = allocationDao.findExistingHolder(subject.getId(), section, academicYear);
        if (existingHolder.isPresent()) {
            log.warn("Duplicate allocation conflict: subject={} section={} year={} holder={}",
                    subject.getSubjectCode(), section, academicYear, existingHolder.get());
            throw new AllocationConflictException(
                    subject.getSubjectCode() + " (Section " + section + ", AY " + academicYear
                            + ") is already allocated to " + existingHolder.get() + ".");
        }

        enforceWorkloadCapacity(faculty, subject, academicYear);

        Allocation allocation = new Allocation();
        allocation.setFacultyId(faculty.getId());
        allocation.setSubjectId(subject.getId());
        allocation.setAcademicYear(academicYear);
        allocation.setSection(section);
        allocation.setAllocatedOn(LocalDate.now());

        try {
            Long id = allocationDao.insert(allocation);
            log.info("Allocated subject={} sec={} year={} to faculty={} (allocId={})",
                    subject.getSubjectCode(), section, academicYear, faculty.getEmployeeCode(), id);
            return id;
        } catch (DuplicateKeyException ex) {
            throw new AllocationConflictException(
                    subject.getSubjectCode() + " (Section " + section + ", AY " + academicYear
                            + ") was concurrently allocated to another faculty member.");
        }
    }

    @Override
    @Transactional
    public String reassignAllocation(Long allocationId, Long newFacultyId) {
        Allocation existing = allocationDao.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation record with ID " + allocationId + " was not found."));
        if (newFacultyId == null) {
            throw new AllocationConflictException("Please select a target faculty member for reassignment.");
        }
        if (existing.getFacultyId().equals(newFacultyId)) {
            throw new AllocationConflictException("Selected faculty member already holds this subject allocation.");
        }

        if (!allocationDao.lockFacultyForUpdate(newFacultyId)) {
            throw new ResourceNotFoundException("Target faculty member with ID " + newFacultyId + " was not found.");
        }
        Faculty targetFaculty = facultyDao.findById(newFacultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Target faculty member was not found."));
        ensureFacultyActive(targetFaculty);

        Subject subject = subjectDao.findById(existing.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Linked subject was not found."));

        enforceWorkloadCapacity(targetFaculty, subject, existing.getAcademicYear());

        allocationDao.updateFacultyAssignment(allocationId, newFacultyId, LocalDate.now());
        log.info("Reassigned allocId={} ({} Sec {} AY {}) -> faculty={}",
                allocationId, subject.getSubjectCode(), existing.getSection(),
                existing.getAcademicYear(), targetFaculty.getEmployeeCode());

        return subject.getSubjectCode() + " (Sec " + existing.getSection() + ") reassigned to "
                + targetFaculty.getFullName() + " (" + targetFaculty.getEmployeeCode() + ")";
    }

    @Override
    @Transactional
    public String removeAllocation(Long allocationId) {
        Allocation existing = allocationDao.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation record with ID " + allocationId + " was not found."));
        String subjectCode = subjectDao.findById(existing.getSubjectId())
                .map(Subject::getSubjectCode)
                .orElse("Subject #" + existing.getSubjectId());
        String facultyName = facultyDao.findById(existing.getFacultyId())
                .map(Faculty::getFullName)
                .orElse("Faculty #" + existing.getFacultyId());

        allocationDao.deleteById(allocationId);
        log.info("Removed allocation id={} ({} Sec {} from {})",
                allocationId, subjectCode, existing.getSection(), facultyName);
        return subjectCode + " (Sec " + existing.getSection() + ", AY " + existing.getAcademicYear()
                + ") removed from " + facultyName;
    }

    private void ensureFacultyActive(Faculty faculty) {
        if (faculty.getStatus() != FacultyStatus.ACTIVE) {
            throw new AllocationConflictException(
                    "Cannot assign courses to " + faculty.getFullName()
                            + " (" + faculty.getEmployeeCode() + ") because their roster status is Inactive.");
        }
    }

    private void enforceWorkloadCapacity(Faculty faculty, Subject subject, String academicYear) {
        if (!workloadService.isOverAllocationBlocked()) {
            return;
        }
        FacultyWorkloadSummaryDto current = workloadService.getFacultyWorkload(faculty.getId(), academicYear);
        int subjectHours = subject.getTotalWeeklyHours();
        int projectedHours = current.getAssignedHours() + subjectHours;
        if (projectedHours > faculty.getMaxWeeklyHours()) {
            double projectedPct = workloadService.calculateUtilizationPct(projectedHours, faculty.getMaxWeeklyHours());
            int excess = projectedHours - faculty.getMaxWeeklyHours();
            log.warn("Blocked over-max allocation for faculty={} ({}): current={} + added={} > max={}",
                    faculty.getEmployeeCode(), academicYear, current.getAssignedHours(), subjectHours, faculty.getMaxWeeklyHours());
            throw new WorkloadLimitExceededException(
                    "Allocation blocked: Adding " + subject.getSubjectCode() + " (" + subjectHours + " hrs/wk) "
                            + "would increase " + faculty.getFullName() + "'s weekly workload from "
                            + current.getAssignedHours() + " to " + projectedHours + " / " + faculty.getMaxWeeklyHours()
                            + " hrs (" + projectedPct + "%), exceeding their limit by " + excess + " hr(s).");
        }
    }

    private String resolveYear(String academicYear) {
        return (academicYear == null || academicYear.isBlank())
                ? workloadService.getDefaultAcademicYear()
                : academicYear.trim();
    }
}
