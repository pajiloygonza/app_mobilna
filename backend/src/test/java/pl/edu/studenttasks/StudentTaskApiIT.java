package pl.edu.studenttasks;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import pl.edu.studenttasks.repository.StudentRepository;
import pl.edu.studenttasks.repository.TaskRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest(properties = "spring.datasource.password=test")
@AutoConfigureMockMvc
class StudentTaskApiIT {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired MockMvc mvc;
    @Autowired StudentRepository students;
    @Autowired TaskRepository tasks;

    @Test
    void filtersTasksByStudentAndStatus() throws Exception {
        long first = createStudent("filters-first@example.com");
        long second = createStudent("filters-second@example.com");
        createTask(first, "TODO");
        createTask(first, "DONE");
        createTask(second, "DONE");

        mvc.perform(get("/api/v1/tasks").param("studentId", Long.toString(first)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].studentId", everyItem(is((int) first))));
        mvc.perform(get("/api/v1/tasks").param("studentId", Long.toString(first)).param("status", "DONE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("DONE"));
        mvc.perform(get("/api/v1/tasks").param("status", "DONE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].status", everyItem(is("DONE"))));
        mvc.perform(get("/api/v1/tasks").param("status", "UNKNOWN")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/tasks").param("studentId", "-1")).andExpect(status().isBadRequest());
    }

    @Test
    void deletedStudentCannotReceiveTasksOrReuseEmail() throws Exception {
        long student = createStudent("deleted@example.com");
        mvc.perform(delete("/api/v1/students/{id}", student)).andExpect(status().isNoContent());
        mvc.perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Read","status":"TODO","studentId":%d}
                                """.formatted(student)))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Anna","lastName":"Nowak","email":"DELETED@example.com"}
                                """))
                .andExpect(status().isConflict());
    }

    private long createStudent(String email) throws Exception {
        String response = mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Anna","lastName":"Nowak","email":"%s"}
                                """.formatted(email)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    private void createTask(long student, String status) throws Exception {
        mvc.perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Read","status":"%s","studentId":%d}
                                """.formatted(status, student)))
                .andExpect(status().isCreated());
    }

    @Test
    void fullLifecycle() throws Exception {
        String studentJson = """
                {"firstName":"Anna","lastName":"Nowak","email":"anna@example.com"}
                """;
        String created = mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long studentId = ((Number) JsonPath.read(created, "$.id")).longValue();

        mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON).content(studentJson))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/v1/students/{id}", studentId).contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson.replace("Anna", "Maria")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Maria"));

        String taskJson = """
                {"title":"Read","description":"Chapter 1","status":"TODO","studentId":%d}
                """.formatted(studentId);
        String task = mvc.perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON).content(taskJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long taskId = ((Number) JsonPath.read(task, "$.id")).longValue();

        mvc.perform(get("/api/v1/tasks").param("studentId", Long.toString(studentId)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value((int) taskId));
        mvc.perform(put("/api/v1/tasks/{id}", taskId).contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson.replace("TODO", "DONE")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DONE"));

        mvc.perform(delete("/api/v1/students/{id}", studentId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/students/{id}", studentId)).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/tasks/{id}", taskId)).andExpect(status().isNotFound());
        assertTrue(students.findById(studentId).orElseThrow().getDeletedAt() != null);
        assertTrue(tasks.findById(taskId).orElseThrow().getDeletedAt() != null);

        mvc.perform(delete("/api/v1/students/{id}/permanent", studentId)).andExpect(status().isNoContent());
        assertFalse(students.existsById(studentId));
        assertFalse(tasks.existsById(taskId));
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":"Nowak","email":"invalid"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
        mvc.perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Read","status":"UNKNOWN","studentId":1}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deletesTaskIndependently() throws Exception {
        String student = mvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Jan","lastName":"Kowalski","email":"jan@example.com"}
                                """))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long studentId = ((Number) JsonPath.read(student, "$.id")).longValue();
        String task = mvc.perform(post("/api/v1/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Read","status":"TODO","studentId":%d}
                                """.formatted(studentId)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long taskId = ((Number) JsonPath.read(task, "$.id")).longValue();
        mvc.perform(delete("/api/v1/tasks/{id}", taskId)).andExpect(status().isNoContent());
        assertTrue(tasks.findById(taskId).orElseThrow().getDeletedAt() != null);
        mvc.perform(delete("/api/v1/tasks/{id}/permanent", taskId)).andExpect(status().isNoContent());
        assertFalse(tasks.existsById(taskId));
        mvc.perform(get("/api/v1/students/{id}", studentId)).andExpect(status().isOk());
    }
}
