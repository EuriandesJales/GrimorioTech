---
tipo: poc
status: feito
criado: 2026-09-23
fim:
---
# PoC: esteira GitOps ponta a ponta

Integração de [[Terraform]], [[Ansible]], [[Netmiko]] e ArgoCD com o Git como única fonte da verdade.

## Como rodar

O passo a passo e a arquitetura estão no [README do projeto](poc-gitops/README.md). A gestão de segredos está em [secrets-management](poc-gitops/docs/secrets-management.md).

> [!warning]
> O Terraform cria recursos na AWS que podem gerar cobrança.

## Ligações

- [[PoCs]]
- [[Terraform]]
- [[Ansible]]
- [[Netmiko]]
- [[Automação de redes (NetDevOps)]]
