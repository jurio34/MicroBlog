# MicroblogX

Microblog no estilo Twitter: posts de até 280 caracteres, curtidas, seguir e deixar de seguir usuários, com feed de quem você segue.

| Pasta | Stack |
|---|---|
| [`backend/`](backend) | Java 21, Spring Boot 4, Spring Security (JWT em cookie HttpOnly), JPA, SQLite |
| [`frontend/`](frontend) | React 19, TypeScript, Vite, React Router |

## Como rodar

São dois processos: o backend na porta **8082** e o frontend na **5173**. Em desenvolvimento, o Vite repassa tudo que começa com `/api` para o backend, então não há configuração de CORS.

### 1. Backend

```bash
cd backend
cp .env.example .env   # e preencha JWT_SECRET (ex.: openssl rand -base64 64)
./mvnw spring-boot:run
```

O banco SQLite (`db.microblogX`) é criado na própria pasta `backend/` na primeira execução.

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

Abra http://localhost:5173.

## API

Todas as rotas ficam sob `/api`. As marcadas com 🔓 funcionam sem login.

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/auth/register` 🔓 | Cadastro |
| POST | `/api/auth/login` 🔓 | Login (devolve o JWT em cookie HttpOnly) |
| POST | `/api/auth/logout` 🔓 | Apaga o cookie |
| GET | `/api/auth/me` | Usuário logado |
| GET | `/api/posts` 🔓 | Todos os posts (paginado) |
| GET | `/api/posts/feed` | Posts de quem você segue + os seus |
| POST | `/api/posts` | Criar post |
| DELETE | `/api/posts/{id}` | Apagar post (só o autor) |
| POST / DELETE | `/api/posts/{id}/like` | Curtir / descurtir |
| GET | `/api/users/{username}` 🔓 | Perfil |
| GET | `/api/users/{username}/posts` 🔓 | Posts do usuário |
| POST / DELETE | `/api/users/{username}/follow` | Seguir / deixar de seguir |

Listas são paginadas com `?page=0&size=20` (máximo 50).
