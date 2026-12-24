---
tipo: nota
area: redes
status: rascunho
criado: 2026-09-03
revisar_em:
tags:
  - netdevops
  - automacao
---
# Automação de redes (NetDevOps)

## Arquitetura Tecnológica

A automação moderna exige a composição de diferentes abstrações. Abaixo, a dissecação do papel arquitetural de cada tecnologia no stack.

### Git (Single Source of Truth - SSOT)

* **Conceito:** Sistema de controle de versão distribuído, pilar da infraestrutura imutável.
* **Tradeoffs e Causa Raiz:** A operação tradicional de redes via CLI gera "Configuration Drift" (desvio de estado). O Git resolve a causa raiz deste problema atuando como a única fonte da verdade. O tradeoff é a resistência cultural inicial e o overhead operacional em alterações emergenciais.
* **Exemplo Compacto:**
  ```bash
  git init && git add config_router.yaml && git commit -m "feat: baseline config via OSPF"
  ```

### Python & Netmiko (Orquestração e Integração Legada)

* **Conceito:** Python atua como a linguagem universal de *glue logic*. O `netmiko` é uma abstração de alto nível sobre SSH, resolvendo o complexo gerenciamento de prompts e estados de dispositivos (exec vs config mode).
* **Tradeoffs e Causa Raiz:** Equipamentos legados carecem de APIs programáticas (NETCONF/RESTCONF). O [[Netmiko]] mitiga isso utilizando *screen-scraping* (parsing de texto), uma abordagem intrinsecamente frágil a atualizações de firmware, mas obrigatória para manter retrocompatibilidade.
* **Exemplo Compacto:**
  ```python
  from netmiko import ConnectHandler

  device = {'device_type': 'cisco_ios', 'host': '10.0.0.1', 'username': 'admin', 'password': '123'}
  with ConnectHandler(**device) as net_connect:
      print(net_connect.send_command('show ip route'))
  ```

### Ansible (Gerência de Configuração)

* **Conceito:** Ferramenta *agentless* que abstrai comandos em módulos YAML.
* **Tradeoffs e Causa Raiz:** O objetivo arquitetural não é "executar comandos", mas sim atingir a **idempotência** (garantir que múltiplas execuções resultem no mesmo estado final, sem refazer ações desnecessárias). O tradeoff é o desempenho (pode ser lento sem tunings como o *Mitogen*) e o mascaramento de falhas de baixo nível pelo motor de execução.
* **Exemplo Compacto:**
  ```yaml
  - name: OSPF Baseline
    hosts: core_routers
    tasks:
      - name: Garantir OSPF ID 10
        cisco.ios.ios_ospf_interfaces:
          config:
            - address_family: ipv4
              process_id: 10
          state: merged
  ```

### Terraform (Infrastructure as Code - IaC)

* **Conceito:** Motor de provisionamento declarativo baseado em grafos de dependência e controle rigoroso de estado.
* **Tradeoffs e Causa Raiz:** Diferente do [[Ansible]] (que gerencia o SO do equipamento), o [[Terraform]] brilha no ciclo de vida de estruturas em nuvem ou SDNs (ex: AWS VPCs, Cisco ACI). O ponto de falha reside no `tfstate`: a dessincronização do arquivo de estado com a realidade física exige operações complexas de reconciliação (`terraform import` ou `taint`).
* **Exemplo Compacto:**
  ```hcl
  resource "aws_vpc" "net_core" {
    cidr_block = "10.0.0.0/16"
  }
  # init -> plan -> apply
  ```

### Bash (Pipelines e Interações de Baixo Nível)

* **Conceito:** Linguagem nativa e onipresente em ambientes POSIX.
* **Tradeoffs e Causa Raiz:** Utilizado para *bootstrapping* rápido e testes de conectividade em CI/CD. Extremamente veloz, mas a ausência de tipos de dados avançados torna-o inadequado e propenso a bugs se usado para manipular JSONs ou regras de negócio complexas.
* **Exemplo Compacto:**
  ```bash
  # Validação assíncrona de conectividade de rede
  for ip in 192.168.1.{1..50}; do
    ping -c 1 -W 1 $ip >/dev/null && echo "$ip UP" &
  done; wait
  ```

## Resumo das Decisões de Design

* **Git** gerencia as intenções.
* **Terraform** constrói a topologia (Cloud/SDN).
* **Ansible** configura o plano de controle e dados ([[Interconexão de Redes - revisão de roteamento Cisco|OSPF]], BGP).
* **Python/Netmiko** atua nas contingências e coletas complexas.
* **Bash** fornece o invólucro para validações rápidas ao nível do sistema operacional.

## Ligações

- Área: [[Redes]]
- [[Netmiko]]
- [[Ansible]]
- [[Terraform]]
- [[Git]]
- [[PoC - Esteira GitOps]]
- Trilha: [[Programação para Redes]]
