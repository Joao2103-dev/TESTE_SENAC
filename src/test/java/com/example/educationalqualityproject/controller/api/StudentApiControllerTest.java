package com.example.educationalqualityproject.controller.api;

import com.example.educationalqualityproject.entity.Student;
import com.example.educationalqualityproject.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração da camada web para StudentApiController.
 * Utiliza @WebMvcTest para testar somente a camada de controller.
 */
@WebMvcTest(StudentApiController.class)
@DisplayName("StudentApiController - Testes de API REST")
class StudentApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    private ObjectMapper objectMapper;
    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        student1 = new Student("João Silva", "joao@email.com", "2024001");
        student1.setId("id-001");

        student2 = new Student("Maria Santos", "maria@email.com", "2024002");
        student2.setId("id-002");
    }

    // ===================== GET ALL =====================

    @Test
    @DisplayName("GET /api/students deve retornar lista de alunos com status 200")
    void getAllStudents_shouldReturn200_withStudentList() throws Exception {
        List<Student> students = Arrays.asList(student1, student2);
        when(studentService.getAllStudents()).thenReturn(students);

        mockMvc.perform(get("/api/students")
                .accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("João Silva")))
                .andExpect(jsonPath("$[0].email", is("joao@email.com")))
                .andExpect(jsonPath("$[1].name", is("Maria Santos")));
    }

    @Test
    @DisplayName("GET /api/students deve retornar lista vazia quando não há alunos")
    void getAllStudents_shouldReturnEmptyList_whenNoStudents() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of());

        mockMvc.perform(get("/api/students")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ===================== GET BY ID =====================

    @Test
    @DisplayName("GET /api/students/{id} deve retornar aluno quando encontrado")
    void getStudentById_shouldReturn200_whenFound() throws Exception {
        when(studentService.getStudentById("id-001")).thenReturn(Optional.of(student1));

        mockMvc.perform(get("/api/students/id-001")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("id-001")))
                .andExpect(jsonPath("$.name", is("João Silva")))
                .andExpect(jsonPath("$.registrationNumber", is("2024001")));
    }

    @Test
    @DisplayName("GET /api/students/{id} deve retornar 404 quando não encontrado")
    void getStudentById_shouldReturn404_whenNotFound() throws Exception {
        when(studentService.getStudentById("inexistente")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/students/inexistente")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // ===================== POST =====================

    @Test
    @DisplayName("POST /api/students deve criar aluno e retornar 201")
    void createStudent_shouldReturn201_whenCreated() throws Exception {
        Student novoAluno = new Student("Carlos Pereira", "carlos@email.com", "2024003");
        when(studentService.existsByEmail(anyString())).thenReturn(false);
        when(studentService.existsByRegistrationNumber(anyString())).thenReturn(false);
        when(studentService.saveStudent(any(Student.class))).thenReturn(novoAluno);

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(novoAluno)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Carlos Pereira")))
                .andExpect(jsonPath("$.email", is("carlos@email.com")));
    }

    @Test
    @DisplayName("POST /api/students deve retornar 409 quando email já existe")
    void createStudent_shouldReturn409_whenEmailConflict() throws Exception {
        when(studentService.existsByEmail("joao@email.com")).thenReturn(true);

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student1)))
                .andExpect(status().isConflict());

        verify(studentService, never()).saveStudent(any());
    }

    @Test
    @DisplayName("POST /api/students deve retornar 409 quando matrícula já existe")
    void createStudent_shouldReturn409_whenRegistrationConflict() throws Exception {
        when(studentService.existsByEmail(anyString())).thenReturn(false);
        when(studentService.existsByRegistrationNumber("2024001")).thenReturn(true);

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student1)))
                .andExpect(status().isConflict());
    }

    // ===================== PUT =====================

    @Test
    @DisplayName("PUT /api/students/{id} deve atualizar aluno e retornar 200")
    void updateStudent_shouldReturn200_whenUpdated() throws Exception {
        Student atualizado = new Student("João Silva Atualizado", "joao@email.com", "2024001");
        atualizado.setId("id-001");

        when(studentService.getStudentById("id-001")).thenReturn(Optional.of(student1));
        when(studentService.existsByEmail(anyString())).thenReturn(false);
        when(studentService.existsByRegistrationNumber(anyString())).thenReturn(false);
        when(studentService.saveStudent(any(Student.class))).thenReturn(atualizado);

        mockMvc.perform(put("/api/students/id-001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("João Silva Atualizado")));
    }

    @Test
    @DisplayName("PUT /api/students/{id} deve retornar 404 quando aluno não existe")
    void updateStudent_shouldReturn404_whenNotFound() throws Exception {
        when(studentService.getStudentById("nao-existe")).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/students/nao-existe")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(student1)))
                .andExpect(status().isNotFound());
    }

    // ===================== DELETE =====================

    @Test
    @DisplayName("DELETE /api/students/{id} deve deletar aluno e retornar 204")
    void deleteStudent_shouldReturn204_whenDeleted() throws Exception {
        when(studentService.getStudentById("id-001")).thenReturn(Optional.of(student1));
        doNothing().when(studentService).deleteStudent("id-001");

        mockMvc.perform(delete("/api/students/id-001"))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent("id-001");
    }

    @Test
    @DisplayName("DELETE /api/students/{id} deve retornar 404 quando aluno não existe")
    void deleteStudent_shouldReturn404_whenNotFound() throws Exception {
        when(studentService.getStudentById("nao-existe")).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/students/nao-existe"))
                .andExpect(status().isNotFound());

        verify(studentService, never()).deleteStudent(anyString());
    }
}
