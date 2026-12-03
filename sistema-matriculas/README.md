# Sistema de Matrículas

Sistema web de matrículas de uma universidade: a secretaria mantém cursos, disciplinas, alunos e professores;
os alunos se matriculam nas disciplinas; os professores consultam os alunos matriculados.
Desenvolvimento e Integração de Aplicações Web — PUC Minas.

## Tecnologias

- **Back-end:** Java 25, Spring Boot 4, Maven (arquitetura MVC)
- **Front-end:** React + Vite
- **Banco de dados:** MongoDB Atlas
- **Login:** Spring Security (usuário e senha) para alunos, professores e secretaria

## Histórias de Usuário

| ID | História | Critérios de aceitação |
|----|----------|------------------------|
| US01 | Como **usuário** (aluno, professor ou secretaria), quero fazer login com usuário e senha para acessar o sistema. | Sem login, nada pode ser acessado. |
| US02 | Como **aluno**, quero me matricular em disciplinas como 1ª opção (obrigatórias) ou optativas. | No máximo 4 obrigatórias e 2 optativas por semestre; só durante o período de matrículas. |
| US03 | Como **aluno**, quero cancelar uma matrícula feita anteriormente. | Só durante o período de matrículas. |
| US04 | Como **aluno**, quero ver as disciplinas oferecidas e quantas vagas restam. | Ao atingir 60 alunos, as inscrições da disciplina são encerradas. |
| US05 | Como **professor**, quero ver os alunos matriculados em cada disciplina que leciono. | O professor vê apenas as próprias disciplinas. |
| US06 | Como **secretaria**, quero cadastrar cursos (nome e créditos) e as disciplinas que os compõem. | Cada disciplina tem curso, professor e valor. |
| US07 | Como **secretaria**, quero cadastrar alunos e professores com login e senha. | O login é único. |
| US08 | Como **secretaria**, quero abrir e encerrar o período de matrículas do semestre. | Ao encerrar, disciplinas com pelo menos 3 alunos ficam ativas e as demais são canceladas. |
| US09 | Como **sistema de cobranças**, quero ser notificado quando o aluno se matricula, para cobrá-lo pelas disciplinas do semestre. | A notificação é atualizada a cada matrícula, cancelamento e no encerramento (disciplinas canceladas não são cobradas). |

## Modelagem

Diagramas em PlantUML na pasta [`docs/diagramas/`](docs/diagramas/):

- [Diagrama de Casos de Uso](docs/diagramas/casos-de-uso.puml)
- [Diagrama de Classes](docs/diagramas/classes.puml)
- [Diagrama de Pacotes](docs/diagramas/pacotes.puml)

Para visualizar, use a extensão PlantUML do VS Code ou cole o conteúdo em https://www.plantuml.com/plantuml.

## Como rodar

**1. Banco de dados:** crie um cluster gratuito no [MongoDB Atlas](https://www.mongodb.com/atlas), copie a
connection string e defina a variável `MONGODB_URI` (veja [`backend/.env.example`](backend/.env.example)):

```bash
export MONGODB_URI="mongodb+srv://USUARIO:SENHA@SEU_CLUSTER.mongodb.net/matriculas"
```

Sem essa variável, o sistema tenta usar um MongoDB local (`mongodb://localhost:27017`).

**2. Back-end** (Git Bash):

```bash
cd backend
./mvnw spring-boot:run
```

**3. Front-end** (outro terminal):

```bash
cd frontend
npm install
npm run dev
```

Acesse **http://localhost:5173**.

**Usuários de teste** (senha `123456`), criados na primeira execução:

| Login | Perfil |
|-------|--------|
| `secretaria` | Secretaria |
| `professor`, `carlos` | Professores |
| `aluno`, `maria`, `pedro` | Alunos |

O período de matrículas de 2027/1 já começa aberto.

## Estrutura

```
backend/   API Spring Boot (controller, service, repository, model)
frontend/  Telas em React
docs/      Diagramas UML
```

## Autor

- _Seu nome_ — [@renan3098](https://github.com/renan3098)
