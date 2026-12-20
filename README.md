# fiapx-auth-service

Microsserviço de **Identity & Access** da plataforma **FIAP X (Sistema de Processamento de Vídeos)**, responsável pelo cadastro de usuários, autenticação com hash `BCrypt`, emissão de tokens **JWT RS256** e exposição da chave pública via **JWKS** para validação local *stateless* pelos demais serviços (como o `fiapx-video-api`).

---

## Arquitetura (Clean Architecture)

Desenvolvido em **Java 21** (com *Virtual Threads* habilitadas) e **Spring Boot 3**, seguindo estritamente as fronteiras da **Clean Architecture** (validadas em todo build via **ArchUnit**):

```text
src/main/java/com/fiapx/auth/
├── domain/           # Entidades, Value Objects (Email, RawPassword), Exceptions e Gateways (Java puro)
├── application/      # Use Cases (Register, Login, GetProfile, GetJwks) e Ports
├── interfaces/       # Controllers REST, DTOs com Bean Validation e GlobalExceptionHandler
└── infrastructure/   # JPA/PostgreSQL, Flyway, BCrypt, JWT RS256/JWKS, Micrometer, MDC CorrelationId, OpenAPI
```

### Regras de Dependência
- `domain` não possui dependências de Spring, JPA, Jackson ou bibliotecas externas.
- `application` depende apenas de `domain`.
- `interfaces` depende apenas de `application` e `domain`.
- `infrastructure` implementa as portas e adapta frameworks externos.

---

## Contratos da API

Documentação interativa **Swagger UI** disponível em `/swagger-ui.html` (e spec OpenAPI em `/v3/api-docs`).  
Uma collection Postman pronta com captura automática do JWT está disponível em [`docs/FIAPX_Auth_Service.postman_collection.json`](docs/FIAPX_Auth_Service.postman_collection.json).

| Método | Rota | Autenticação | Descrição | Retornos |
|---|---|---|---|---|
| `POST` | `/api/v1/auth/register` | Público | Cadastra usuário (`name`, `email`, `password`). | `201`, `400`, `409` |
| `POST` | `/api/v1/auth/login` | Público | Autentica credenciais e emite JWT RS256 (`accessToken`, `expiresIn`). | `200`, `400`, `401` |
| `GET` | `/api/v1/auth/.well-known/jwks.json` | Público | Expõe a chave pública RSA em formato JWKS para validação local do JWT. | `200` |
| `GET` | `/api/v1/auth/me` | Bearer JWT | Retorna os dados do usuário autenticado a partir da claim `sub`. | `200`, `401`, `404` |

### Claims do JWT RS256
- Header: `alg: RS256`, `kid: <key-id>`
- Payload: `sub` (`userId` UUID), `email`, `name`, `iss` (`fiapx-auth-service`), `iat`, `exp`

---

## Banco de Dados e Migrations

Utiliza **PostgreSQL 16** com migrations versionadas pelo **Flyway** (`src/main/resources/db/migration/V1__create_auth_users_table.sql`):
- Tabela `auth_users`: `id (UUID PK)`, `name`, `email (UNIQUE)`, `password_hash`, `created_at`, `updated_at`.

---

## Variáveis de Ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `SERVER_PORT` | `8080` | Porta HTTP da aplicação |
| `DB_URL` | `jdbc:postgresql://localhost:5432/auth_db` | URL JDBC do PostgreSQL |
| `DB_USERNAME` | `auth_user` | Usuário do banco `auth_db` |
| `DB_PASSWORD` | `auth_pass` | Senha do banco `auth_db` |
| `BCRYPT_STRENGTH` | `12` | Fator de custo do BCrypt (>= 10) |
| `JWT_ISSUER` | `fiapx-auth-service` | Claim `iss` dos tokens emitidos |
| `JWT_EXPIRATION_SECONDS` | `3600` | Tempo de expiração do JWT em segundos |
| `JWT_KEY_ID` | `fiapx-auth-key-1` | Identificador `kid` no header JWT e no JWKS |
| `JWT_PRIVATE_KEY_PEM` | *(vazio)* | Chave privada RSA PKCS#8 PEM (obrigatória em produção) |
| `JWT_PUBLIC_KEY_PEM` | *(vazio)* | Chave pública RSA X.509 PEM (obrigatória em produção) |

> Quando `JWT_PRIVATE_KEY_PEM` e `JWT_PUBLIC_KEY_PEM` não são informadas, um par de chaves RSA 2048-bit efêmero é gerado automaticamente para desenvolvimento local e testes.

---

## Execução Local

### Via Docker Compose
```bash
docker compose up --build
```
A API ficará acessível em `http://localhost:8081` (Swagger em `http://localhost:8081/swagger-ui.html`).

### Via Maven (local)
```bash
mvn spring-boot:run
```

---

## Qualidade, Testes e Observabilidade

- **Testes Unitários:** JUnit 5 + Mockito + AssertJ (domínio e casos de uso isolados).
- **Testes de Arquitetura:** ArchUnit validando isolamento das camadas da Clean Architecture.
- **Testes de Integração:** MockMvc + Flyway + Testcontainers (`postgres:16-alpine`).
- **Testes BDD:** Cucumber + Gherkin (`src/test/resources/features/authentication.feature`).
- **Cobertura:** JaCoCo com mínimo obrigatório de **80%**.
- **Observabilidade:**
  - Healthchecks: `/actuator/health/liveness` e `/actuator/health/readiness`
  - Métricas Prometheus: `/actuator/prometheus` (inclui `fiapx_auth_registrations_total` e `fiapx_auth_logins_total`)
  - Logs estruturados JSON (Logstash Encoder) com `correlationId` via header `X-Correlation-Id`.

Para rodar toda a suíte de verificação e checagem de cobertura:
```bash
mvn clean verify
```

---

## Deploy no Kubernetes (AWS EKS) e CI/CD

Os manifestos Kubernetes ficam em `k8s/` ([deployment.yaml](k8s/deployment.yaml), [service.yaml](k8s/service.yaml), [configmap.yaml](k8s/configmap.yaml), [secret.yaml](k8s/secret.yaml), [hpa.yaml](k8s/hpa.yaml)) e a esteira em [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

- **Serviço interno no cluster (para `fiapx-video-api` validar JWT via JWKS):**
  `http://fiapx-auth-service:8080/api/v1/auth/.well-known/jwks.json`
- **Secrets no GitHub Actions para deploy no EKS:**
  - `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` (e `AWS_SESSION_TOKEN` se usar AWS Academy)
  - `DB_URL` (opcional se `/fiapx/db/auth_endpoint` existir no SSM Parameter Store), `DB_USERNAME`, `DB_PASSWORD`
  - `JWT_PRIVATE_KEY_PEM`, `JWT_PUBLIC_KEY_PEM` (par de chaves RSA PKCS#8 / X.509 para assinatura consistente entre réplicas)
- **Variables no GitHub Actions:**
  - `AWS_REGION` (padrão `us-east-1`), `ECR_REPOSITORY` (padrão `fiapx-auth-service`), `EKS_CLUSTER_NAME` (padrão `fiapx-eks-cluster`), `K8S_NAMESPACE` (padrão `fiapx`), `CORS_ALLOWED_ORIGIN_PATTERNS` (URL do `fiapx-web`).
