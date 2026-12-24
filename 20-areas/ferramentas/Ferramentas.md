---
tipo: mapa
---
# 🧰 Ferramentas

Git, Docker, Ansible, Terraform, Obsidian, VS Code.

## Por tema

- **Versionamento:** [[Git]] · [[Padrões de nomes de branch]]
- **Infraestrutura como código:** [[Ansible]] · [[Terraform]]
- **Estudo e notas:** [[Glossário do Obsidian]] · [[NotebookLM]]
- **Terminal:** [[Atalhos de lvim, tmux e zsh]] · [[uv]] · [[yt-dlp]]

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
