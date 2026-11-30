package org.n3gd0r.app.employee.application.ports.in.query;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record GetEmployeeQuery(@NotNull UUID id) {
}
