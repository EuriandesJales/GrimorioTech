---
tipo: mapa
---
# 🧩 Programação

Conceitos que valem em qualquer linguagem: lógica, POO, estruturas de dados.

## Por tema

- **Projetos:** [[Estrutura de pastas de projetos]] · [[Metodologias ágeis]]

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
