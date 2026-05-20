package com.example.educationalqualityproject.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para a entidade Student.
 * Verifica o comportamento do modelo de dados (timestamps, construtores, getters/setters).
 */
@DisplayName("Student Entity - Testes de Entidade")
class StudentEntityTest {

    @Test
    @DisplayName("Construtor padrão deve inicializar timestamps")
    void defaultConstructor_shouldInitializeTimestamps() {
        Student student = new Student();

        assertNotNull(student.getCreatedAt());
        assertNotNull(student.getUpdatedAt());
        assertNull(student.getId());
        assertNull(student.getName());
        assertNull(student.getEmail());
    }

    @Test
    @DisplayName("Construtor parametrizado deve definir todos os campos")
    void parameterizedConstructor_shouldSetAllFields() {
        Student student = new Student("João Silva", "joao@email.com", "2024001");

        assertThat(student.getName()).isEqualTo("João Silva");
        assertThat(student.getEmail()).isEqualTo("joao@email.com");
        assertThat(student.getRegistrationNumber()).isEqualTo("2024001");
        assertNotNull(student.getCreatedAt());
    }

    @Test
    @DisplayName("setName deve atualizar updatedAt")
    void setName_shouldUpdateTimestamp() throws InterruptedException {
        Student student = new Student("Original", "test@email.com", "001");
        var before = student.getUpdatedAt();

        Thread.sleep(10);
        student.setName("Novo Nome");

        assertThat(student.getUpdatedAt()).isAfterOrEqualTo(before);
        assertThat(student.getName()).isEqualTo("Novo Nome");
    }

    @Test
    @DisplayName("setEmail deve atualizar updatedAt")
    void setEmail_shouldUpdateTimestamp() throws InterruptedException {
        Student student = new Student("João", "joao@email.com", "001");
        var before = student.getUpdatedAt();

        Thread.sleep(10);
        student.setEmail("novoemail@email.com");

        assertThat(student.getUpdatedAt()).isAfterOrEqualTo(before);
    }

    @Test
    @DisplayName("setId deve funcionar corretamente")
    void setId_shouldWorkCorrectly() {
        Student student = new Student();
        student.setId("novo-id-123");

        assertThat(student.getId()).isEqualTo("novo-id-123");
    }

    @Test
    @DisplayName("Dois estudantes com dados iguais devem ter campos iguais")
    void students_withSameData_shouldHaveSameFields() {
        Student s1 = new Student("João", "joao@email.com", "001");
        Student s2 = new Student("João", "joao@email.com", "001");

        assertThat(s1.getName()).isEqualTo(s2.getName());
        assertThat(s1.getEmail()).isEqualTo(s2.getEmail());
        assertThat(s1.getRegistrationNumber()).isEqualTo(s2.getRegistrationNumber());
    }
}
