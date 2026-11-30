package org.n3gd0r.app.employee.application.ports.in.usecase;

import org.n3gd0r.app.employee.application.ports.in.command.UpdateEmployeeCommand;

import java.util.UUID;

public interface ModifyEmployeeUseCase {
    void updateEmployee(UUID id, UpdateEmployeeCommand command);
}
