package org.n3gd0r.app.employee.application.ports.in;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.n3gd0r.app.employee.EmployeeFixtures;
import org.n3gd0r.app.employee.application.ports.in.command.CreateEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.command.DeleteEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.command.UpdateEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeeQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeesByNameQuery;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.n3gd0r.app.employee.EmployeeFixtures.ID;

class CommandValidationTest {
    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void acceptsValidCommandsAndOptionalUpdateFields() {
        assertThat(validator.validate(EmployeeFixtures.createCommand())).isEmpty();
        assertThat(validator.validate(new UpdateEmployeeCommand(null, null, null, null,
                null, null, null, null, null))).isEmpty();
        assertThat(validator.validate(new DeleteEmployeeCommand(ID))).isEmpty();
        assertThat(validator.validate(new GetEmployeeQuery(ID))).isEmpty();
        assertThat(validator.validate(new GetEmployeesByNameQuery("Ada"))).isEmpty();
    }

    @Test
    void rejectsInvalidRequiredCreateFields() {
        CreateEmployeeCommand invalid = new CreateEmployeeCommand("", null, " ", "",
                0, null, LocalDate.of(2999, 1, 1), " ", false);

        assertThat(validator.validate(invalid))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactlyInAnyOrder("firstname", "paternalName", "maternalName",
                        "age", "gender", "birthDate", "position");
    }

    @Test
    void rejectsNonpositiveAgeAndFutureBirthDateInUpdate() {
        UpdateEmployeeCommand invalid = new UpdateEmployeeCommand(null, null, null, null,
                -1, null, LocalDate.of(2999, 1, 1), null, null);

        assertThat(validator.validate(invalid))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactlyInAnyOrder("age", "birthDate");
    }

    @Test
    void rejectsMissingIdsAndBlankSearchNames() {
        assertThat(validator.validate(new DeleteEmployeeCommand(null)))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("id");
        assertThat(validator.validate(new GetEmployeeQuery(null)))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("id");
        assertThat(validator.validate(new GetEmployeesByNameQuery(" \t")))
                .extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("name");
    }
}
