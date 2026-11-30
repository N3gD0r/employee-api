package org.n3gd0r.app.employee.application.ports.out;

import org.n3gd0r.app.employee.application.domain.Employee;

public interface DeleteEmployeePort {
    void deleteEmployee(Employee employee);
}
