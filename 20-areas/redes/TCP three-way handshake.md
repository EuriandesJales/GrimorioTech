---
tipo: nota
area: redes
status: rascunho
criado: 2026-12-24
revisar_em: 2026-12-31
tags:
  - tcp
---
# TCP three-way handshake

> [!note] Nota de exemplo
> Ela mostra o formato. Reescreva com as suas palavras ou apague.

> [!abstract] Em uma frase
> Antes de enviar dados, cliente e servidor trocam três mensagens para combinar os números de sequência.

> [!analogia]
> É como começar uma ligação: "está me ouvindo?", "estou, e você?", "também".

## Como funciona

```mermaid
sequenceDiagram
    participant C as Cliente
    participant S as Servidor
    C->>S: SYN (seq = x)
    S->>C: SYN-ACK (seq = y, ack = x + 1)
    C->>S: ACK (ack = y + 1)
    Note over C,S: Conexão estabelecida
```

## Na prática

Em um terminal, escute:

```bash
sudo tcpdump -ni any -c 6 'host example.com and tcp port 443'
```

Em outro, conecte:

```python
import socket

with socket.create_connection(("example.com", 443), timeout=5) as s:
    print(s.getsockname(), "->", s.getpeername())
```

> [!armadilha]
> Porta aberta não quer dizer serviço funcionando: o handshake pode dar certo e a aplicação falhar.

## Teste-se

> [!question]- Por que são três mensagens e não duas?
> Cada lado precisa enviar o seu número de sequência e receber a confirmação dele. A segunda mensagem junta duas dessas coisas.

## Ligações
- Área: [[Redes]]
- Exercício: [[Exercício 001 - Observar o handshake]]
