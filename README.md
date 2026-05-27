# Teachgram — Desafio Final Fullstack

Mini rede social desenvolvida como projeto final do curso **TEACH 3035**.

- **Backend:** Spring Boot 3 + Java 21 + Maven + JPA + Spring Security + JWT
- **Banco:** PostgreSQL 16
- **Frontend:** React + Vite + TypeScript + TailwindCSS + React Router + Axios

---

## Estrutura

```
ProjetoDesafioFinal/
├── backend/              # API Spring Boot
├── frontend/             # SPA React + Vite
├── docker-compose.yml    # Postgres + pgAdmin (opcional)
└── README.md
```

---

## Pré-requisitos

- Java 21
- Maven 3.8+
- Node.js 20+
- **Uma das opções para o banco:**
  - PostgreSQL 16 instalado localmente + pgAdmin (recomendado para quem fez o curso)
  - **OU** Docker (basta `docker compose up -d`)

---

## Banco de dados

### Opção A — Postgres local (pgAdmin)

1. Abra o pgAdmin e conecte no servidor local
2. Crie um banco chamado `teachgram`:
   ```sql
   CREATE DATABASE teachgram;
   ```
3. Confirme que está usando as credenciais default do `application.yml`:
   - host: `localhost`
   - porta: `5432`
   - usuário: `postgres`
   - senha: `postgres`
4. Se sua senha for diferente, ajuste em `backend/src/main/resources/application.yml`

### Opção B — Docker (Postgres + pgAdmin)

```bash
docker compose up -d
```

Sobe:
- **Postgres** em `localhost:5432` (db: `teachgram`, user: `postgres`, senha: `postgres`)
- **pgAdmin** em http://localhost:5050 (login: `admin@teachgram.local` / `admin`)

> O Hibernate cria as tabelas automaticamente (`ddl-auto: update`) no primeiro start do backend.

---

## Backend

```bash
cd backend
./mvnw spring-boot:run
```

API disponível em `http://localhost:8080`.

### Variáveis (application.yml)
- `spring.datasource.url`: jdbc:postgresql://localhost:5432/teachgram
- `app.cors.allowed-origins`: http://localhost:5173
- `app.jwt.secret`: chave HMAC (**troque em produção**)
- `app.jwt.expiration-ms`: 86400000 (24h)

---

## Frontend

```bash
cd frontend
npm install
npm run dev
```

Disponível em `http://localhost:5173`.

Configure a URL da API em `frontend/.env`:
```
VITE_API_URL=http://localhost:8080
```

---

## Endpoints planejados

### Auth
- `POST /auth/login` — login com `userName` + senha → retorna JWT

### Users
- `POST /users/signup` — criar conta (público)
- `GET /users/me` — dados do usuário logado
- `PUT /users/me` — editar perfil
- `DELETE /users/me` — deletar conta (lógico)
- `GET /users` — listar usuários ativos
- `GET /users/{id}` — buscar por id
- `POST /users/me/friends/{id}` — adicionar amigo
- `DELETE /users/me/friends/{id}` — remover amigo

### Posts
- `POST /posts` — criar post
- `PUT /posts/{id}` — atualizar
- `DELETE /posts/{id}` — deletar (lógico)
- `GET /posts/user/{userId}` — posts de um usuário
- `GET /posts/feed` — feed (posts de amigos + próprios)
- `PATCH /posts/{id}/privacy` — alterar `private`
- `POST /posts/{id}/like` — curtir (incrementa contador)

---

## Regras importantes

- **Exclusão lógica** em User e Post (campo `deleted`)
- Senha **criptografada com BCrypt**
- Validações: e-mail com `@`, unicidade de `userName`/`mail`/`phone`
- Relação **User 1xN Post** (JPA)
- Relação **N–N entre Users** (amizade)

---

## Design

Layout no Figma:
https://www.figma.com/design/kstnnREkgicTbvFxfBzu3C/Teach-3035---Desafio-Front-end-final

Cores principais:
- Coral primário: `#F47C7C`
- Logo Teachgram: degradê laranja → rosa

---

## Stack — versões instaladas

- Java: 21
- Spring Boot: 3.5.4
- PostgreSQL: 16
- Node: 20+
- Vite: 7
- Tailwind: 3
