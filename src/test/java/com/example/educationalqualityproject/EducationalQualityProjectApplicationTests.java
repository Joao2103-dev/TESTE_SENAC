package com.example.educationalqualityproject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Teste de integração: verifica se o contexto Spring inicializa corretamente.
 * Usa MongoDB embarcado (Flapdoodle) configurado via dependência de teste.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Contexto da Aplicação - Teste de Integração")
class EducationalQualityProjectApplicationTests {

    @Test
    @DisplayName("O contexto Spring deve carregar sem erros")
    void contextLoads() {
        // Verifica que todos os beans foram criados corretamente
    }
}
