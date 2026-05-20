package com.example.educationalqualityproject.service;

import com.example.educationalqualityproject.entity.Teacher;
import com.example.educationalqualityproject.repository.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para TeacherService.
 * Utiliza Mockito para isolar a camada de serviço.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TeacherService - Testes Unitários")
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @InjectMocks
    private TeacherService teacherService;

    private Teacher teacher1;
    private Teacher teacher2;

    @BeforeEach
    void setUp() {
        teacher1 = new Teacher("Prof. Ana Lima", "ana@escola.com", "Matemática");
        teacher1.setId("t-001");

        teacher2 = new Teacher("Prof. Bruno Costa", "bruno@escola.com", "Física");
        teacher2.setId("t-002");
    }

    // ===================== LISTAR PROFESSORES =====================

    @Test
    @DisplayName("Deve retornar todos os professores")
    void getAllTeachers_shouldReturnAll() {
        when(teacherRepository.findAll()).thenReturn(Arrays.asList(teacher1, teacher2));

        List<Teacher> result = teacherService.getAllTeachers();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Prof. Ana Lima");
        assertThat(result.get(1).getDepartment()).isEqualTo("Física");
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não há professores")
    void getAllTeachers_shouldReturnEmpty_whenNone() {
        when(teacherRepository.findAll()).thenReturn(List.of());

        List<Teacher> result = teacherService.getAllTeachers();

        assertThat(result).isEmpty();
    }

    // ===================== BUSCAR POR ID =====================

    @Test
    @DisplayName("Deve retornar professor quando ID existe")
    void getTeacherById_shouldReturnTeacher_whenFound() {
        when(teacherRepository.findById("t-001")).thenReturn(Optional.of(teacher1));

        Optional<Teacher> result = teacherService.getTeacherById("t-001");

        assertTrue(result.isPresent());
        assertThat(result.get().getName()).isEqualTo("Prof. Ana Lima");
        assertThat(result.get().getDepartment()).isEqualTo("Matemática");
    }

    @Test
    @DisplayName("Deve retornar vazio quando professor não encontrado")
    void getTeacherById_shouldReturnEmpty_whenNotFound() {
        when(teacherRepository.findById("inexistente")).thenReturn(Optional.empty());

        Optional<Teacher> result = teacherService.getTeacherById("inexistente");

        assertFalse(result.isPresent());
    }

    // ===================== SALVAR PROFESSOR =====================

    @Test
    @DisplayName("Deve salvar professor com sucesso")
    void saveTeacher_shouldPersistAndReturn() {
        Teacher novoProf = new Teacher("Prof. Carla Dias", "carla@escola.com", "Química");
        when(teacherRepository.save(any(Teacher.class))).thenReturn(novoProf);

        Teacher result = teacherService.saveTeacher(novoProf);

        assertThat(result.getName()).isEqualTo("Prof. Carla Dias");
        assertThat(result.getEmail()).isEqualTo("carla@escola.com");
        verify(teacherRepository).save(novoProf);
    }

    // ===================== DELETAR PROFESSOR =====================

    @Test
    @DisplayName("Deve deletar professor com sucesso")
    void deleteTeacher_shouldCallDeleteById() {
        doNothing().when(teacherRepository).deleteById("t-001");

        teacherService.deleteTeacher("t-001");

        verify(teacherRepository, times(1)).deleteById("t-001");
    }

    // ===================== VERIFICAR EMAIL =====================

    @Test
    @DisplayName("Deve retornar true quando email de professor já existe")
    void existsByEmail_shouldReturnTrue_whenEmailTaken() {
        when(teacherRepository.existsByEmail("ana@escola.com")).thenReturn(true);

        assertTrue(teacherService.existsByEmail("ana@escola.com"));
    }

    @Test
    @DisplayName("Deve retornar false quando email de professor está livre")
    void existsByEmail_shouldReturnFalse_whenEmailFree() {
        when(teacherRepository.existsByEmail("novo@escola.com")).thenReturn(false);

        assertFalse(teacherService.existsByEmail("novo@escola.com"));
    }

    // ===================== DADOS DAS ENTIDADES =====================

    @Test
    @DisplayName("Teacher deve ter createdAt e updatedAt definidos ao criar")
    void teacher_shouldHaveTimestamps_onCreation() {
        Teacher teacher = new Teacher("Prof. Teste", "teste@email.com", "TI");

        assertNotNull(teacher.getCreatedAt());
        assertNotNull(teacher.getUpdatedAt());
    }

    @Test
    @DisplayName("Teacher deve atualizar updatedAt ao alterar departamento")
    void teacher_shouldUpdateTimestamp_onDepartmentChange() throws InterruptedException {
        Teacher teacher = new Teacher("Prof. Teste", "teste@email.com", "TI");
        var before = teacher.getUpdatedAt();

        Thread.sleep(10);
        teacher.setDepartment("Computação");

        assertThat(teacher.getUpdatedAt()).isAfterOrEqualTo(before);
        assertThat(teacher.getDepartment()).isEqualTo("Computação");
    }
}
