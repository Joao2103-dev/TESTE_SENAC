package com.example.educationalqualityproject.controller.api;

import com.example.educationalqualityproject.entity.Student;
import com.example.educationalqualityproject.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para StudentApiController.
 * Usa @SpringBootTest (contexto completo) + @AutoConfigureMockMvc.
 * Sem Mock — banco MongoDB real é utilizado.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("StudentApiController - Testes de Integração REST")
class StudentApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        studentRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        studentRepository.deleteAll();
    }

    // ===================== GET ALL =====================

    @Test
    @DisplayName("GET /api/students deve retornar lista vazia")
    void getAllStudents_shouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/api/students").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/students deve retornar alunos cadastrados")
    void getAllStudents_shouldReturnStudents() throws Exception {
        studentRepository.save(new Student("João Silva", "joao@email.com", "2024001"));
        studentRepository.save(new Student("Maria Santos", "maria@email.com", "2024002"));

        mockMvc.perform(get("/api/students").accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name", hasItems("João Silva", "Maria Santos")));
    }

    // ===================== GET BY ID =====================

    @Test
    @DisplayName("GET /api/students/{id} deve retornar aluno existente")
    void getStudentById_shouldReturn200_whenFound() throws Exception {
        Student saved = studentRepository.save(
            new Student("Carlos", "carlos@email.com", "2024003")
        );

        mockMvc.perform(get("/api/students/" + saved.getId())
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Carlos")))
                .andExpect(jsonPath("$.email", is("carlos@email.com")));
    }

    @Test
    @DisplayName("GET /api/students/{id} deve retornar 404 quando não existe")
    void getStudentById_shouldReturn404_whenNotFound() throws Exception {
        mockMvc.perform(get("/api/students/id-que-nao-existe"))
                .andExpect(status().isNotFound());
    }

    // ===================== POST =====================

    @Test
    @DisplayName("POST /api/students deve criar aluno e retornar 201")
    void createStudent_shouldReturn201() throws Exception {
        Student novo = new Student("Ana Lima", "ana@email.com", "2024004");

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(novo)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Ana Lima")))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @DisplayName("POST /api/students deve retornar 409 quando email já existe")
    void createStudent_shouldReturn409_whenEmailDuplicated() throws Exception {
        studentRepository.save(new Student("João", "joao@email.com", "2024001"));

        Student duplicado = new Student("João 2", "joao@email.com", "2024099");

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /api/students deve retornar 409 quando matrícula já existe")
    void createStudent_shouldReturn409_whenRegistrationDuplicated() throws Exception {
        studentRepository.save(new Student("João", "joao@email.com", "MAT-001"));

        Student duplicado = new Student("Pedro", "pedro@email.com", "MAT-001");

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isConflict());
    }

    // ===================== PUT =====================

    @Test
    @DisplayName("PUT /api/students/{id} deve atualizar aluno e retornar 200")
    void updateStudent_shouldReturn200() throws Exception {
        Student saved = studentRepository.save(
            new Student("Nome Original", "original@email.com", "2024005")
        );

        Student atualizado = new Student("Nome Atualizado", "original@email.com", "2024005");

        mockMvc.perform(put("/api/students/" + saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Nome Atualizado")));
    }

    @Test
    @DisplayName("PUT /api/students/{id} deve retornar 404 quando não existe")
    void updateStudent_shouldReturn404() throws Exception {
        Student qualquer = new Student("Qualquer", "qualquer@email.com", "9999");

        mockMvc.perform(put("/api/students/id-inexistente")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(qualquer)))
                .andExpect(status().isNotFound());
    }

    // ===================== DELETE =====================

    @Test
    @DisplayName("DELETE /api/students/{id} deve retornar 204 e remover do banco")
    void deleteStudent_shouldReturn204_andRemove() throws Exception {
        Student saved = studentRepository.save(
            new Student("Para Deletar", "deletar@email.com", "2024006")
        );

        mockMvc.perform(delete("/api/students/" + saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/" + saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/students/{id} deve retornar 404 quando não existe")
    void deleteStudent_shouldReturn404_whenNotFound() throws Exception {
        mockMvc.perform(delete("/api/students/nao-existe"))
                .andExpect(status().isNotFound());
    }
}
