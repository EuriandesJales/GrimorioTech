---
tipo: nota
area: redes
status: rascunho
criado: 2026-12-13
revisar_em:
tags:
  - cisco
  - comandos
---
# Glossário de comandos Cisco IOS para roteadores

Este guia reúne os comandos do Cisco IOS usados no dia a dia, agrupados por tarefa e, quando útil, em hierarquia (`show` → `ip` → `route`). Cada linha traz o comando e o que ele faz. Os exemplos valem para roteadores ISR (1900/2900/4000) e para o Packet Tracer.

## 1. Modos do IOS e navegação

O prompt mostra em qual modo você está; cada modo libera um conjunto diferente de comandos.

| Prompt | Modo | Como entrar | Como sair |
| --- | --- | --- | --- |
| `Router>` | Usuário (user EXEC) | Padrão ao conectar | `exit` |
| `Router#` | Privilegiado (privileged EXEC) | `enable` | `disable` |
| `Router(config)#` | Configuração global | `configure terminal` (ou `conf t`) | `exit`, `end` ou Ctrl+Z |
| `Router(config-if)#` | Interface | `interface g0/0` | `exit` (volta ao global) |
| `Router(config-subif)#` | Subinterface | `interface g0/0.10` | `exit` |
| `Router(config-line)#` | Linha (console, VTY) | `line console 0` ou `line vty 0 4` | `exit` |
| `Router(config-router)#` | Protocolo de roteamento | `router ospf 10` | `exit` |
| `Router(dhcp-config)#` | Pool DHCP | `ip dhcp pool NOME` | `exit` |
| `Router(config-std-nacl)#` / `(config-ext-nacl)#` | ACL nomeada | `ip access-list standard NOME` | `exit` |

### Ajuda e atalhos do CLI

| Atalho / comando | O que faz |
| --- | --- |
| `?` | Lista os comandos disponíveis no modo atual |
| `show ?` | Lista as opções que continuam o comando `show` |
| `sh ip ?` | Lista o que vem depois de `sh ip` (mesmo abreviado) |
| `sho` + Tab | Completa o comando |
| Abreviações | `conf t`, `int g0/0`, `sh run`, `sh ip int br` funcionam desde que não haja ambiguidade |
| Seta ↑ ou Ctrl+P / Seta ↓ ou Ctrl+N | Navega no histórico de comandos |
| Ctrl+A / Ctrl+E | Vai ao início / fim da linha |
| Ctrl+C | Cancela o comando atual |
| Ctrl+Z | Sai do modo de configuração direto para `#` (igual a `end`) |
| Ctrl+Shift+6 | Interrompe ping, traceroute ou DNS que travou |
| `no <comando>` | Desfaz um comando de configuração |
| `do <comando>` | Executa um comando do modo `#` dentro do modo de configuração (ex.: `do show ip route`) |
| `terminal length 0` | Mostra a saída inteira, sem pausa `--More--` |
| `show ... \| include texto` | Mostra só as linhas que contêm o texto |
| `show ... \| exclude texto` | Esconde as linhas que contêm o texto |
| `show ... \| begin texto` | Começa a exibir a partir da primeira linha com o texto |
| `show ... \| section texto` | Mostra a seção inteira que contém o texto (ex.: `show run \| section ospf`) |

## 2. Configuração básica e acesso seguro

Estes comandos entram no modo `(config)#` e são a base de qualquer roteador novo: identidade, senhas, banner e acesso remoto por SSH.

### Identidade e comportamento

| Comando | O que faz |
| --- | --- |
| `hostname R1` | Define o nome do roteador (aparece no prompt) |
| `no ip domain-lookup` | Impede que erros de digitação sejam tratados como nome DNS (evita a espera de 'Translating...') |
| `ip domain-name lab.local` | Define o domínio (exigido para gerar chaves SSH) |
| `banner motd # texto #` | Mensagem exibida a quem conecta; o `#` é o delimitador |
| `clock set 14:30:00 13 December 2026` | Ajusta o relógio (rodar no modo `#`, não no `(config)#`) |
| `service timestamps log datetime msec` | Coloca data e hora nas mensagens de log |

### Senhas

| Comando | O que faz |
| --- | --- |
| `enable secret SENHA` | Senha do modo privilegiado, armazenada com hash (use esta) |
| `enable password SENHA` | Mesma função, mas em texto claro; evite (o `secret` tem prioridade se ambos existirem) |
| `service password-encryption` | Cifra de forma fraca as senhas de linha que estão em texto claro no `running-config` |
| `security passwords min-length 10` | Exige tamanho mínimo para novas senhas |
| `username admin secret SENHA` | Cria usuário local com senha em hash |

### Linhas de acesso

| Comando | O que faz |
| --- | --- |
| `line console 0` | Entra na configuração da porta console |
| `line vty 0 4` | Entra na configuração das 5 linhas de acesso remoto (Telnet/SSH); em muitos modelos vão até `0 15` |
| `password SENHA` + `login` | Exige senha de linha ao conectar |
| `login local` | Autentica pela base local de usuários (`username`) |
| `logging synchronous` | Evita que mensagens de log interrompam o que você está digitando |
| `exec-timeout 5 0` | Encerra a sessão após 5 min parado (`0 0` desativa o tempo limite) |
| `transport input ssh` | Aceita só SSH nas linhas VTY (bloqueia Telnet) |
| `access-class 10 in` | Restringe quem pode acessar a VTY usando a ACL 10 |

### SSH

| Comando | O que faz |
| --- | --- |
| `crypto key generate rsa modulus 2048` | Gera o par de chaves RSA (precisa de hostname e domain-name definidos) |
| `ip ssh version 2` | Força SSH versão 2 |
| `ip ssh time-out 60` | Tempo limite da negociação SSH, em segundos |
| `ip ssh authentication-retries 3` | Número de tentativas de autenticação |
| `login block-for 120 attempts 3 within 60` | Bloqueia login por 120 s após 3 falhas em 60 s |
| `show ip ssh` | Confirma versão e estado do SSH |
| `show ssh` | Lista as sessões SSH abertas |

### Exemplo completo: acesso remoto seguro

```text
R1(config)# hostname R1
R1(config)# ip domain-name lab.local
R1(config)# username admin secret Senha@Forte1
R1(config)# enable secret Enable@Forte1
R1(config)# crypto key generate rsa modulus 2048
R1(config)# ip ssh version 2
R1(config)# line vty 0 4
R1(config-line)# transport input ssh
R1(config-line)# login local
R1(config-line)# exec-timeout 5 0
R1(config-line)# end
```

## 3. A família show (consulta, nada é alterado)

O `show` só lê informações e roda no modo `Router#` (dentro de `(config)#` use `do show ...`). Ele funciona como uma árvore: cada palavra a mais afunila o resultado.

### Mapa da hierarquia

```text
show
├── running-config                 configuração ativa agora (RAM)
│   └── | section ospf             só o trecho do OSPF
├── startup-config                 configuração salva (NVRAM)
├── version                        IOS, uptime, memória, config-register
├── ip
│   ├── interface brief            resumo de IPs e status de todas as portas
│   ├── interface g0/0             detalhes de IP de uma porta
│   ├── route                      tabela de roteamento
│   │   ├── ospf | rip | eigrp     só rotas desse protocolo
│   │   ├── static                 só rotas estáticas
│   │   └── connected              só redes diretamente conectadas
│   ├── protocols                  protocolos de roteamento ativos
│   ├── ospf
│   │   ├── neighbor               vizinhos OSPF e estado
│   │   ├── interface brief        portas participando do OSPF
│   │   └── database               LSDB (banco de estados de enlace)
│   ├── dhcp
│   │   ├── binding                IPs entregues a clientes
│   │   └── pool                   pools e uso
│   ├── nat
│   │   ├── translations           traduções ativas
│   │   └── statistics             contadores de NAT
│   ├── access-lists               ACLs e contadores de acertos
│   ├── arp                        tabela ARP (IP → MAC)
│   └── ssh                        estado do SSH
├── interfaces                     detalhes e contadores de todas as portas
├── cdp neighbors                  dispositivos Cisco vizinhos
├── access-lists                   todas as ACLs
├── logging                        buffer de log e destino dos logs
├── clock | users | history        hora, usuários conectados, comandos digitados
├── flash: | file systems          arquivos de IOS e sistemas de arquivos
├── processes cpu | memory         uso de CPU e memória
├── controllers                    camada física (seriais DCE/DTE, clock rate)
├── inventory                      módulos e números de série
└── ntp status                     sincronização de horário
```

### Sistema e configuração

| Comando | O que faz |
| --- | --- |
| `show running-config` (`sh run`) | Mostra a configuração que está rodando agora |
| `show running-config \| section ospf` | Mostra só o trecho do OSPF da configuração |
| `show running-config interface g0/0` | Mostra só a configuração de uma interface |
| `show startup-config` | Mostra a configuração salva, que será carregada no próximo boot |
| `show version` | IOS, modelo, uptime, memória, motivo do último reload e `config-register` |
| `show clock` | Data e hora do roteador |
| `show users` | Quem está conectado (console, VTY) |
| `show history` | Últimos comandos digitados na sessão |
| `show flash:` | Lista os arquivos na flash (imagens do IOS) |
| `show inventory` | Módulos, placas e números de série |
| `show processes cpu` | Uso de CPU por processo |
| `show memory statistics` | Uso de memória |
| `show logging` | Mensagens de log guardadas no buffer |

### Interfaces e IP

| Comando | O que faz |
| --- | --- |
| `show ip interface brief` (`sh ip int br`) | Resumo de todas as portas: IP, status e protocolo |
| `show interfaces` | Detalhes completos: MAC, MTU, velocidade, erros, colisões |
| `show interfaces g0/0` | Detalhes de uma porta específica |
| `show ip interface g0/0` | Detalhes da camada 3 da porta: ACLs aplicadas, helper-address, proxy-arp |
| `show interfaces description` | Lista as portas com o texto de `description` |
| `show interfaces trunk` | Trunks 802.1Q (em switches) |
| `show controllers s0/0/0` | Mostra se o cabo serial é DCE ou DTE e o clock rate |
| `show arp` ou `show ip arp` | Tabela ARP (IP → MAC) |

### Roteamento

| Comando | O que faz |
| --- | --- |
| `show ip route` | Tabela de roteamento completa |
| `show ip route ospf` | Apenas as rotas aprendidas por OSPF |
| `show ip route static` | Apenas rotas estáticas (`S`) |
| `show ip route connected` | Apenas redes diretamente conectadas (`C`) |
| `show ip route 192.168.1.0` | Detalha como chegar a uma rede específica |
| `show ip protocols` | Protocolos ativos, redes anunciadas, interfaces passivas, Router ID |
| `show ip ospf neighbor` | Vizinhos OSPF e estado (`FULL`, `2WAY`, `INIT`) |
| `show ip ospf interface brief` | Portas no OSPF, área, custo e estado (DR/BDR/P2P) |
| `show ip ospf database` | LSDB, que deve ser igual em todos os roteadores da área |
| `show ip eigrp neighbors` | Vizinhos EIGRP |
| `show ip rip database` | Rotas aprendidas pelo RIP |

### Serviços e segurança

| Comando | O que faz |
| --- | --- |
| `show ip dhcp binding` | Endereços IP já entregues e MAC do cliente |
| `show ip dhcp pool` | Pools, faixa e quantos endereços foram usados |
| `show ip nat translations` | Traduções de NAT ativas |
| `show ip nat statistics` | Contadores de NAT e interfaces inside/outside |
| `show access-lists` | Todas as ACLs com o contador de acertos (`matches`) |
| `show ip access-lists 101` | Só a ACL indicada |
| `show cdp neighbors detail` | Vizinhos Cisco com IP, modelo e versão do IOS |
| `show ntp status` | Se o horário está sincronizado |

### Como ler o status das interfaces

O resultado de `show ip interface brief` traz dois estados: **Status** (camada 1) e **Protocol** (camada 2).

| Status / Protocol | Significado | Causa provável |
| --- | --- | --- |
| `up` / `up` | Funcionando | Nenhuma, tudo certo |
| `up` / `down` | Camada 2 com problema | Encapsulamento diferente, falta de `clock rate` em serial, keepalives |
| `down` / `down` | Camada 1 com problema | Cabo desconectado ou errado, equipamento do outro lado desligado |
| `administratively down` / `down` | Desligada por configuração | Falta `no shutdown` na interface |

## 4. Interfaces

No roteador, nenhuma interface vem ligada por padrão: sem `no shutdown` ela fica `administratively down`. Todos os comandos abaixo rodam no modo `(config-if)#`, depois de `interface <tipo><número>`.

### Entrar na interface

| Comando | O que faz |
| --- | --- |
| `interface g0/0` | Entra na configuração de uma porta GigabitEthernet |
| `interface range g0/0 - 2` | Configura várias portas de uma vez |
| `interface s0/0/0` | Entra em uma porta serial |
| `interface loopback 0` | Cria e entra em uma interface virtual (sempre `up`) |
| `interface g0/0.10` | Cria uma subinterface (ver seção 8, router-on-a-stick) |
| `default interface g0/0` | Volta a porta à configuração de fábrica |

### Endereçamento e estado

| Comando | O que faz |
| --- | --- |
| `ip address 192.168.1.1 255.255.255.0` | Define o IPv4 e a máscara |
| `ip address 10.0.0.1 255.255.255.0 secondary` | Adiciona um segundo IP na mesma porta |
| `ip address dhcp` | Obtém IP de um servidor DHCP (comum na porta WAN) |
| `no shutdown` | Liga a interface |
| `shutdown` | Desliga a interface (usado também para derrubar enlace em testes) |
| `description LAN-VENDAS` | Texto de identificação que aparece em `show interfaces description` |
| `ipv6 address 2001:db8:1::1/64` | Define IPv6 na porta |
| `ipv6 unicast-routing` | Habilita roteamento IPv6 (modo `(config)#`) |

### Camada física e enlace

| Comando | O que faz |
| --- | --- |
| `speed 100` / `speed auto` | Fixa ou negocia a velocidade em Mbps |
| `duplex full` / `duplex auto` | Fixa ou negocia o duplex |
| `bandwidth 1000000` | Informa a largura de banda em kbps; não limita o tráfego, mas influencia o custo OSPF e o EIGRP |
| `clock rate 64000` | Define o clock da serial; só no lado **DCE** do cabo |
| `encapsulation ppp` | Troca a encapsulação serial (padrão: HDLC) |
| `mtu 1500` | Tamanho máximo do quadro |
| `no cdp enable` | Desativa o CDP só nessa porta |

### Exemplos

```text
R1(config)# interface g0/0
R1(config-if)# description LAN-VENDAS
R1(config-if)# ip address 192.168.1.1 255.255.255.128
R1(config-if)# no shutdown

R1(config)# interface loopback 0
R1(config-if)# ip address 1.1.1.1 255.255.255.255

R1(config)# interface s0/0/0
R1(config-if)# ip address 192.168.2.1 255.255.255.252
R1(config-if)# clock rate 64000
R1(config-if)# no shutdown
```

## 5. Roteamento estático e rota padrão

Rotas estáticas são digitadas à mão no modo `(config)#`, e a sintaxe é sempre `ip route <rede> <máscara> <próximo salto ou interface de saída>`.

| Comando | O que faz |
| --- | --- |
| `ip route 192.168.2.0 255.255.255.0 10.0.0.2` | Para chegar a 192.168.2.0/24, envia ao próximo salto 10.0.0.2 |
| `ip route 192.168.2.0 255.255.255.0 s0/0/0` | Rota estática por interface de saída (indicada em enlaces seriais ponto a ponto) |
| `ip route 0.0.0.0 0.0.0.0 203.0.113.1` | Rota padrão: tudo que não tem rota específica vai para 203.0.113.1 |
| `ip route 0.0.0.0 0.0.0.0 s0/0/1` | Rota padrão por interface de saída |
| `ip route 192.168.2.0 255.255.255.0 10.0.0.2 130` | Rota estática flutuante: o `130` é a distância administrativa, então ela só entra se a rota dinâmica (menor distância) sumir |
| `ip route 10.9.9.9 255.255.255.255 10.0.0.2` | Rota para um único host (/32) |
| `no ip route 192.168.2.0 255.255.255.0 10.0.0.2` | Remove a rota (repetir o comando original com `no` na frente) |
| `show ip route static` | Lista só as rotas estáticas |
| `show running-config \| include ip route` | Mostra as rotas estáticas configuradas |

### Códigos na tabela de rotas (`show ip route`)

| Código | Origem |
| --- | --- |
| `C` | Rede diretamente conectada |
| `L` | Endereço local da própria interface (/32) |
| `S` | Rota estática |
| `S*` | Rota estática candidata a padrão |
| `R` | RIP |
| `D` | EIGRP |
| `O` | OSPF (rota interna da área) |
| `O IA` | OSPF de outra área |
| `O*E2` | OSPF, rota padrão externa (tipo 2) |

### Distância administrativa (quem ganha quando duas fontes ensinam a mesma rede)

| Origem | Distância |
| --- | --- |
| Conectada | 0 |
| Estática | 1 |
| EIGRP (interna) | 90 |
| OSPF | 110 |
| RIP | 120 |

Quanto menor a distância administrativa, mais confiável é a origem. No `show ip route` o valor aparece entre colchetes: `[110/2]` significa distância 110 e métrica 2.

## 6. Roteamento dinâmico: OSPF, RIP e EIGRP

Os três protocolos seguem o mesmo padrão: entrar no processo (`router ...`), anunciar as redes com `network`, proteger as portas de LAN com `passive-interface` e conferir com `show ip protocols` e `show ip route`.

### OSPF (modo `(config-router)#`)

| Comando | O que faz |
| --- | --- |
| `router ospf 10` | Cria o processo OSPF; o número (10) só tem significado local |
| `router-id 1.1.1.1` | Define o identificador do roteador; mudar depois exige `clear ip ospf process` |
| `network 192.168.1.0 0.0.0.127 area 0` | Ativa o OSPF nas interfaces cujo IP está nessa faixa (máscara curinga) e as coloca na área 0 |
| `network 192.168.1.1 0.0.0.0 area 0` | Mesma ideia, mas casando o IP exato da interface ("quad zero") |
| `passive-interface g0/0` | A porta anuncia a rede mas não envia Hello (use nas LANs de usuários) |
| `passive-interface default` | Torna todas passivas; depois libere as de enlace com `no passive-interface g0/1` |
| `default-information originate` | Propaga a rota padrão estática aos vizinhos |
| `auto-cost reference-bandwidth 1000` | Ajusta a banda de referência (Mbps) para o cálculo de custo; deve ser igual em todos os roteadores |
| `ip ospf cost 10` | (na interface) Fixa o custo manualmente |
| `ip ospf priority 100` | (na interface) Prioridade na eleição de DR/BDR; `0` impede de ser DR |
| `ip ospf hello-interval 10` | (na interface) Intervalo dos pacotes Hello em segundos |
| `ip ospf dead-interval 40` | (na interface) Tempo sem Hello para declarar o vizinho morto |
| `ip ospf 10 area 0` | (na interface) Ativa o OSPF direto na porta, sem usar `network` |
| `clear ip ospf process` | Reinicia o processo (pede confirmação `y`) |

**Máscara curinga** é a máscara de sub-rede invertida (255.255.255.255 menos a máscara).

| Prefixo | Máscara | Curinga |
| --- | --- | --- |
| /24 | 255.255.255.0 | 0.0.0.255 |
| /25 | 255.255.255.128 | 0.0.0.127 |
| /26 | 255.255.255.192 | 0.0.0.63 |
| /27 | 255.255.255.224 | 0.0.0.31 |
| /28 | 255.255.255.240 | 0.0.0.15 |
| /30 | 255.255.255.252 | 0.0.0.3 |

**Estados de vizinhança [[Interconexão de Redes - revisão de roteamento Cisco|OSPF]]** (em `show ip ospf neighbor`):

| Estado | Significado |
| --- | --- |
| `DOWN` | Nenhum Hello recebido |
| `INIT` | Recebeu Hello do vizinho, mas ele ainda não viu o seu; costuma indicar máscara ou ACL errada |
| `2WAY` | Comunicação bidirecional; entre dois `DROTHER` em rede multiacesso este é o estado normal |
| `EXSTART` / `EXCHANGE` / `LOADING` | Trocando bancos de dados; ficar preso aqui sugere MTU diferente |
| `FULL` | Adjacência completa e bancos sincronizados |

### RIP v2

| Comando | O que faz |
| --- | --- |
| `router rip` | Entra no processo RIP |
| `version 2` | Usa RIPv2 (com máscara e multicast) |
| `no auto-summary` | Impede o resumo automático em fronteiras de classe |
| `network 192.168.1.0` | Anuncia a rede (sem máscara; o RIP usa a classe) |
| `passive-interface g0/0` | Não envia atualizações pela porta |
| `default-information originate` | Propaga a rota padrão |
| `no router rip` | Remove o RIP (útil antes de trocar para OSPF) |

### EIGRP

| Comando | O que faz |
| --- | --- |
| `router eigrp 100` | Cria o processo; o número (AS) deve ser igual entre vizinhos |
| `eigrp router-id 1.1.1.1` | Define o identificador do roteador |
| `network 192.168.1.0 0.0.0.255` | Anuncia a rede usando máscara curinga |
| `no auto-summary` | Desliga o resumo automático (necessário em IOS mais antigos) |
| `passive-interface g0/0` | Não forma vizinhança pela porta |
| `show ip eigrp neighbors` | Lista os vizinhos |
| `show ip eigrp topology` | Mostra a tabela de topologia (rotas sucessoras e viáveis) |

### Exemplo: OSPF em um roteador

```text
R1(config)# router ospf 10
R1(config-router)# router-id 1.1.1.1
R1(config-router)# network 192.168.1.0 0.0.0.127 area 0
R1(config-router)# network 192.168.1.208 0.0.0.3 area 0
R1(config-router)# passive-interface g0/0
R1(config-router)# end
R1# show ip ospf neighbor
R1# show ip route ospf
```

## 7. DHCP, NAT e ACL

Serviços que o roteador presta à rede: entregar IPs ([[DHCP]]), traduzir endereços privados para públicos (NAT) e filtrar tráfego (ACL).

### DHCP

| Comando | O que faz |
| --- | --- |
| `ip dhcp excluded-address 192.168.1.1 192.168.1.10` | Reserva uma faixa que o servidor nunca entrega (gateway, servidores); rodar **antes** de criar o pool |
| `ip dhcp pool VENDAS` | Cria o pool e entra em `(dhcp-config)#` |
| `network 192.168.1.0 255.255.255.128` | Rede e máscara que o pool distribui |
| `default-router 192.168.1.1` | Gateway entregue aos clientes |
| `dns-server 8.8.8.8` | DNS entregue aos clientes |
| `domain-name lab.local` | Domínio entregue aos clientes |
| `lease 7` | Tempo de concessão em dias |
| `ip helper-address 10.0.0.10` | (na interface da LAN) Encaminha pedidos DHCP para um servidor em outra rede (relay) |
| `service dhcp` / `no service dhcp` | Liga ou desliga o serviço DHCP |
| `show ip dhcp binding` | IPs entregues e MAC de cada cliente |
| `show ip dhcp pool` | Faixa e uso do pool |
| `show ip dhcp conflict` | Endereços em conflito detectados |
| `clear ip dhcp binding *` | Apaga todas as concessões |

### NAT / PAT

| Comando | O que faz |
| --- | --- |
| `ip nat inside` | (na interface) Marca a porta voltada para a rede interna |
| `ip nat outside` | (na interface) Marca a porta voltada para a Internet |
| `access-list 1 permit 192.168.1.0 0.0.0.255` | Define quais origens internas podem ser traduzidas |
| `ip nat inside source list 1 interface g0/1 overload` | PAT: muitos hosts internos compartilham o IP da porta g0/1 |
| `ip nat pool PUBLICO 203.0.113.10 203.0.113.20 netmask 255.255.255.0` | Cria um grupo de IPs públicos |
| `ip nat inside source list 1 pool PUBLICO overload` | PAT usando o pool |
| `ip nat inside source static 192.168.1.10 203.0.113.10` | NAT estático: um servidor interno sempre aparece com o mesmo IP público |
| `show ip nat translations` | Traduções ativas |
| `show ip nat statistics` | Contadores e interfaces inside/outside |
| `clear ip nat translation *` | Apaga as traduções dinâmicas |

### ACL (listas de controle de acesso)

| Comando | O que faz |
| --- | --- |
| `access-list 10 permit 192.168.1.0 0.0.0.255` | ACL padrão numerada (1-99): filtra só pelo IP de origem |
| `access-list 110 permit tcp 192.168.1.0 0.0.0.127 any eq 80` | ACL estendida numerada (100-199): origem, destino, protocolo e porta |
| `ip access-list standard NOME` | Cria uma ACL padrão nomeada |
| `ip access-list extended NOME` | Cria uma ACL estendida nomeada |
| `permit ...` / `deny ...` | Regras dentro da ACL nomeada |
| `remark texto` | Comentário dentro da ACL |
| `ip access-group NOME in` | (na interface) Aplica a ACL na entrada (`in`) ou saída (`out`) |
| `access-class 10 in` | (na linha VTY) Aplica a ACL ao acesso remoto |
| `show access-lists` | Todas as ACLs com contador de acertos |
| `show ip interface g0/0 \| include access list` | Mostra qual ACL está aplicada na porta |
| `clear access-list counters` | Zera os contadores de acertos |
| `no access-list 10` | Apaga a ACL numerada inteira |

Regras de ouro das ACLs:

1. As regras são lidas de cima para baixo e a primeira que casa vale.
2. Existe um `deny any` implícito no final; sem ao menos um `permit`, tudo é bloqueado.
3. ACL padrão vai perto do destino; ACL estendida vai perto da origem.
4. Em ACL nomeada dá para apagar uma linha pelo número (`no 20`) ou inserir outra (`15 permit ...`) sem refazer a lista.

```text
R1(config)# ip access-list extended BLOQUEIA-FIN
R1(config-ext-nacl)# remark Vendas nao acessa Financeiro
R1(config-ext-nacl)# deny ip 192.168.1.0 0.0.0.127 192.168.1.128 0.0.0.63
R1(config-ext-nacl)# permit ip any any
R1(config-ext-nacl)# exit
R1(config)# interface g0/0
R1(config-if)# ip access-group BLOQUEIA-FIN in
```

## 8. VLANs (router-on-a-stick), CDP/LLDP, NTP e logging

O roteador não cria VLANs, mas roteia entre elas usando uma subinterface por VLAN sobre um único enlace trunk com o switch.

### Roteamento entre VLANs (router-on-a-stick)

| Comando | O que faz |
| --- | --- |
| `interface g0/0` + `no shutdown` | Liga a porta física, **sem IP** |
| `interface g0/0.10` | Cria a subinterface da VLAN 10 (o número depois do ponto é só um rótulo; use o mesmo da VLAN) |
| `encapsulation dot1Q 10` | Associa a subinterface à VLAN 10 (802.1Q) |
| `encapsulation dot1Q 99 native` | Marca a VLAN nativa, quando houver |
| `ip address 192.168.10.1 255.255.255.0` | Gateway da VLAN 10 |
| `show ip interface brief` | Confere se as subinterfaces estão `up/up` |
| `show vlans` | Mostra as VLANs vistas pelo roteador nas subinterfaces |

No switch, a porta que liga ao roteador precisa estar em trunk: `switchport mode trunk`. Confira com `show interfaces trunk` e `show vlan brief`.

```text
R1(config)# interface g0/0
R1(config-if)# no shutdown
R1(config)# interface g0/0.10
R1(config-subif)# encapsulation dot1Q 10
R1(config-subif)# ip address 192.168.10.1 255.255.255.0
R1(config)# interface g0/0.20
R1(config-subif)# encapsulation dot1Q 20
R1(config-subif)# ip address 192.168.20.1 255.255.255.0
```

### Descoberta de vizinhos (CDP e LLDP)

| Comando | O que faz |
| --- | --- |
| `show cdp neighbors` | Lista equipamentos Cisco ligados diretamente: nome, porta local, porta remota e modelo |
| `show cdp neighbors detail` | Acrescenta IP e versão do IOS do vizinho |
| `cdp run` / `no cdp run` | Liga ou desliga o CDP no equipamento todo |
| `no cdp enable` | (na interface) Desliga o CDP só naquela porta (útil em portas voltadas à Internet) |
| `lldp run` | Liga o LLDP, protocolo aberto que funciona com outros fabricantes |
| `show lldp neighbors` | Lista os vizinhos descobertos por LLDP |

### Hora (NTP)

| Comando | O que faz |
| --- | --- |
| `ntp server 10.0.0.1` | Sincroniza o relógio com um servidor NTP |
| `ntp master 3` | Faz do roteador uma fonte de hora (estrato 3), comum em laboratório |
| `clock timezone BRT -3` | Define o fuso horário (Brasil, UTC-3) |
| `show ntp status` | Mostra se está sincronizado e o estrato |
| `show ntp associations` | Lista os servidores NTP configurados |

### Logs (syslog)

| Comando | O que faz |
| --- | --- |
| `logging buffered 16384` | Guarda logs na memória (16 KB), consultáveis com `show logging` |
| `logging host 10.0.0.50` | Envia os logs a um servidor syslog |
| `logging trap informational` | Nível mínimo enviado ao servidor (0 emergência até 7 debug) |
| `logging console warnings` | Nível exibido no console |
| `terminal monitor` | Mostra logs e `debug` na sessão SSH/Telnet atual |
| `clear logging` | Apaga o buffer de logs |

## 9. Diagnóstico: ping, traceroute, debug e clear

Estes comandos rodam no modo `Router#` e servem para testar o caminho, observar o que o roteador está fazendo e limpar contadores ou estados.

### Teste de conectividade

| Comando | O que faz |
| --- | --- |
| `ping 192.168.1.130` | Envia 5 pacotes ICMP ao destino |
| `ping 192.168.1.130 source g0/0` | Faz o ping saindo com o IP da porta indicada (testa o retorno da rota) |
| `ping 192.168.1.130 repeat 100 size 1400` | Ping longo, com pacotes grandes (testa MTU e perdas) |
| `ping` (sem argumentos) | Modo estendido: pergunta destino, origem, repetições e tamanho |
| `traceroute 192.168.1.130` | Mostra cada roteador no caminho até o destino (no Windows é `tracert`) |
| `telnet 10.0.0.2` | Abre sessão Telnet para outro equipamento |
| `ssh -l admin 10.0.0.2` | Abre sessão SSH com o usuário `admin` |
| Ctrl+Shift+6, depois `x` | Suspende a sessão remota e volta ao roteador local |
| `show sessions` | Lista as sessões suspensas |
| `resume 1` | Volta à sessão número 1 |
| `disconnect 1` | Encerra a sessão número 1 |

**Símbolos do ping:**

| Símbolo | Significado |
| --- | --- |
| `!` | Resposta recebida |
| `.` | Tempo esgotado (sem resposta, ou o primeiro pacote perdido na resolução ARP) |
| `U` | Destino inalcançável: algum roteador no caminho não tem rota |
| `?` | Resposta desconhecida |
| `&` | TTL expirou (possível loop de roteamento) |

### Debug (use com cuidado)

O `debug` consome CPU e pode travar um roteador em produção. Ative por pouco tempo e desligue logo.

| Comando | O que faz |
| --- | --- |
| `debug ip ospf adj` | Mostra a formação de adjacências OSPF |
| `debug ip ospf events` | Mostra eventos gerais do OSPF |
| `debug ip routing` | Mostra rotas entrando e saindo da tabela |
| `debug ip icmp` | Mostra pacotes ICMP que o roteador envia e recebe |
| `debug ip nat` | Mostra traduções de NAT em tempo real |
| `show debugging` | Lista os debugs ativos |
| `undebug all` (ou `no debug all`) | Desliga todos os debugs |
| `terminal monitor` | Faz a saída do debug aparecer na sessão SSH/Telnet (no console aparece por padrão) |

### Clear (limpar estados e contadores)

| Comando | O que faz |
| --- | --- |
| `clear ip route *` | Apaga a tabela de rotas para ser reconstruída |
| `clear ip ospf process` | Reinicia o OSPF (aplica novo `router-id`) |
| `clear arp-cache` | Apaga a tabela ARP |
| `clear counters g0/0` | Zera os contadores da interface (para medir erros novos) |
| `clear ip nat translation *` | Apaga as traduções de NAT dinâmicas |
| `clear ip dhcp binding *` | Apaga as concessões DHCP |
| `clear line vty 0` | Derruba a sessão remota da linha VTY 0 |
| `clear access-list counters` | Zera os contadores das ACLs |

### Coleta para suporte

| Comando | O que faz |
| --- | --- |
| `show tech-support` | Reúne um grande relatório do equipamento (use `terminal length 0` e registre a saída em arquivo) |
| `show logging` | Mensagens recentes de erro e mudança de estado |
| `show interfaces g0/0 \| include errors\|CRC\|collisions` | Filtra só os contadores de erro da porta |

## 10. Salvar, backup, reinício e recuperação

O que você digita vale só na RAM (`running-config`) até ser salvo; se o roteador reiniciar sem salvar, as mudanças somem.

| Memória | Guarda | Apaga ao reiniciar? |
| --- | --- | --- |
| RAM | `running-config`, tabela de rotas, ARP | Sim |
| NVRAM | `startup-config` | Não |
| Flash | Imagem do IOS e arquivos | Não |
| ROM | Bootstrap, POST e ROMMON | Não |

### Salvar e fazer backup

| Comando | O que faz |
| --- | --- |
| `copy running-config startup-config` (`copy run start`) | Salva a configuração atual na NVRAM |
| `write memory` (`wr`) | Atalho antigo para o mesmo efeito |
| `copy running-config tftp:` | Envia a configuração para um servidor TFTP (pergunta IP e nome do arquivo) |
| `copy startup-config tftp:` | Faz backup da configuração salva |
| `copy tftp: running-config` | Traz configuração do TFTP; ela é **mesclada** com a atual, não substitui |
| `copy tftp: startup-config` | Traz configuração do TFTP para a NVRAM (vale após `reload`) |
| `copy flash: tftp:` | Faz backup da imagem do IOS |
| `copy tftp: flash:` | Instala uma imagem do IOS na flash |
| `show running-config \| redirect flash:backup.txt` | Grava a saída em um arquivo local |

### Arquivos

| Comando | O que faz |
| --- | --- |
| `dir flash:` | Lista arquivos e espaço livre na flash |
| `show file systems` | Lista os sistemas de arquivos disponíveis |
| `more flash:backup.txt` | Lê um arquivo de texto |
| `delete flash:arquivo` | Apaga um arquivo |
| `verify /md5 flash:imagem.bin` | Confere a integridade de uma imagem |
| `boot system flash:imagem.bin` | (no `(config)#`) Define qual imagem iniciar |

### Reiniciar e apagar

| Comando | O que faz |
| --- | --- |
| `reload` | Reinicia o roteador (pergunta se deseja salvar) |
| `reload in 10` | Agenda reinício em 10 minutos, útil para mudanças arriscadas de acesso remoto |
| `reload cancel` | Cancela o reinício agendado |
| `erase startup-config` (ou `write erase`) | Apaga a configuração salva; depois, `reload` deixa o roteador "zerado" |

### Recuperação de senha (roteador próprio, com acesso físico)

| Passo | Comando / ação |
| --- | --- |
| 1 | Reinicie e pressione Ctrl+Break nos primeiros segundos para entrar no ROMMON (`rommon 1 >`) |
| 2 | `confreg 0x2142` faz o roteador ignorar a configuração salva |
| 3 | `reset` |
| 4 | Responda `no` ao assistente de configuração inicial e entre em `enable` |
| 5 | `copy startup-config running-config` carrega a configuração antiga |
| 6 | Defina a nova senha com `enable secret NOVA` e ligue as interfaces com `no shutdown`, se estiverem desligadas |
| 7 | `config-register 0x2102` volta ao registro normal |
| 8 | `copy running-config startup-config` salva |

O `config-register` atual aparece no fim da saída de `show version`.

## 11. Roteiro de troubleshooting do dia a dia

A regra é investigar de baixo para cima: cabo e porta, depois IP, depois rotas, depois serviços. Cada passo descarta uma camada.

1. `show ip interface brief`: as portas envolvidas estão `up/up`? Se não, pare aqui e resolva a camada 1 ou 2.
2. `show interfaces g0/0`: há erros de entrada (`CRC`, `input errors`), colisões ou duplex divergente?
3. `ping` ao vizinho direto: o enlace funciona e os IPs e máscaras estão na mesma sub-rede?
4. `show ip route`: existe rota para o destino **e** rota de volta no outro roteador?
5. `show ip protocols` e `show ip ospf neighbor`: o protocolo anuncia as redes certas e os vizinhos estão em `FULL`?
6. `show access-lists` e `show ip interface g0/0`: alguma ACL está bloqueando e contando acertos?
7. `show ip nat translations`: o NAT está traduzindo (quando há saída para a Internet)?
8. `traceroute destino`: em qual salto o caminho para?
9. `show running-config \| section <tema>`: a configuração bate com o planejado?
10. `show logging`: o roteador registrou alguma queda de interface ou vizinhança?

### Sintoma → onde olhar

| Sintoma | Comandos | O que procurar |
| --- | --- | --- |
| PC não recebe IP | `show ip dhcp pool`, `show ip dhcp binding`, `show ip interface brief` | Pool esgotado, `excluded-address` errado, falta de `ip helper-address`, porta `down` |
| Ping funciona na própria LAN, mas não em outra rede | `show ip route`, `show ip protocols` | Falta de rota, de ida ou de volta; gateway ou máscara errados no PC |
| Vizinho OSPF não sobe | `show ip ospf interface`, `show ip ospf neighbor`, `debug ip ospf adj` | Hello/dead diferentes, área ou máscara diferentes, `passive-interface` em porta de enlace, MTU diferente |
| Rota da LAN não aparece nos outros roteadores | `show ip protocols`, `show running-config \| section ospf` | `network` com curinga errada, interface não incluída |
| Sem Internet, mas LAN funciona | `show ip route static`, `show ip nat translations`, `show ip nat statistics` | Rota padrão ausente, `inside`/`outside` invertidos, ACL do NAT errada |
| Lentidão no enlace | `show interfaces`, `show processes cpu` | Erros, `duplex mismatch`, CPU alta |
| SSH não conecta | `show ip ssh`, `show running-config \| section vty` | Faltam `crypto key`, `transport input ssh`, `login local` ou `access-class` bloqueia o IP |
| Configuração sumiu após reiniciar | `show startup-config`, `show version` | Faltou `copy run start`; `config-register` em `0x2142` |

### Comandos equivalentes no Windows (PCs de teste)

| Comando | O que faz |
| --- | --- |
| `ipconfig /all` | IP, máscara, gateway, DNS e se veio por DHCP |
| `ipconfig /release` e `/renew` | Libera e pede novo IP ao DHCP |
| `ping 192.168.1.1` | Testa o gateway; depois teste hosts de outras redes |
| `tracert 192.168.1.130` | Mostra o caminho salto a salto |
| `arp -a` | Tabela ARP do PC |

## Ligações

- Área: [[Redes]]
- [[Interconexão de Redes - revisão de roteamento Cisco]]
- [[Netmiko]]
- [[DHCP]]
- [[Packet Tracer no Distrobox]]
