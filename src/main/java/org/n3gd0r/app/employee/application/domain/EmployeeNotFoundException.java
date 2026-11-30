package org.n3gd0r.app.employee.application.domain;

import java.util.UUID;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(UUID id) {
        super("Employee with id %s not found".formatted(id));
    }
}
