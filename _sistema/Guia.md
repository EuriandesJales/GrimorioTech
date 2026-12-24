---
tipo: mapa
---
# 📖 Guia do vault

## Onde coloco isso?

| É... | Vai para | Modelo |
|---|---|---|
| Ideia solta | `inbox` | nenhum |
| Explicação de um conceito | `areas/<assunto>` | Nota |
| Exercício | `areas/<assunto>/exercicios/001-nome` | Exercício |
| Experimento para responder uma pergunta | `pocs/AAAA-MM-nome` | PoC |
| Vídeo, link, curso, questões | `referencias` | Referência |
| Ordem de estudo | `trilhas` | Trilha |
| PDF de livro ou apostila | `Estudos-privados/livros`, com ficha em `referencias` | Referência |
| Rotina, nota diária, ideia pessoal | `Estudos-privados` | Daily |

**Assunto novo:** pasta em `areas` e uma nota com o nome dele, pelo modelo **Área**.

> [!warning] Público e privado
> `Estudos-privados` é um repositório à parte, que não aparece no GitHub público. Nota pública nunca aponta para ele.

## Fluxo
1. Capturo no [[Inbox]].
2. Transformo em nota, com minhas palavras.
3. Ligo a outras notas com `[[ ]]`.
4. Reviso pelo painel da nota [[Início]] e atualizo `revisar_em`.

## Usar um modelo
Paleta de comandos (`Ctrl+P`) → **Templates: Insert template**.

## Recursos do Obsidian
- **Backlinks e grafo:** mostram o que se conecta.
- **Canvas:** quadros visuais, como o [[Mapa.canvas\|Mapa]].
- **Bases:** as tabelas automáticas das áreas e do painel.
- **Propriedades:** `tipo`, `area`, `status`, `revisar_em`.

Destaques próprios deste vault: `[!analogia]` e `[!armadilha]`.

## VS Code e Claude
Abra a mesma pasta no VS Code e aceite as extensões recomendadas. Com o Claude Code no terminal, na raiz, o arquivo `CLAUDE.md` passa as minhas regras.

## Antes de publicar
- [ ] Sem senhas, chaves ou dados pessoais
- [ ] Sem livros ou apostilas de terceiros (guardo o link)
- [ ] Imagens são minhas ou têm licença que permite

## Plugins

O caderno funciona sem eles. O código fica fora do repositório público; só a lista dos ativos é salva.

| Plugin | Para quê | Como usar |
|---|---|---|
| PDF++ | marcar trechos e criar links para a página do PDF | links de PDF só em notas privadas |
| Spaced Repetition | cartões de memorização | `#flashcards/assunto` na nota e `pergunta::resposta` |
| Omnisearch | busca que tolera erros | `Ctrl+P` → Omnisearch |
| Linter | arrumar a formatação | `Ctrl+P` → Linter: Lint the current file |
| Calendar | abrir ou criar a nota do dia | painel da direita |
| Various Complements | sugerir links e palavras | aparece ao digitar |
| Excalidraw | desenhos à mão | nascem em `inbox`, que é público |
| Execute Code | rodar Python e Bash na nota | botão **Run**, na visualização de leitura |
| Highlightr | marca-texto colorido | selecionar o texto e usar `Ctrl+P` |
| Code Styler | visual dos blocos de código | automático |

> [!warning]
> O Execute Code roda de verdade na máquina. Leia o bloco antes de clicar.
