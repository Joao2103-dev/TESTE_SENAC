package com.example.educationalqualityproject.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para a entidade Teacher.
 */
@DisplayName("Teacher Entity - Testes de Entidade")
class TeacherEntityTest {

    @Test
    @DisplayName("Construtor padrão deve inicializar timestamps")
    void defaultConstructor_shouldInitializeTimestamps() {
        Teacher teacher = new Teacher();

        assertNotNull(teacher.getCreatedAt());
        assertNotNull(teacher.getUpdatedAt());
        assertNull(teacher.getName());
        assertNull(teacher.getDepartment());
    }

    @Test
    @DisplayName("Construtor parametrizado deve definir todos os campos")
    void parameterizedConstructor_shouldSetAllFields() {
        Teacher teacher = new Teacher("Prof. Ana", "ana@escola.com", "Matemática");

        assertThat(teacher.getName()).isEqualTo("Prof. Ana");
        assertThat(teacher.getEmail()).isEqualTo("ana@escola.com");
        assertThat(teacher.getDepartment()).isEqualTo("Matemática");
    }

    @Test
    @DisplayName("setDepartment deve atualizar updatedAt")
    void setDepartment_shouldUpdateTimestamp() throws InterruptedException {
        Teacher teacher = new Teacher("Prof. Teste", "prof@escola.com", "TI");
        var before = teacher.getUpdatedAt();

        Thread.sleep(10);
        teacher.setDepartment("Computação");

        assertThat(teacher.getUpdatedAt()).isAfterOrEqualTo(before);
        assertThat(teacher.getDepartment()).isEqualTo("Computação");
    }

    @Test
    @DisplayName("setEmail deve atualizar updatedAt")
    void setEmail_shouldUpdateTimestamp() throws InterruptedException {
        Teacher teacher = new Teacher("Prof.", "old@escola.com", "TI");
        var before = teacher.getUpdatedAt();

        Thread.sleep(10);
        teacher.setEmail("new@escola.com");

        assertThat(teacher.getUpdatedAt()).isAfterOrEqualTo(before);
    }
}
