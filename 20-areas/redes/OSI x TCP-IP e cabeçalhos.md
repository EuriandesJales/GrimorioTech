---
tipo: nota
area: redes
status: rascunho
criado: 2026-08-11
revisar_em:
aliases:
  - CCNA
tags:
  - ccna
  - osi
  - tcp
  - udp
---
# OSI x TCP/IP e cabeçalhos

## Camadas

| Camada OSI | Nome no OSI | Camada no TCP/IP |
|---|---|---|
| 7 | Aplicação | 4 - Aplicação |
| 6 | Apresentação | 4 - Aplicação |
| 5 | Sessão | 4 - Aplicação |
| 4 | Transporte | 3 - Host-to-Host (transporte) |
| 3 | Rede | 2 - Internet |
| 2 | Enlace | 1 - Network Interface (acesso à rede) |
| 1 | Física | 1 - Network Interface (acesso à rede) |

## Cabeçalho TCP

| Campo | Bits |
|---|---|
| Porta de origem / porta de destino | 16 + 16 |
| Sequence Number | 32 |
| Acknowledgment Number | 32 |
| Data Offset, Reserved, flags (URG, ACK, PSH, RST, SYN, FIN) e Window | 32 |
| Checksum / Urgent Pointer | 16 + 16 |
| Options e Padding | variável |
| Dados (payload) | variável |

## Cabeçalho UDP

Tamanho total do cabeçalho: **8 bytes**.

| Campo | Bits |
|---|---|
| Porta de origem / porta de destino | 16 + 16 |
| Length / Checksum | 16 + 16 |
| Dados (payload) | variável |

## Cabeçalho IPv4

Tamanho do cabeçalho sem opções: **20 bytes**.

| Linha de 32 bits | Campos |
|---|---|
| 1 | Version, Header Length, Priority and Type of Service, Total Length |
| 2 | Identification, Flags, Fragment Offset |
| 3 | Time to Live, Protocol, Header Checksum |
| 4 | Endereço IP de origem |
| 5 | Endereço IP de destino |
| depois | Options e dados (payload) |

O exemplo de VLSM está em [[IPv4#VLSM Máscara de tamanho variável|IPv4]].

## Ligações

- Área: [[Redes]]
- [[TCP three-way handshake]]
- [[IPv4]]
- [[DHCP]]
