---
tipo: mapa
---
# 🐍 Python

Sintaxe, bibliotecas, automação.

## Por tema

- **Sintaxe:** [[Glossário de Python]]
- **Ferramentas e bibliotecas:** [[uv]] · [[Bibliotecas Python para automação]] · [[Netmiko]]
- **Exercícios:** [[Exercício 001 - Lista de exercícios 1]] · [[Exercício 002 - Módulos e o módulo os]] · [[Exercício 003 - Hora da revisão]] · [[Exercício 004 - Simplificador matemático]] · [[Exercício 005 - Prova de algoritmos]]
- **Provas de conceito:** [[PoC - Jogo com Pygame]] · [[PoC - Raspagem de notícias do Diolinux]] · [[PoC - Busca no Google]]

## Tudo desta área

```base
filters:
  and:
    - file.inFolder(this.file.folder)
    - file.path != this.file.path
    - 'file.ext == "md"'
views:
  - type: table
    name: Conteúdo desta área
    order:
      - file.name
      - tipo
      - status
      - revisar_em
```
