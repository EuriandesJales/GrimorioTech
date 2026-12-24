---
tipo: nota
area: ferramentas
status: rascunho
criado: 2026-09-23
revisar_em:
tags:
  - git
  - convencoes
---
# Padrões de nomes de branch

## Convenção mais usada: `tipo/descricao-curta`

|Prefixo|Uso|Exemplo|
|---|---|---|
|`feature/`|nova funcionalidade|`feature/login-com-google`|
|`fix/`|correção de bug|`fix/erro-calculo-frete`|
|`hotfix/`|correção urgente direto em produção|`hotfix/falha-pagamento`|
|`bugfix/`|alternativa a `fix/`, mesmo sentido|`bugfix/token-expirado`|
|`chore/`|tarefas de manutenção (configs, dependências, etc.)|`chore/atualizar-dependencias`|
|`refactor/`|refatoração sem mudar comportamento|`refactor/servico-usuario`|
|`docs/`|mudanças só de documentação|`docs/atualizar-readme`|
|`test/`|adicionar ou ajustar testes|`test/cobertura-checkout`|
|`release/`|preparação de uma versão/release|`release/v2.1.0`|
|`experiment/`|testes exploratórios, protótipos|`experiment/nova-arquitetura`|

**Regras gerais de nome:**

- Sempre em minúsculas.
- Palavras separadas por hífen (`-`), nunca espaço.
- Descrição curta e objetiva (3-5 palavras no máximo).
- Se usar ticket/issue de sistema de gestão (Jira, Linear, GitHub Issues), incluir o número: `feature/PROJ-123-login-google`

## Branches principais (permanentes) — modelos comuns

### Git Flow (mais formal, usado em projetos com ciclo de release definido)

```text
main / master     → código em produção, sempre estável
develop           → integração das próximas features
feature/*         → branches de features individuais, saem de develop e voltam pra develop
release/*         → preparação de uma versão antes de ir pra main
hotfix/*          → correção urgente, sai de main e volta pra main E develop
```

### Trunk-Based Development / GitHub Flow (mais simples, usado com CI/CD forte)

```text
main              → única branch de longa duração, sempre "deployável"
feature/*         → branches curtas, viram Pull Request e voltam pra main rapidamente
```

**Qual escolher?**

- Times pequenos, deploy contínuo → **Trunk-Based / GitHub Flow** (mais simples, menos branches vivas).
- Produtos com versões formais, releases espaçadas, múltiplos ambientes → **Git Flow**.

## Ligações

- Área: [[Ferramentas]]
- [[Git]]
- [[Estrutura de pastas de projetos]]
