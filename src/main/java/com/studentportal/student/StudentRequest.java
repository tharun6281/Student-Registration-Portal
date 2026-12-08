package com.studentportal.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StudentRequest(
        @NotBlank String studentId,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull LocalDate dob,
        @NotBlank String gender,
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "Phone must contain 10 digits")
        String phone,
        @NotBlank String course,
        @NotBlank String department,
        @NotNull @Min(1) @Max(4) Integer year,
        @NotBlank @Size(max = 2000) String address,
        String password
) {
}
