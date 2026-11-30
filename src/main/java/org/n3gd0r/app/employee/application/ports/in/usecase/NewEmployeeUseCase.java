package org.n3gd0r.app.employee.application.ports.in.usecase;

import org.n3gd0r.app.employee.application.domain.Employee;
import org.n3gd0r.app.employee.application.ports.in.command.CreateEmployeeCommand;

public interface NewEmployeeUseCase {
    Employee addNewEmployee(CreateEmployeeCommand command);
}
