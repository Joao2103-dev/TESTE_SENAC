package com.example.educationalqualityproject;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Teste de integração: verifica se o contexto Spring sobe corretamente
 * com todas as dependências e conexão com o MongoDB.
 */
@SpringBootTest
@DisplayName("Contexto da Aplicação - Teste de Integração")
class EducationalQualityProjectApplicationTests {

    @Test
    @DisplayName("O contexto Spring deve carregar sem erros")
    void contextLoads() {
        // Garante que todos os beans foram criados e MongoDB conectou
    }
}
