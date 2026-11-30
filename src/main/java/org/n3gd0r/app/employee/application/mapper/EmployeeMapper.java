package org.n3gd0r.app.employee.application.mapper;

import org.mapstruct.*;
import org.n3gd0r.app.employee.application.domain.Employee;
import org.n3gd0r.app.employee.application.ports.in.command.CreateEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.command.UpdateEmployeeCommand;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EmployeeMapper {
    @Mapping(target = "id", ignore = true)
    Employee toEmployee(CreateEmployeeCommand command);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateEmployee(UpdateEmployeeCommand command, @MappingTarget Employee employee);
}
