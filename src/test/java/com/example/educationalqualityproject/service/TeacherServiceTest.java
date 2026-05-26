package com.example.educationalqualityproject.service;

import com.example.educationalqualityproject.entity.Teacher;
import com.example.educationalqualityproject.repository.TeacherRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração para TeacherService.
 * Usa @SpringBootTest com o MongoDB real — sem Mock.
 */
@SpringBootTest
@DisplayName("TeacherService - Testes de Integração com MongoDB Real")
class TeacherServiceTest {

    @Autowired
    private TeacherService teacherService;

    @Autowired
    private TeacherRepository teacherRepository;

    @BeforeEach
    void setUp() {
        teacherRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        teacherRepository.deleteAll();
    }

    // ===================== LISTAR =====================

    @Test
    @DisplayName("Deve retornar lista vazia quando não há professores")
    void getAllTeachers_shouldReturnEmpty_whenNoData() {
        List<Teacher> result = teacherService.getAllTeachers();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Deve retornar todos os professores salvos")
    void getAllTeachers_shouldReturnAll() {
        teacherService.saveTeacher(new Teacher("Prof. Ana", "ana@escola.com", "Matemática"));
        teacherService.saveTeacher(new Teacher("Prof. Bruno", "bruno@escola.com", "Física"));

        List<Teacher> result = teacherService.getAllTeachers();

        assertThat(result).hasSize(2);
    }

    // ===================== SALVAR =====================

    @Test
    @DisplayName("Deve salvar professor e gerar ID automaticamente")
    void saveTeacher_shouldPersistAndGenerateId() {
        Teacher teacher = new Teacher("Prof. Carla", "carla@escola.com", "Química");

        Teacher saved = teacherService.saveTeacher(teacher);

        assertNotNull(saved.getId());
        assertThat(saved.getName()).isEqualTo("Prof. Carla");
        assertThat(saved.getDepartment()).isEqualTo("Química");
    }

    @Test
    @DisplayName("Deve persistir professor no banco de dados")
    void saveTeacher_shouldPersistInDatabase() {
        teacherService.saveTeacher(new Teacher("Prof. Diego", "diego@escola.com", "História"));

        List<Teacher> all = teacherRepository.findAll();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).getDepartment()).isEqualTo("História");
    }

    // ===================== BUSCAR POR ID =====================

    @Test
    @DisplayName("Deve retornar professor quando ID existe")
    void getTeacherById_shouldReturn_whenExists() {
        Teacher saved = teacherService.saveTeacher(
            new Teacher("Prof. Elisa", "elisa@escola.com", "Biologia")
        );

        Optional<Teacher> found = teacherService.getTeacherById(saved.getId());

        assertTrue(found.isPresent());
        assertThat(found.get().getName()).isEqualTo("Prof. Elisa");
    }

    @Test
    @DisplayName("Deve retornar vazio quando ID não existe")
    void getTeacherById_shouldReturnEmpty_whenNotExists() {
        Optional<Teacher> found = teacherService.getTeacherById("id-inexistente");

        assertFalse(found.isPresent());
    }

    // ===================== DELETAR =====================

    @Test
    @DisplayName("Deve deletar professor do banco de dados")
    void deleteTeacher_shouldRemoveFromDatabase() {
        Teacher saved = teacherService.saveTeacher(
            new Teacher("Prof. Temp", "temp@escola.com", "TI")
        );

        teacherService.deleteTeacher(saved.getId());

        assertFalse(teacherService.getTeacherById(saved.getId()).isPresent());
    }

    // ===================== VERIFICAR EMAIL =====================

    @Test
    @DisplayName("Deve retornar true quando email já existe")
    void existsByEmail_shouldReturnTrue() {
        teacherService.saveTeacher(new Teacher("Prof. Fábio", "fabio@escola.com", "Ed. Física"));

        assertTrue(teacherService.existsByEmail("fabio@escola.com"));
    }

    @Test
    @DisplayName("Deve retornar false quando email não existe")
    void existsByEmail_shouldReturnFalse() {
        assertFalse(teacherService.existsByEmail("naoexiste@escola.com"));
    }
}
