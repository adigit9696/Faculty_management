package com.faculty.workload.service.impl;

import com.faculty.workload.dao.DepartmentDao;
import com.faculty.workload.dao.SubjectDao;
import com.faculty.workload.dto.PagedResult;
import com.faculty.workload.dto.SubjectForm;
import com.faculty.workload.dto.SubjectListItemDto;
import com.faculty.workload.dto.SubjectSearchCriteria;
import com.faculty.workload.exception.DuplicateResourceException;
import com.faculty.workload.exception.ReferentialIntegrityException;
import com.faculty.workload.exception.ResourceNotFoundException;
import com.faculty.workload.model.Subject;
import com.faculty.workload.model.SubjectType;
import com.faculty.workload.service.SubjectService;
import com.faculty.workload.util.PaginationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Transactional business logic implementation for {@link SubjectService}.
 */
@Service
@Transactional(readOnly = true)
public class SubjectServiceImpl implements SubjectService {

    private static final Logger log = LoggerFactory.getLogger(SubjectServiceImpl.class);

    private final SubjectDao subjectDao;
    private final DepartmentDao departmentDao;
    private final int defaultPageSize;
    private final int maxPageSize;

    public SubjectServiceImpl(
            SubjectDao subjectDao,
            DepartmentDao departmentDao,
            @Value("${pagination.defaultPageSize:10}") int defaultPageSize,
            @Value("${pagination.maxPageSize:50}") int maxPageSize) {
        this.subjectDao = subjectDao;
        this.departmentDao = departmentDao;
        this.defaultPageSize = defaultPageSize;
        this.maxPageSize = maxPageSize;
    }

    @Override
    public PagedResult<SubjectListItemDto> searchSubjects(SubjectSearchCriteria criteria) {
        SubjectSearchCriteria sanitized = criteria == null ? new SubjectSearchCriteria() : criteria;
        sanitized.setSize(PaginationUtil.normalizePageSize(sanitized.getSize(), defaultPageSize, maxPageSize));
        return subjectDao.findPage(sanitized);
    }

    @Override
    public List<SubjectListItemDto> listByDepartment(Long departmentId) {
        return subjectDao.findByDepartmentId(departmentId);
    }

    @Override
    public SubjectForm getFormForEdit(Long id) {
        Subject subject = subjectDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject with ID " + id + " was not found."));
        SubjectForm form = new SubjectForm();
        form.setId(subject.getId());
        form.setSubjectCode(subject.getSubjectCode());
        form.setSubjectName(subject.getSubjectName());
        form.setDepartmentId(subject.getDepartmentId());
        form.setSemester(subject.getSemester());
        form.setCredits(subject.getCredits());
        form.setLectureHours(subject.getLectureHours());
        form.setTutorialHours(subject.getTutorialHours());
        form.setPracticalHours(subject.getPracticalHours());
        form.setType(subject.getType());
        return form;
    }

    @Override
    @Transactional
    public Long createSubject(SubjectForm form) {
        ensureDepartmentExists(form.getDepartmentId());
        validateUniqueCode(form.getSubjectCode(), null);
        Subject entity = mapFormToEntity(new Subject(), form);
        try {
            Long id = subjectDao.insert(entity);
            log.info("Created subject id={} code={} totalHours={}", id, entity.getSubjectCode(), entity.getTotalWeeklyHours());
            return id;
        } catch (DuplicateKeyException ex) {
            throw new DuplicateResourceException("subjectCode",
                    "Subject Code '" + form.getSubjectCode() + "' is already registered.");
        }
    }

    @Override
    @Transactional
    public void updateSubject(Long id, SubjectForm form) {
        Subject existing = subjectDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject with ID " + id + " was not found."));
        ensureDepartmentExists(form.getDepartmentId());
        validateUniqueCode(form.getSubjectCode(), id);
        mapFormToEntity(existing, form);
        try {
            subjectDao.update(existing);
            log.info("Updated subject id={} code={} totalHours={}", id, existing.getSubjectCode(), existing.getTotalWeeklyHours());
        } catch (DuplicateKeyException ex) {
            throw new DuplicateResourceException("subjectCode",
                    "Subject Code '" + form.getSubjectCode() + "' is already registered.");
        }
    }

    @Override
    @Transactional
    public String deleteSubject(Long id) {
        Subject existing = subjectDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject with ID " + id + " was not found."));
        List<String> holders = subjectDao.findAllocatedHoldersBySubjectId(id);
        if (!holders.isEmpty()) {
            log.warn("Blocked delete of subject id={} code={} held by {} allocation(s)",
                    id, existing.getSubjectCode(), holders.size());
            throw new ReferentialIntegrityException(
                    "Cannot delete " + existing.getSubjectCode() + " (" + existing.getSubjectName()
                            + ") because it is currently held by: " + String.join("; ", holders)
                            + ". Remove or reassign those allocations first.");
        }
        try {
            subjectDao.deleteById(id);
            log.info("Deleted subject id={} code={}", id, existing.getSubjectCode());
            return existing.getSubjectCode() + " — " + existing.getSubjectName();
        } catch (DataIntegrityViolationException ex) {
            throw new ReferentialIntegrityException(
                    "Cannot delete " + existing.getSubjectCode() + " because active faculty allocations still reference it.");
        }
    }

    private void ensureDepartmentExists(Long departmentId) {
        if (departmentId == null || departmentDao.findById(departmentId).isEmpty()) {
            throw new ResourceNotFoundException("Selected department does not exist.");
        }
    }

    private void validateUniqueCode(String subjectCode, Long excludeId) {
        if (subjectDao.existsBySubjectCodeExcludingId(subjectCode, excludeId)) {
            throw new DuplicateResourceException("subjectCode",
                    "Subject Code '" + subjectCode + "' is already registered.");
        }
    }

    private Subject mapFormToEntity(Subject entity, SubjectForm form) {
        entity.setSubjectCode(form.getSubjectCode());
        entity.setSubjectName(form.getSubjectName());
        entity.setDepartmentId(form.getDepartmentId());
        entity.setSemester(form.getSemester());
        entity.setCredits(form.getCredits());
        entity.setLectureHours(form.getLectureHours());
        entity.setTutorialHours(form.getTutorialHours());
        entity.setPracticalHours(form.getPracticalHours());
        entity.setType(form.getType() == null ? SubjectType.THEORY : form.getType());
        return entity;
    }
}
