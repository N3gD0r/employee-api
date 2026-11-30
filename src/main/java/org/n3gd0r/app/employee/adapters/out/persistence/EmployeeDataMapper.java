package org.n3gd0r.app.employee.adapters.out.persistence;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.n3gd0r.app.employee.adapters.out.persistence.model.EmployeeData;
import org.n3gd0r.app.employee.application.domain.Employee;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface EmployeeDataMapper {
    Employee toDomain(EmployeeData employeeData);

    EmployeeData toJPA(Employee employee);
}
