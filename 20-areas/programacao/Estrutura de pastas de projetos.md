---
tipo: nota
area: programacao
status: rascunho
criado: 2026-09-23
revisar_em:
tags:
  - organizacao
  - convencoes
---
# Estrutura de pastas de projetos

## Estrutura genérica (a maioria das linguagens)

```text
meu-projeto/
├── src/                  # código-fonte principal
├── tests/                # testes automatizados
├── docs/                 # documentação
├── scripts/              # scripts auxiliares (build, deploy, migração)
├── .github/
│   └── workflows/        # pipelines de CI/CD (GitHub Actions)
├── .gitignore
├── README.md
├── LICENSE
└── (arquivo de dependências: package.json, requirements.txt, go.mod, etc.)
```

## Projeto Python

```text
meu-projeto/
├── src/
│   └── meu_pacote/
│       ├── __init__.py
│       ├── main.py
│       └── modulo.py
├── tests/
│   └── test_modulo.py
├── requirements.txt      # ou pyproject.toml (padrão mais moderno)
├── .venv/                # ambiente virtual (vai no .gitignore)
├── README.md
└── .gitignore
```

## Projeto Node.js / JavaScript

```text
meu-projeto/
├── src/
│   ├── index.js
│   ├── components/
│   ├── services/
│   └── utils/
├── tests/
├── node_modules/         # (no .gitignore, nunca commitado)
├── public/               # arquivos estáticos (se for frontend)
├── package.json
├── package-lock.json
├── .env.example          # modelo de variáveis de ambiente (sem valores reais)
└── .gitignore
```

## Aplicação Web (front + back separados)

```text
meu-projeto/
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
├── backend/
│   ├── src/
│   ├── tests/
│   └── requirements.txt (ou package.json)
├── docker-compose.yml
└── README.md
```

## Estrutura em camadas (backend, arquitetura em N-camadas)

```text
src/
├── controllers/    # recebe requisições, chama a lógica
├── services/       # regra de negócio
├── repositories/   # acesso a dados/banco
├── models/         # entidades/estrutura de dados
├── routes/         # definição de endpoints
├── middlewares/     # interceptadores (auth, log, etc.)
└── config/          # configurações (banco, variáveis de ambiente)
```

## Monorepo (múltiplos projetos relacionados em um repositório)

```text
monorepo/
├── packages/
│   ├── app-web/
│   ├── app-mobile/
│   └── shared-lib/
├── package.json           # configuração raiz (ex: workspaces do npm/yarn)
└── turbo.json / lerna.json (ferramentas de orquestração de monorepo)
```

### Convenções úteis de nomeação de pastas/arquivos

- `snake_case` (nomes_assim) → comum em Python
- `kebab-case` (nomes-assim) → comum em pastas, URLs, projetos JS/config
- `camelCase` (nomesAssim) → comum em variáveis/arquivos JS
- `PascalCase` (NomesAssim) → comum em componentes React/classes

---

## Ligações

- Área: [[Programação]]
- [[Git]]
- [[Padrões de nomes de branch]]
- [[uv]]
