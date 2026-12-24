---
tipo: mapa
---
# 💬 Linguagens

[[Python]] · [[Rust]] · [[Bash]] · [[PowerShell]] · [[Java]] · [[Web]]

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
