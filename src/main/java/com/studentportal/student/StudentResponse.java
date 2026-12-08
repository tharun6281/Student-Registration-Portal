package com.studentportal.student;

import java.time.LocalDate;

public record StudentResponse(
        Long id,
        String studentId,
        String firstName,
        String lastName,
        LocalDate dob,
        String gender,
        String email,
        String phone,
        String course,
        String department,
        Integer year,
        String address
) {
    public static StudentResponse from(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getStudentId(),
                student.getFirstName(),
                student.getLastName(),
                student.getDob(),
                student.getGender(),
                student.getEmail(),
                student.getPhone(),
                student.getCourse(),
                student.getDepartment(),
                student.getYear(),
                student.getAddress()
        );
    }
}
