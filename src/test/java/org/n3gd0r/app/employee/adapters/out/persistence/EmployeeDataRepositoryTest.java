package org.n3gd0r.app.employee.adapters.out.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.n3gd0r.app.employee.EmployeeFixtures;
import org.n3gd0r.app.employee.adapters.out.persistence.model.EmployeeData;
import org.n3gd0r.app.employee.application.domain.Employee;
import org.n3gd0r.app.employee.application.domain.EmployeeNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.n3gd0r.app.employee.EmployeeFixtures.ID;
import static org.n3gd0r.app.employee.EmployeeFixtures.OTHER_ID;

@ExtendWith(MockitoExtension.class)
class EmployeeDataRepositoryTest {
    @Mock
    private SpringDataJpaEmployeeRepository jpaRepository;

    private EmployeeDataRepository repository;

    @BeforeEach
    void setUp() {
        repository = new EmployeeDataRepository(jpaRepository, Mappers.getMapper(EmployeeDataMapper.class));
    }

    @Test
    void loadsAndMapsAnEmployee() {
        when(jpaRepository.findById(ID)).thenReturn(Optional.of(EmployeeFixtures.employeeData()));

        Employee result = repository.loadEmployee(ID);

        assertThat(result).usingRecursiveComparison().isEqualTo(EmployeeFixtures.employee());
        verify(jpaRepository).findById(ID);
    }

    @Test
    void reportsTheMissingEmployeeId() {
        when(jpaRepository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> repository.loadEmployee(ID))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessage("Employee with id %s not found".formatted(ID));
    }

    @Test
    void mapsAllEmployeesInRepositoryOrder() {
        EmployeeData second = EmployeeFixtures.employeeData();
        second.setId(OTHER_ID);
        second.setFirstname("Grace");
        when(jpaRepository.findAll()).thenReturn(List.of(EmployeeFixtures.employeeData(), second));

        assertThat(repository.loadAll())
                .extracting(Employee::getFirstname)
                .containsExactly("Ada", "Grace");
        verify(jpaRepository).findAll();
    }

    @Test
    void returnsAnEmptyCollectionWhenThereAreNoEmployees() {
        when(jpaRepository.findAll()).thenReturn(List.of());

        assertThat(repository.loadAll()).isEmpty();
    }

    @Test
    void filtersByNameAndMapsTheResults() {
        when(jpaRepository.filterByName("Aug")).thenReturn(List.of(EmployeeFixtures.employeeData()));

        assertThat(repository.loadAllByName("Aug"))
                .singleElement()
                .usingRecursiveComparison()
                .isEqualTo(EmployeeFixtures.employee());
        verify(jpaRepository).filterByName("Aug");
    }

    @Test
    void savesMappedDataAndReturnsThePersistedValues() {
        Employee employee = EmployeeFixtures.employee();
        employee.setId(null);
        employee.setCreatedAt(null);
        when(jpaRepository.save(any(EmployeeData.class))).thenReturn(EmployeeFixtures.employeeData());

        Employee result = repository.save(employee);

        ArgumentCaptor<EmployeeData> saved = ArgumentCaptor.forClass(EmployeeData.class);
        verify(jpaRepository).save(saved.capture());
        EmployeeData expectedInput = EmployeeFixtures.employeeData();
        expectedInput.setId(null);
        expectedInput.setCreatedAt(null);
        assertThat(saved.getValue()).usingRecursiveComparison().isEqualTo(expectedInput);
        assertThat(result).usingRecursiveComparison().isEqualTo(EmployeeFixtures.employee());
    }

    @Test
    void propagatesPersistenceFailures() {
        DataIntegrityViolationException failure = new DataIntegrityViolationException("save failed");
        when(jpaRepository.save(any(EmployeeData.class))).thenThrow(failure);

        assertThatThrownBy(() -> repository.save(EmployeeFixtures.employee())).isSameAs(failure);
    }

    @Test
    void deletesTheMappedEmployee() {
        repository.deleteEmployee(EmployeeFixtures.employee());

        ArgumentCaptor<EmployeeData> deleted = ArgumentCaptor.forClass(EmployeeData.class);
        verify(jpaRepository).delete(deleted.capture());
        assertThat(deleted.getValue()).usingRecursiveComparison().isEqualTo(EmployeeFixtures.employeeData());
    }
}
