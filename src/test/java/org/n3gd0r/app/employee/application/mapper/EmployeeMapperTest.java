package org.n3gd0r.app.employee.application.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.n3gd0r.app.employee.EmployeeFixtures;
import org.n3gd0r.app.employee.application.domain.Employee;
import org.n3gd0r.app.employee.application.domain.Gender;
import org.n3gd0r.app.employee.application.ports.in.command.UpdateEmployeeCommand;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.n3gd0r.app.employee.EmployeeFixtures.BIRTH_DATE;
import static org.n3gd0r.app.employee.EmployeeFixtures.CREATED_AT;
import static org.n3gd0r.app.employee.EmployeeFixtures.ID;

class EmployeeMapperTest {
    private final EmployeeMapper mapper = Mappers.getMapper(EmployeeMapper.class);

    @Test
    void createsEmployeeWithAllCommandFieldsAndNoGeneratedFields() {
        Employee employee = mapper.toEmployee(EmployeeFixtures.createCommand());

        assertThat(employee)
                .extracting(Employee::getId, Employee::getFirstname, Employee::getMiddleName,
                        Employee::getPaternalName, Employee::getMaternalName, Employee::getAge,
                        Employee::getGender, Employee::getBirthDate, Employee::getPosition,
                        Employee::getCreatedAt, Employee::isActive)
                .containsExactly(null, "Ada", "Augusta", "Byron", "Milbanke", 34,
                        Gender.FEMALE, BIRTH_DATE, "Engineer", null, true);
    }

    @Test
    void returnsNullForNullCreateCommand() {
        assertThat(mapper.toEmployee(null)).isNull();
    }

    @Test
    void updatesAllSuppliedFieldsWithoutChangingIdentityOrCreationTime() {
        Employee employee = EmployeeFixtures.employee();
        LocalDate newBirthDate = LocalDate.of(1980, 12, 9);
        UpdateEmployeeCommand command = new UpdateEmployeeCommand("Grace", "Brewster", "Murray",
                "Hopper", 45, Gender.NOT_SPECIFIED, newBirthDate, "Admiral", false);

        mapper.updateEmployee(command, employee);

        assertThat(employee)
                .extracting(Employee::getId, Employee::getFirstname, Employee::getMiddleName,
                        Employee::getPaternalName, Employee::getMaternalName, Employee::getAge,
                        Employee::getGender, Employee::getBirthDate, Employee::getPosition,
                        Employee::getCreatedAt, Employee::isActive)
                .containsExactly(ID, "Grace", "Brewster", "Murray", "Hopper", 45,
                        Gender.NOT_SPECIFIED, newBirthDate, "Admiral", CREATED_AT, false);
    }

    @Test
    void ignoresMissingUpdateFieldsButAppliesFalseAndNumericValues() {
        Employee employee = EmployeeFixtures.employee();
        UpdateEmployeeCommand command = new UpdateEmployeeCommand(null, null, null, null,
                40, null, null, null, false);

        mapper.updateEmployee(command, employee);

        assertThat(employee)
                .extracting(Employee::getId, Employee::getFirstname, Employee::getMiddleName,
                        Employee::getPaternalName, Employee::getMaternalName, Employee::getAge,
                        Employee::getGender, Employee::getBirthDate, Employee::getPosition,
                        Employee::getCreatedAt, Employee::isActive)
                .containsExactly(ID, "Ada", "Augusta", "Byron", "Milbanke", 40,
                        Gender.FEMALE, BIRTH_DATE, "Engineer", CREATED_AT, false);
    }

    @Test
    void leavesEmployeeUnchangedForNullOrEmptyUpdate() {
        Employee employee = EmployeeFixtures.employee();
        UpdateEmployeeCommand empty = new UpdateEmployeeCommand(null, null, null, null,
                null, null, null, null, null);

        mapper.updateEmployee(null, employee);
        mapper.updateEmployee(empty, employee);

        assertThat(employee).usingRecursiveComparison().isEqualTo(EmployeeFixtures.employee());
    }
}
