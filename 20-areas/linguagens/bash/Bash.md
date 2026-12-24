---
tipo: mapa
---
# 📜 Bash

Scripts e pipelines no terminal.

## Por tema

- **Sintaxe:** [[Glossário de Bash]]
- **Scripts:** [[Scripts de Linux]] · [[Scripts de redes]] · [[Scripts de segurança]]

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
