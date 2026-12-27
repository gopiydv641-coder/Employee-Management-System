package com.example.ems.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank(message = "First name is required") @Size(max = 100) String firstName,
        @NotBlank(message = "Last name is required") @Size(max = 100) String lastName,
        @NotBlank(message = "Email is required") @Email(message = "Email must be valid") @Size(max = 150) String email,
        @Size(max = 20) String phone,
        @NotNull(message = "Salary is required") @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be greater than zero") @Digits(integer = 10, fraction = 2) BigDecimal salary,
        @NotNull(message = "Joining date is required") @PastOrPresent(message = "Joining date cannot be in the future") LocalDate joiningDate,
        @NotNull(message = "Department ID is required") @Positive Long departmentId
) {}
