package org.n3gd0r.app.employee.application.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.n3gd0r.app.employee.EmployeeFixtures;
import org.n3gd0r.app.employee.application.mapper.EmployeeMapper;
import org.n3gd0r.app.employee.application.ports.in.command.DeleteEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.command.UpdateEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.query.GetAllEmployeesQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeeQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeesByNameQuery;
import org.n3gd0r.app.employee.application.ports.out.EmployeeRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.n3gd0r.app.employee.EmployeeFixtures.CREATED_AT;
import static org.n3gd0r.app.employee.EmployeeFixtures.ID;
import static org.n3gd0r.app.employee.EmployeeFixtures.OTHER_ID;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock
    private EmployeeRepository repository;

    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService(Mappers.getMapper(EmployeeMapper.class), repository);
    }

    @Test
    void getsAnEmployeeById() {
        Employee expected = EmployeeFixtures.employee();
        when(repository.loadEmployee(ID)).thenReturn(expected);

        Employee result = service.getEmployee(new GetEmployeeQuery(ID));

        assertThat(result).isSameAs(expected);
        verify(repository).loadEmployee(ID);
    }

    @Test
    void getsAllEmployees() {
        Employee first = EmployeeFixtures.employee();
        Employee second = EmployeeFixtures.employee();
        second.setId(OTHER_ID);
        when(repository.loadAll()).thenReturn(List.of(first, second));

        assertThat(service.getAll(new GetAllEmployeesQuery())).containsExactly(first, second);
        verify(repository).loadAll();
    }

    @Test
    void findsEmployeesByTheRequestedName() {
        Employee employee = EmployeeFixtures.employee();
        when(repository.loadAllByName("Ada")).thenReturn(List.of(employee));

        assertThat(service.getAllByName(new GetEmployeesByNameQuery("Ada"))).containsExactly(employee);
        verify(repository).loadAllByName("Ada");
    }

    @Test
    void createsAndReturnsThePersistedEmployee() {
        Employee persisted = EmployeeFixtures.employee();
        when(repository.save(any(Employee.class))).thenReturn(persisted);

        Employee result = service.addNewEmployee(EmployeeFixtures.createCommand());

        ArgumentCaptor<Employee> saved = ArgumentCaptor.forClass(Employee.class);
        verify(repository).save(saved.capture());
        assertThat(result).isSameAs(persisted);
        assertThat(saved.getValue())
                .extracting(Employee::getId, Employee::getFirstname, Employee::getPaternalName,
                        Employee::getMaternalName, Employee::getCreatedAt)
                .containsExactly(null, "Ada", "Byron", "Milbanke", null);
    }

    @Test
    void updatesTheLoadedEmployeeBeforeSavingIt() {
        Employee employee = EmployeeFixtures.employee();
        when(repository.loadEmployee(ID)).thenReturn(employee);
        UpdateEmployeeCommand command = new UpdateEmployeeCommand("Grace", null, null, null,
                null, null, null, null, false);

        service.updateEmployee(ID, command);

        assertThat(employee)
                .extracting(Employee::getId, Employee::getFirstname, Employee::getMiddleName,
                        Employee::getCreatedAt, Employee::isActive)
                .containsExactly(ID, "Grace", "Augusta", CREATED_AT, false);
        InOrder order = inOrder(repository);
        order.verify(repository).loadEmployee(ID);
        order.verify(repository).save(employee);
    }

    @Test
    void doesNotSaveWhenTheEmployeeToUpdateDoesNotExist() {
        when(repository.loadEmployee(ID)).thenThrow(new EmployeeNotFoundException(ID));
        UpdateEmployeeCommand command = new UpdateEmployeeCommand("Grace", null, null, null,
                null, null, null, null, null);

        assertThatThrownBy(() -> service.updateEmployee(ID, command))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessage("Employee with id %s not found".formatted(ID));
        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void deletesTheLoadedEmployee() {
        Employee employee = EmployeeFixtures.employee();
        when(repository.loadEmployee(ID)).thenReturn(employee);

        service.removeEmployee(new DeleteEmployeeCommand(ID));

        InOrder order = inOrder(repository);
        order.verify(repository).loadEmployee(ID);
        order.verify(repository).deleteEmployee(employee);
    }

    @Test
    void doesNotDeleteWhenTheEmployeeDoesNotExist() {
        when(repository.loadEmployee(ID)).thenThrow(new EmployeeNotFoundException(ID));

        assertThatThrownBy(() -> service.removeEmployee(new DeleteEmployeeCommand(ID)))
                .isInstanceOf(EmployeeNotFoundException.class);
        verify(repository, never()).deleteEmployee(any(Employee.class));
    }
}
