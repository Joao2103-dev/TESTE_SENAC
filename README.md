# Projeto de Qualidade de Software

Projeto educacional em Java/Spring Boot demonstrando boas práticas de **Qualidade de Software**.

## 🛠️ Tecnologias

- Java 17
- Spring Boot 3.2.0
- Spring Data MongoDB
- Thymeleaf + Bootstrap
- JUnit 5 + Mockito (Testes)
- JaCoCo (Cobertura de Código)
- Checkstyle (Qualidade de Código)
- SpotBugs (Análise Estática)

## ✅ Estrutura de Testes

```
src/test/
├── entity/
│   ├── StudentEntityTest.java       # Testes de modelo
│   └── TeacherEntityTest.java
├── service/
│   ├── StudentServiceTest.java      # Testes unitários (Mockito)
│   └── TeacherServiceTest.java
├── controller/
│   ├── HomeControllerTest.java      # Testes de camada web
│   └── api/
│       ├── StudentApiControllerTest.java  # Testes de REST API
│       └── TeacherApiControllerTest.java
└── EducationalQualityProjectApplicationTests.java  # Teste de contexto
```

## 🚀 Como Executar

### Pré-requisitos
- Java 17+
- Maven 3.6+

### Executar Aplicação
```bash
# Com MongoDB local
./mvnw spring-boot:run

# Com URI customizada
MONGODB_URI=mongodb://seu-servidor:27017 ./mvnw spring-boot:run
```

### Executar Testes
```bash
# Todos os testes
./mvnw test

# Testes + verificação de cobertura (mínimo 70%)
./mvnw verify

# Relatório de cobertura (abre target/site/jacoco/index.html)
./mvnw jacoco:report

# Análise estática com SpotBugs
./mvnw spotbugs:check

# Verificação de estilo
./mvnw checkstyle:check
```

### Pipeline completo de qualidade
```bash
./mvnw clean verify
```

## 📊 Métricas de Qualidade

| Ferramenta | Descrição | Threshold |
|-----------|-----------|-----------|
| JaCoCo | Cobertura de linhas | ≥ 70% |
| JaCoCo | Cobertura de branches | ≥ 60% |
| Checkstyle | Padrões de código | Warnings |
| SpotBugs | Bugs estáticos | Medium |

## 🌐 Endpoints

### Web
- `GET /` — Página inicial
- `GET /students` — Lista de alunos
- `GET /teachers` — Lista de professores

### API REST
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/students` | Listar alunos |
| GET | `/api/students/{id}` | Buscar aluno |
| POST | `/api/students` | Criar aluno |
| PUT | `/api/students/{id}` | Atualizar aluno |
| DELETE | `/api/students/{id}` | Deletar aluno |
| GET | `/api/teachers` | Listar professores |
| GET | `/api/teachers/{id}` | Buscar professor |
| POST | `/api/teachers` | Criar professor |
| PUT | `/api/teachers/{id}` | Atualizar professor |
| DELETE | `/api/teachers/{id}` | Deletar professor |

## 📐 Arquitetura (MVC)

```
Controller (Web/API)
    ↓
Service (Regras de Negócio)
    ↓
Repository (Acesso a Dados)
    ↓
MongoDB
```

## 🔐 Variáveis de Ambiente

| Variável | Padrão | Descrição |
|----------|--------|-----------|
| `MONGODB_URI` | `mongodb://localhost:27017/educational_db` | URI do MongoDB |
| `MONGODB_DB` | `educational_db` | Nome do banco |
