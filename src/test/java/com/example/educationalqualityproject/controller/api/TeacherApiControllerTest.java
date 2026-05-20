package com.example.educationalqualityproject.controller.api;

import com.example.educationalqualityproject.entity.Teacher;
import com.example.educationalqualityproject.service.TeacherService;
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
 * Testes de integração da camada web para TeacherApiController.
 */
@WebMvcTest(TeacherApiController.class)
@DisplayName("TeacherApiController - Testes de API REST")
class TeacherApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TeacherService teacherService;

    private ObjectMapper objectMapper;
    private Teacher teacher1;
    private Teacher teacher2;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        teacher1 = new Teacher("Prof. Ana Lima", "ana@escola.com", "Matemática");
        teacher1.setId("t-001");

        teacher2 = new Teacher("Prof. Bruno Costa", "bruno@escola.com", "Física");
        teacher2.setId("t-002");
    }

    // ===================== GET ALL =====================

    @Test
    @DisplayName("GET /api/teachers deve retornar lista com status 200")
    void getAllTeachers_shouldReturn200() throws Exception {
        when(teacherService.getAllTeachers()).thenReturn(Arrays.asList(teacher1, teacher2));

        mockMvc.perform(get("/api/teachers").accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Prof. Ana Lima")))
                .andExpect(jsonPath("$[0].department", is("Matemática")))
                .andExpect(jsonPath("$[1].name", is("Prof. Bruno Costa")));
    }

    @Test
    @DisplayName("GET /api/teachers deve retornar lista vazia")
    void getAllTeachers_shouldReturnEmptyList() throws Exception {
        when(teacherService.getAllTeachers()).thenReturn(List.of());

        mockMvc.perform(get("/api/teachers").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ===================== GET BY ID =====================

    @Test
    @DisplayName("GET /api/teachers/{id} deve retornar professor quando encontrado")
    void getTeacherById_shouldReturn200_whenFound() throws Exception {
        when(teacherService.getTeacherById("t-001")).thenReturn(Optional.of(teacher1));

        mockMvc.perform(get("/api/teachers/t-001").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("t-001")))
                .andExpect(jsonPath("$.name", is("Prof. Ana Lima")))
                .andExpect(jsonPath("$.department", is("Matemática")));
    }

    @Test
    @DisplayName("GET /api/teachers/{id} deve retornar 404 quando não encontrado")
    void getTeacherById_shouldReturn404_whenNotFound() throws Exception {
        when(teacherService.getTeacherById("nao-existe")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/teachers/nao-existe"))
                .andExpect(status().isNotFound());
    }

    // ===================== POST =====================

    @Test
    @DisplayName("POST /api/teachers deve criar professor e retornar 201")
    void createTeacher_shouldReturn201() throws Exception {
        Teacher novoProf = new Teacher("Prof. Carla Dias", "carla@escola.com", "Química");
        when(teacherService.existsByEmail(anyString())).thenReturn(false);
        when(teacherService.saveTeacher(any(Teacher.class))).thenReturn(novoProf);

        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(novoProf)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Prof. Carla Dias")))
                .andExpect(jsonPath("$.department", is("Química")));
    }

    @Test
    @DisplayName("POST /api/teachers deve retornar 409 quando email já cadastrado")
    void createTeacher_shouldReturn409_whenEmailExists() throws Exception {
        when(teacherService.existsByEmail("ana@escola.com")).thenReturn(true);

        mockMvc.perform(post("/api/teachers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(teacher1)))
                .andExpect(status().isConflict());

        verify(teacherService, never()).saveTeacher(any());
    }

    // ===================== PUT =====================

    @Test
    @DisplayName("PUT /api/teachers/{id} deve atualizar e retornar 200")
    void updateTeacher_shouldReturn200() throws Exception {
        Teacher atualizado = new Teacher("Prof. Ana Lima PhD", "ana@escola.com", "Matemática Avançada");
        atualizado.setId("t-001");

        when(teacherService.getTeacherById("t-001")).thenReturn(Optional.of(teacher1));
        when(teacherService.existsByEmail(anyString())).thenReturn(false);
        when(teacherService.saveTeacher(any(Teacher.class))).thenReturn(atualizado);

        mockMvc.perform(put("/api/teachers/t-001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Prof. Ana Lima PhD")))
                .andExpect(jsonPath("$.department", is("Matemática Avançada")));
    }

    @Test
    @DisplayName("PUT /api/teachers/{id} deve retornar 404 quando não existe")
    void updateTeacher_shouldReturn404_whenNotFound() throws Exception {
        when(teacherService.getTeacherById("nao-existe")).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/teachers/nao-existe")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(teacher1)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/teachers/{id} deve retornar 409 quando novo email já pertence a outro")
    void updateTeacher_shouldReturn409_whenEmailConflict() throws Exception {
        Teacher outro = new Teacher("Prof. Outro", "bruno@escola.com", "Física");
        outro.setId("t-001");

        when(teacherService.getTeacherById("t-001")).thenReturn(Optional.of(teacher1));
        when(teacherService.existsByEmail("bruno@escola.com")).thenReturn(true);

        mockMvc.perform(put("/api/teachers/t-001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(outro)))
                .andExpect(status().isConflict());
    }

    // ===================== DELETE =====================

    @Test
    @DisplayName("DELETE /api/teachers/{id} deve retornar 204 ao deletar")
    void deleteTeacher_shouldReturn204() throws Exception {
        when(teacherService.getTeacherById("t-001")).thenReturn(Optional.of(teacher1));
        doNothing().when(teacherService).deleteTeacher("t-001");

        mockMvc.perform(delete("/api/teachers/t-001"))
                .andExpect(status().isNoContent());

        verify(teacherService).deleteTeacher("t-001");
    }

    @Test
    @DisplayName("DELETE /api/teachers/{id} deve retornar 404 quando não existe")
    void deleteTeacher_shouldReturn404_whenNotFound() throws Exception {
        when(teacherService.getTeacherById("nao-existe")).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/teachers/nao-existe"))
                .andExpect(status().isNotFound());

        verify(teacherService, never()).deleteTeacher(anyString());
    }
}
