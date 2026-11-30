package org.n3gd0r.app.employee.application.ports.in.command;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import org.n3gd0r.app.employee.application.domain.Gender;

import java.time.LocalDate;

public record CreateEmployeeCommand(
        @NotBlank String firstname,
        @Nullable String middleName,
        @NotBlank String paternalName,
        @NotBlank String maternalName,
        @Positive int age,
        @NotNull Gender gender,
        @Past LocalDate birthDate,
        @NotBlank String position,
        boolean active) {
}
