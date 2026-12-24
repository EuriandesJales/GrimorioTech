---
tipo: mapa
---
# 🐧 Linux

Sistema, terminal, usuários, serviços e distribuições.

## Por tema

- **Sistema:** [[Usuários e grupos no Linux]]
- **Pacotes e sandbox:** [[Flatpak, AppImage e Snap]] · [[Flatseal]] · [[Nix]] · [[Nix x Flatpak]]
- **Problemas resolvidos:** [[Distrobox - erro de permissão OCI]] · [[Packet Tracer no Distrobox]] · [[Limine e snapshots Btrfs]]
- **Scripts:** [[Scripts de Linux]]
- **Livros:** [[LPIC-1 101-500 - material oficial]] · [[LPIC-1 102-500 - material oficial]] · [[LPI Linux Pro]]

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
