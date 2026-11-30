package org.n3gd0r.app.employee.application.ports.in.command;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record DeleteEmployeeCommand(@NotNull UUID id) {
}
