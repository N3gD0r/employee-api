package org.n3gd0r.app.employee.adapters.in.web.dto;

import org.n3gd0r.app.employee.application.domain.EmployeeNotFoundException;

public record ErrorMessage(int status, String message) {
    public static ErrorMessage of(EmployeeNotFoundException ex) {
        return new ErrorMessage(404, ex.getMessage());
    }
}
