# Sistema de Aluguel de Carros

Sistema web para clientes fazerem pedidos de aluguel de carros e agentes (empresas e bancos) avaliarem esses pedidos.
Desenvolvimento e Integração de Aplicações Web — PUC Minas.

## Tecnologias

- **Back-end:** Java 25, Spring Boot 4, Maven (arquitetura MVC)
- **Front-end:** React + Vite
- **Banco de dados:** Supabase (PostgreSQL)
- **Login:** Spring Security (usuário e senha)

## Funcionalidades

- Cadastro e login (só é possível usar o sistema logado)
- CRUD do cliente, com até 3 rendimentos
- Cadastro de automóveis
- Cliente: cria, modifica, cancela e acompanha seus pedidos
- Agente: modifica e aprova/reprova pedidos. Ao aprovar, o contrato é gerado; se for um banco, é um contrato de crédito

## Como rodar

**1. Back-end** (Git Bash):

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

O perfil `dev` usa um banco em memória, sem precisar do Supabase.
Para usar o Supabase, defina as variáveis `SUPABASE_DB_URL`, `SUPABASE_DB_USER` e `SUPABASE_DB_PASSWORD`
(veja [`backend/.env.example`](backend/.env.example)) e rode sem o `-Dspring-boot.run.profiles=dev`.

**2. Front-end** (outro terminal):

```bash
cd frontend
npm install
npm run dev
```

Acesse **http://localhost:5173**.

**Usuários de teste** (senha `123456`): `locadora` (empresa) e `banco` (banco). Para ser cliente, use a tela de cadastro.

## Modelagem

Histórias do usuário e diagramas de casos de uso, classes e pacotes: [`docs/modelagem.md`](docs/modelagem.md).

## Estrutura

```
backend/   API Spring Boot (controller, service, repository, model)
frontend/  Telas em React
docs/      Diagramas UML
```

## Autor

- _Seu nome_ — [@renan3098](https://github.com/renan3098)
