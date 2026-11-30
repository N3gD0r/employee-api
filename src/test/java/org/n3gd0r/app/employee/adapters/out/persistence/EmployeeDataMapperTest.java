package org.n3gd0r.app.employee.adapters.out.persistence;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.n3gd0r.app.employee.EmployeeFixtures;
import org.n3gd0r.app.employee.adapters.out.persistence.model.EmployeeData;
import org.n3gd0r.app.employee.application.domain.Employee;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeDataMapperTest {
    private final EmployeeDataMapper mapper = Mappers.getMapper(EmployeeDataMapper.class);

    @Test
    void mapsEveryDomainFieldToPersistenceAndBack() {
        Employee employee = EmployeeFixtures.employee();

        EmployeeData data = mapper.toJPA(employee);
        Employee mappedEmployee = mapper.toDomain(data);

        assertThat(data).usingRecursiveComparison().isEqualTo(EmployeeFixtures.employeeData());
        assertThat(mappedEmployee).usingRecursiveComparison().isEqualTo(employee);
    }

    @Test
    void mapsNullInputsToNull() {
        assertThat(mapper.toJPA(null)).isNull();
        assertThat(mapper.toDomain(null)).isNull();
    }
}
