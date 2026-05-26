package com.example.educationalqualityproject.service;

import com.example.educationalqualityproject.entity.Student;
import com.example.educationalqualityproject.repository.StudentRepository;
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
 * Testes de integração para StudentService.
 * Usa @SpringBootTest com o MongoDB real — sem Mock.
 * Cada teste limpa os dados inseridos para não interferir nos outros.
 */
@SpringBootTest
@DisplayName("StudentService - Testes de Integração com MongoDB Real")
class StudentServiceTest {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        // Limpa apenas os dados de teste antes de cada teste
        studentRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        // Garante limpeza após cada teste
        studentRepository.deleteAll();
    }

    // ===================== LISTAR =====================

    @Test
    @DisplayName("Deve retornar lista vazia quando não há alunos")
    void getAllStudents_shouldReturnEmpty_whenNoData() {
        List<Student> result = studentService.getAllStudents();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Deve retornar todos os alunos salvos")
    void getAllStudents_shouldReturnAllSaved() {
        studentService.saveStudent(new Student("João Silva", "joao@email.com", "2024001"));
        studentService.saveStudent(new Student("Maria Santos", "maria@email.com", "2024002"));

        List<Student> result = studentService.getAllStudents();

        assertThat(result).hasSize(2);
    }

    // ===================== SALVAR =====================

    @Test
    @DisplayName("Deve salvar aluno e gerar ID automaticamente")
    void saveStudent_shouldPersistAndGenerateId() {
        Student student = new Student("Carlos Pereira", "carlos@email.com", "2024003");

        Student saved = studentService.saveStudent(student);

        assertNotNull(saved.getId());
        assertThat(saved.getName()).isEqualTo("Carlos Pereira");
        assertThat(saved.getEmail()).isEqualTo("carlos@email.com");
    }

    @Test
    @DisplayName("Deve persistir aluno no banco de dados")
    void saveStudent_shouldPersistInDatabase() {
        studentService.saveStudent(new Student("Ana Lima", "ana@email.com", "2024004"));

        List<Student> all = studentRepository.findAll();

        assertThat(all).hasSize(1);
        assertThat(all.get(0).getName()).isEqualTo("Ana Lima");
    }

    // ===================== BUSCAR POR ID =====================

    @Test
    @DisplayName("Deve retornar aluno quando ID existe no banco")
    void getStudentById_shouldReturnStudent_whenExists() {
        Student saved = studentService.saveStudent(
            new Student("Bruno Costa", "bruno@email.com", "2024005")
        );

        Optional<Student> found = studentService.getStudentById(saved.getId());

        assertTrue(found.isPresent());
        assertThat(found.get().getName()).isEqualTo("Bruno Costa");
    }

    @Test
    @DisplayName("Deve retornar vazio quando ID não existe")
    void getStudentById_shouldReturnEmpty_whenNotExists() {
        Optional<Student> found = studentService.getStudentById("id-que-nao-existe");

        assertFalse(found.isPresent());
    }

    // ===================== DELETAR =====================

    @Test
    @DisplayName("Deve deletar aluno do banco de dados")
    void deleteStudent_shouldRemoveFromDatabase() {
        Student saved = studentService.saveStudent(
            new Student("Delete Me", "delete@email.com", "2024006")
        );

        studentService.deleteStudent(saved.getId());

        Optional<Student> found = studentService.getStudentById(saved.getId());
        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("Após deletar, lista deve estar vazia")
    void deleteStudent_shouldLeaveEmptyList() {
        Student saved = studentService.saveStudent(
            new Student("Temp", "temp@email.com", "2024007")
        );

        studentService.deleteStudent(saved.getId());

        assertThat(studentService.getAllStudents()).isEmpty();
    }

    // ===================== VERIFICAR EMAIL =====================

    @Test
    @DisplayName("Deve retornar true quando email já existe no banco")
    void existsByEmail_shouldReturnTrue_whenEmailExists() {
        studentService.saveStudent(new Student("Joana", "joana@email.com", "2024008"));

        boolean exists = studentService.existsByEmail("joana@email.com");

        assertTrue(exists);
    }

    @Test
    @DisplayName("Deve retornar false quando email não existe no banco")
    void existsByEmail_shouldReturnFalse_whenEmailNotExists() {
        boolean exists = studentService.existsByEmail("nao@existe.com");

        assertFalse(exists);
    }

    // ===================== VERIFICAR MATRÍCULA =====================

    @Test
    @DisplayName("Deve retornar true quando matrícula já existe no banco")
    void existsByRegistrationNumber_shouldReturnTrue_whenExists() {
        studentService.saveStudent(new Student("Lucas", "lucas@email.com", "MAT-001"));

        boolean exists = studentService.existsByRegistrationNumber("MAT-001");

        assertTrue(exists);
    }

    @Test
    @DisplayName("Deve retornar false quando matrícula não existe")
    void existsByRegistrationNumber_shouldReturnFalse_whenNotExists() {
        boolean exists = studentService.existsByRegistrationNumber("MAT-9999");

        assertFalse(exists);
    }
}
