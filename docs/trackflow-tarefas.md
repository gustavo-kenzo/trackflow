# TrackFlow — Tarefas

> Base para criar as issues no GitHub (uma issue por tarefa, uma branch por tarefa no formato `tNN-descricao-curta`).
> Implementado com IA e modificado à medida que o projeto prossegue. Os testes são feitos somente na tarefa T14.
> Contexto, regras e contrato da API estão em `trackflow-plano.md`.

## Tarefas

| Etapa | ID  | Tarefa                                                                                                                                                            | Depende de    | Pronto quando                                                                |
|-------|-----|-------------------------------------------------------------------------------------------------------------------------------------------------------------------|---------------|------------------------------------------------------------------------------|
| A     | T01 | Repositório no GitHub: `.gitignore`, `.env.example`, README inicial, modelos de issue e pull request, quadro Kanban, branches                                     | —             | Repositório e quadro criados, com as primeiras issues                        |
| A     | T02 | Projeto Spring Boot: estrutura de pastas, dependências iniciais, `docker-compose` com PostgreSQL local, perfis de configuração e tratamento global de erros       | T01           | A aplicação sobe localmente e conecta ao PostgreSQL                          |
| A     | T03 | Modelo e migrations (`users`, `categories`, `bank_accounts`, `transactions`)                                                                                      | T02           | Banco vazio recebe as migrations                                             |
| A     | T04 | Planejar o contrato da API faltante: formatos de resposta, itens do resumo, corpo de "mês sem transações" e catálogo de códigos de erro                           | T02           | Contrato completo escrito no plano                                           |
| B     | T05 | Autenticação com OAuth2 (preferência: dependências padrão do Spring Security; detalhes a decidir): cadastro com token, login e logout (204, sem ação no servidor) | T03           | Cadastro, login e logout funcionando; token expirado ou inválido retorna 401 |
| B     | T06 | Categorias: padrão ao criar usuário (cadastro atômico) e CRUD com unicidade por normalização na aplicação                                                         | T03, T05      | Categorias padrão criadas no cadastro; nome repetido recusado                |
| B     | T07 | CRUD de contas bancárias                                                                                                                                          | T03, T05      | Criar, listar, editar e excluir (com cascata das transações) funcionando     |
| C     | T08 | Registrar transação manual em endpoint único (`INCOME` ou `EXPENSE`, valor positivo, arredondamento para 2 casas, descrição opcional)                             | T05, T06, T07 | Campos validados; `type` e `amount` gravados corretamente                    |
| C     | T09 | Listar e filtrar por mês, conta bancária, categoria e sem categoria, com paginação (página a partir de 0, 15 itens) e ordenação (`sort`, `direction`)             | T08           | Filtros, paginação e ordenação funcionando; só dados do dono                 |
| C     | T10 | Editar (tipo, valor, data, descrição, categoria e conta bancária) e excluir transação                                                                             | T09           | Só o dono altera e exclui; categoria pode ser atribuída, alterada e removida |
| D     | T11 | Cálculo dos totais (fórmula única, em serviço próprio)                                                                                                            | T08, T09      | Receitas, despesas, saldo e quantidade nas três visões                       |
| D     | T12 | Resumo mensal: conta do usuário, por conta bancária e por categoria (incluindo "sem categoria") e resposta de mês sem transações                                  | T11           | Endpoint devolve os totais do mês escolhido (ou do mês atual)                |
| E     | T13 | Exportação dos dados e exclusão da conta do usuário (JSON; cascata pelo banco)                                                                                    | T05, T10      | Exportação completa e exclusão em cascata atômica funcionando                |
| F     | T14 | **Testes** (unitários, integração com PostgreSQL real, API, segurança e isolamento entre usuários)                                                                | T05–T13       | Caminhos críticos e isolamento cobertos e passando                           |
| F     | T15 | Revisão de logs e backups                                                                                                                                         | T14           | Logs sem dados financeiros nem senhas; backups revisados                     |
| F     | T16 | Deploy: configuração, CORS, chaves, logs, verificação de saúde                                                                                                    | T14           | HTTPS; segredos fora do repositório; logs revisados                          |
| G     | T17 | Teste exploratório com dados fictícios e atualização da documentação (depende do front-end futuro)                                                                | T16           | Resultados registrados (inclusive negativos); limitações atualizadas         |

## Marcos

| Marco                       | Tarefas | Entrega                                                              |
|-----------------------------|---------|----------------------------------------------------------------------|
| M0 Fundação                 | T01–T04 | Repositório, projeto base, banco e contrato da API completo          |
| M1 Autenticação e cadastros | T05–T07 | Autenticação, categorias e contas bancárias                          |
| M2 Transações               | T08–T10 | Criar, listar, editar e excluir transações, com categorização manual |
| M3 Analisar                 | T11–T12 | Totais corretos e resumo mensal                                      |
| M4 Dados do usuário         | T13     | Exportação e exclusão da conta do usuário                            |
| M5 Testes e release         | T14–T16 | Testes, revisão de logs e backups e deploy seguro                    |
| M6 Validar                  | T17     | Teste de uso, métricas e documentação final do MVP                   |