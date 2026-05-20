# Changelog

## [1.1.0] - 2025-05

### Adicionado - Qualidade de Software
- **Testes Unitários** com JUnit 5 + Mockito para StudentService e TeacherService
- **Testes de API REST** com MockMvc para StudentApiController e TeacherApiController
- **Testes de Entidade** para Student e Teacher (timestamps, construtores)
- **JaCoCo** para cobertura de código (mínimo 70% linhas, 60% branches)
- **Checkstyle** para padronização de código (`checkstyle.xml`)
- **SpotBugs** para análise estática de bugs
- MongoDB embarcado (Flapdoodle) para testes sem dependência de servidor externo
- `application-test.properties` para configuração isolada de testes
- `application.properties` com suporte a variável de ambiente `MONGODB_URI`

### Corrigido
- `HomeControllerTest` reescrito com `@WebMvcTest` correto
- `EducationalQualityProjectApplicationTests` com `@ActiveProfiles("test")`
- URI do MongoDB movida para variável de ambiente (segurança)

## [1.0.0] - 2024
### Inicial
- CRUD de Alunos e Professores
- API REST
- Interface Web com Thymeleaf + Bootstrap
- MongoDB como banco de dados
