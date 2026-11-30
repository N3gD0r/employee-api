package org.n3gd0r.app.employee.application.domain;

import lombok.RequiredArgsConstructor;
import org.n3gd0r.app.employee.application.mapper.EmployeeMapper;
import org.n3gd0r.app.employee.application.ports.in.EmployeeUseCase;
import org.n3gd0r.app.employee.application.ports.in.command.CreateEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.command.DeleteEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.command.UpdateEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.query.GetAllEmployeesQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeeQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeesByNameQuery;
import org.n3gd0r.app.employee.application.ports.out.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeService implements EmployeeUseCase {
    private final EmployeeMapper mapper;
    private final EmployeeRepository repository;

    @Override
    public Employee getEmployee(GetEmployeeQuery query) {
        return repository.loadEmployee(query.id());
    }

    @Override
    public Collection<Employee> getAll(GetAllEmployeesQuery query) {
        return repository.loadAll();
    }

    @Override
    public Collection<Employee> getAllByName(GetEmployeesByNameQuery query) {
        return repository.loadAllByName(query.name());
    }

    @Override
    public void updateEmployee(UUID id, UpdateEmployeeCommand command) {
        Employee employee = repository.loadEmployee(id);
        mapper.updateEmployee(command, employee);
        repository.save(employee);
    }

    @Override
    public Employee addNewEmployee(CreateEmployeeCommand command) {
        Employee employee = mapper.toEmployee(command);
        employee = repository.save(employee);
        return employee;
    }

    @Override
    public void removeEmployee(DeleteEmployeeCommand command) {
        Employee employee = repository.loadEmployee(command.id());
        repository.deleteEmployee(employee);
    }
}
