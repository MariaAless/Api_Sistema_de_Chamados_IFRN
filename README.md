
# Sistema de Chamados do IFRN 

API REST desenvolvida em Java com Spring Boot para gerenciar chamados de suporte técnico do Instituto Federal do Rio Grande do Norte (IFRN).

## O Problema

Quando um projetor para de funcionar ou o Wi-Fi do laboratório cai, o servidor ou aluno avisa o setor responsável por WhatsApp, e-mail ou pessoalmente. Isso gera:

- **Sem registro** → ninguém sabe o que foi solicitado
- **Sem prioridade** → tudo é tratado como igualmente urgente
- **Sem histórico** → não há rastreabilidade do que foi feito

## A Solução

A API centraliza esses pedidos. Um solicitante abre um chamado informando o problema, o local e a categoria. O chamado vai para o setor responsável (ex: COTIC para TI ou Manutenção para infraestrutura), onde um técnico o assume, registra o andamento e o encerra. O solicitante acompanha tudo pelo histórico do chamado.

## Como Executar o Projeto

### Pré-requisitos

- Docker
- Docker Compose

Não é necessário instalar Java, Maven ou PostgreSQL localmente.

### Passo a Passo

1. **Clonar o repositório:**

```bash
git clone <URL_DO_REPOSITORIO>
cd api-sistema-de-chamados-ifrn
```

2. **Configurar as variáveis de ambiente:**

```bash
cp .env.example .env
```

Edite o arquivo `.env` e defina uma senha segura para o banco de dados.

3. **Iniciar a aplicação:**

```bash
docker compose up --build
```

4. **Acessar a API:**

A aplicação estará disponível em `http://localhost:8080`

5. **Encerrar a aplicação:**

```bash
docker compose down
```

Para remover também os dados do banco:

```bash
docker compose down -v
```

## Credenciais de Acesso

O banco de dados sobe com um usuário ADMIN pré-cadastrado:

| Perfil | E-mail | Senha | Matrícula |
|--------|--------|-------|-----------|
| **ADMIN** | `admin@ifrn.edu.br` | `123456` | `ADMIN001` |



## Fluxo de Autenticação

### 1. Registrar um Solicitante (Público)

```bash
POST http://localhost:8080/auth/registrar
Content-Type: application/json

{
  "nome": "João Silva",
  "email": "joao@ifrn.edu.br",
  "senha": "123456",
  "matricula": "2024001"
}
```

### 2. Fazer Login e Obter o Token

```bash
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "email": "admin@ifrn.edu.br",
  "senha": "123456"
}
```

**Resposta:**

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "ADMIN",
  "nome": "Administrador do Sistema",
  "email": "admin@ifrn.edu.br"
}
```

### 3. Usar o Token em Requisições Protegidas

Adicione o cabeçalho em todas as requisições:

```
Authorization: Bearer <token>
```

## Perfis de Usuário

### ADMIN

- CRUD de Setor e Categoria
- Cadastrar, editar e desativar técnicos (vinculando cada um a um setor)
- Listar todos os chamados

### SOLICITANTE

- Abrir chamado
- Listar e consultar apenas os próprios chamados
- Adicionar interação nos próprios chamados
- Cancelar chamados próprios (apenas se estiverem ABERTOS)

### TECNICO

- Listar os chamados do seu setor
- Assumir um chamado ABERTO (vira EM_ATENDIMENTO)
- Adicionar interação
- Encerrar com a solução (vira RESOLVIDO)

## Endpoints da API

### Autenticação (Público)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/auth/registrar` | Cria um novo usuário (sempre como SOLICITANTE) |
| POST | `/auth/login` | Autentica e retorna o token JWT |

### Setores (ADMIN)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/setores` | Cadastra um setor |
| GET | `/setores` | Lista setores |
| GET | `/setores/{id}` | Consulta um setor |
| PUT | `/setores/{id}` | Atualiza um setor |
| DELETE | `/setores/{id}` | Exclui um setor |

### Categorias (ADMIN)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/categorias` | Cadastra uma categoria |
| GET | `/categorias` | Lista categorias |
| GET | `/categorias/{id}` | Consulta uma categoria |
| PUT | `/categorias/{id}` | Atualiza uma categoria |
| DELETE | `/categorias/{id}` | Exclui uma categoria |

### Usuários (ADMIN)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/usuarios` | Cadastra um usuário (ex: Técnico) |
| GET | `/usuarios` | Lista usuários |
| GET | `/usuarios/{id}` | Consulta um usuário |
| PUT | `/usuarios/{id}` | Atualiza um usuário |
| GET | `/usuarios/{id}/chamados` | Lista chamados de um usuário |

### Chamados

| Método | Endpoint | Descrição | Perfil |
|--------|----------|-----------|--------|
| POST | `/chamados` | Abre um chamado | SOLICITANTE |
| GET | `/chamados` | Lista chamados com filtros | Autenticado |
| GET | `/chamados/{id}` | Consulta detalhes | Autenticado |
| PATCH | `/chamados/{id}/assumir` | Técnico assume o chamado | TECNICO |
| PATCH | `/chamados/{id}/resolver` | Técnico resolve o chamado | TECNICO |
| PATCH | `/chamados/{id}/cancelar` | Solicitante cancela | SOLICITANTE |
| POST | `/chamados/{id}/interacoes` | Registra uma interação | SOLICITANTE ou TECNICO |

## Regras de Negócio

### Ciclo de Vida do Chamado

```
ABERTO → EM_ATENDIMENTO → RESOLVIDO
   ↓
CANCELADO
```

Nenhuma outra transição é permitida.

### Regras Principais

1. Todo chamado nasce com status `ABERTO` e prioridade `MEDIA` (quando não informada)
2. Apenas SOLICITANTE pode abrir chamados
3. Um técnico só pode assumir chamado ABERTO cuja categoria pertença ao seu setor
4. Somente o técnico atribuído pode resolver o chamado (solução obrigatória)
5. Somente o próprio solicitante pode cancelar (apenas enquanto ABERTO)
6. Chamados RESOLVIDO ou CANCELADO não aceitam alterações nem novas interações
7. Apenas o solicitante e o técnico atribuído podem registrar interações
8. Não é permitido excluir setor ou categoria que tenha chamados vinculados

### Regras de Segurança

- **Dono do Recurso:** Um solicitante só pode visualizar, cancelar ou interagir nos chamados que ele mesmo abriu
- **Setor do Técnico:** Um técnico só pode assumir/resolver chamados do seu próprio setor
- **Identidade Confiável:** O sistema não confia em IDs de usuário enviados no body. A identidade é extraída do token JWT

## Arquitetura

O projeto utiliza arquitetura em camadas com separação de responsabilidades:

```
src/main/java/com/alessandra/api_sistema_de_chamados_ifrn/
├── config/          # Configurações (SecurityConfig)
├── controller/      # Endpoints da API
├── dto/             # Data Transfer Objects
├── enums/           # Enumerações (Status, Prioridade, TipoUsuario)
├── exception/       # Tratamento Global de Erros
├── mapper/          # Interfaces MapStruct
├── models/          # Entidades JPA
├── repository/      # Interfaces Spring Data JPA
├── security/        # JWT e Segurança
└── service/         # Regras de Negócio
```

### Tecnologias

- **Java 21** + **Spring Boot 3.3.4**
- **Spring Security** com JWT
- **Spring Data JPA** + **Hibernate**
- **PostgreSQL 16**
- **Flyway** (versionamento de banco)
- **MapStruct** (mapeamento de DTOs)
- **Docker** + **Docker Compose**

## Testes com Insomnia

Uma coleção do Insomnia está disponível em `colecao-insomnia.json` cobrindo o fluxo completo:

1. Registrar solicitante
2. Login
3. Abrir chamado
4. Técnico assume
5. Registrar interação
6. Encerrar chamado

Para importar: File → Import → selecione o arquivo JSON.
```