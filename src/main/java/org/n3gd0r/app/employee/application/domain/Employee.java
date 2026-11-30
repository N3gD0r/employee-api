package org.n3gd0r.app.employee.application.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee {
    private UUID id;
    private String firstname;
    private String middleName;
    private String paternalName;
    private String maternalName;
    private int age;
    private Gender gender;
    private LocalDate birthDate;
    private String position;
    private LocalDateTime createdAt;
    private boolean active;

    public Employee(UUID id,
                    String firstname,
                    String middleName,
                    String fathersName,
                    String mothersName,
                    int age,
                    Gender gender,
                    LocalDate birthDate,
                    String position,
                    boolean active) {
        this.id = id;
        this.firstname = firstname;
        this.middleName = middleName;
        this.paternalName = fathersName;
        this.maternalName = mothersName;
        this.age = age;
        this.gender = gender;
        this.birthDate = birthDate;
        this.position = position;
        this.active = active;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Employee employee)) return false;
        return Objects.equals(id, employee.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
