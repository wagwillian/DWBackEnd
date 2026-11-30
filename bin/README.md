# MotoStore – API REST

API REST para gerenciamento de uma loja de motocicletas, desenvolvida com Java 17, Spring Boot, Spring Data JPA e MySQL.

## 1. Requisitos
- JDK 17 ou superior
- Maven 3.6+
- MySQL 8+
- Postman (para testar os endpoints)

## 2. Configuração do banco
O arquivo `src/main/resources/application.properties` contém as configurações do MySQL.
Altere `spring.datasource.username` e `spring.datasource.password` para os dados do seu ambiente.

O banco `motostore` será criado automaticamente se o usuário MySQL tiver permissão para isso.
O Hibernate cria/atualiza as tabelas com `spring.jpa.hibernate.ddl-auto=update`.

## 3. Executar
Na pasta do projeto, execute:

```bash
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

## 4. Entidades
- **Cliente:** id, nome, clienteDesde.
- **Moto:** id, marca, modelo, ano, cilindrada, preco, estoque.
- **Venda:** id, clienteId, motoId, quantidade.

`estoque` é booleano: `true` significa disponível e `false` significa vendida/indisponível.
Como cada registro representa uma motocicleta, a API exige `quantidade = 1` ao registrar uma venda.

## 5. Endpoints

| Método | Endpoint | Ação |
|---|---|---|
| POST | `/api/clientes` | Cadastrar cliente |
| GET | `/api/clientes` | Listar clientes |
| GET | `/api/clientes/{id}` | Consultar cliente |
| PUT | `/api/clientes/{id}` | Atualizar cliente |
| DELETE | `/api/clientes/{id}` | Excluir cliente |
| POST | `/api/motos` | Cadastrar motocicleta |
| GET | `/api/motos` | Listar motocicletas |
| GET | `/api/motos/{id}` | Consultar motocicleta |
| PUT | `/api/motos/{id}` | Atualizar motocicleta |
| DELETE | `/api/motos/{id}` | Excluir motocicleta |
| POST | `/api/vendas` | Registrar venda |
| GET | `/api/vendas` | Listar vendas |
| GET | `/api/vendas/{id}` | Consultar venda |
| PUT | `/api/vendas/{id}` | Atualizar venda |
| DELETE | `/api/vendas/{id}` | Excluir/cancelar venda |

Os endpoints POST e PUT recebem JSON e retornam JSON. Consultas inexistentes retornam HTTP 404. Uma venda com cliente/moto inexistente ou moto indisponível retorna HTTP 400.

## 6. Exemplos para Postman

### Cadastrar cliente
`POST http://localhost:8080/api/clientes`

```json
{
  "nome": "Wagner123456",
  "clienteDesde": "2026-11-30"
}
```

### Cadastrar motocicleta
`POST http://localhost:8080/api/motos`

```json
{
  "marca": "Honda",
  "modelo": "CG 160 Titan",
  "ano": 2026,
  "cilindrada": 160,
  "preco": 18990.00,
  "estoque": true
}
```

### Registrar venda
Use os IDs retornados pelo cadastro do cliente e da moto.

`POST http://localhost:8080/api/vendas`

```json
{
  "clienteId": 1,
  "motoId": 1,
  "quantidade": 1
}
```

### Consultar todos os registros
- `GET http://localhost:8080/api/clientes`
- `GET http://localhost:8080/api/motos`
- `GET http://localhost:8080/api/vendas`

### Consultar por ID
- `GET http://localhost:8080/api/clientes/1`
- `GET http://localhost:8080/api/motos/1`
- `GET http://localhost:8080/api/vendas/1`

### Excluir
- `DELETE http://localhost:8080/api/clientes/1`
- `DELETE http://localhost:8080/api/motos/1`
- `DELETE http://localhost:8080/api/vendas/1`

Ao excluir uma venda, a motocicleta associada volta a ficar disponível no estoque.

## 7. Observações para a entrega
O projeto contempla as entidades, repositórios e controladores, além dos endpoints CRUD solicitados no enunciado. Para concluir a atividade acadêmica, ainda será necessário executar a API no seu computador, realizar os testes no Postman e capturar as telas reais de POST, GET geral, GET por ID e DELETE. Também devem ser incluídos no PDF do trabalho o diagrama de caso de uso, a descrição do estudo de caso e o link do repositório GitHub.
