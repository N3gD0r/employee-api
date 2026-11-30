package org.n3gd0r.app.employee.adapters.in.web;

import org.jspecify.annotations.NullMarked;
import org.n3gd0r.app.employee.adapters.in.web.controller.EmployeeController;
import org.n3gd0r.app.employee.application.domain.Employee;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class EmployeeAssembler implements RepresentationModelAssembler<Employee, EntityModel<Employee>> {
    @NullMarked
    @Override
    public EntityModel<Employee> toModel(Employee entity) {
        return EntityModel.of(entity,
                linkTo(methodOn(EmployeeController.class).getEmployee(entity.getId())).withSelfRel(),
                linkTo(methodOn(EmployeeController.class).getEmployees()).withRel(IanaLinkRelations.COLLECTION),
                linkTo(methodOn(EmployeeController.class).getEmployeesByName(entity.getFirstname())).withRel(IanaLinkRelations.ITEM),
                linkTo(methodOn(EmployeeController.class).putEmployee(entity.getId(), null)).withRel(IanaLinkRelations.EDIT),
                linkTo(methodOn(EmployeeController.class).deleteEmployee(entity.getId())).withRel("delete"));
    }
}
