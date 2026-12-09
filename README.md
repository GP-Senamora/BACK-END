# Senamora (back-end)

API REST em Java com Spring Boot, Spring Data JPA (Hibernate) e MySQL.

## Como rodar
1. No MySQL Workbench, execute o arquivo `database.sql` (cria o banco e as tabelas).
2. Em `src/main/resources/application.properties`, ajuste usuário e senha do MySQL.
3. Rode a classe `SenamoraApplication`.
4. Abra o Swagger: http://localhost:8080/swagger-ui.html

## Como testar no Swagger
1. `POST /api/auth/register` para cadastrar.
2. `POST /api/auth/login` e copie o `token` da resposta.
3. Nos outros endpoints, cole o token no campo `token`.

## Status codes usados
200 OK, 201 Created, 204 No Content, 400 Bad Request, 401 Unauthorized,
403 Forbidden, 404 Not Found, 409 Conflict.

## Git
git init
git add .
git commit -m "Primeira versão do back-end"
