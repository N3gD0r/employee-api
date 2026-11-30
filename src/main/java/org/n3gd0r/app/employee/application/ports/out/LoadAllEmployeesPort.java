package org.n3gd0r.app.employee.application.ports.out;

import org.n3gd0r.app.employee.application.domain.Employee;

import java.util.Collection;

public interface LoadAllEmployeesPort {
    Collection<Employee> loadAll();

    Collection<Employee> loadAllByName(String name);
}
