---
tipo: nota
area: ferramentas
status: rascunho
criado: 2026-04-30
revisar_em:
tags:
  - git
  - versionamento
---
# Git

## Configuração inicial

Antes de qualquer operação, defina quem é você no histórico do projeto.

```bash
git config --global user.name "Seu Nome" #config user name
git config --global user.email "seu@email.com" #config email user
git config --global init.defaultBranch main # branch padrão
```

---

## Criar / clonar repositório

```bash
git init                          # cria repositório novo na pasta atual
git clone <url>                   # copia um repositório remoto para sua máquina
git clone <url> pasta-destino     # clona em uma pasta com nome específico
```

---

## Ciclo básico do dia a dia

O fluxo básico de trabalho para o dia a dia:

|**Comando**|**Descrição**|
|---|---|
|`git status`|Verifica o estado atual (UnTracked, Modified, Staged).|
|`git add .`|Move todas as alterações para a **Staging Area**.|
|`git commit -m "msg"`|Cria um snapshot das alterações na **Local Database**.|
|`git push`|Sincroniza o repositório local com o **Remote**.|
|`git log --oneline`|Exibe o histórico de forma simplificada.|

```bash
git status                # mostra o que mudou, o que está staged, branch atual
git add arquivo.txt        # adiciona um arquivo específico ao staging
git add .                  # adiciona tudo que mudou na pasta atual
git add -p                 # adiciona interativamente, pedaço por pedaço (útil pra commits limpos)
git commit -m "mensagem"   # cria um commit com a mensagem
git commit -am "mensagem"  # add + commit em um passo (só para arquivos já rastreados)
```

---

## Histórico e inspeção

```bash
git log                        # histórico de commits
git log --oneline              # histórico compacto (uma linha por commit)
git log --oneline --graph --all  # histórico visual com branches
git show <hash>                 # detalhes de um commit específico
git diff                        # diferenças não staged
git diff --staged               # diferenças já no staging
git blame arquivo.txt            # quem alterou cada linha e quando
```

---

## Branches

Essencial para manter o código de produção seguro enquanto você testa novos scripts.

```bash
git branch                       # lista branches locais
git branch -a                    # lista todas (locais + remotas)
git branch nome-da-branch        # cria uma branch nova (sem mudar para ela)
git checkout nome-da-branch      # muda para uma branch
git checkout -b nome-da-branch   # cria E muda para a branch (atalho mais usado)
git switch nome-da-branch        # forma moderna de trocar de branch (substitui checkout)
git switch -c nome-da-branch     # forma moderna de criar + trocar

git branch -d nome-da-branch     # deleta branch local (só se já foi mesclada)
git branch -D nome-da-branch     # força deleção (mesmo sem merge)
git push origin --delete nome    # deleta branch remota
```

---

## Merge e Rebase (juntar branches)

```bash
git checkout main
git merge feature/login          # traz as mudanças de feature/login para main
```

- **Merge:** preserva o histórico como aconteceu, cria um "commit de merge" quando há divergência. Mais seguro, mas o histórico fica com mais ramificações visuais.
- **Rebase:** reescreve o histórico, aplicando seus commits "por cima" da branch de destino, como se você tivesse começado a trabalhar dali. Histórico mais limpo, mas reescreve commits (cuidado se já foi compartilhado com outras pessoas).

```bash
git checkout feature/login
git rebase main                  # reaplica commits de feature/login em cima de main
```

**Regra prática:** nunca dar rebase em branch compartilhada que outras pessoas já usam — só em branches locais/próprias antes de compartilhar.

---

## Trabalhando com o remoto

```bash
git remote -v                   # lista remotos configurados
git remote add origin <url>      # associa um remoto chamado "origin"

git fetch                        # baixa mudanças do remoto SEM aplicar no seu código
git pull                         # fetch + merge (baixa e já aplica)
git pull --rebase                # fetch + rebase (baixa e reaplica seus commits por cima)

git push                         # envia commits locais para o remoto
git push -u origin nome-branch   # primeiro push de uma branch nova (define upstream)
git push --force                 # força sobrescrever o remoto (perigoso — evite em branch compartilhada)
git push --force-with-lease      # versão mais segura do force (verifica se ninguém mais alterou antes)
```

---

## Desfazendo coisas

Indispensável quando um script de automação não sai como o esperado.

> [!warning]
> Cuidado com comandos de `reset`, eles podem apagar trabalho não comitado.

|Situação|Comando|
|---|---|
|Descartar mudanças não commitadas em um arquivo|`git checkout -- arquivo.txt` ou `git restore arquivo.txt`|
|Tirar arquivo do staging (sem perder a mudança)|`git reset arquivo.txt` ou `git restore --staged arquivo.txt`|
|Desfazer o último commit, mantendo as mudanças|`git reset --soft HEAD~1`|
|Desfazer o último commit e as mudanças também|`git reset --hard HEAD~1`|
|Criar um commit que desfaz outro (sem apagar histórico)|`git revert <hash>`|
|Editar mensagem do último commit|`git commit --amend`|

**Regra prática:** `revert` é seguro para histórico já compartilhado/pushed. `reset --hard` é destrutivo — use só em commits locais que ninguém mais viu.

---

## Guardando trabalho temporariamente (stash)

```bash
git stash                    # guarda mudanças não commitadas de lado
git stash list                # lista os stashes guardados
git stash pop                 # traz de volta o último stash e remove da lista
git stash apply               # traz de volta mas mantém na lista
git stash drop                # descarta um stash
```

Útil quando você precisa trocar de branch rapidamente sem commitar algo pela metade.

---

## Resolvendo conflitos

Quando um merge/rebase não consegue combinar automaticamente, o Git marca o conflito no arquivo:

```text
<<<<<<< HEAD
sua versão
=======
versão da outra branch
>>>>>>> feature/login
```

Passos:

1. Editar o arquivo, decidir o que fica, remover os marcadores (`<<<<<<<`, `=======`, `>>>>>>>`).
2. `git add arquivo.txt` (marca como resolvido).
3. `git commit` (se for merge) ou `git rebase --continue` (se for rebase).

---

## Tags (marcar versões)

```bash
git tag v1.0.0                        # cria tag simples
git tag -a v1.0.0 -m "Versão 1.0.0"    # tag anotada (com mensagem, recomendado)
git push origin v1.0.0                 # envia tag específica
git push origin --tags                 # envia todas as tags
```

---

## .gitignore

Arquivo que lista o que o Git deve ignorar (não versionar nem subir para nuvem):

```gitignore
# dependências

node_modules/
venv/
__pycache__/

# builds

dist/
build/

# segredos e configs locais

.env
*.log

# arquivos de IDE/SO

.vscode/
.idea/
.DS_Store
```

## Padronização de Mercado (Conventional Commits)

Siga este padrão para que seus repositórios de estudo pareçam profissionais.

**Estrutura:** `tipo(escopo): descrição curta`

- `feat`: Nova funcionalidade (ex: um novo script de segurança).
- `fix`: Correção de bug.
- `docs`: Alteração apenas em documentação (como este arquivo).
- `refactor`: Mudança no código que não altera comportamento (melhorar legibilidade).

## 💡 Dicas de fluxo

- **Git Diff:** Sempre use `git diff` antes de dar um `git add .` para ter certeza do que está enviando.
- **Dica final:** o fluxo mais comum no dia a dia de times pequenos/médios é: `git switch -c feature/algo` → trabalhar e commitar → `git push -u origin feature/algo` → abrir Pull Request → merge para `main` → deletar a branch. Fixando esse ciclo, 90% do uso prático de Git no trabalho já está coberto.

## Tabela-resumo rápida (cola de referência)

|Preciso de...|Comando/Padrão|
|---|---|
|Começar a versionar uma pasta|`git init`|
|Copiar um repositório existente|`git clone <url>`|
|Ver o que mudou|`git status` / `git diff`|
|Preparar mudanças|`git add .`|
|Salvar um snapshot|`git commit -m "mensagem"`|
|Criar e mudar de branch|`git switch -c feature/nome`|
|Enviar pro remoto|`git push -u origin feature/nome`|
|Trazer mudanças do remoto|`git pull`|
|Juntar branches|`git merge` (preserva histórico) ou `git rebase` (reescreve)|
|Desfazer commit local (mantendo mudanças)|`git reset --soft HEAD~1`|
|Desfazer commit já compartilhado|`git revert <hash>`|
|Guardar trabalho temporário|`git stash`|
|Nome de branch de feature|`feature/nome-curto-da-tarefa`|
|Nome de branch de correção urgente|`hotfix/nome-do-problema`|

## Ligações

- Área: [[Ferramentas]]
- [[Padrões de nomes de branch]]
- [[Estrutura de pastas de projetos]]
- [[Automação de redes (NetDevOps)]]
