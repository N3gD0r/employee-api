package org.n3gd0r.app.employee.adapters.out.persistence;

import lombok.RequiredArgsConstructor;
import org.n3gd0r.app.employee.adapters.out.persistence.model.EmployeeData;
import org.n3gd0r.app.employee.application.domain.Employee;
import org.n3gd0r.app.employee.application.domain.EmployeeNotFoundException;
import org.n3gd0r.app.employee.application.ports.out.EmployeeRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class EmployeeDataRepository implements EmployeeRepository {
    private final SpringDataJpaEmployeeRepository repository;
    private final EmployeeDataMapper mapper;

    @Override
    public void deleteEmployee(Employee employee) {
        EmployeeData jpaEntity = mapper.toJPA(employee);
        repository.delete(jpaEntity);
    }

    @Override
    public Collection<Employee> loadAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public Collection<Employee> loadAllByName(String name) {
        return repository.filterByName(name).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Employee loadEmployee(UUID id) {
        EmployeeData jpaEntity = repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        return mapper.toDomain(jpaEntity);
    }

    @Override
    public Employee save(Employee employee) {
        EmployeeData jpaEntity = mapper.toJPA(employee);
        jpaEntity = repository.save(jpaEntity);
        employee = mapper.toDomain(jpaEntity);
        return employee;
    }
}
