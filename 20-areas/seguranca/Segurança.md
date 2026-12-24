---
tipo: mapa
---
# 🔐 Segurança

Defesa, hardening, CTFs e resposta a incidentes.

## Por tema

- **Scripts:** [[Scripts de segurança]]
- **Em outras áreas:** [[Flatseal]] · [[Nix x Flatpak]] · [[Usuários e grupos no Linux]]
- **Livros:** [[Criptografia e Segurança de Redes]] · [[Pentest em redes sem fio]] · [[Guia de boas práticas da LGPD]]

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
