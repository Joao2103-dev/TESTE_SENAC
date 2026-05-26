package com.example.educationalqualityproject.controller.api;

import com.example.educationalqualityproject.entity.Teacher;
import com.example.educationalqualityproject.repository.TeacherRepository;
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
 * Testes de integração para TeacherApiController.
 * Usa @SpringBootTest + @AutoConfigureMockMvc sem Mock.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("TeacherApiController - Testes de Integração REST")
class TeacherApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TeacherRepository teacherRepository;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        teacherRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        teacherRepository.deleteAll();
    }

    // ===================== GET ALL =====================

    @Test
    @DisplayName("GET /api/teachers deve retornar lista vazia")
    void getAllTeachers_shouldReturnEmpty() throws Exception {
        mockMvc.perform(get("/api/teachers").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/teachers deve retornar professores cadastrados")
    void getAllTeachers_shouldReturnAll() throws Exception {
        teacherRepository.save(new Teacher("Prof. Ana", "ana@escola.com", "Matemática"));
        teacherRepository.save(new Teacher("Prof. Bruno", "bruno@escola.com", "Física"));

        mockMvc.perform(get("/api/teachers").accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name", hasItems("Prof. Ana", "Prof. Bruno")));
    }

    // ===================== GET BY ID =====================

    @Test
    @DisplayName("GET /api/teachers/{id} deve retornar professor existente")
    void getTeacherById_shouldReturn200_whenFound() throws Exception {
        Teacher saved = teacherRepository.save(
            new Teacher("Prof. Carla", "carla@escola.com", "Química")
        );

        mockMvc.perform(get("/api/teachers/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Prof. Carla")))
                .andExpect(jsonPath("$.department", is("Química")));
    }

    @Test
    @DisplayName("GET /api/teachers/{id} deve retornar 404 quando não existe")
    void getTeacherById_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/teachers/id-inexistente"))
                .andExpect(status().isNotFound());
    }

    // ===================== POST =====================

    @Test
    @DisplayName("POST /api/teachers deve criar professor e retornar 201")
    void createTeacher_shouldReturn201() throws Exception {
        Teacher novo = new Teacher("Prof. Diego", "diego@escola.com", "História");

        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(novo)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Prof. Diego")))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @DisplayName("POST /api/teachers deve retornar 409 quando email já existe")
    void createTeacher_shouldReturn409_whenEmailDuplicated() throws Exception {
        teacherRepository.save(new Teacher("Prof. Elisa", "elisa@escola.com", "Biologia"));

        Teacher duplicado = new Teacher("Prof. Outra", "elisa@escola.com", "Outra");

        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicado)))
                .andExpect(status().isConflict());
    }

    // ===================== PUT =====================

    @Test
    @DisplayName("PUT /api/teachers/{id} deve atualizar professor e retornar 200")
    void updateTeacher_shouldReturn200() throws Exception {
        Teacher saved = teacherRepository.save(
            new Teacher("Prof. Original", "original@escola.com", "TI")
        );

        Teacher atualizado = new Teacher("Prof. Atualizado", "original@escola.com", "Computação");

        mockMvc.perform(put("/api/teachers/" + saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Prof. Atualizado")))
                .andExpect(jsonPath("$.department", is("Computação")));
    }

    @Test
    @DisplayName("PUT /api/teachers/{id} deve retornar 404 quando não existe")
    void updateTeacher_shouldReturn404() throws Exception {
        Teacher qualquer = new Teacher("Qualquer", "q@escola.com", "Q");

        mockMvc.perform(put("/api/teachers/nao-existe")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(qualquer)))
                .andExpect(status().isNotFound());
    }

    // ===================== DELETE =====================

    @Test
    @DisplayName("DELETE /api/teachers/{id} deve retornar 204 e remover do banco")
    void deleteTeacher_shouldReturn204_andRemove() throws Exception {
        Teacher saved = teacherRepository.save(
            new Teacher("Para Deletar", "deletar@escola.com", "X")
        );

        mockMvc.perform(delete("/api/teachers/" + saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/teachers/" + saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/teachers/{id} deve retornar 404 quando não existe")
    void deleteTeacher_shouldReturn404() throws Exception {
        mockMvc.perform(delete("/api/teachers/nao-existe"))
                .andExpect(status().isNotFound());
    }
}
