package org.n3gd0r.app.employee.application.ports.in.command;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import org.n3gd0r.app.employee.application.domain.Gender;

import java.time.LocalDate;

public record UpdateEmployeeCommand(
        String firstname,
        String middleName,
        String paternalName,
        String maternalName,
        @Positive Integer age,
        Gender gender,
        @Past LocalDate birthDate,
        String position,
        Boolean active) {
}
