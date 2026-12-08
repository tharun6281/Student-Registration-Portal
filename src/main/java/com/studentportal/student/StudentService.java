package com.studentportal.student;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StudentResponse register(StudentRequest request) {
        if (request.password() == null || request.password().length() < 6) {
            throw new InvalidRequestException("Password must contain at least 6 characters.");
        }
        if (repository.existsByStudentId(request.studentId())) {
            throw new ConflictException("Student ID is already registered.");
        }
        if (repository.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered.");
        }

        Student student = new Student();
        applyProfile(student, request);
        student.setPasswordHash(passwordEncoder.encode(request.password()));
        return saveStudent(student);
    }

    @Transactional(readOnly = true)
    public StudentResponse login(LoginRequest request) {
        Student student = repository.findByStudentId(request.studentId())
                .filter(candidate -> passwordEncoder.matches(
                        request.password(),
                        candidate.getPasswordHash()
                ))
                .orElseThrow(() -> new UnauthorizedException("Invalid Student ID or password."));
        return StudentResponse.from(student);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return repository.findAll().stream()
                .map(StudentResponse::from)
                .toList();
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found."));

        if (!student.getStudentId().equals(request.studentId())
                && repository.existsByStudentId(request.studentId())) {
            throw new ConflictException("Student ID is already registered.");
        }
        if (!student.getEmail().equals(request.email())
                && repository.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered.");
        }

        applyProfile(student, request);
        return saveStudent(student);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Student not found.");
        }
        repository.deleteById(id);
    }

    private StudentResponse saveStudent(Student student) {
        try {
            return StudentResponse.from(repository.saveAndFlush(student));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Student ID or email is already registered.");
        }
    }

    private void applyProfile(Student student, StudentRequest request) {
        student.setStudentId(request.studentId());
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setDob(request.dob());
        student.setGender(request.gender());
        student.setEmail(request.email());
        student.setPhone(request.phone());
        student.setCourse(request.course());
        student.setDepartment(request.department());
        student.setYear(request.year());
        student.setAddress(request.address());
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    public static class InvalidRequestException extends RuntimeException {
        public InvalidRequestException(String message) {
            super(message);
        }
    }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) {
            super(message);
        }
    }

    public static class UnauthorizedException extends RuntimeException {
        public UnauthorizedException(String message) {
            super(message);
        }
    }
}
