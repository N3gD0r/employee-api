package org.n3gd0r.app.employee;

import org.n3gd0r.app.employee.adapters.out.persistence.model.EmployeeData;
import org.n3gd0r.app.employee.application.domain.Employee;
import org.n3gd0r.app.employee.application.domain.Gender;
import org.n3gd0r.app.employee.application.ports.in.command.CreateEmployeeCommand;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class EmployeeFixtures {
    public static final UUID ID = UUID.fromString("dc8be242-ec71-4239-8de3-a9dd55557e0e");
    public static final UUID OTHER_ID = UUID.fromString("ece20073-dd4a-4899-9b05-aed16d159d1a");
    public static final LocalDate BIRTH_DATE = LocalDate.of(1990, 3, 15);
    public static final LocalDateTime CREATED_AT = LocalDateTime.of(2024, 1, 2, 3, 4, 5);

    private EmployeeFixtures() {
    }

    public static Employee employee() {
        Employee employee = new Employee(ID, "Ada", "Augusta", "Byron", "Milbanke",
                34, Gender.FEMALE, BIRTH_DATE, "Engineer", true);
        employee.setCreatedAt(CREATED_AT);
        return employee;
    }

    public static EmployeeData employeeData() {
        EmployeeData data = new EmployeeData();
        data.setId(ID);
        data.setFirstname("Ada");
        data.setMiddleName("Augusta");
        data.setPaternalName("Byron");
        data.setMaternalName("Milbanke");
        data.setAge(34);
        data.setGender(Gender.FEMALE);
        data.setBirthDate(BIRTH_DATE);
        data.setPosition("Engineer");
        data.setCreatedAt(CREATED_AT);
        data.setActive(true);
        return data;
    }

    public static CreateEmployeeCommand createCommand() {
        return new CreateEmployeeCommand("Ada", "Augusta", "Byron", "Milbanke",
                34, Gender.FEMALE, BIRTH_DATE, "Engineer", true);
    }
}
