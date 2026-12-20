package com.faculty.workload.service.impl;

import com.faculty.workload.dao.DepartmentDao;
import com.faculty.workload.dto.DepartmentForm;
import com.faculty.workload.dto.DepartmentSummaryDto;
import com.faculty.workload.exception.DuplicateResourceException;
import com.faculty.workload.exception.ReferentialIntegrityException;
import com.faculty.workload.exception.ResourceNotFoundException;
import com.faculty.workload.model.Department;
import com.faculty.workload.service.DepartmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Transactional business logic implementation for {@link DepartmentService}.
 */
@Service
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentServiceImpl.class);

    private final DepartmentDao departmentDao;

    public DepartmentServiceImpl(DepartmentDao departmentDao) {
        this.departmentDao = departmentDao;
    }

    @Override
    public List<DepartmentSummaryDto> listDepartments(String keyword, String sortBy, String sortDir) {
        return departmentDao.findAllSummaries(keyword, sortBy, sortDir);
    }

    @Override
    public List<Department> listAllForDropdown() {
        return departmentDao.findAllOrderByCode();
    }

    @Override
    public DepartmentSummaryDto getDepartmentDetail(Long id) {
        return departmentDao.findSummaryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department with ID " + id + " was not found."));
    }

    @Override
    public DepartmentForm getFormForEdit(Long id) {
        Department dept = departmentDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department with ID " + id + " was not found."));
        DepartmentForm form = new DepartmentForm();
        form.setId(dept.getId());
        form.setCode(dept.getCode());
        form.setName(dept.getName());
        form.setHodName(dept.getHodName());
        return form;
    }

    @Override
    public long[] getOverviewCounts() {
        long deptCount = departmentDao.findAllOrderByCode().size();
        long facultyCount = departmentDao.countAllFaculty();
        long subjectCount = departmentDao.countAllSubjects();
        return new long[] { deptCount, facultyCount, subjectCount };
    }

    @Override
    @Transactional
    public Long createDepartment(DepartmentForm form) {
        validateUniqueConstraints(form, null);
        Department entity = toEntity(new Department(), form);
        try {
            Long id = departmentDao.insert(entity);
            log.info("Created department id={} code={}", id, entity.getCode());
            return id;
        } catch (DuplicateKeyException ex) {
            throw translateDuplicateKey(ex, form);
        }
    }

    @Override
    @Transactional
    public void updateDepartment(Long id, DepartmentForm form) {
        Department existing = departmentDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department with ID " + id + " was not found."));
        validateUniqueConstraints(form, id);
        toEntity(existing, form);
        try {
            departmentDao.update(existing);
            log.info("Updated department id={} code={}", id, existing.getCode());
        } catch (DuplicateKeyException ex) {
            throw translateDuplicateKey(ex, form);
        }
    }

    @Override
    @Transactional
    public String deleteDepartment(Long id) {
        DepartmentSummaryDto summary = departmentDao.findSummaryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department with ID " + id + " was not found."));
        if (!summary.isDeletable()) {
            log.warn("Blocked delete of department id={} code={} (faculty={}, subjects={})",
                    id, summary.getCode(), summary.getFacultyCount(), summary.getSubjectCount());
            throw new ReferentialIntegrityException(
                    "Cannot delete department " + summary.getCode() + " (" + summary.getName() + ") because it has "
                            + summary.getFacultyCount() + " assigned faculty member(s) and "
                            + summary.getSubjectCount() + " subject(s). Reassign or remove linked records first.");
        }
        try {
            departmentDao.deleteById(id);
            log.info("Deleted department id={} code={}", id, summary.getCode());
            return summary.getCode() + " — " + summary.getName();
        } catch (DataIntegrityViolationException ex) {
            throw new ReferentialIntegrityException(
                    "Cannot delete department " + summary.getCode() + " because dependent records still reference it.");
        }
    }

    private void validateUniqueConstraints(DepartmentForm form, Long excludeId) {
        Map<String, String> conflicts = new LinkedHashMap<>();
        if (departmentDao.existsByCodeExcludingId(form.getCode(), excludeId)) {
            conflicts.put("code", "Department code '" + form.getCode() + "' is already registered.");
        }
        if (departmentDao.existsByNameExcludingId(form.getName(), excludeId)) {
            conflicts.put("name", "Department name '" + form.getName() + "' is already registered.");
        }
        if (!conflicts.isEmpty()) {
            throw new DuplicateResourceException(conflicts, "Department code or name already exists.");
        }
    }

    private DuplicateResourceException translateDuplicateKey(DuplicateKeyException ex, DepartmentForm form) {
        String msg = ex.getMessage() == null ? "" : ex.getMessage();
        if (msg.contains("uk_department_name")) {
            return new DuplicateResourceException("name", "Department name '" + form.getName() + "' is already registered.");
        }
        return new DuplicateResourceException("code", "Department code '" + form.getCode() + "' is already registered.");
    }

    private Department toEntity(Department entity, DepartmentForm form) {
        entity.setCode(form.getCode());
        entity.setName(form.getName());
        entity.setHodName(form.getHodName());
        return entity;
    }
}
