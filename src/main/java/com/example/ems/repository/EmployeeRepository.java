package com.example.ems.repository;

import com.example.ems.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmailIgnoreCase(String email);
    Optional<Employee> findByEmailIgnoreCase(String email);

    @Query("select e from Employee e join fetch e.department d " +
           "where (:search is null or :search = '' or " +
           "lower(e.firstName) like lower(concat('%', :search, '%')) or " +
           "lower(e.lastName) like lower(concat('%', :search, '%')) or " +
           "lower(e.email) like lower(concat('%', :search, '%'))) " +
           "and (:departmentId is null or d.id = :departmentId)")
    Page<Employee> search(@Param("search") String search, @Param("departmentId") Long departmentId, Pageable pageable);

    long countByDepartmentId(Long departmentId);
}
