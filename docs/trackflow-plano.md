# TrackFlow — Especificação do Projeto

> **Linguagem padrão do desenvolvimento: inglês.** Entidades, tabelas, colunas, enums, endpoints, campos JSON, códigos
> de erro e qualquer outra coisa que vá direto para o código são em inglês. O texto do plano e as mensagens mostradas ao
> usuário final são em português.

> As tarefas do projeto (base para as issues) estão em `trackflow-tarefas.md`.

---

## 1. Levantamento do problema

**Problema hoje.** Quem quer controlar gastos costuma usar planilha (exige conhecimento e tempo para montar) ou caderno
(manual, sem correção limpa, refeito todo mês). Resultado: muitos desistem de controlar os gastos.

**Solução.** O TrackFlow é um app web gratuito em que o usuário registra receitas e despesas, escolhe a categoria de
cada transação (com opção de criar suas próprias categorias) e consulta um painel mensal que mostra para onde o dinheiro
foi. Funções futuras podem ser adicionadas; possíveis feats estão na última seção.

**Público-alvo.** Jovens que nunca controlaram seus gastos por falta de tempo e não querem pagar por automações (faixa
etária é hipótese, não validada).

**Resultado esperado ao concluir o MVP:** o usuário cria contas bancárias que representam suas contas, registra
transações manualmente, escolhe a categoria, revisa as transações sem categoria e consulta o painel mensal. O MVP prova
viabilidade técnica e dá sinais iniciais de utilidade; **não comprova demanda de mercado**.

---

## 2. Levantamento de requisitos

### 2.1 Visão geral

Cada usuário tem uma conta de acesso; não há compartilhamento de contas bancárias ou outros dados entre usuários. Sem
integração bancária. Interface em português (pt-BR) e moeda BRL. Nomes de categoria e descrições de transação são
guardados exatamente como o usuário digitou. A normalização usada para evitar categorias duplicadas é regra de negócio
da aplicação e não é gravada no banco.

### 2.2 Requisitos funcionais

| ID    | Requisito                                                                                                                                                                                                                                |
|-------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| RF-01 | Cadastro (conta do usuário), login e logout                                                                                                                                                                                              |
| RF-02 | Criar conta bancária: nome do banco e descrição, vinculada ao usuário                                                                                                                                                                    |
| RF-03 | Registrar transação manual associada a uma conta bancária: data (se o usuário não escolher, o front-end envia a data atual do navegador), descrição opcional, tipo (receita/despesa), valor positivo, categoria opcional, conta bancária |
| RF-04 | Atribuir ou alterar a categoria de uma transação                                                                                                                                                                                         |
| RF-05 | Listar transações por mês, categoria/sem categoria, conta bancária                                                                                                                                                                       |
| RF-06 | Editar e excluir transações                                                                                                                                                                                                              |
| RF-07 | Resumo mensal (painel): despesas, receitas e saldo da conta do usuário, de cada conta bancária e por categoria ("sem categoria é visto como uma categoria"                                                                               |
| RF-08 | CRUD de categorias (criar, renomear, alterar, excluir)                                                                                                                                                                                   |
| RF-09 | Exportar dados da conta do usuário (perfil sem senha, contas bancárias, categorias e transações) em JSON                                                                                                                                 |
| RF-10 | Excluir minha conta de usuário e todos os dados associados                                                                                                                                                                               |
| RF-11 | Excluir contas bancárias e transações associadas                                                                                                                                                                                         |
| RF-12 | Editar nome e descrição em contas bancárias                                                                                                                                                                                              |

### 2.3 Requisitos não funcionais

| ID     | Categoria        | Requisito                                                                                                                                                                                                                              |
|--------|------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| RNF-01 | Segurança        | Cada usuário só acessa os próprios dados. O dono vem do token, não do corpo da requisição. O banco reforça o isolamento com FKs compostas. Recurso de outro usuário retorna 404.                                                       |
| RNF-02 | Segurança        | Senhas com BCrypt. HTTPS obrigatório. Segredos e chaves fora do repositório em .env com gitignore.                                                                                                                                     |
| RNF-03 | Usabilidade      | Uso confortável em celular; registrar uma transação exige no máximo 3 campos obrigatórios para o usuário (valor, tipo e conta bancária). A data é preenchida pelo front-end e a API sempre recebe a data. Depende do front-end futuro. |
| RNF-04 | Confiabilidade   | Operações que alteram várias linhas são atômicas. Valores monetários em `NUMERIC(11,2)`/`BigDecimal`, nunca ponto flutuante.                                                                                                           |
| RNF-05 | Manutenibilidade | Cálculo de totais isolado em serviço próprio, com testes automatizados e **uma única implementação** dos totais.                                                                                                                       |

### 2.4 Cenários de erro

- Valor zero, negativo ou não numérico; valor acima do máximo; tipo diferente de `INCOME` ou `EXPENSE`; tipo ausente;
  data ausente ou inválida.
- Categoria, transação ou conta bancária de outro usuário acessada por ID (retorna 404).
- Token expirado, inválido ou ausente (retorna 401).
- Login com credenciais erradas (mensagem genérica, sem indicar qual campo falhou).
- E-mail já cadastrado (resposta 400 genérica, sem revelar que o e-mail existe); e-mail em formato inválido.
- Senha fora da regra (mínimo de 10 caracteres, com maiúscula, minúscula, número e caractere especial).
- Nome de categoria repetido (a aplicação compara os nomes normalizados) ou em branco.
- Parâmetro `month` em formato inválido.
- Falha no cadastro após criar o usuário: a operação é desfeita por inteiro, sem usuário parcialmente inicializado.
- Falha na exclusão da conta do usuário: a operação é desfeita por inteiro (atômica).
- Falha de banco ou erro inesperado: resposta 500 genérica, sem detalhes internos.

## 3. Escopo

### 3.1 O que será feito no MVP

RF-01 a RF-12, com o fluxo: **cadastrar → criar conta bancária → registrar transação → categorizar → revisar transações
sem categoria → consultar painel**.

### 3.2 Critérios de conclusão do MVP

1. Criação de conta bancária.
2. Receita e despesa registradas sem erro de tipo ou valor.
3. Usuário lista, edita e exclui apenas os próprios lançamentos.
4. Categorização manual e lista de transações sem categoria funcionando.
5. Resumo mensal com totais corretos pela API (a exibição no painel depende do front-end futuro).
6. Testes automatizados de isolamento entre usuários e de integridade do banco passando (escritos na fase final).
7. Teste exploratório com dados fictícios (depende do front-end futuro).

---

## 4. Regras de negócio

**Transações e totais**

- **RN-01 Tipo e valor.** O usuário escolhe o tipo e informa valor **positivo**. A API aceita apenas os tipos `INCOME`
  (receita) e `EXPENSE` (despesa), ambos enviados no mesmo endpoint de registro de transações (não há endpoints
  separados para entrada e saída). O back-end grava `type` e `amount`, sempre positivo; o sentido (entrada ou saída)
  vem somente de `type`. Valor zero ou negativo e tipo diferente dos dois são recusados. O tipo pode ser alterado
  depois, na edição da transação.
- **RN-02 Moeda.** Apenas BRL, `NUMERIC(11,2)` (máximo 999.999.999,99). Valores com mais de duas casas decimais podem
  ser enviados: o back-end converte para `BigDecimal` com 2 casas, arredondando (`RoundingMode.HALF_UP`), antes de
  validar e gravar.
- **RN-03 Data.** `transaction_date` aceita qualquer data válida, inclusive futura (não é erro). A data é sempre enviada
  pelo cliente: se o usuário não escolher, o front-end envia a data atual do navegador dele.
- **RN-04 Datas e fuso.** As datas enviadas para a API (`transaction_date`) são `LocalDate`, sem fuso. O fuso só importa
  para `created_at`: ele é gravado como instante (`TIMESTAMPTZ`) e devolvido em ISO-8601 com UTC, e o front-end converte
  para o fuso do usuário ao mostrar quando a transação ou a conta bancária foi criada. O fuso de Brasília só é usado no
  servidor para definir o mês atual quando `month` não é enviado (usa esse padrão porque month é query param e não
  request body)
- **RN-05 Totais.** Os totais são calculados em três visões, e em cada uma há a **quantidade de transações**, o **total
  de despesas** (soma de `amount` das transações `EXPENSE`), o **total de receitas** (soma das `INCOME`) e o **saldo**
  (receitas − despesas):
    1. **Conta do usuário:** todas as transações do usuário (inclui as sem categoria).
    2. **Cada conta bancária:** as transações daquela conta bancária (inclui as sem categoria).
    3. **Cada categoria:** as transações da categoria. Na visão por categoria, as transações sem categoria formam a
       categoria de nome "sem categoria", tratada como qualquer outra. Assim, a soma de todos os itens da visão por
       categoria é igual ao total da conta do usuário.

  Os totais são calculados por mês e podem ser filtrados por conta bancária. Cada item (conta bancária e categoria)
  mostra apenas a quantidade de transações, o total de receitas, o total de despesas e o saldo, sem listar as
  transações. Categorias que não possuem transações não aparecem na visualização de categorias (inclusive "sem
  categoria", que só aparece se houver transações sem categoria no mês); as contas bancárias aparecem sempre, com totais
  zerados quando não há transações no mês. As categorias são ordenadas pela data da transação (mais recente primeiro).
- **RN-06 Descrição.** A descrição da transação é opcional (o usuário pode deixar sem descrição para agilizar). Se não
  for enviada, ou se for enviada vazia ou só com espaços, é gravada como `NULL` (não é erro). Quando informada com
  conteúdo, é guardada exatamente como digitada, sem normalização. O MVP não identifica duplicatas: o usuário pode
  registrar duas transações idênticas.

**Categoria**

- **RN-08 Categoria da transação.** Toda categoria no MVP é escolhida pelo usuário. Se informada no registro, a
  transação nasce categorizada; senão, fica "sem categoria".
- **RN-09 Cor.** Se o usuário não escolher, a categoria fica sem cor (`NULL`).
- **RN-10 Categorias padrão.** Ao cadastrar, o usuário recebe algumas **categorias padrão**. Lista inicial (nomes
  exibidos em português para o usuário): Alimentação, Transporte, Moradia, Saúde, Lazer, Educação, Salário, Outras
  receitas (editáveis e excluíveis).
- **RN-11 Nome de categoria.** Não pode se repetir para o mesmo usuário. Para evitar categorias duplicadas vale a
  normalização como **regra de negócio na aplicação**: ela normaliza o nome recebido, normaliza também os nomes que vêm
  do banco e compara os dois já normalizados. A normalização não é gravada (a categoria é guardada como o usuário
  digitou) e segue estes passos:
    1. Remover os espaços do início e do fim.
    2. Converter para minúsculas (assim "João" e "JOÃO" são iguais).
    3. Remover acentos e cedilhas (`"Conceição"` vira `"conceicao"`).
    4. Manter os caracteres especiais e a pontuação como digitados (`"D'Ávila"` vira `"d'avila"`).
    5. Transformar espaços duplos (ou mais) no meio do nome em um só (`"Ana  Clara"` vira `"ana clara"`).

  O banco impede apenas o nome exatamente igual.
- **RN-12 Exclusão de categoria.** Ao apagar a categoria, as transações dela voltam a ficar sem categoria (`category_id`
  nulo). Isso é feito pelo próprio banco (`ON DELETE SET NULL (category_id)`), na mesma operação da exclusão.

**Conta bancária**

- **RN-13 Conta bancária.** `bank_name` obrigatório (até 60); `description` opcional (até 255). Duas contas bancárias
  idênticas são permitidas. Nenhuma conta bancária é criada automaticamente. Ao excluir uma conta bancária, as
  transações dela são apagadas junto (cascata do banco). A confirmação antes de excluir é responsabilidade exclusiva do
  front-end; a API não exige confirmação.

**Conta do usuário**

- **RN-14 Cadastro.** A senha deve ter no mínimo 10 caracteres, com pelo menos 1 letra maiúscula, 1 minúscula, 1 número
  e 1 caractere especial. O e-mail é validado apenas quanto ao formato (ex.: `gustavo@email.com`). O cadastro devolve o
  token de acesso (login automático).
- **RN-15 Exclusão da conta do usuário.** A aplicação faz a exclusão normal do usuário (um `DELETE` em `users`) e o
  banco apaga automaticamente, em cascata, tudo o que pertence a ele: contas bancárias, categorias e transações. A
  cascata é assegurada pelo `ON DELETE CASCADE` das chaves estrangeiras e acontece na mesma operação atômica. A
  confirmação antes de excluir é responsabilidade exclusiva do front-end.
- **RN-16 Exportação.** O arquivo contém os dados da conta do usuário: perfil (nome e e-mail, sem senha), contas
  bancárias, categorias e transações, em JSON.

**Consultas**

- **RN-17 Resumo e período.** O mês é enviado por query param `month`, no formato `yyyymm` (ex.: `202511`). O resumo é
  gerado sob demanda: o usuário o requisita e escolhe o mês. Se `month` não for enviado (no resumo ou na listagem de
  transações), vale o mês atual no fuso de Brasília (`America/Sao_Paulo`). Se o mês não tiver transações, o back-end
  responde 200 com um JSON informando que não houve transações encontradas.
- **RN-18 Listagem de transações.** A lista é paginada: a página começa em 0 e o tamanho é de 15 itens (padrão e
  máximo). A ordem padrão é por data, decrescente (do mais recente para o mais antigo), com opção de ordenar por tipo ou
  por valor e de escolher a direção (`asc` ou `desc`, padrão `desc`). Itens com o mesmo valor de ordenação são
  desempatados por `id`, na mesma direção. Filtros: período, categoria, conta bancária e sem categoria.

---

## 5. Modelo de entidades (a ser revisado durante implementação)

> **Pendente de revisão conjunta.** A modelagem (tabelas, diagrama e decisões) ainda será revisada com o Claude antes
> da implementação. Já levantado para essa revisão: atualizar o texto "nada foi implementado ainda" e avaliar índice
> único em `lower(email)` para garantir e-mail único sem diferenciar maiúsculas no banco.

### 5.1 Tabelas

Nomes de tabelas, colunas e valores de enum em inglês. Nada foi implementado ainda: as migrations (Flyway) serão criadas
na ordem `users`, `categories`, `bank_accounts` e `transactions`. Como a normalização usada na comparação de nomes
acontece só na aplicação, não existem colunas `normalized_*`.

#### users (conta do usuário)

| Coluna        | Tipo         | Restrições                                                                    |
|---------------|--------------|-------------------------------------------------------------------------------|
| id            | BIGINT       | PK, identity                                                                  |
| email         | VARCHAR(255) | NOT NULL, `users_email_uk` UNIQUE (guardado em minúsculas **pela aplicação**) |
| name          | VARCHAR(60)  | NOT NULL (nome exibido no perfil; **não é único**, preenchido pelo usuário)   |
| password_hash | VARCHAR(255) | NOT NULL                                                                      |
| created_at    | TIMESTAMPTZ  | NOT NULL, default `now()`                                                     |

#### categories

| Coluna     | Tipo        | Restrições                                                                                                         |
|------------|-------------|--------------------------------------------------------------------------------------------------------------------|
| id         | BIGINT      | PK, identity                                                                                                       |
| user_id    | BIGINT      | NOT NULL, `categories_user_id_fk` FK → users (id) ON DELETE CASCADE                                                |
| name       | VARCHAR(60) | NOT NULL (exatamente como o usuário digitou)                                                                       |
| color      | VARCHAR(7)  | NULL; `categories_color_fmt_ck`: formato `#RRGGBB`                                                                 |
| created_at | TIMESTAMPTZ | NOT NULL, default `now()`                                                                                          |
| —          | —           | `categories_id_user_id_uk` UNIQUE (id, user_id)                                                                    |
| —          | —           | `categories_user_id_name_uk` UNIQUE (user_id, name): só barra nome exatamente igual; o resto é lógica da aplicação |

#### bank_accounts (conta bancária)

| Coluna      | Tipo         | Restrições                                                                                       |
|-------------|--------------|--------------------------------------------------------------------------------------------------|
| id          | BIGINT       | PK, identity                                                                                     |
| user_id     | BIGINT       | NOT NULL, `bank_accounts_user_id_fk` FK → users (id) ON DELETE CASCADE                           |
| bank_name   | VARCHAR(60)  | NOT NULL (nome exibido na interface)                                                             |
| description | VARCHAR(255) | NULL                                                                                             |
| created_at  | TIMESTAMPTZ  | NOT NULL, default `now()`                                                                        |
| —           | —            | `bank_accounts_id_user_id_uk` UNIQUE (id, user_id) (necessária para a FK composta de transações) |

#### transactions

| Coluna           | Tipo          | Restrições                                                                                                                     |
|------------------|---------------|--------------------------------------------------------------------------------------------------------------------------------|
| id               | BIGINT        | PK, identity                                                                                                                   |
| user_id          | BIGINT        | NOT NULL, `transactions_user_id_fk` FK → users (id) ON DELETE CASCADE                                                          |
| bank_account_id  | BIGINT        | NOT NULL (sem FK própria; participa da FK composta `transactions_user_bank_account_fk`)                                        |
| category_id      | BIGINT        | NULL (sem FK própria; participa da FK composta `transactions_user_category_fk`)                                                |
| type             | VARCHAR(10)   | NOT NULL, `transactions_type_enum_ck` CHECK IN ('EXPENSE', 'INCOME')                                                           |
| amount           | NUMERIC(11,2) | NOT NULL, `transactions_amount_valid_ck` CHECK (amount > 0); sempre positivo, o sentido vem de `type`                          |
| transaction_date | DATE          | NOT NULL                                                                                                                       |
| description      | VARCHAR(255)  | NULL (opcional; exatamente como o usuário digitou)                                                                             |
| created_at       | TIMESTAMPTZ   | NOT NULL, default `now()`                                                                                                      |
| —                | —             | `transactions_user_bank_account_fk` FOREIGN KEY (user_id, bank_account_id) → bank_accounts (user_id, id) ON DELETE CASCADE     |
| —                | —             | `transactions_user_category_fk` FOREIGN KEY (user_id, category_id) → categories (user_id, id) ON DELETE SET NULL (category_id) |

**Observação:** com `category_id` nulo a FK composta de categoria não é verificada, então transação sem categoria é
válida. O `ON DELETE SET NULL (category_id)` zera só essa coluna e preserva `user_id`; exige **PostgreSQL 15 ou
superior** (local, Testcontainers e ambiente de hospedagem). A exclusão de categoria não depende da aplicação.

**Índices:** `transactions_user_id_transaction_date_idx (user_id, transaction_date)`,
`transactions_user_id_category_id_idx (user_id, category_id)` (cobre a FK composta e o `SET NULL`),
`transactions_user_id_bank_account_id_idx (user_id, bank_account_id)` (cobre a FK composta de conta bancária).

**Por que FK composta:** `transactions` mantém `user_id` porque transações sem categoria precisam de dono; as FKs
`(user_id, category_id)` e `(user_id, bank_account_id)` impedem no banco que uma transação aponte para categoria ou
conta bancária de outro usuário. O PostgreSQL exige uma constraint única sobre as colunas referenciadas, daí
`UNIQUE (id, user_id)` em `categories` e `bank_accounts` (a ordem das colunas na FK pode diferir da ordem no `UNIQUE`).

### 5.2 Diagrama (UML / ER)

```mermaid
erDiagram
    USERS ||--o{ BANK_ACCOUNTS: possui
    USERS ||--o{ CATEGORIES: possui
    USERS ||--o{ TRANSACTIONS: possui
    BANK_ACCOUNTS ||--o{ TRANSACTIONS: registra
    CATEGORIES |o--o{ TRANSACTIONS: classifica

    USERS {
        bigint id PK
        varchar email UK
        varchar name
        varchar password_hash
        timestamptz created_at
    }
    BANK_ACCOUNTS {
        bigint id PK
        bigint user_id FK
        varchar bank_name
        varchar description
        timestamptz created_at
    }
    CATEGORIES {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar color
        timestamptz created_at
    }
    TRANSACTIONS {
        bigint id PK
        bigint user_id FK
        bigint bank_account_id FK
        bigint category_id FK "opcional"
        varchar type "EXPENSE|INCOME"
        numeric amount "11,2 e maior que 0"
        date transaction_date
        varchar description "opcional"
        timestamptz created_at
    }
```

### 5.3 Decisões de modelagem

| Item                           | Decidido                                                                                                                                                                                                                                                                                                              |
|--------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Idioma dos nomes               | Inglês em tabelas, colunas e enums (`users`, `bank_accounts`, `categories`, `transactions`, `amount`, `created_at`...); enums `EXPENSE`/`INCOME`                                                                                                                                                                      |
| Termos                         | Conta do usuário = `users` (`User`); conta bancária = `bank_accounts` (`BankAccount`, coluna `bank_account_id`)                                                                                                                                                                                                       |
| Mapeamento de colunas          | `users`: `email`, `name`, `password_hash`, `created_at`. `bank_accounts`: `user_id`, `bank_name`, `description`, `created_at`. `categories`: `user_id`, `name`, `color`, `created_at`. `transactions`: `user_id`, `bank_account_id`, `category_id`, `type`, `amount`, `transaction_date`, `description`, `created_at` |
| Normalização                   | A normalização que evita categorias duplicadas é regra de negócio da aplicação (nada normalizado é gravado): nenhuma coluna `normalized_*`; nome e descrição guardados como digitados                                                                                                                                 |
| Nome de categoria único        | Lógica da aplicação (normaliza o nome recebido e os nomes vindos do banco); o banco só barra nome exatamente igual (`UNIQUE (user_id, name)`)                                                                                                                                                                         |
| Duplicatas de transação        | Não identificadas no MVP                                                                                                                                                                                                                                                                                              |
| Tipo da transação              | Coluna `type` com `CHECK IN ('EXPENSE','INCOME')`; `amount` sempre positivo (`CHECK (amount > 0)`)                                                                                                                                                                                                                    |
| Descrição da transação         | Opcional (`NULL`); se enviada vazia ou só com espaços, a aplicação grava `NULL` (não é erro)                                                                                                                                                                                                                          |
| Tipos de texto                 | `VARCHAR`: e-mail e hash 255; nome do usuário, do banco e de categoria 60; cor 7; tipo 10; descrições 255                                                                                                                                                                                                             |
| Valor monetário                | `NUMERIC(11,2)`: máximo 999.999.999,99, suficiente para o caso de uso; o arredondamento para 2 casas é feito no back-end                                                                                                                                                                                              |
| Datas e fuso                   | `transaction_date` é `DATE`; `created_at` é `TIMESTAMPTZ`. Datas enviadas pelo cliente são `LocalDate`, sem fuso; só `created_at` usa fuso, convertido pelo front-end                                                                                                                                                 |
| Cor da categoria               | `VARCHAR(7)` com `CHECK` de regex no banco                                                                                                                                                                                                                                                                            |
| E-mail em minúsculas           | Garantido só pela aplicação (sem `CHECK` no banco)                                                                                                                                                                                                                                                                    |
| Nome vazio                     | Validado só pela aplicação (ex.: `@NotBlank`); **sem `CHECK` no banco**, então script ou outro cliente poderia gravar vazio                                                                                                                                                                                           |
| Exclusão de categoria          | `ON DELETE SET NULL (category_id)` na FK composta: o banco zera a coluna e nenhuma transação é apagada. Exige PostgreSQL 15+                                                                                                                                                                                          |
| Isolamento de contas bancárias | FK composta `(user_id, bank_account_id)` → `bank_accounts (user_id, id)` com `UNIQUE (id, user_id)` em `bank_accounts`                                                                                                                                                                                                |
| Exclusão de conta bancária     | `ON DELETE CASCADE` na FK composta apaga as transações da conta bancária; a confirmação é só do front-end                                                                                                                                                                                                             |
| Exclusão da conta do usuário   | A aplicação apaga o usuário e o banco apaga em cascata contas bancárias, categorias e transações, assegurado pelo `ON DELETE CASCADE` das FKs `user_id`, na mesma operação atômica. Ao apagar o usuário, a cascata pode zerar `category_id` e apagar a transação juntos, sem conflito                                 |
| Conta bancária padrão          | Não existe: o fluxo do MVP começa em "criar conta bancária". Categorias padrão sim                                                                                                                                                                                                                                    |
| Índices em `transactions`      | Data, categoria e conta bancária, todos com `user_id` na frente                                                                                                                                                                                                                                                       |
| Nomes de constraints e índices | Sufixos `_uk`, `_fk`, `_ck`, `_idx`; nomes no formato `<tabela>_<colunas ou regra>_<sufixo>`                                                                                                                                                                                                                          |
| Migrations                     | Flyway, na ordem: `V1__create_users_table`, `V2__create_categories_table`, `V3__create_bank_accounts_table`, `V4__create_transactions_table`                                                                                                                                                                          |

---

## 6. Decisões técnicas

### 6.1 Stack

| Camada                    | Escolha                                              | Motivo                                                                                                                                  |
|---------------------------|------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------|
| Arquitetura               | Front-end (a definir) + API REST Java + PostgreSQL   | Constraints, `NUMERIC` e transações do PostgreSQL atendem integridade e dinheiro exato; API demonstra back-end, acesso a banco e testes |
| Back-end                  | Java 21 + Spring Boot 3                              | Escolha do desenvolvedor                                                                                                                |
| Banco de dados            | PostgreSQL 15+                                       | Escolha do desenvolvedor; exigência do `ON DELETE SET NULL (category_id)`                                                               |
| Migrations                | Flyway                                               | Permite rastrear quais modificações foram feitas no banco e quando                                                                      |
| Testes back-end           | JUnit 5 + Mockito + Testcontainers (PostgreSQL real) | Permite testar com banco real                                                                                                           |
| **Front-end [IA]**        | a definir                                            |                                                                                                                                         |
| **Testes front-end [IA]** | a definir                                            |                                                                                                                                         |
| Hospedagem                | Front: a definir · API: OCI · Banco: a definir       | Custo zero. O banco pode ficar junto da aplicação ou separado, em outra plataforma ou VM                                                |

### 6.2 Arquitetura e fluxo da requisição

```mermaid
flowchart LR
    U[Navegador] -->|HTTPS + Bearer JWT| F[Filtro de CORS e validação JWT com chave pública]
    F -->|usuário autenticado| C[Controller REST<br/>valida entrada]
    C --> S[Services<br/>BankAccount / Transaction /<br/>Category / Summary]
    S --> R[Repositories<br/>Spring Data JPA]
    R --> D[(PostgreSQL)]
    D --> R --> S --> C -->|JSON| U
```

Fluxo: o navegador envia a requisição com o access token → assinatura é validada → o ID do usuário é extraído do token →
o controller recebe a entrada → o service aplica as regras de negócio → o repository acessa o PostgreSQL → a resposta
volta como JSON.

### 6.3 Autenticação e autorização (OAuth2 + duas chaves)

A API é **stateless** (RESTful): não há sessão no servidor, cada requisição carrega o token. Os detalhes desta seção
estão **a decidir** à medida que o sistema é desenvolvido.

- **Padrão (a decidir):** preferência por OAuth2 usando as dependências padrão do Spring Security (Resource Server para
  validar o JWT, com emissão do token pela própria aplicação). Nenhuma criptografia ou protocolo é escrito à mão.
- **Duas chaves (par RSA 2048, algoritmo RS256):** a **chave privada** assina os tokens e só existe no servidor de
  emissão; a **chave pública** valida a assinatura. O par é gerado fora do repositório e injetado por variável de
  ambiente; a rotação é feita trocando o par e publicando a nova chave pública.
- **Tokens:** apenas *access token* JWT com validade de **8 h**, contendo apenas `sub` (id do usuário), criação e
  expiração. Sem prorrogação de sessão: ao expirar, o usuário faz login novamente.
- **Cadastro:** devolve o token (login automático).
- **Validação do token:** o token não é guardado no servidor. Ele carrega o instante de criação e o de expiração, e a
  aplicação só confere a assinatura e se o token já venceu em relação ao horário atual.
- **Logout:** é um endpoint (`POST /auth/logout`, resposta 204) sem ação no servidor: o cliente descarta o token e deixa
  de usá-lo, mas ele continua válido até expirar (risco aceito no MVP).
- **Identificação do usuário:** o token já informa quem fez a requisição (`sub`); a aplicação não consulta o banco a
  cada requisição para confirmar se o usuário existe. (risco aceito no mvp)
- **Desenho final (a definir antes de implementar a autenticação):** como a aplicação emite o token (OAuth2 com Resource
  Server validando com a chave pública, emissão pela própria aplicação) e como as duas chaves são usadas.
- **Senha e login:** BCrypt; mensagem genérica em falha.
- **Autorização:** o `user_id` vem sempre do token; recurso de outro usuário retorna 404; as FKs compostas são a segunda
  barreira.
- **CORS:** liberado só para o domínio do front-end publicado e `localhost` em desenvolvimento.

### 6.4 Gerenciamento do projeto

- **Kanban** (GitHub Projects): Backlog · A fazer · Em andamento · Concluído. Uma tarefa por vez em "Em andamento".
- **Rotina por sessão:** escolher 1 tarefa → conferir dependências → definir o resultado esperado → implementar →
  verificar "pronto quando".
- **Git:** commits pequenos; uma branch por tarefa (`t08-register-transaction`); issues ligadas às tarefas; nenhum
  segredo ou dado real no repositório.
- **Testes:** feitos somente no final do desenvolvimento, concentrados em uma ou mais tarefa (s); durante o
  desenvolvimento o foco é só implementar.
- **Definição de pronto:** critérios da tarefa atendidos · sem segredo ou dado real no código · documentação atualizada
  (se cabível) · integrado à branch principal (develop ou main quando mvp concluído).

### 6.5 Estratégia de testes (a complementar posteriormente)

Testes serão implementados por último, somente no fim do desenvolvimento.

| Nível         | O que testar                                                                                                                                                                                    |
|---------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Unitário      | Regras de negócio e requisitos funcionais                                                                                                                                                       |
| Integração    | PostgreSQL real: migrations em banco vazio, FKs compostas (categoria e conta bancária), CHECKs, exclusão de categoria sem apagar transações, exclusão de conta bancária e de usuário em cascata |
| API           | Status, autorização (A não vê nem altera dados de B mesmo sabendo o ID), validações                                                                                                             |
| Segurança     | Token expirado/adulterado, CORS                                                                                                                                                                 |
| Ponta a ponta | Criar conta bancária → registrar transações → categorizar → painel (depende do front-end futuro)                                                                                                |

**Massa de teste:** conjunto fictício com despesas, receitas, transações sem categoria e com categoria, com totais
esperados calculados à mão.

### 6.6 Estrutura de pastas e dependências iniciais

**Estrutura primária do back-end** (organização por funcionalidade):

```
trackflow/
├── .github/
│   ├── ISSUE_TEMPLATE/task.md
│   └── PULL_REQUEST_TEMPLATE.md
├── docs/
│   ├── trackflow-plano.md
│   └── trackflow-tarefas.md
├── src/
│   ├── main/
│   │   ├── java/com/trackflow/
│   │   │   ├── TrackflowApplication.java
│   │   │   ├── config/            (segurança, CORS, JWT, Jackson)
│   │   │   ├── controller/        (controllers REST)
│   │   │   ├── service/           (regras de negócio, inclusive cálculo dos totais)
│   │   │   ├── domain/            (entidades, enums e repositories)
│   │   │   ├── dto/               (requests e responses)
│   │   │   └── exception/         (exceções do projeto e tratamento global de erros)
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── db/migration/      (V1 a V4)
│   └── test/java/com/trackflow/   (testes, escritos na fase final)
├── .env.example
├── .gitignore
├── docker-compose.yml             (PostgreSQL local)
├── pom.xml                        (Maven)
└── README.md
```

A organização é por camada: cada pacote reúne um tipo de classe. Em `domain`, os repositories são apenas as interfaces
do Spring Data JPA; não há implementação própria da camada de acesso.

**Dependências iniciais (Spring Boot 3, Java 21):**

| Dependência               | Para quê                |
|---------------------------|-------------------------|
| `spring-boot-starter-web` | Spring MVC, API REST    |
| `lombok`                  | Menos código repetitivo |

As demais dependências (persistência, segurança, migrations, validação, monitoramento e testes) são adicionadas ao longo
dos commits, conforme cada tarefa exigir.

---

## 7. UI/UX

## 8. Contrato da API (a revisar durante o desenvolvimento)

Base: `/api`. Todos os endpoints, exceto os de cadastro e login, exigem `Authorization: Bearer <access token>`
e só retornam dados do dono. Nomes de endpoints e campos JSON em inglês. Erros usam corpo JSON
`{ "code", "message", "fields?" }` (a `message` é em português).

**Códigos usados:** 200 sucesso · 201 criado · 204 sucesso sem corpo · 400 requisição malformada (JSON inválido, valor
de enum inválido, parâmetro ou ID em formato inválido) · 401 não autenticado/token inválido ou credenciais erradas · 404
não encontrado (inclui recurso de outro usuário) · 409 conflito (nome de categoria repetido) · 422 validação ou regra de
negócio falhou (ex.: valor menor ou igual a zero, senha fraca, e-mail em formato inválido). **Não há 403**: como não
existem perfis de administrador, o único acesso indevido possível seria a dados de outro usuário, e nesse caso a
resposta é 404 para não revelar que o dado existe.

| Método e caminho             | Finalidade                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               | Respostas                                                  |
|------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------|
| `POST /auth/register`        | Criar conta do usuário (`name`, `email`, `password`) com categorias padrão; devolve o token (login automático); e-mail já cadastrado retorna 400 com mensagem genérica, sem revelar que o e-mail existe                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | 201, 400, 422, 500                                         |
| `POST /auth/login`           | Autenticar e emitir access token                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         | 200, 400, 401, 500                                         |
| `POST /auth/logout`          | Encerrar a sessão: sem ação no servidor; o cliente descarta o token e a API responde 204                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                 | 204, 401, 500                                              |
| `GET /bank-accounts`         | Listar contas bancárias                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | 200, 401, 500                                              |
| `POST /bank-accounts`        | Criar conta bancária (`bankName`, `description?`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | 201, 400, 401, 422, 500                                    |
| `PATCH /bank-accounts/{id}`  | Editar nome e descrição                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | 200, 400, 401, 404, 422, 500                               |
| `DELETE /bank-accounts/{id}` | Excluir conta bancária e suas transações (sem exigir confirmação)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | 204, 400, 401, 404, 500                                    |
| `GET /transactions`          | Listar transações, paginado (`page` a partir de 0; `size` padrão e máximo 15). Query params: `month`, `categoryId`, `bankAccountId`, `uncategorized=true` (não combina com `categoryId`), `sort` (`date` padrão, `type`, `amount`), `direction` (`desc` padrão, `asc`)                                                                                                                                                                                                                                                                                                                                                                                                                                                   | 200, 400, 401, 404 (ID de filtro de outro usuário), 500    |
| `POST /transactions`         | Registrar transação em endpoint único: `bankAccountId`, `type` (`INCOME` ou `EXPENSE`), `amount` (positivo), `date`, `description?`, `categoryId?`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       | 201, 400, 401, 404 (categoria ou conta bancária), 422, 500 |
| `GET /transactions/{id}`     | Detalhar uma transação                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   | 200, 400, 401, 404, 500                                    |
| `PATCH /transactions/{id}`   | Editar `type`, categoria (`categoryId`, ou `null` para remover), `amount`, `date`, `description` e `bankAccountId`                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       | 200, 400, 401, 404, 422, 500                               |
| `DELETE /transactions/{id}`  | Excluir transação                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | 204, 400, 401, 404, 500                                    |
| `GET /summary`               | Totais do mês (`month`; padrão: mês atual no fuso de Brasília; `bankAccountId?`): `transactionCount`, `income`, `expenses`, `balance` da conta do usuário; `byBankAccount[]` e `byCategory[]`, cada item com `transactionCount`, `income`, `expenses` e `balance` (sem listar as transações); categorias sem transações no mês não aparecem, mas contas bancárias aparecem sempre, com totais zerados; `byCategory[]` ordenado pela data da transação mais recente de cada categoria; "sem categoria" é um item de `byCategory` como os demais, com nome "sem categoria" e `categoryId: null`, ordenado junto com as outras categorias. Mês sem transações: 200 com JSON informando que não houve transações encontradas | 200, 400, 401, 404 (conta bancária de outro usuário), 500  |
| `GET /categories`            | Listar categorias                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | 200, 401, 500                                              |
| `POST /categories`           | Criar categoria (`name`, `color?`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       | 201, 400, 401, 409, 422, 500                               |
| `PATCH /categories/{id}`     | Renomear ou alterar cor                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  | 200, 400, 401, 404, 409, 422, 500                          |
| `DELETE /categories/{id}`    | Excluir categoria (as transações ficam sem categoria)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    | 204, 400, 401, 404, 500                                    |
| `GET /me/export`             | Exportar todos os dados da conta do usuário (JSON)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       | 200, 401, 500                                              |
| `DELETE /me`                 | Excluir a conta do usuário; o banco apaga em cascata os dados dele, de forma atômica                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     | 204, 401, 500                                              |

**Pendências do contrato (a definir durante a implementação):**

- Formato das respostas: campos de cada recurso (transação, conta bancária, categoria), formato de data (`yyyy-MM-dd`) e
  de `created_at`, formato de valores monetários e estrutura da paginação.
- Resumo: campos que identificam cada item de `byBankAccount[]` e `byCategory[]` (id e nome) e como os totais gerais se
  comportam quando `bankAccountId` é enviado.
- Corpo do 200 de "mês sem transações".
- Catálogo de códigos de erro (valores de `code`).
- `PATCH` com `categoryId: null` (remover categoria) precisa ser distinguido de campo ausente.

---

## 9. Riscos

Riscos conhecidos do MVP e a decisão tomada sobre cada um.

| Risco                                          | Por que importa                                                                                                                                | Decisão                                  |
|------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------|
| Concorrência na unicidade do nome de categoria | A comparação normalizada é só na aplicação e o banco barra apenas o nome idêntico; duas requisições simultâneas podem criar nomes equivalentes | Risco aceito                             |
| Token continua válido após o logout            | O logout não age no servidor: o cliente descarta o token, mas ele continua válido até expirar (8 h), inclusive o de um usuário excluído        | Risco aceito no MVP; melhoria após o MVP |
| Login sem limite de tentativas                 | Não há bloqueio nem aviso no MVP, então não há proteção contra tentativas repetidas de senha                                                   | Risco aceito no MVP                      |
| Transações duplicadas                          | O MVP não identifica duplicatas; o usuário pode registrar a mesma transação duas vezes                                                         | Risco aceito                             |

---

## 10. Funções futuras

Nada desta seção será implementado no MVP. Os itens apenas listam ideias, sem definir como serão implementados.

- **Aplicar categoria a várias transações:** o usuário seleciona várias transações e aplica a mesma categoria a todas,
  estejam ou não categorizadas.
- **Exportação em planilha**
- **Detecção de duplicatas de transação**
- **Comparação com o mês anterior**
- **Invalidação de tokens após o logout**
- **Redução do tempo padrão dos tokens (hoje 8 h) e refresh token com duração maior, com rotação e detecção de reuso**
- **Bloqueio ou aviso após X tentativas de login**
- **Importação OFX (prioridade 1)**
- **Categorização automática (junto com a importação)**
- **Outros:** importação de CSV do Nubank, visão por loja, enriquecimento por CNPJ, IA/LLM para categorização, detecção
  automática de transferências, metas e alertas, Open Finance, investimentos, multi-moeda, tema escuro, app nativo,
  gasto líquido por categoria com associação de estornos.