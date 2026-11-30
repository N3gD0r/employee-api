package org.n3gd0r.app.employee.application.ports.in.usecase;

import org.n3gd0r.app.employee.application.domain.Employee;
import org.n3gd0r.app.employee.application.ports.in.query.GetAllEmployeesQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeeQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeesByNameQuery;

import java.util.Collection;

public interface GetEmployeeUseCase {
    Employee getEmployee(GetEmployeeQuery query);

    Collection<Employee> getAll(GetAllEmployeesQuery query);

    Collection<Employee> getAllByName(GetEmployeesByNameQuery query);
}
