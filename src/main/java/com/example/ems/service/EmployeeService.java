package com.example.ems.service;

import com.example.ems.dto.EmployeeRequest;
import com.example.ems.dto.EmployeeResponse;
import com.example.ems.entity.Department;
import com.example.ems.entity.Employee;
import com.example.ems.exception.DuplicateResourceException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.repository.EmployeeRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;

@Service
@Transactional
public class EmployeeService {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("firstName", "lastName", "email", "salary", "joiningDate", "id");
    private final EmployeeRepository employees;
    private final DepartmentService departments;

    public EmployeeService(EmployeeRepository employees, DepartmentService departments) {
        this.employees = employees;
        this.departments = departments;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        if (employees.existsByEmailIgnoreCase(request.email().trim()))
            throw new DuplicateResourceException("An employee with this email already exists");
        Department department = departments.getDepartment(request.departmentId());
        Employee employee = new Employee(request.firstName().trim(), request.lastName().trim(),
                request.email().trim().toLowerCase(), request.phone(), request.salary(), request.joiningDate(), department);
        return toResponse(employees.save(employee));
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> findAll(String search, Long departmentId, int page, int size, String sortBy, String direction) {
        if (page < 0) throw new IllegalArgumentException("Page index cannot be negative");
        if (size < 1 || size > 100) throw new IllegalArgumentException("Page size must be between 1 and 100");
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) throw new IllegalArgumentException("Unsupported sort field: " + sortBy);
        Sort.Direction sortDirection;
        try { sortDirection = Sort.Direction.fromString(direction); }
        catch (IllegalArgumentException ex) { throw new IllegalArgumentException("Direction must be 'asc' or 'desc'"); }
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
        return employees.search(search == null || search.isBlank() ? null : search.trim(), departmentId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) { return toResponse(getEmployee(id)); }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getEmployee(id);
        employees.findByEmailIgnoreCase(request.email().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) throw new DuplicateResourceException("An employee with this email already exists");
        });
        Department department = departments.getDepartment(request.departmentId());
        employee.update(request.firstName().trim(), request.lastName().trim(), request.email().trim().toLowerCase(),
                request.phone(), request.salary(), request.joiningDate(), department);
        return toResponse(employee);
    }

    public void delete(Long id) { employees.delete(getEmployee(id)); }

    private Employee getEmployee(Long id) {
        return employees.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(e.getId(), e.getFirstName(), e.getLastName(), e.getEmail(), e.getPhone(),
                e.getSalary(), e.getJoiningDate(), e.getDepartment().getId(), e.getDepartment().getName());
    }
}
