---
tipo: mapa
---
# 🧪 Provas de conceito

Uma pasta por PoC: `30-pocs/2027-01-nome-curto/`, com uma nota criada pelo modelo **PoC** e o código ao lado.

> [!warning] Regra
> Toda PoC tem uma pergunta, um critério de pronto e uma **data de fim**.

```base
filters:
  and:
    - 'tipo == "poc"'
    - not:
        - file.inFolder("_sistema")
views:
  - type: table
    name: PoCs
    order:
      - file.name
      - status
      - fim
```
