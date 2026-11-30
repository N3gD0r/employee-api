package org.n3gd0r.app.employee.application.ports.in.query;

import jakarta.validation.constraints.NotBlank;

public record GetEmployeesByNameQuery(@NotBlank String name) {
}
