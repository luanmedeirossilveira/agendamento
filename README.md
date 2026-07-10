# Agendamentos

API de agendamentos de consulta medicas domiciliares.

## Stack utilizada

- Java 21
- Spring Boot 4.0.7
- Maven (wrapper incluso)
- H2
- Docker como opcional.
- Swagger
- Kafka

### Observações

- Utilizei JAVA 21 porque tinha conhecimento breve ao ter utilizado em outro projeto, e a versão do Spring Boot 4.0.7 por ser compatível com o Java 21 e não ter problemas com Swagger Springdocs, pois versões acima desta apresentavam problemas com o Swagger.

## Como rodar o projeto

```bash
# Rodar a aplicação (sobe em http://localhost:8080)
./mvnw spring-boot:run

# Rodar os testes (unitários + integração)
./mvnw test

# Empacotar e rodar o JAR
./mvnw clean package
java -jar target/agendamento-0.0.1-SNAPSHOT.jar

# Opcional: Rodar via Docker (build multi-stage, expõe 8080)
docker compose up --build
```

Links úteis depois de subir:

- Swagger: <http://localhost:8080/swagger-ui.html>
- H2: <http://localhost:8080/h2-console>

## Exemplos de requisições

Você pode testar pelo Swagger ou pelos cURLs abaixo. Todos os endpoints ficam sob /api/v1/agendamentos.

- Criar agendamento (POST /api/v1/agendamentos)

```bash
curl -X POST http://localhost:8080/api/v1/agendamentos \
  -H "Content-Type: application/json" \
  -d '{
    "pacienteNome": "Maria Silva",
    "pacienteCpf": "12345678901",
    "dataAgendamento": "2026-12-31T14:30:00",
    "observacao": "Paciente prefere período da tarde"
  }'
```

- Listar paginado + filtro opcional por status (GET /api/v1/agendamentos)

```bash
# Todos
curl "http://localhost:8080/api/v1/agendamentos"

# Filtrando por status e paginando a página
curl "http://localhost:8080/api/v1/agendamentos?status=PENDENTE&pagina=0&tamanho=20"
```

- Atualizar status (PATCH /api/v1/agendamentos/{id}/status)

```bash
# Confirmar
curl -X PATCH http://localhost:8080/api/v1/agendamentos/{id}/status \
  -H "Content-Type: application/json" \
  -d '{ "status": "CONFIRMADO" }'

# Cancelar (observacao é OBRIGATÓRIA ao cancelar)
curl -X PATCH http://localhost:8080/api/v1/agendamentos/{id}/status \
  -H "Content-Type: application/json" \
  -d '{ "status": "CANCELADO", "observacao": "Paciente solicitou cancelamento" }'
```

- Buscar por ID (GET /api/v1/agendamentos/{id})

```bash
curl "http://localhost:8080/api/v1/agendamentos/{id}"
```

## Decisões arquiteturais

### Arquitetura Hexagonal (Clean Architecture)

Conforme o requisito do desafio, utilizo na maioria dos projetos pois isola a regra de negócio do framework, deixa o núcleo testável sem subir Spring.

### Domínio rico e sem Spring/JPA

a entidade Agendamento.java é final, construtor privado, com fábricas criar() (gera id, criadoEm e status PENDENTE automaticamente) e reconstituir() (reidrata do banco).

As regras moram dentro dela: valida nome (seja igual ou maior que 3 caracteres), CPF (11 dígitos), data não no passado, e alterarStatus() bloqueia mudar um CANCELADO e exige observacao ao cancelar. O motivo é que a entidade nunca existe em estado inválido, independente de quem a chama. Optei por Lombok só para getters/equals, sem acoplar a nada.

### Entidade JPA separada + mapper

AgendamentoJpaEntity.java e um mapper isolam a persistência, então o domínio não tem anotações de JPA. O AgendamentoRepositoryAdapter implementa a porta de saída. Dessa forma, trocar o banco/ORM não toca no domínio.

### Use cases

em UseCaseConfig.java via @Bean (não @Component). Os use cases têm zero dependência de Spring, o que torna o teste unitário com Mockito mais simples.

### Ports com Command records

Pré requisito, as portas de entrada recebem comandos (CriarAgendamentoCommand, AtualizarStatusCommand). As de saída são AgendamentoRepositoryPort e AgendamentoEventPublisher. Dessa forma ha contrato explícito entre camadas, o controller não fala com repositório direto.

### Envelope de resposta padronizado

ApiResponse.java com data, message, timestamp, usado inclusive nos erros. Como pedido, torna a resposta previsível para quem consome.

### Tratamento de erro centralizado

Também pré requisito, mas faz sentindo com GlobalExceptionHandler.java e com @RestControllerAdvice, traduzindo cada exceção para o HTTP certo (validação = 400, not found = 404, IllegalState = 409, IllegalArgument = 400, genérico = 500).

### Validação em duas camadas (intencional)

Bean Validation nos DTOs (@NotBlank, @Pattern, @FutureOrPresent) falha rápido na borda, as mesmas invariantes também vivem no domínio. Defesa em profundidade, a borda dá mensagens amigáveis, o domínio garante a regra mesmo se chamado por outro adapter.

### Paginação sem vazar tipos do Spring

PaginacaoQuery/PaginaResultado próprios em entities/pagination, convertidos para Pageable/Page só no adapter (ordenado por criadoEm DESC).

Usado pois o domínio e use cases não dependem do Page do Spring Data.

### @ConfigurationProperties tipado

AgendamentoProperties.java externaliza paginação (padrão 20, teto 100) e Kafka. Dessa forma com o config fora do código, com tipos.

### Publicação de evento plugável (Strategy)

MessagingConfig.java escolhe em runtime: se kafka.enabled=true usa KafkaAgendamentoEventPublisher, senão LoggingAgendamentoEventPublisher (só loga). A app roda isolada por padrão, mas publica agendamento-criado num Kafka real só ligando uma flag, sem alterar o use case.

## Testes

- unitários para os 4 use cases com Mockito, conforme o requisito do desafio.
- teste de integração @SpringBootTest com Testcontainers. Cobre as regras críticas do desafio e um fluxo ponta a ponta, é o ideal para app em prod.
