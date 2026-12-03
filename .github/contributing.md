# Convenções do projeto TrackFlow

Este documento define o fluxo de trabalho com Git e GitHub. Vale para todo o desenvolvimento do projeto. O plano está em
`../docs/trackflow-plano.md`.

> Regras de ouro: **uma issue = uma branch = um PR**; tudo nasce da `develop`; **nada é commitado direto** em `main`
> ou `develop`; nenhum segredo ou dado real entra no repositório.

---

## 1. Fluxo Git

### Branches permanentes

| Branch    | Função                                                    | Quem recebe merge                    |
|-----------|-----------------------------------------------------------|--------------------------------------|
| `main`    | Código estável, pronto para entrega                       | Somente `develop`, via PR            |
| `develop` | Integração: junta o trabalho concluído de todas as issues | Branches de issue, via PR com squash |

### Ciclo de uma issue

```
main ──────────────────────────────────────────────●──── (release / MVP)
                                                    ↑ PR (merge commit)
develop ──●───────────────●───────────────●────────┘
           \              ↑ squash        ↑ squash
            └─ t08-register-transaction   └─ t09-list-transactions
```

1. Escolher **uma** issue (coluna "A fazer"), detalhar se necessário e mover para "Em andamento".
2. Atualizar a `develop` e criar a branch a partir dela.
3. Desenvolver com commits pequenos.
4. Verificar manualmente o "pronto quando" da issue.
5. Abrir PR para `develop`, fazer a autorrevisão e o **squash merge**.
6. Apagar a branch (local e remota) e mover a issue para "Concluído".

```bash
git checkout develop
git pull origin develop
git checkout -b t08-register-transaction
# ... trabalho e commits ...
git push -u origin t08-register-transaction
```

Para manter a branch atualizada durante o trabalho, trazer a `develop` para ela:

### Release: `develop` → `main`

Quando a `develop` estiver pronta para o MVP (marco concluído e critérios de conclusão do plano atendidos):

1. Abrir PR `develop` → `main` com título `release: MVP vX.Y.Z`. (primeiro MVP deve ser 1.0.0)
2. **Merge commit** (não squash), para preservar o histórico dos squashes de cada issue.
3. Criar tag na `main`

Versionamento: `v0.x.y` até o MVP estar publicado; depois, [SemVer](https://semver.org/lang/pt-BR/).

## 2. Nome de branches

Formato: **`t<ID>-<short-description>`** para tarefas do projeto (T01 a T16), em minúsculas, palavras separadas por
hífen, sem acento. A branch sugerida de cada tarefa vem nas notas da issue.

| Situação                             | Formato                        | Exemplo                    |
|--------------------------------------|--------------------------------|----------------------------|
| Tarefa do projeto                    | `t<ID>-<short-description>`    | `t06-categories`           |
| Issue fora das tarefas (bug, ajuste) | `issue-<number>-<description>` | `issue-42-fix-month-total` |
| Correção urgente na `main`           | `hotfix/<description>`         | `hotfix/expired-jwt-key`   |

Regras: máximo de ~40 caracteres; a branch trata **uma** issue; nunca reutilizar a branch de uma issue já concluída.

---

## 3. Commits

Padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/):

```
<tipo>(<escopo opcional>): <descrição no imperativo, minúscula, sem ponto final>

[corpo opcional: o quê e por quê]

```

### Tipos

| Tipo       | Uso                                                         |
|------------|-------------------------------------------------------------|
| `feat`     | Nova funcionalidade                                         |
| `fix`      | Correção de bug                                             |
| `refactor` | Mudança de código sem alterar comportamento                 |
| `test`     | Criação ou ajuste de testes                                 |
| `docs`     | Documentação (README, plano)                                |
| `chore`    | Tarefas de manutenção (dependências, configuração, scripts) |
| `build`    | Build, Maven, Docker, Flyway (estrutura de migrations)      |
| `perf`     | Melhoria de desempenho                                      |
| `style`    | Formatação sem mudar lógica                                 |

### Escopos sugeridos

`auth`, `bank-account`, `category`, `transaction`, `summary`, `user`, `db`, `api`, `config`, `docs`.

### Exemplos

```
feat(transaction): registra transação manual com tipo INCOME ou EXPENSE
fix(summary): corrige total de despesas na visão por categoria
feat(category): impede nome repetido após normalização
build(db): cria migration da tabela transactions
docs: atualiza contrato da API no plano
```

### Regras

- Commits **pequenos e atômicos**: uma ideia por commit.
- Idioma: português, de forma consistente (código, branches e nomes técnicos em inglês).
- Primeira linha com no máximo ~72 caracteres.
- Mudança que quebra compatibilidade: `feat(api)!: ...` e explicar no corpo com `BREAKING CHANGE:`.
- Nunca commitar: segredos, chaves JWT, `.env` ou dados financeiros reais.

> Como o merge é **squash**, o histórico da `develop` terá **um commit por issue**. Os commits da branch podem ser
> simples, mas o **título do PR** vira a mensagem final.

---

## 4. Issues (as tarefas do GitHub Projects)

Cada tarefa do projeto (T01 a T16) vira **uma issue**. Trabalho fora das tarefas também vira issue antes de ser feito.
Quem desenvolve pode ajustar o conteúdo da issue livremente.

O corpo da issue segue o modelo abaixo (o mesmo de `.github/ISSUE_TEMPLATE/task.md`). Labels, issue type e milestone são
preenchidos nos campos da issue, não no corpo.

### Título

`T06 — Categorias` (tarefas do projeto) ou `Bug: total do mês ignora estorno` (demais casos).

### Corpo (modelo)

```markdown
## Objetivo

O que será entregue e por quê (1 a 3 linhas).

## Requisitos e regras relacionados

RF-00, RN-00 (IDs do plano) e seções do plano que se aplicam.

## Pronto quando

- [ ] critério 1
- [ ] critério 2

## Notas

Branch sugerida, dependências, detalhes de implementação, avisos e outras informações relevantes para quem for detalhar
e fazer a issue.
```

### Labels

| Grupo  | Labels                                      |
|--------|---------------------------------------------|
| Tipo   | `feature`, `bug`, `docs`, `chore`, `test`   |
| Área   | `back-end`, `banco`, `infra`, `segurança`   |
| Etapa  | `etapa-A` a `etapa-G` (conforme as tarefas) |
| Estado | `bloqueada`, `precisa-decisão`              |

### Milestones

Um por marco do roadmap do README: `M0 Fundação`, `M1 Autenticação e cadastros`, `M2 Transações`, `M3 Analisar`,
`M4 Dados do usuário`, `M5 Testes e release`, `M6 Validar`.

---

## 5. GitHub Projects (Kanban)

Colunas: **Backlog · A fazer · Em andamento · Concluído**.

| Regra                    | Descrição                                                                                     |
|--------------------------|-----------------------------------------------------------------------------------------------|
| Limite                   | **Uma** issue em "Em andamento" por vez                                                       |
| Backlog → A fazer        | Issue com dependências já concluídas e "Pronto quando" definido                               |
| A fazer → Em andamento   | Ao criar a branch                                                                             |
| Em andamento → Concluído | Ao concluir o squash merge na `develop` (a issue fecha automaticamente via `Closes #N` no PR) |
| Issue bloqueada          | Fica na coluna atual com label `bloqueada` e comentário explicando o bloqueio                 |

**Rotina por sessão:** escolher 1 tarefa → conferir dependências → definir o resultado esperado → implementar →
verificar "pronto quando".

---

## 6. Pull requests

### Regras

- Todo PR vai de `tNN-...` (ou similar) para **`develop`**, exceto o de release (`develop` → `main`).
- **Um PR por issue**, pequeno e focado. Se ficar grande, dividir a issue.
- **Título** no padrão de commit: `feat(transaction): registra transação manual`.
- Vincular a issue no corpo: `Closes #8`.
- Merge somente com o checklist completo (não há CI).
- Tipo de merge: **squash** para `develop`; **merge commit** para `main`.

### Modelo de PR (`.github/PULL_REQUEST_TEMPLATE.md`)

```markdown
## O que foi feito

Resumo objetivo.

Closes #

## Como verificar

Passos para conferir o "pronto quando" (ex.: subir a aplicação e chamar o endpoint).

## Checklist (definição de pronto)

- [ ] Critérios "Pronto quando" da issue atendidos
- [ ] Sem segredo, chave ou dado real no código
- [ ] Documentação atualizada (README ou plano, se aplicável)
- [ ] Migrations Flyway novas **não editam** migrations já aplicadas
- [ ] Branch atualizada com a `develop`

## Observações

Riscos, decisões, pontos para atenção.
```

### Checklist específico do PR de release (`develop` → `main`)

- [ ] Todas as issues do marco concluídas
- [ ] Critérios de conclusão do MVP do plano conferidos
- [ ] Testes de integração e de isolamento entre usuários passando (T14)
- [ ] Segredos fora do repositório; logs revisados (T15)
- [ ] README e documentação atualizados
- [ ] Tag criada após o merge

Como o projeto é individual, a revisão é uma **autorrevisão**

---

## 7. Arquivos de apoio

```
.github/
├── CONTRIBUTING.md                # este arquivo
├── PULL_REQUEST_TEMPLATE.md       # modelo da seção 6
└── ISSUE_TEMPLATE/
    └── task.md                    # modelo da seção 4
docs/
└── trackflow-plano.md
.gitignore                         # inclui .env, *.pem, *.key, target/ e arquivos de IDE
```