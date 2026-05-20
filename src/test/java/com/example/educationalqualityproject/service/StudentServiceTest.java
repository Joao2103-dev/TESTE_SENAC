package com.example.educationalqualityproject.service;

import com.example.educationalqualityproject.entity.Student;
import com.example.educationalqualityproject.repository.StudentRepository;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para StudentService.
 * Utiliza Mockito para isolar a camada de serviço do repositório.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StudentService - Testes Unitários")
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student student1;
    private Student student2;

    @BeforeEach
    void setUp() {
        student1 = new Student("João Silva", "joao@email.com", "2024001");
        student1.setId("id-001");

        student2 = new Student("Maria Santos", "maria@email.com", "2024002");
        student2.setId("id-002");
    }

    // ===================== LISTAR ALUNOS =====================

    @Test
    @DisplayName("Deve retornar lista com todos os alunos")
    void getAllStudents_shouldReturnAllStudents() {
        when(studentRepository.findAll()).thenReturn(Arrays.asList(student1, student2));

        List<Student> result = studentService.getAllStudents();

        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(student1, student2);
        verify(studentRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não há alunos")
    void getAllStudents_shouldReturnEmptyList_whenNoStudents() {
        when(studentRepository.findAll()).thenReturn(List.of());

        List<Student> result = studentService.getAllStudents();

        assertThat(result).isEmpty();
        verify(studentRepository).findAll();
    }

    // ===================== BUSCAR POR ID =====================

    @Test
    @DisplayName("Deve retornar aluno quando ID existe")
    void getStudentById_shouldReturnStudent_whenIdExists() {
        when(studentRepository.findById("id-001")).thenReturn(Optional.of(student1));

        Optional<Student> result = studentService.getStudentById("id-001");

        assertTrue(result.isPresent());
        assertThat(result.get().getName()).isEqualTo("João Silva");
        assertThat(result.get().getEmail()).isEqualTo("joao@email.com");
    }

    @Test
    @DisplayName("Deve retornar Optional vazio quando ID não existe")
    void getStudentById_shouldReturnEmpty_whenIdNotFound() {
        when(studentRepository.findById("nao-existe")).thenReturn(Optional.empty());

        Optional<Student> result = studentService.getStudentById("nao-existe");

        assertFalse(result.isPresent());
    }

    // ===================== SALVAR ALUNO =====================

    @Test
    @DisplayName("Deve salvar e retornar aluno com sucesso")
    void saveStudent_shouldSaveAndReturnStudent() {
        Student novoAluno = new Student("Carlos Pereira", "carlos@email.com", "2024003");
        when(studentRepository.save(any(Student.class))).thenReturn(novoAluno);

        Student result = studentService.saveStudent(novoAluno);

        assertThat(result.getName()).isEqualTo("Carlos Pereira");
        assertThat(result.getEmail()).isEqualTo("carlos@email.com");
        verify(studentRepository, times(1)).save(novoAluno);
    }

    @Test
    @DisplayName("Não deve salvar aluno nulo")
    void saveStudent_shouldNotSave_whenStudentIsNull() {
        when(studentRepository.save(null)).thenThrow(new IllegalArgumentException("Student cannot be null"));

        assertThrows(IllegalArgumentException.class, () -> studentService.saveStudent(null));
    }

    // ===================== DELETAR ALUNO =====================

    @Test
    @DisplayName("Deve deletar aluno por ID com sucesso")
    void deleteStudent_shouldDeleteById() {
        doNothing().when(studentRepository).deleteById(anyString());

        studentService.deleteStudent("id-001");

        verify(studentRepository, times(1)).deleteById("id-001");
    }

    // ===================== VERIFICAR EMAIL =====================

    @Test
    @DisplayName("Deve retornar true quando email já existe")
    void existsByEmail_shouldReturnTrue_whenEmailExists() {
        when(studentRepository.existsByEmail("joao@email.com")).thenReturn(true);

        boolean result = studentService.existsByEmail("joao@email.com");

        assertTrue(result);
    }

    @Test
    @DisplayName("Deve retornar false quando email não existe")
    void existsByEmail_shouldReturnFalse_whenEmailNotExists() {
        when(studentRepository.existsByEmail("novo@email.com")).thenReturn(false);

        boolean result = studentService.existsByEmail("novo@email.com");

        assertFalse(result);
    }

    // ===================== VERIFICAR MATRÍCULA =====================

    @Test
    @DisplayName("Deve retornar true quando matrícula já existe")
    void existsByRegistrationNumber_shouldReturnTrue_whenExists() {
        when(studentRepository.existsByRegistrationNumber("2024001")).thenReturn(true);

        boolean result = studentService.existsByRegistrationNumber("2024001");

        assertTrue(result);
    }

    @Test
    @DisplayName("Deve retornar false quando matrícula não existe")
    void existsByRegistrationNumber_shouldReturnFalse_whenNotExists() {
        when(studentRepository.existsByRegistrationNumber("9999999")).thenReturn(false);

        boolean result = studentService.existsByRegistrationNumber("9999999");

        assertFalse(result);
    }

    // ===================== VERIFICAÇÕES DE INTERAÇÕES =====================

    @Test
    @DisplayName("Deve chamar repository corretamente ao salvar")
    void saveStudent_shouldInteractWithRepository() {
        when(studentRepository.save(any(Student.class))).thenReturn(student1);

        studentService.saveStudent(student1);

        verify(studentRepository, times(1)).save(student1);
        verifyNoMoreInteractions(studentRepository);
    }
}
