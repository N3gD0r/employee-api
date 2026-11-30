package org.n3gd0r.app.employee.adapters.in.web.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.n3gd0r.app.employee.adapters.in.web.EmployeeAssembler;
import org.n3gd0r.app.employee.application.ports.in.EmployeeUseCase;
import org.n3gd0r.app.employee.application.ports.in.command.CreateEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.command.DeleteEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.command.UpdateEmployeeCommand;
import org.n3gd0r.app.employee.application.ports.in.query.GetAllEmployeesQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeeQuery;
import org.n3gd0r.app.employee.application.ports.in.query.GetEmployeesByNameQuery;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/{version}/employees", version = "1.0")
public class EmployeeController {
    private final EmployeeUseCase employeeUseCase;
    private final EmployeeAssembler hateoasAssembler;

    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployee(@PathVariable UUID id) {
        var employee = employeeUseCase.getEmployee(new GetEmployeeQuery(id));
        var model = hateoasAssembler.toModel(employee);
        return ResponseEntity.ok(model);
    }

    @GetMapping
    public ResponseEntity<?> getEmployees() {
        var employees = employeeUseCase.getAll(new GetAllEmployeesQuery());
        var model = hateoasAssembler.toCollectionModel(employees);
        return ResponseEntity.ok(model);
    }

    @PostMapping
    public ResponseEntity<?> postEmployees(@Valid @RequestBody CreateEmployeeCommand dto) {
        var employee = employeeUseCase.addNewEmployee(dto);
        var model = hateoasAssembler.toModel(employee);
        return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> putEmployee(@PathVariable UUID id, @Valid @RequestBody UpdateEmployeeCommand dto) {
        employeeUseCase.updateEmployee(id, dto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable UUID id) {
        employeeUseCase.removeEmployee(new DeleteEmployeeCommand(id));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<?> getEmployeesByName(@NotBlank @RequestParam String name) {
        var employees = employeeUseCase.getAllByName(new GetEmployeesByNameQuery(name));
        var model = hateoasAssembler.toCollectionModel(employees);
        return ResponseEntity.ok(model);
    }
}
