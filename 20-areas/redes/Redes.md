---
tipo: mapa
---
# 🌐 Redes

Modelos, protocolos, endereçamento, roteamento e automação.

## Por tema

- **Fundamentos:** [[OSI x TCP-IP e cabeçalhos]] · [[TCP three-way handshake]]
- **Endereçamento:** [[IPv4]] · [[IPv6]] · [[DHCP]]
- **Cisco e roteamento:** [[Glossário de comandos Cisco IOS]] · [[Interconexão de Redes - revisão de roteamento Cisco]] · [[Packet Tracer no Distrobox]]
- **Automação:** [[Automação de redes (NetDevOps)]] · [[Netmiko]] · [[Scripts de redes]]
- **Exercícios:** [[Exercício 001 - Observar o handshake]] · [[Exercício 002 - Scan de portas]]
- **Trilha:** [[Programação para Redes]]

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
