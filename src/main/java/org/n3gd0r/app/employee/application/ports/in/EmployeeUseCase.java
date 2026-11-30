package org.n3gd0r.app.employee.application.ports.in;

import org.n3gd0r.app.employee.application.ports.in.usecase.GetEmployeeUseCase;
import org.n3gd0r.app.employee.application.ports.in.usecase.ModifyEmployeeUseCase;
import org.n3gd0r.app.employee.application.ports.in.usecase.NewEmployeeUseCase;
import org.n3gd0r.app.employee.application.ports.in.usecase.RemoveEmployeeUseCase;

public interface EmployeeUseCase extends NewEmployeeUseCase, ModifyEmployeeUseCase, RemoveEmployeeUseCase, GetEmployeeUseCase {
}
