package org.n3gd0r.app.employee;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.n3gd0r.app.employee.adapters.out.persistence.SpringDataJpaEmployeeRepository;
import org.n3gd0r.app.employee.adapters.out.persistence.model.EmployeeData;
import org.n3gd0r.app.employee.application.domain.Gender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.endsWith;
import static org.n3gd0r.app.employee.EmployeeFixtures.BIRTH_DATE;
import static org.n3gd0r.app.employee.EmployeeFixtures.ID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
// The existing security test starter adds filters that are absent from the application runtime.
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class EmployeeApplicationTests {
    private static final String EMPLOYEES_URL = "/api/1.0/employees";
    private static final String CREATE_EMPLOYEE = """
            {
              "firstname": "Ada",
              "middleName": "Augusta",
              "paternalName": "Byron",
              "maternalName": "Milbanke",
              "age": 34,
              "gender": "FEMALE",
              "birthDate": "1990-03-15",
              "position": "Engineer",
              "active": true
            }
            """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private SpringDataJpaEmployeeRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void createsAnEmployeeAndReturnsItsLocationAndRepresentation() throws Exception {
        MvcResult result = mvc.perform(post(EMPLOYEES_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaTypes.HAL_JSON)
                        .content(CREATE_EMPLOYEE))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.firstname").value("Ada"))
                .andExpect(jsonPath("$.paternalName").value("Byron"))
                .andExpect(jsonPath("$.maternalName").value("Milbanke"))
                .andExpect(jsonPath("$.active").value(true))
                .andReturn();

        String location = result.getResponse().getHeader("Location");
        assertThat(location).isNotNull();
        String path = URI.create(location).getPath();
        UUID id = UUID.fromString(path.substring(path.lastIndexOf('/') + 1));
        assertThat(path).endsWith("/employees/" + id);
        jsonPath("$.id").value(id.toString()).match(result);
        jsonPath("$._links.self.href", endsWith("/employees/" + id)).match(result);
        EmployeeData saved = repository.findById(id).orElseThrow();
        assertThat(saved)
                .extracting(EmployeeData::getFirstname, EmployeeData::getMiddleName,
                        EmployeeData::getPaternalName, EmployeeData::getMaternalName,
                        EmployeeData::getAge, EmployeeData::getGender, EmployeeData::getBirthDate,
                        EmployeeData::getPosition, EmployeeData::isActive)
                .containsExactly("Ada", "Augusta", "Byron", "Milbanke", 34,
                        Gender.FEMALE, BIRTH_DATE, "Engineer", true);
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void getsAnEmployeeWithOperationLinkRelations() throws Exception {
        EmployeeData employee = saveEmployee("Ada", "Augusta", "Byron");
        String employeeSuffix = "/employees/" + employee.getId();

        mvc.perform(get(EMPLOYEES_URL + "/{id}", employee.getId()).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employee.getId().toString()))
                .andExpect(jsonPath("$.firstname").value("Ada"))
                .andExpect(jsonPath("$._links.self.href", endsWith(employeeSuffix)))
                .andExpect(jsonPath("$._links.collection.href", endsWith("/employees")))
                .andExpect(jsonPath("$._links.item.href", endsWith("/employees/search?name=Ada")))
                .andExpect(jsonPath("$._links.edit.href", endsWith(employeeSuffix)))
                .andExpect(jsonPath("$._links.delete.href", endsWith(employeeSuffix)));
    }

    @Test
    void listsAllEmployees() throws Exception {
        saveEmployee("Ada", "Augusta", "Byron");
        saveEmployee("Grace", "Brewster", "Murray");

        mvc.perform(get(EMPLOYEES_URL).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.employeeList[*].firstname",
                        containsInAnyOrder("Ada", "Grace")));
    }

    @Test
    void listsNoEmployeesWhenTheRepositoryIsEmpty() throws Exception {
        mvc.perform(get(EMPLOYEES_URL).accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded").doesNotExist());
    }

    @Test
    void searchesFirstnameAndMiddleNameWithoutMatchingPaternalName() throws Exception {
        saveEmployee("Ada", null, "Byron");
        saveEmployee("Grace", "Adaline", "Murray");
        saveEmployee("Alan", "Mathison", "Ada");

        mvc.perform(get(EMPLOYEES_URL + "/search").param("name", "Ada").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.employeeList[*].firstname",
                        containsInAnyOrder("Ada", "Grace")));

        mvc.perform(get(EMPLOYEES_URL + "/search").param("name", "Unmatched").accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded").doesNotExist());
    }

    @Test
    void partiallyUpdatesAnEmployeeWithoutOverwritingUnspecifiedFields() throws Exception {
        EmployeeData employee = saveEmployee("Ada", "Augusta", "Byron");
        UUID id = employee.getId();
        entityManager.clear();
        var createdAt = repository.findById(id).orElseThrow().getCreatedAt();

        mvc.perform(put(EMPLOYEES_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstname": "Grace", "age": 45, "active": false}
                                """))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        entityManager.flush();
        entityManager.clear();
        EmployeeData updated = repository.findById(id).orElseThrow();
        assertThat(updated)
                .extracting(EmployeeData::getFirstname, EmployeeData::getMiddleName,
                        EmployeeData::getPaternalName, EmployeeData::getMaternalName,
                        EmployeeData::getAge, EmployeeData::getGender, EmployeeData::getBirthDate,
                        EmployeeData::getPosition, EmployeeData::isActive)
                .containsExactly("Grace", "Augusta", "Byron", "Milbanke", 45,
                        Gender.FEMALE, BIRTH_DATE, "Engineer", false);
        assertThat(updated.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void deletesAnEmployee() throws Exception {
        UUID id = saveEmployee("Ada", "Augusta", "Byron").getId();

        mvc.perform(delete(EMPLOYEES_URL + "/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        entityManager.flush();
        entityManager.clear();
        assertThat(repository.findById(id)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "PUT", "DELETE"})
    void returnsNotFoundForAnUnknownEmployee(String method) throws Exception {
        MockHttpServletRequestBuilder request = switch (method) {
            case "GET" -> get(EMPLOYEES_URL + "/{id}", ID);
            case "PUT" -> put(EMPLOYEES_URL + "/{id}", ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}");
            case "DELETE" -> delete(EMPLOYEES_URL + "/{id}", ID);
            default -> throw new IllegalArgumentException("Unexpected method: " + method);
        };

        mvc.perform(request)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee with id %s not found".formatted(ID)));
    }

    @Test
    void rejectsInvalidCreationWithoutPersistingAnything() throws Exception {
        mvc.perform(post(EMPLOYEES_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstname": " ",
                                  "paternalName": "Byron",
                                  "maternalName": "Milbanke",
                                  "age": 0,
                                  "gender": null,
                                  "birthDate": "2999-01-01",
                                  "position": "Engineer",
                                  "active": true
                                }
                                """))
                .andExpect(status().isBadRequest());

        assertThat(repository.count()).isZero();
    }

    @Test
    void rejectsInvalidUpdatesWithoutChangingTheEmployee() throws Exception {
        UUID id = saveEmployee("Ada", "Augusta", "Byron").getId();

        mvc.perform(put(EMPLOYEES_URL + "/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstname": "Grace", "age": -1, "birthDate": "2999-01-01"}
                                """))
                .andExpect(status().isBadRequest());

        entityManager.flush();
        entityManager.clear();
        assertThat(repository.findById(id).orElseThrow())
                .extracting(EmployeeData::getFirstname, EmployeeData::getAge, EmployeeData::getBirthDate)
                .containsExactly("Ada", 34, BIRTH_DATE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  "})
    void rejectsBlankSearchNames(String name) throws Exception {
        mvc.perform(get(EMPLOYEES_URL + "/search").param("name", name))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsAMissingSearchName() throws Exception {
        mvc.perform(get(EMPLOYEES_URL + "/search"))
                .andExpect(status().isBadRequest());
    }

    private EmployeeData saveEmployee(String firstname, String middleName, String paternalName) {
        EmployeeData employee = EmployeeFixtures.employeeData();
        employee.setId(null);
        employee.setCreatedAt(null);
        employee.setFirstname(firstname);
        employee.setMiddleName(middleName);
        employee.setPaternalName(paternalName);
        return repository.saveAndFlush(employee);
    }
}
