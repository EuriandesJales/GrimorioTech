---
tipo: mapa
---
# 📖 Guia do vault

## Onde coloco isso?

| É... | Vai para | Modelo |
|---|---|---|
| Ideia solta | `00-inbox` | nenhum |
| Explicação de um conceito | `20-areas/<assunto>` | Nota |
| Exercício | `20-areas/<assunto>/exercicios/001-nome` | Exercício |
| Experimento para responder uma pergunta | `30-pocs/AAAA-MM-nome` | PoC |
| Vídeo, link, curso, questões | `40-referencias` | Referência |
| Ordem de estudo | `10-trilhas` | Trilha |
| PDF de livro ou apostila | `50-livros` (privado), com ficha em `40-referencias` | Referência |
| Rotina, nota diária, ideia pessoal | `60-privado` | Daily |

**Assunto novo:** pasta em `20-areas` e uma nota com o nome dele, pelo modelo **Área**.

> [!warning] Público e privado
> `50-livros` e `60-privado` são repositórios à parte, que não aparecem no GitHub público. Nota pública nunca aponta para eles.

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

## Plugins opcionais
**Git** (sincronizar) e **Execute Code** (rodar blocos). Plugins que executam código rodam na sua máquina: leia antes de rodar.
