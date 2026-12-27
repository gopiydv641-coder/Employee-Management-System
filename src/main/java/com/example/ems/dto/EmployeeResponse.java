package com.example.ems.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(Long id, String firstName, String lastName, String email,
                               String phone, BigDecimal salary, LocalDate joiningDate,
                               Long departmentId, String departmentName) {}
