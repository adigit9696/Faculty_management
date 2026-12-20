package com.faculty.workload.service.impl;

import com.faculty.workload.dao.DepartmentDao;
import com.faculty.workload.dao.FacultyDao;
import com.faculty.workload.dto.FacultyDetailDto;
import com.faculty.workload.dto.FacultyForm;
import com.faculty.workload.dto.FacultyListItemDto;
import com.faculty.workload.dto.FacultySearchCriteria;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.exception.DuplicateResourceException;
import com.faculty.workload.exception.ReferentialIntegrityException;
import com.faculty.workload.exception.ResourceNotFoundException;
import com.faculty.workload.model.Department;
import com.faculty.workload.model.Faculty;
import com.faculty.workload.model.FacultyStatus;
import com.faculty.workload.service.FacultyService;
import com.faculty.workload.service.WorkloadService;
import com.faculty.workload.util.PaginationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Transactional business logic implementation for {@link FacultyService}.
 */
@Service
@Transactional(readOnly = true)
public class FacultyServiceImpl implements FacultyService {

    private static final Logger log = LoggerFactory.getLogger(FacultyServiceImpl.class);

    private final FacultyDao facultyDao;
    private final DepartmentDao departmentDao;
    private final WorkloadService workloadService;
    private final int defaultPageSize;
    private final int maxPageSize;

    public FacultyServiceImpl(
            FacultyDao facultyDao,
            DepartmentDao departmentDao,
            WorkloadService workloadService,
            @Value("${pagination.defaultPageSize:10}") int defaultPageSize,
            @Value("${pagination.maxPageSize:50}") int maxPageSize) {
        this.facultyDao = facultyDao;
        this.departmentDao = departmentDao;
        this.workloadService = workloadService;
        this.defaultPageSize = defaultPageSize;
        this.maxPageSize = maxPageSize;
    }

    @Override
    public PagedResult<FacultyListItemDto> searchFaculty(FacultySearchCriteria criteria) {
        FacultySearchCriteria sanitized = criteria == null ? new FacultySearchCriteria() : criteria;
        sanitized.setSize(PaginationUtil.normalizePageSize(sanitized.getSize(), defaultPageSize, maxPageSize));
        PagedResult<FacultyListItemDto> page = facultyDao.findPage(sanitized, workloadService.getDefaultAcademicYear());
        page.getItems().forEach(this::enrichWorkload);
        return page;
    }

    @Override
    public List<FacultyListItemDto> listByDepartment(Long departmentId) {
        List<FacultyListItemDto> list = facultyDao.findByDepartmentId(
                departmentId, workloadService.getDefaultAcademicYear());
        list.forEach(this::enrichWorkload);
        return list;
    }

    @Override
    public List<FacultyListItemDto> listOutsideDepartment(Long departmentId) {
        List<FacultyListItemDto> list = facultyDao.findOutsideDepartment(
                departmentId, workloadService.getDefaultAcademicYear());
        list.forEach(this::enrichWorkload);
        return list;
    }

    @Override
    public FacultyDetailDto getFacultyDetail(Long id) {
        return facultyDao.findDetailById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty member with ID " + id + " was not found."));
    }

    @Override
    public FacultyForm getFormForEdit(Long id) {
        Faculty faculty = facultyDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty member with ID " + id + " was not found."));
        FacultyForm form = new FacultyForm();
        form.setId(faculty.getId());
        form.setEmployeeCode(faculty.getEmployeeCode());
        form.setFullName(faculty.getFullName());
        form.setEmail(faculty.getEmail());
        form.setPhone(faculty.getPhone());
        form.setDesignation(faculty.getDesignation());
        form.setDepartmentId(faculty.getDepartmentId());
        form.setQualification(faculty.getQualification());
        form.setJoiningDate(faculty.getJoiningDate());
        form.setMaxWeeklyHours(faculty.getMaxWeeklyHours());
        form.setStatus(faculty.getStatus());
        return form;
    }

    @Override
    @Transactional
    public Long createFaculty(FacultyForm form) {
        ensureDepartmentExists(form.getDepartmentId());
        validateUniqueness(form, null);
        Faculty entity = mapFormToEntity(new Faculty(), form);
        try {
            Long id = facultyDao.insert(entity);
            log.info("Created faculty id={} code={}", id, entity.getEmployeeCode());
            return id;
        } catch (DuplicateKeyException ex) {
            throw translateDuplicateKey(ex, form);
        }
    }

    @Override
    @Transactional
    public void updateFaculty(Long id, FacultyForm form) {
        Faculty existing = facultyDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty member with ID " + id + " was not found."));
        ensureDepartmentExists(form.getDepartmentId());
        validateUniqueness(form, id);
        mapFormToEntity(existing, form);
        try {
            facultyDao.update(existing);
            log.info("Updated faculty id={} code={}", id, existing.getEmployeeCode());
        } catch (DuplicateKeyException ex) {
            throw translateDuplicateKey(ex, form);
        }
    }

    @Override
    @Transactional
    public FacultyStatus toggleStatus(Long id) {
        Faculty existing = facultyDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty member with ID " + id + " was not found."));
        FacultyStatus nextStatus = existing.getStatus() == FacultyStatus.ACTIVE
                ? FacultyStatus.INACTIVE
                : FacultyStatus.ACTIVE;
        facultyDao.updateStatus(id, nextStatus);
        log.info("Toggled status for faculty id={} ({}) -> {}", id, existing.getEmployeeCode(), nextStatus);
        return nextStatus;
    }

    @Override
    @Transactional
    public String assignDepartment(Long facultyId, Long departmentId) {
        Faculty existing = facultyDao.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty member with ID " + facultyId + " was not found."));
        Department targetDept = departmentDao.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Selected department does not exist."));
        if (!existing.getDepartmentId().equals(departmentId)) {
            facultyDao.updateDepartment(facultyId, departmentId);
            log.info("Transferred faculty id={} ({}) from deptId={} to dept={}",
                    facultyId, existing.getEmployeeCode(), existing.getDepartmentId(), targetDept.getCode());
        }
        return existing.getFullName() + " assigned to " + targetDept.getCode() + " (" + targetDept.getName() + ")";
    }

    private void enrichWorkload(FacultyListItemDto item) {
        double pct = workloadService.calculateUtilizationPct(item.getAssignedHours(), item.getMaxWeeklyHours());
        item.setUtilizationPct(pct);
        item.setWorkloadStatus(workloadService.evaluateStatus(pct));
    }

    @Override
    @Transactional
    public String deleteFaculty(Long id) {
        Faculty existing = facultyDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty member with ID " + id + " was not found."));
        int allocCount = facultyDao.countAllocationsByFacultyId(id);
        if (allocCount > 0) {
            log.warn("Blocked delete of faculty id={} code={} due to {} allocation(s)",
                    id, existing.getEmployeeCode(), allocCount);
            throw new ReferentialIntegrityException(
                    "Cannot delete " + existing.getFullName() + " (" + existing.getEmployeeCode() + ") because "
                            + allocCount + " course allocation(s) still reference this profile. "
                            + "Reassign or remove those allocations first, or mark the faculty member Inactive.");
        }
        try {
            facultyDao.deleteById(id);
            log.info("Deleted faculty id={} code={}", id, existing.getEmployeeCode());
            return existing.getFullName() + " (" + existing.getEmployeeCode() + ")";
        } catch (DataIntegrityViolationException ex) {
            throw new ReferentialIntegrityException(
                    "Cannot delete " + existing.getFullName() + " because active course allocations reference this record.");
        }
    }

    private void ensureDepartmentExists(Long departmentId) {
        if (departmentId == null || departmentDao.findById(departmentId).isEmpty()) {
            throw new ResourceNotFoundException("Selected department does not exist.");
        }
    }

    private void validateUniqueness(FacultyForm form, Long excludeId) {
        Map<String, String> conflicts = new LinkedHashMap<>();
        if (facultyDao.existsByEmployeeCodeExcludingId(form.getEmployeeCode(), excludeId)) {
            conflicts.put("employeeCode", "Employee Code '" + form.getEmployeeCode() + "' is already assigned.");
        }
        if (facultyDao.existsByEmailExcludingId(form.getEmail(), excludeId)) {
            conflicts.put("email", "Institutional email '" + form.getEmail() + "' is already registered.");
        }
        if (!conflicts.isEmpty()) {
            throw new DuplicateResourceException(conflicts, "Faculty employee code or email already exists.");
        }
    }

    private DuplicateResourceException translateDuplicateKey(DuplicateKeyException ex, FacultyForm form) {
        String msg = ex.getMessage() == null ? "" : ex.getMessage();
        if (msg.contains("uk_faculty_email")) {
            return new DuplicateResourceException("email", "Institutional email '" + form.getEmail() + "' is already registered.");
        }
        return new DuplicateResourceException("employeeCode", "Employee Code '" + form.getEmployeeCode() + "' is already assigned.");
    }

    private Faculty mapFormToEntity(Faculty entity, FacultyForm form) {
        entity.setEmployeeCode(form.getEmployeeCode());
        entity.setFullName(form.getFullName());
        entity.setEmail(form.getEmail());
        entity.setPhone(form.getPhone());
        entity.setDesignation(form.getDesignation());
        entity.setDepartmentId(form.getDepartmentId());
        entity.setQualification(form.getQualification());
        entity.setJoiningDate(form.getJoiningDate());
        entity.setMaxWeeklyHours(form.getMaxWeeklyHours());
        entity.setStatus(form.getStatus() == null ? FacultyStatus.ACTIVE : form.getStatus());
        return entity;
    }
}
