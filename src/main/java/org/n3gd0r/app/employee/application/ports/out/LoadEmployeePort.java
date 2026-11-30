package org.n3gd0r.app.employee.application.ports.out;

import org.n3gd0r.app.employee.application.domain.Employee;

import java.util.UUID;

public interface LoadEmployeePort {
    Employee loadEmployee(UUID id);
}
