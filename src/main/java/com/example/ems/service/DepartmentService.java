package com.example.ems.service;

import com.example.ems.dto.DepartmentRequest;
import com.example.ems.dto.DepartmentResponse;
import com.example.ems.entity.Department;
import com.example.ems.exception.DuplicateResourceException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class DepartmentService {
    private final DepartmentRepository departments;
    private final EmployeeRepository employees;

    public DepartmentService(DepartmentRepository departments, EmployeeRepository employees) {
        this.departments = departments;
        this.employees = employees;
    }

    public DepartmentResponse create(DepartmentRequest request) {
        if (departments.existsByNameIgnoreCase(request.name().trim()))
            throw new DuplicateResourceException("Department name already exists");
        return toResponse(departments.save(new Department(request.name().trim(), request.description())));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departments.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) { return toResponse(getDepartment(id)); }

    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = getDepartment(id);
        if (!department.getName().equalsIgnoreCase(request.name().trim()) &&
                departments.existsByNameIgnoreCase(request.name().trim()))
            throw new DuplicateResourceException("Department name already exists");
        department.setName(request.name().trim());
        department.setDescription(request.description());
        return toResponse(department);
    }

    public void delete(Long id) {
        Department department = getDepartment(id);
        if (employees.countByDepartmentId(id) > 0)
            throw new IllegalArgumentException("Cannot delete a department that has employees. Reassign or delete its employees first.");
        departments.delete(department);
    }

    public Department getDepartment(Long id) {
        return departments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department not found: " + id));
    }

    private DepartmentResponse toResponse(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription());
    }
}
