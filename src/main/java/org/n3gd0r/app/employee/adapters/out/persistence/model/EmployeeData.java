package org.n3gd0r.app.employee.adapters.out.persistence.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.n3gd0r.app.employee.application.domain.Gender;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity(name = "employee")
public class EmployeeData {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String firstname;
    private String middleName;
    @Column(nullable = false)
    private String paternalName;
    @Column(nullable = false)
    private String maternalName;
    @Column(nullable = false)
    private int age;
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(nullable = false)
    private LocalDate birthDate;
    @Column(nullable = false)
    private String position;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    @Column(nullable = false)
    private boolean active;

    @PrePersist
    void pre() {
        createdAt = LocalDateTime.now();
    }
}
