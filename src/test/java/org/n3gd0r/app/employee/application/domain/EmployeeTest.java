package org.n3gd0r.app.employee.application.domain;

import org.junit.jupiter.api.Test;
import org.n3gd0r.app.employee.EmployeeFixtures;

import static org.assertj.core.api.Assertions.assertThat;
import static org.n3gd0r.app.employee.EmployeeFixtures.OTHER_ID;

class EmployeeTest {
    @Test
    void equalityAndHashCodeDependOnIdRatherThanOtherFields() {
        Employee employee = EmployeeFixtures.employee();
        Employee sameId = EmployeeFixtures.employee();
        sameId.setFirstname("Grace");
        Employee differentId = EmployeeFixtures.employee();
        differentId.setId(OTHER_ID);

        assertThat(employee).isEqualTo(employee).isEqualTo(sameId);
        assertThat(employee.hashCode()).isEqualTo(sameId.hashCode());
        assertThat(employee).isNotEqualTo(differentId).isNotEqualTo(null).isNotEqualTo("employee");
    }

    @Test
    void employeesWithNullIdsHaveEqualIdsAndHashCodes() {
        Employee first = EmployeeFixtures.employee();
        Employee second = EmployeeFixtures.employee();
        first.setId(null);
        second.setId(null);

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isZero().isEqualTo(second.hashCode());
    }
}
