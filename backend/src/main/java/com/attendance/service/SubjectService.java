
package com.attendance.service;

import com.attendance.entity.Subject;
import com.attendance.entity.Faculty;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.repository.SubjectRepository;
import com.attendance.repository.FacultyRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.time.LocalDateTime;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final FacultyRepository facultyRepository;
    private final AccessControlService accessControlService;

    public SubjectService(
            SubjectRepository subjectRepository,
            FacultyRepository facultyRepository,
            AccessControlService accessControlService) {
        this.subjectRepository = subjectRepository;
        this.facultyRepository = facultyRepository;
        this.accessControlService = accessControlService;
    }

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAllByDeletedFalse();
    }

    public List<Subject> getRecentlyDeletedSubjects() {
        return subjectRepository.findAllByDeletedTrue();
    }

    public Subject getSubjectById(Long id) {
        return subjectRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Subject not found with id: " + id));
    }

    public Subject saveSubject(Subject subject) {
        return subjectRepository.save(subject);
    }

    public Subject updateSubject(Long id, Subject updatedSubject) {
        Subject subject = getSubjectById(id);
        subject.setSubjectName(updatedSubject.getSubjectName());
        return subjectRepository.save(subject);
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject subject = getSubjectById(id);

        subject.setDeleted(true);
        subject.setDeletedAt(LocalDateTime.now());
        subject.setDeletedBy(accessControlService.getCurrentEmail());

        subjectRepository.save(subject);
    }

    @Transactional
    public Subject restoreSubject(Long id) {
        Subject subject = subjectRepository.findByIdAndDeletedTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Deleted subject not found with id: " + id));

        subject.setDeleted(false);
        subject.setDeletedAt(null);
        subject.setDeletedBy(null);

        return subjectRepository.save(subject);
    }

    public List<Faculty> getAssignedFaculty(Long subjectId) {
        return facultyRepository.findAllByDeletedFalse()
                .stream()
                .filter(faculty ->
                        subjectRepository
                                .findDistinctByFaculty_IdAndDeletedFalse(faculty.getId())
                                .stream()
                                .anyMatch(subject ->
                                        subject.getId().equals(subjectId)))
                .toList();
    }

    @Transactional
    public Subject assignFaculty(Long subjectId, List<Long> facultyIds) {
        Subject subject = getSubjectById(subjectId);

        Set<Faculty> assignedFaculty = new HashSet<>();

        if (facultyIds != null) {
            for (Long facultyId : facultyIds) {
                Faculty faculty = facultyRepository.findByIdAndDeletedFalse(facultyId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Faculty not found with id: " + facultyId));

                assignedFaculty.add(faculty);
            }
        }

        subject.setFaculty(assignedFaculty);

        return subjectRepository.save(subject);
    }
}
