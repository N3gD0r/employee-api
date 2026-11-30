package org.n3gd0r.app.employee.adapters.out.persistence;

import org.n3gd0r.app.employee.adapters.out.persistence.model.EmployeeData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface SpringDataJpaEmployeeRepository extends JpaRepository<EmployeeData, UUID> {
    @Query("SELECT e FROM employee  e WHERE e.firstname LIKE %?1% OR e.middleName LIKE %?1%")
    List<EmployeeData> filterByName(String name);
}
