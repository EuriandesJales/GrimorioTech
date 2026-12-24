---
tipo: nota
area: redes
status: rascunho
criado: 2026-05-10
revisar_em:
tags:
  - ipv6
---
# IPv6: formato e regras

A verdade é que o [[IPv4]] já foi criado meio obsoleto, devido à sua limitação do número de IPs possíveis, e por esta razão foi criado quase que em conjunto o IPv6, embora o IPv4 já tivesse sido implementado. Desta forma, estamos hoje em um cenário de migração do IPv4 para o IPv6. Mas, afinal:

## Qual é a diferença do IPv4 para o IPv6?

O número de endereços possíveis seria a primeira e mais significativa diferença.
No IPv4 temos 32 bits, com 4.294.967.296 endereços; já no IPv6 temos 128 bits, totalizando 340 undecilhões (340.282.366.920.938.463.463.374.607.431.768.211.456) de endereços possíveis.

Além disso, temos correções e ampliações de funcionalidade: o IPv6 aproveitou para corrigir as limitações do IPv4 e incluir aprimoramentos. Um exemplo é o ICMPv6 (Internet Control Message Protocol versão 6), que inclui a resolução de endereços e a configuração automática de endereços, não encontradas no ICMP para IPv4 (ICMPv4).

Hoje coexistimos em um mundo que usa ambas as tecnologias através de técnicas de migração para manter ambos os suportes, como:

- *Pilha dupla:* permite que IPv4 e IPv6 coexistam no mesmo segmento de rede. Os dispositivos de pilha dupla executam os protocolos IPv4 e IPv6 simultaneamente.
- *Tunelamento:* é um método de transporte de pacote IPv6 através de uma rede IPv4. O pacote IPv6 é encapsulado dentro de um pacote IPv4
- *NAT64:* camada de tradução entre IPv6 e IPv4.

## Diferentes bases numéricas

O IPv4 é escrito em decimal e o IPv6 em hexadecimal; nos dois casos, por baixo, tudo é binário.

Elementos decimais:

| 0   | 1   | 2   | 3   | 4   | 5   | 6   | 7   | 8   | 9   |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |

Elementos binários:

| 0   | 1   |
| --- | --- |

Elementos hexadecimais:

| 0   | 1   | 2   | 3   | 4   | 5   | 6   | 7   | 8   | 9   | A   | B   | C   | D   | E   | F   |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |

## Endereçamento IPv6 hexadecimal

Cada 4 bits são representados por um único dígito hexadecimal, totalizando 32 valores hexadecimais.

Seus campos vão de 0000 até ffff; esses 4 dígitos hexadecimais representam 16 dígitos binários.

- Separador `:` para cada 4 dígitos hexadecimais
- IPv6 é `x:x:x:x:x:x:x:x`
- No total, temos 8 campos

**IMPORTANTE: O IPV6 NÃO É CASE SENSITIVE (não diferencia maiúsculo de minúsculo).**

Exemplos de endereços válidos:

```text
2001:0db8:0000:1111:0000:0000:0000:0200
2001:0db8:0000:00a3:abcd:0000:0000:1234
2001:0db8:000a:0001:c012:9aff:fe9a:19ac
2001:0db8:aaaa:0001:0000:0000:0000:0000
fe80:0000:0000:0000:0123:4567:89ab:cdef
fe80:0000:0000:0000:0000:0000:0000:0001
fe80:0000:0000:0000:c012:9aff:fe9a:19ac
fe80:0000:0000:0000:0123:4567:89ab:cdef
0000:0000:0000:0000:0000:0000:0000:0001
0000:0000:0000:0000:0000:0000:0000:0001
```

O script abaixo mostra um IPv4 em decimal, binário e hexadecimal:

```python
import ipaddress
import sys

def converter_ipv4_completo(ip_str):
    try:
        # Validação técnica via biblioteca padrão
        ip_obj = ipaddress.IPv4Address(ip_str)
        ip_int = int(ip_obj)
        
        # 1. Binário 32-bits
        ip_bin_raw = f"{ip_int:032b}"
        
        # 2. Binário por Octetos
        octetos = ip_str.split('.')
        ip_bin_formatado = ".".join([f"{int(o):08b}" for o in octetos])
        
        # 3. Hexadecimal
        ip_hex = f"0x{ip_int:08X}"
        
        print(f"--- Análise Técnica: {ip_str} ---")
        print(f"Decimal (Int): {ip_int}")
        print(f"Binário (Oct): {ip_bin_formatado}")
        print(f"Hexadecimal:   {ip_hex}")
        print("-" * 34)

    except ValueError:
        print(f"Erro: '{ip_str}' inválido.", file=sys.stderr)
    except Exception as e:
        print(f"Erro: {e}", file=sys.stderr)

if __name__ == "__main__":
    # Teste estático para evitar erro de input no plugin do Obsidian
    ip_teste = "192.168.0.1"
    converter_ipv4_completo(ip_teste)
```

## Processo de encurtamento de IPv6

**Zero à esquerda pode e deve ser omitido.**

```text
2001:0db8:acad:000a:0000:0000:0000:0000
2001:db8:acad:a:0:0:0:0        zeros à esquerda omitidos
2001:db8:acad:a::              sequência de zeros vira ::
```

Grandes cadeias de zeros no meio do endereço (o `::` só pode ser usado uma vez):

```text
2001:db8:0000:0000:0000:1234:0000:5678
2001:db8::1234:0:5678
```

## Ligações

- Área: [[Redes]]
- [[IPv4]]
- [[Glossário de comandos Cisco IOS]]
- [[Interconexão de Redes - revisão de roteamento Cisco]]
