---
tipo: nota
area: ferramentas
status: rascunho
criado: 2026-04-30
revisar_em:
tags:
  - obsidian
  - markdown
---
# Glossário do Obsidian e Markdown

```md
!#obsidian/glossario #markdown #pkm
```

---

## 🧠 1. Estrutura Básica de Notas

### Títulos (Headings)

```md
# Título H1

## Título H2

### Título H3

#### H4

##### H5

###### H6

```

📌 **Arquitetura:**
Obsidian usa parsing Markdown padrão → headings estruturam o documento como uma árvore (AST — _Abstract Syntax Tree_).

---

## ✍️ 2. Formatação de Texto

|Estilo|Sintaxe|Exemplo|
|---|---|---|
|Negrito|`**texto**`|**texto**|
|Itálico|`*texto*`|_texto_|
|Sublinhado|`__texto__`|**texto**|
|Riscado|`~~texto~~`|~~texto~~|
|Destaque|`==texto==`|==texto==|

📌 **Insight:**
`==highlight==` é extensão do Obsidian (não padrão Markdown).

---

## 📋 3. Listas e Tarefas

### Lista simples

```md
- Item 1
- Item 2
```

### Lista numerada

```md
1. Item
2. Item
```

### Checklist (Task system)

```md
- [ ] Fazer lab de redes
- [x] Estudar TCP/IP
```

📌 **Interno:**
Obsidian trata isso como **task metadata**, usado por plugins como _Tasks_.

---

## 🔗 4. Links (Core do Obsidian)

### Link interno (Wiki Link)

```md
[[Nome da Nota]]
```

### Link com alias

```md
[[Nome da Nota|Texto exibido]]
```

### Link para seção

```md
[[Nota#Seção]]
```

### Link externo

```md
[Google](https://google.com)
```

📌 **Conceito-chave:**
Isso cria um **grafo de conhecimento** (Graph View).

---

## 🔁 5. Backlinks (Automático)

📌 Quando você usa:

```md
[[Outra Nota]]
```

➡️ O Obsidian cria automaticamente um backlink.

---

## 🧩 6. Embeds (Incorporação)

### Nota dentro de nota

```md
![[Outra Nota]]
```

### Seção específica

```md
![[Nota#Seção]]
```

### Imagem

```md
![[imagem.png]]
```

📌 **Diferença crítica:**

- `[[link]]` → referência
- `![[embed]]` → renderiza conteúdo

---

## 🖼️ 7. Mídia (Imagens, Áudio, PDF)

### Imagem com tamanho

```md
![[imagem.png|300]]
```

### Método Markdown padrão

```md
![Alt](imagem.png)
```

### Áudio / vídeo

```md
![[audio.mp3]]
![[video.mp4]]
```

### PDF

```md
![[arquivo.pdf]]
```

---

## 💻 8. Código

### Inline

```md
`comando`
```

### Bloco de código

````md
```python
def teste():
    print("hello")
````

````

📌 **Importante:**
Syntax highlighting depende do parser (Prism.js / CodeMirror).

---

# 📊 9. Tabelas

```md
| Nome | Idade |
|------|------|
| Ana  | 20   |
````

### Alinhamento

```md
| Esquerda | Direita |
|:---------|--------:|
```

---

## 🧮 10. Matemática (LaTeX)

### Inline

```md
$a^2 + b^2 = c^2$
```

### Bloco

```md
$$
E = mc^2
$$
```

### Exemplos

```md
$$\frac{a}{b}$$
$$\sqrt{x}$$
$$x_1 + x_2$$
$$x^2$$
```

📌 Usa engine MathJax.

---

## 🧭 11. Separadores

```md
---
***
___
```

---

## 🏷️ 12. Tags

```md
#seguranca
#linux/rede
```

📌 **Boas práticas:**

- Hierárquicas (`#area/subarea`)
- Evitar spam de tags

---

## 🧠 13. Callouts (UI Avançada)

```md
> [!note]
> Isso é uma nota

> [!warning]
> Atenção

> [!tip]
> Dica importante
```

📌 Renderização visual no Obsidian.

---

## 🔍 14. Pesquisa Avançada

```md
tag:#linux
```

```md
"texto exato"
```

```md
file:seguranca
```

---

## ⚙️ 15. Dataview (Plugin Avançado)

📌 **Dataview = query engine dentro do Obsidian**

### Exemplo

````md
```dataview
table file.name, file.ctime
from "notas"
````

````

---

# 🔁 16. Templates

```md
<% tp.date.now() %>
````

📌 Plugin: _Templater_

---

## ⌨️ 17. Atalhos Importantes

|Atalho|Função|
|---|---|
|Ctrl + O|Abrir nota|
|Ctrl + P|Command palette|
|Ctrl + Shift + F|Busca global|
|Ctrl + Click|Abrir em split|
|Ctrl + E|Editar/Preview|
|Ctrl + K|Inserir link|

---

## 📦 18. Estrutura de Vault (Boas práticas)

```text
Vault/
 ├── 00-Inbox
 ├── 01-Projects
 ├── 02-Areas
 ├── 03-Resources
 └── 04-Archive
```

📌 Baseado em metodologia **PARA**.

---

## 🧩 19. Plugins Essenciais (Arquitetura)

|Plugin|Função|
|---|---|
|Dataview|Queries|
|Templater|Automação|
|Tasks|Gerenciamento de tarefas|
|Calendar|Organização temporal|
|QuickAdd|Automação|

---

## 🧠 20. Conceitos Fundamentais

|Conceito|Definição|
|---|---|
|PKM|Gestão pessoal de conhecimento|
|Vault|Diretório raiz|
|Graph|Visualização de conexões|
|Backlink|Referência reversa|
|Embed|Conteúdo incorporado|

---

## 🧪 21. Exemplo de Nota Profissional

```md
# TCP/IP

## Definição

Modelo de comunicação de redes.

## Camadas

- Aplicação
- Transporte
- Internet
- Rede

## Referências

[[OSI Model]]

## Tags

#network #protocol

> [!tip]
> TCP é confiável, UDP não.

```

---

## 📌 Conclusão Técnica

O Obsidian não é apenas um editor Markdown — ele funciona como:

- **Graph database leve**
- **Sistema de linking semântico**
- **Ambiente de automação com plugins**

👉 Em termos de arquitetura:

- Markdown = camada de persistência
- Plugins = camada de lógica
- Graph = camada de relacionamento

## Ligações

- Área: [[Ferramentas]]
- [[Guia]]
- [[NotebookLM]]
