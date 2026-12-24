---
tipo: nota
area: redes
status: rascunho
criado: 2026-09-23
revisar_em:
tags:
  - scripts
  - automacao
---
# Scripts de redes

## Netmiko

| Script | O que faz |
|---|---|
| [AutoRollbackDeploy.py](netmiko/AutoRollbackDeploy.py) | compara a versão a implantar com a que está em produção e pula o deploy se forem iguais |
| [CheckVersonSoftwares.py](netmiko/CheckVersonSoftwares.py) | confere versões de softwares contra uma lista homologada |
| [InterconexaoAuto.py](netmiko/InterconexaoAuto.py) | calcula as sub-redes e configura a interconexão de roteadores |
| [backup_configs.py](netmiko/backup_configs.py) | salva a configuração de vários dispositivos |
| [mass_command_runner.py](netmiko/mass_command_runner.py) | executa os mesmos comandos em vários dispositivos |
| [network_health_check.py](netmiko/network_health_check.py) | testa conexão e coleta versão e uptime |

## Bash

| Script | O que faz |
|---|---|
| [MonitorRede.sh](bash/MonitorRede.sh) | analisa o tráfego de rede |
| [ResetConfigNet.sh](bash/ResetConfigNet.sh) | reinicia a configuração da interface ativa |
| [ScanerARP.sh](bash/ScanerARP.sh) | lista dispositivos da rede local pela tabela ARP |
| [sshMulthosts.sh](bash/sshMulthosts.sh) | executa comandos por SSH em vários hosts ao mesmo tempo |

## Python

| Script | O que faz |
|---|---|
| [BkpConfig.py](python/BkpConfig.py) | copia os arquivos de configuração listados em um CSV |
| [PortasOpen.py](python/PortasOpen.py) | audita portas abertas em hosts Linux por SSH |
| [TestPilhaTCP-IP.py](python/TestPilhaTCP-IP.py) | diagnostica a pilha TCP/IP |

> [!warning] Antes de rodar
> `ResetConfigNet.sh` altera a rede da máquina. Os demais acessam outros equipamentos: use só em laboratório próprio ou autorizado. Usuários e senhas nos arquivos são exemplos.

## Ligações

- Área: [[Redes]]
- [[Netmiko]]
- [[Automação de redes (NetDevOps)]]
- [[Glossário de Bash]]
