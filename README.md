# TrackFlow

App web gratuito de controle de gastos pessoais. O usuário cria suas contas bancárias, registra receitas e despesas,
escolhe a categoria de cada transação (com opção de criar as próprias categorias) e consulta um resumo mensal que mostra
para onde o dinheiro foi.

> **Status:** em planejamento, sem código ainda. A especificação está em [`docs/trackflow-plano.md`](docs/trackflow-plano.md)
> e as tarefas (base das issues) em [`docs/trackflow-tarefas.md`](docs/trackflow-tarefas.md). Este repositório contém
> apenas o back-end (API); o front-end será definido depois.

## Problema

Planilhas e cadernos exigem tempo e conhecimento, e muita gente acaba desistindo de controlar os gastos.

**Público-alvo:** jovens que nunca controlaram seus gastos por falta de tempo e não querem pagar por automações (faixa
etária é hipótese, ainda não validada).

## Escopo do MVP

Fluxo: **cadastrar → criar conta bancária → registrar transação → categorizar → revisar transações sem categoria →
consultar o resumo mensal**.

- Cadastro, login e logout, com JWT
- CRUD de contas bancárias (nome do banco e descrição)
- Registro manual de receitas (`INCOME`) e despesas (`EXPENSE`) em endpoint único, com descrição e categoria opcionais
- Listagem de transações com filtros (mês, categoria, conta bancária e sem categoria), paginação e ordenação
- Edição e exclusão de transações, com atribuição, alteração e remoção da categoria
- CRUD de categorias, com categorias padrão criadas no cadastro
- Resumo mensal: quantidade, receitas, despesas e saldo da conta do usuário, de cada conta bancária e de cada
  categoria ("sem categoria" é tratada como uma categoria)
- Exportar todos os dados em JSON e excluir a conta do usuário

**Fora do MVP:** importação OFX/CSV, categorização automática, detecção de duplicatas, comparação com o mês anterior,
refresh token, bloqueio por tentativas de login, Open Finance, IA, metas, app nativo e demais itens listados na última
seção do plano.

> O MVP prova viabilidade técnica e dá sinais iniciais de utilidade. Não comprova demanda de mercado.

## Tecnologias

| Camada     | Tecnologia                                              |
|------------|---------------------------------------------------------|
| Back-end   | Java 21, Spring Boot 3, Maven                           |
| Banco      | PostgreSQL 15+, Flyway                                  |
| Segurança  | Spring Security (OAuth2 Resource Server), JWT (RS256)   |
| Testes     | JUnit 5, Mockito, Testcontainers (PostgreSQL real)      |
| Front-end  | A definir                                               |
| Hospedagem | API: OCI · Front-end e banco: a definir                 |

As dependências são adicionadas ao longo dos commits, conforme cada tarefa exige.

## Arquitetura

```
Navegador ──HTTPS + Bearer JWT──> API Spring Boot ──> PostgreSQL
                                   ├─ Filtro de CORS e validação do JWT (chave pública)
                                   ├─ Controllers (validam a entrada)
                                   ├─ Services (regras de negócio e totais)
                                   └─ Repositories (Spring Data JPA)
```

Organização por camada em `com.trackflow`: `config`, `controller`, `service`, `domain` (entidades, enums e
repositories), `dto` e `exception`.

**Autenticação:** API stateless. Par de chaves RSA 2048 (a privada assina, a pública valida) e access token JWT de 8 h
com `sub` e expiração. Sem refresh token no MVP. O `user_id` vem sempre do token, e recurso de outro usuário retorna 404.

**Banco:** as chaves estrangeiras compostas garantem que uma transação nunca aponte para categoria ou conta bancária de
outro usuário. Excluir categoria deixa as transações sem categoria; excluir conta bancária ou usuário apaga os dados
associados em cascata.

## Estrutura do repositório

```
trackflow/
├── .github/        # modelos de issue e pull request
├── docs/           # plano e tarefas
├── src/            # código da API e recursos (migrations)
├── docker-compose.yml   # PostgreSQL local
├── .env.example
└── README.md
```

## Como rodar

> A ser preenchido durante o desenvolvimento. Pré-requisitos previstos: Java 21 e Docker (PostgreSQL local e
> Testcontainers).

```bash
docker compose up -d        # PostgreSQL local (exemplo previsto)
./mvnw spring-boot:run      # API (exemplo previsto)
```

### Variáveis de ambiente

Definidas em `.env` (nunca versionado); o modelo está em `.env.example`. Previstas:

| Variável                            | Descrição                           |
|-------------------------------------|-------------------------------------|
| `DB_URL`, `DB_USER`, `DB_PASSWORD`  | Conexão com o PostgreSQL            |
| `JWT_PRIVATE_KEY`, `JWT_PUBLIC_KEY` | Par de chaves RSA (nunca versionar) |
| `CORS_ALLOWED_ORIGIN`               | Domínio do front-end                |

## Testes

Os testes são escritos no fim do desenvolvimento, em tarefa própria.

```bash
./mvnw test    # unitários e integração (PostgreSQL via Testcontainers)
```

## Roadmap

| Marco                       | Tarefas | Entrega                                                              |
|-----------------------------|---------|----------------------------------------------------------------------|
| M0 Fundação                 | T01–T04 | Repositório, projeto base, banco e contrato da API completo          |
| M1 Autenticação e cadastros | T05–T07 | Autenticação, categorias e contas bancárias                          |
| M2 Transações               | T08–T10 | Criar, listar, editar e excluir transações, com categorização manual |
| M3 Analisar                 | T11–T12 | Totais corretos e resumo mensal                                      |
| M4 Dados do usuário         | T13     | Exportação e exclusão da conta do usuário                            |
| M5 Testes e release         | T14–T16 | Testes, revisão de logs e backups e deploy seguro                    |
| M6 Validar                  | T17     | Teste de uso e documentação final do MVP                             |

## Dados e segurança

Segredos e chaves ficam só em variáveis de ambiente e no `.env` local. Nunca versione dados reais ou segredos; durante o
desenvolvimento e o teste exploratório, use apenas dados fictícios.

## Limitações conhecidas

- Sem importação de extratos: todo lançamento é manual.
- Sem categorização automática: toda categoria é escolhida pelo usuário.
- O MVP não identifica transações duplicadas.
- Estorno é tratado como receita comum (fluxo bruto, não gasto líquido).
- O logout não age no servidor: o token continua válido até expirar (8 h), inclusive o de um usuário excluído.
- Não há bloqueio nem aviso após tentativas repetidas de login.
- Front-end e UI/UX ainda a definir; critérios do MVP que dependem dele só são verificados depois.

## Licença

A definir.