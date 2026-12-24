---
tipo: nota
area: redes
status: rascunho
criado: 2026-12-11
revisar_em:
tags:
  - cisco
  - roteamento
  - ospf
  - rip
---
# Interconexão de Redes: revisão de roteamento Cisco

*Prova prática no Packet Tracer (11/12) · consulta ao caderno, sem internet · sem VLAN. Este guia reorganiza e corrige o rascunho original e usa um único cenário de exemplo, do início ao fim.*

## 1. O que a prova cobra

A prova é uma atividade prática no Packet Tracer. Você recebe uma topologia com roteadores, switches e PCs e precisa configurar os roteadores para que todas as redes se comuniquem, em [[IPv4]] e em [[IPv6]]. O critério final é objetivo: os pings ponta a ponta funcionam.

Entra na prova:

- Rotas estáticas IPv4 e IPv6, incluindo a rota padrão.
- RIP versão 2 (IPv4) e RIPng (o RIP do IPv6).
- OSPF para IPv4 (OSPFv2), em área única (área 0).
- As “configs de sempre”: `enable`, `configure terminal`, `hostname`, `ipv6 unicast-routing`, endereços nas interfaces e `no shutdown`.

Fica de fora: VLAN (o professor avisou que não cai), camada física, OSPFv3, EIGRP e BGP. O BGP só aparece como o protocolo de roteamento externo, em nível de conceito.

## 2. As 10 regras de ouro

Se der tempo de revisar uma única coisa, revise esta lista. Cada regra evita um erro que derruba pings na prática.

1. **Toda interface precisa de `no shutdown`.** Interfaces de roteador Cisco nascem desligadas; sem esse comando, nada funciona.
2. **IPv6 exige `ipv6 unicast-routing` no modo global, em cada roteador.** Sem ele, o roteador só age como host IPv6: não encaminha pacotes nem participa de roteamento.
3. **Todo IPv4 acompanha uma máscara e todo IPv6 acompanha um /prefixo.** Em `ipv6 route`, o prefixo vai junto do endereço (`2001:DB8:A:3::/64`), sem máscara separada.
4. **Rota estática = destino + máscara + próximo salto.** O próximo salto é o IP do roteador vizinho, nunca o IP da sua própria interface.
5. **A ida e a volta precisam existir.** O ping só funciona se o pacote chega e a resposta consegue voltar. Cada roteador precisa conhecer todas as redes remotas.
6. **O `network` do RIP e do OSPF seleciona interfaces locais.** Ele não “anuncia uma rota remota” e não filtra destinos: as interfaces escolhidas passam a falar o protocolo e suas sub-redes passam a ser anunciadas.
7. **RIPv2 pede `version 2` e `network` com a rede classful** (por exemplo, `10.0.0.0`). Acrescente `no auto-summary`.
8. **OSPF usa máscara curinga (a máscara invertida) e `area 0` em todos os roteadores.**
9. **RIPng não tem `network`.** Ele é ativado dentro de cada interface, com `ipv6 rip NOME enable`.
10. **Salve tudo:** `copy running-config startup-config` em cada roteador e salve o arquivo `.pkt` no fim.

## 3. Como o roteador pensa (base teórica em um minuto)

**Tabela de roteamento.** Ao receber um pacote, o roteador olha apenas a parte de rede do IP de destino e procura na tabela a entrada que combina. Se várias combinam, vence a mais específica, a de maior prefixo (*longest prefix match*). Se nenhuma combina e não existe rota padrão, o pacote é descartado e o remetente recebe “Destination host unreachable”.

**De onde vêm as rotas:**

- **Conectada (`C` e `L`):** criada automaticamente quando uma interface com IP fica ativa.
- **Estática (`S`):** configurada à mão pelo administrador. É fixa e não se adapta a falhas.
- **Padrão (`0.0.0.0/0` ou `::/0`):** o “caminho de último recurso”, usado para tudo que não está na tabela. Normalmente aponta para a Internet.
- **Dinâmica (`R` para RIP, `O` para OSPF):** aprendida por protocolos. Os roteadores conversam entre si e recalculam caminhos se um enlace cai.

**Quem ganha uma disputa.** Para a mesma rede, o roteador instala a origem com menor **distância administrativa (AD)**. Dentro de um mesmo protocolo, vence a menor **métrica**.

| Origem da rota | AD |
| --- | --- |
| Conectada | 0 |
| Estática | 1 |
| OSPF | 110 |
| RIP e RIPng | 120 |

Na tabela de roteamento, `[AD/métrica]` mostra os dois valores. No RIP a métrica é o número de saltos (máximo 15; 16 significa inalcançável). No OSPF é o custo, calculado a partir da largura de banda do enlace.

**Estático ou dinâmico?** Estático para redes pequenas e simples: não consome CPU nem banda com mensagens de controle. Dinâmico para redes maiores, onde manter rotas à mão é inviável e a rede precisa reagir sozinha a falhas. Reduzir o intervalo de teste dos enlaces deixa a rede mais rápida para perceber quedas, mas aumenta o tráfego de controle; vale reduzir só em meios instáveis, como rádio.

**O que muda a cada salto.** Cada roteador descarta o quadro que chegou e monta um novo: os endereços MAC de origem e destino mudam a cada salto, enquanto os endereços IP de origem e destino continuam os mesmos de ponta a ponta. O encapsulamento segue a ordem segmento (transporte: portas) → pacote (rede: IPs e TTL) → quadro (enlace: MACs e FCS). Redes diferentes só se comunicam por intermédio de um roteador com rota configurada.

## 4. Cenário de referência

Todos os exemplos usam a mesma topologia: três roteadores em linha (R1 – R2 – R3), uma LAN em R1, uma LAN em R3 e o roteador de borda R3 ligado ao provedor (ISP). R2 é só de trânsito. Os enlaces entre roteadores usam redes /30 em IPv4 e /64 em IPv6. São quatro redes internas: LAN1, enlace R1–R2, enlace R2–R3 e LAN3.

| Roteador | Interface | Liga a | IPv4 | IPv6 |
| --- | --- | --- | --- | --- |
| R1 | G0/0 | LAN1 | 192.168.1.1/24 | 2001:DB8:A:1::1/64 |
| R1 | G0/1 | R2 | 10.0.12.1/30 | 2001:DB8:A:12::1/64 |
| R2 | G0/0 | R1 | 10.0.12.2/30 | 2001:DB8:A:12::2/64 |
| R2 | G0/1 | R3 | 10.0.23.1/30 | 2001:DB8:A:23::1/64 |
| R3 | G0/0 | R2 | 10.0.23.2/30 | 2001:DB8:A:23::2/64 |
| R3 | G0/1 | LAN3 | 192.168.3.1/24 | 2001:DB8:A:3::1/64 |
| R3 | G0/2 | ISP | 203.0.113.1/30 | 2001:DB8:A:FF::1/64 |

O ISP usa `203.0.113.2` e `2001:DB8:A:FF::2` (você não configura o ISP). PC1, na LAN1: `192.168.1.10/24`, gateway `192.168.1.1`, IPv6 `2001:DB8:A:1::10/64`, gateway IPv6 `2001:DB8:A:1::1`. PC3, na LAN3: `192.168.3.10/24`, gateway `192.168.3.1`, IPv6 `2001:DB8:A:3::10/64`, gateway IPv6 `2001:DB8:A:3::1`.

Na prova, os nomes de porta e os endereços serão outros, mas o método é idêntico. O roteador 2911 do Packet Tracer tem três portas Gigabit; o 1941 tem duas.

## 5. Fluxo de trabalho na prova

A ordem abaixo evita retrabalho. Cada etapa isola um tipo de erro, então, quando algo falha, você já sabe onde procurar.

1. **Montar a topologia.** Use o cabo automático (o raio) ou lembre a regra: equipamentos iguais ou de camadas parecidas usam cabo cruzado (roteador–roteador, roteador–PC); roteador–switch e switch–PC usam cabo direto.
2. **Fazer a tabela de endereçamento no papel:** rede, máscara e IP de cada interface. Quase todo erro de prova nasce de um IP trocado.
3. **Configurar os PCs:** IP, máscara e gateway padrão (mais IPv6 e gateway IPv6, se pedido). O gateway é o IP da interface do roteador na LAN do PC. Com `ipv6 unicast-routing` ativo no roteador, um PC em IPv6 automático recebe prefixo e gateway por Router Advertisement.
4. **Configuração base em cada roteador:** hostname, `ipv6 unicast-routing`, interfaces e `no shutdown`.
5. **Testar o que está conectado:** ping entre vizinhos diretos. Se falha aqui, o problema é cabo, IP ou interface, não roteamento.
6. **Configurar o roteamento pedido:** estático, RIP, RIPng ou OSPF.
7. **Verificar:** `show ip route`, `show ipv6 route`, ping de PC a PC (`ping 192.168.3.10`) e `tracert` no PC.
8. **Salvar:** `copy running-config startup-config` em cada roteador e salvar o arquivo `.pkt`.

## 6. Fase 1 — Configuração base (as “configs de sempre”)

Antes de qualquer protocolo, o roteador precisa de interfaces ativas com endereço. A ordem é sempre a mesma: entrar no modo de configuração, dar nome ao roteador, habilitar o IPv6 e configurar cada interface.

**Em que modo estou?** O prompt responde:

| Prompt | Modo | Como chegar |
| --- | --- | --- |
| `Router>` | Usuário | Ao abrir a CLI |
| `Router#` | Privilegiado | `enable` |
| `Router(config)#` | Configuração global | `configure terminal` (ou `conf t`) |
| `R1(config-if)#` | Interface | `interface g0/0` |
| `R1(config-router)#` | Processo RIP ou OSPF | `router rip` ou `router ospf 1` |
| `R1(config-rtr)#` | Processo RIPng | `ipv6 router rip NOME` |

Atalhos que economizam tempo: `exit` sobe um nível; `end` volta direto ao `#`; `do show ip route` executa um comando `show` sem sair do modo de configuração; `no` na frente de qualquer comando o desfaz; `?` lista as opções; Tab completa; abreviações valem (`int g0/0`, `sh ip int br`). Se o Packet Tracer perguntar “Continue with configuration dialog?”, responda `no`.

Sequência completa de R1, com os prompts:

```text
Router> enable
Router# configure terminal
Router(config)# hostname R1
R1(config)# no ip domain-lookup
R1(config)# ipv6 unicast-routing
R1(config)# interface GigabitEthernet0/0
R1(config-if)# description LAN1
R1(config-if)# ip address 192.168.1.1 255.255.255.0
R1(config-if)# ipv6 address 2001:DB8:A:1::1/64
R1(config-if)# no shutdown
R1(config-if)# interface GigabitEthernet0/1
R1(config-if)# description Enlace para R2
R1(config-if)# ip address 10.0.12.1 255.255.255.252
R1(config-if)# ipv6 address 2001:DB8:A:12::1/64
R1(config-if)# no shutdown
R1(config-if)# end
```

**Por que cada comando existe:**

- `enable` sai do modo usuário (`>`) para o privilegiado (`#`); `configure terminal` abre a configuração global.
- `hostname` identifica o equipamento e evita configurar o roteador errado.
- `no ip domain-lookup` (opcional) impede que o roteador trave tentando resolver como nome um comando digitado errado.
- `ipv6 unicast-routing` é a diferença arquitetural crítica: no IOS o encaminhamento IPv4 já vem ativo, mas o IPv6 só opera como host até este comando. Ele habilita o encaminhamento de pacotes IPv6 e o envio de *Router Advertisements*.
- `ip address` atribui IP e máscara e insere na tabela as rotas conectada (`C`) e local (`L`).
- `ipv6 address` atribui o endereço global e gera sozinho o endereço *link-local* (`FE80::`), base do roteamento dinâmico IPv6. Para um link-local fácil de ler: `ipv6 address FE80::1 link-local`.
- `no shutdown` liga a interface (camadas 1 e 2). Os roteadores Cisco entregam as interfaces desligadas por segurança.

Configuração base de R2 e R3 (mesma lógica, outros endereços):

```text
! ===== R2 =====
enable
configure terminal
hostname R2
no ip domain-lookup
ipv6 unicast-routing
interface GigabitEthernet0/0
 description Enlace para R1
 ip address 10.0.12.2 255.255.255.252
 ipv6 address 2001:DB8:A:12::2/64
 no shutdown
interface GigabitEthernet0/1
 description Enlace para R3
 ip address 10.0.23.1 255.255.255.252
 ipv6 address 2001:DB8:A:23::1/64
 no shutdown
end

! ===== R3 =====
enable
configure terminal
hostname R3
no ip domain-lookup
ipv6 unicast-routing
interface GigabitEthernet0/0
 description Enlace para R2
 ip address 10.0.23.2 255.255.255.252
 ipv6 address 2001:DB8:A:23::2/64
 no shutdown
interface GigabitEthernet0/1
 description LAN3
 ip address 192.168.3.1 255.255.255.0
 ipv6 address 2001:DB8:A:3::1/64
 no shutdown
interface GigabitEthernet0/2
 description Enlace para o ISP
 ip address 203.0.113.1 255.255.255.252
 ipv6 address 2001:DB8:A:FF::1/64
 no shutdown
end
```

**Se o enunciado pedir algo a mais** (extras comuns de laboratório):

```text
enable secret cisco
line console 0
 password cisco
 login
line vty 0 4
 password cisco
 login
service password-encryption
banner motd #Acesso restrito#
```

**Se o enlace entre roteadores for serial,** um dos lados é o DCE e precisa gerar o clock:

```text
interface Serial0/0/0
 ip address 10.0.99.1 255.255.255.252
 clock rate 64000
 no shutdown
```

Para saber qual lado é o DCE, use `show controllers serial 0/0/0`.

**Como conferir a base.** `show ip interface brief` e `show ipv6 interface brief` mostram o estado de cada porta. O ideal é `up/up`. Se aparecer `administratively down`, faltou `no shutdown`. Se aparecer `up/down` ou `down/down`, o problema é cabo, porta ou a outra ponta desligada. O segundo comando também mostra o endereço link-local `FE80::` gerado em cada interface.

## 7. Fase 2 — Rotas estáticas (IPv4 e IPv6)

**Lógica.** Você diz ao roteador: “para chegar à rede X, entregue ao vizinho Y”. Y é o **próximo salto**: o IP, na rede que os dois têm em comum, do roteador do outro lado do enlace. Por isso o próximo salto precisa estar numa rede diretamente conectada ao roteador que você está configurando.

```text
ip route <rede_destino> <máscara> <ip_próximo_salto>
ipv6 route <prefixo_destino>/<tamanho> <ipv6_próximo_salto>
```

Exemplo em R1: `ip route 192.168.3.0 255.255.255.0 10.0.12.2` (“para a LAN3, mande para R2”). No IPv4 a máscara vai por extenso (`255.255.255.0`), nunca como `/24`. No IPv6 o `/64` vem colado ao prefixo.

**Quantas rotas configurar?** Para cada roteador, liste todas as redes da topologia e risque as que estão diretamente conectadas a ele. Cada rede que sobra precisa de uma rota estática (ou de uma rota padrão que a cubra). No cenário são 4 redes internas e cada roteador tem 2 conectadas, então cada um precisa de 2 rotas por família de endereços.

| Roteador | Rede remota | Próximo salto |
| --- | --- | --- |
| R1 | 10.0.23.0/30 e 192.168.3.0/24 | 10.0.12.2 (R2) |
| R2 | 192.168.1.0/24 | 10.0.12.1 (R1) |
| R2 | 192.168.3.0/24 | 10.0.23.2 (R3) |
| R3 | 192.168.1.0/24 e 10.0.12.0/30 | 10.0.23.1 (R2) |

Scripts IPv4:

```text
! ===== R1 =====
ip route 10.0.23.0 255.255.255.252 10.0.12.2
ip route 192.168.3.0 255.255.255.0 10.0.12.2

! ===== R2 =====
ip route 192.168.1.0 255.255.255.0 10.0.12.1
ip route 192.168.3.0 255.255.255.0 10.0.23.2

! ===== R3 =====
ip route 192.168.1.0 255.255.255.0 10.0.23.1
ip route 10.0.12.0 255.255.255.252 10.0.23.1
```

Scripts IPv6 (mesma lógica; lembre que `ipv6 unicast-routing` precisa estar ativo):

```text
! ===== R1 =====
ipv6 route 2001:DB8:A:23::/64 2001:DB8:A:12::2
ipv6 route 2001:DB8:A:3::/64 2001:DB8:A:12::2

! ===== R2 =====
ipv6 route 2001:DB8:A:1::/64 2001:DB8:A:12::1
ipv6 route 2001:DB8:A:3::/64 2001:DB8:A:23::2

! ===== R3 =====
ipv6 route 2001:DB8:A:1::/64 2001:DB8:A:23::1
ipv6 route 2001:DB8:A:12::/64 2001:DB8:A:23::1
```

**Rota padrão.** É uma rota estática para “qualquer destino”: `0.0.0.0 0.0.0.0` no IPv4 e `::/0` no IPv6. O roteador de borda aponta para o ISP; os demais apontam para o vizinho que fica na direção da Internet.

```text
! R3 (borda, sai para o ISP)
ip route 0.0.0.0 0.0.0.0 203.0.113.2
ipv6 route ::/0 2001:DB8:A:FF::2

! R2 (a Internet fica na direção de R3)
ip route 0.0.0.0 0.0.0.0 10.0.23.2
ipv6 route ::/0 2001:DB8:A:23::2

! R1 (a Internet fica na direção de R2)
ip route 0.0.0.0 0.0.0.0 10.0.12.2
ipv6 route ::/0 2001:DB8:A:12::2
```

Um roteador de ponta (*stub*), como R1, tem uma única saída. Nele, uma rota padrão substitui a lista de redes remotas. Se o enunciado pedir rotas para cada rede, configure as específicas; se pedir conectividade com o mínimo de comandos, a padrão resolve.

**Variações que podem aparecer:**

- **Interface de saída em vez de próximo salto:** `ip route 192.168.3.0 255.255.255.0 GigabitEthernet0/1`. Funciona bem em enlaces ponto a ponto. Em Ethernet, prefira o IP do próximo salto, para o roteador não depender de ARP para cada destino.
- **Próximo salto IPv6 link-local:** exige informar a interface: `ipv6 route 2001:DB8:A:3::/64 GigabitEthernet0/1 FE80::2`.
- **Desfazer ou apagar:** repita o comando com `no` na frente: `no ip route 192.168.3.0 255.255.255.0 10.0.12.2`.
- **Rota estática flutuante (backup):** acrescente uma AD maior no fim, por exemplo `ip route 192.168.3.0 255.255.255.0 10.0.12.2 150`. Ela só entra na tabela se a rota principal desaparecer.

**Erros típicos:** escrever `/24` no `ip route`; usar como próximo salto o IP da própria interface ou de uma rede não conectada; esquecer a rota de volta no outro roteador; escrever máscara separada no `ipv6 route`; esquecer `ipv6 unicast-routing`.

**Como verificar.** `show ip route static` e `show ipv6 route static`. Linhas esperadas, em formato simplificado:

```text
S    192.168.3.0/24 [1/0] via 10.0.12.2
S*   0.0.0.0/0 [1/0] via 10.0.12.2
```

`S` é rota estática; `S*` é a estática marcada como candidata a padrão. `[1/0]` é AD 1 e métrica 0.

## 8. Fase 3 — RIPv2 (IPv4, vetor de distância)

**Como funciona.** O RIP é um protocolo de vetor de distância: a cada 30 segundos, cada roteador envia a tabela inteira aos vizinhos diretos, por multicast (`224.0.0.9`, UDP porta 520). Ninguém enxerga a topologia completa; cada um só conhece o que os vizinhos contam (“roteamento por rumor”). A métrica é o número de saltos, o limite é 15 e a AD é 120. Temporizadores padrão: atualização 30 s, rota inválida 180 s, *holddown* 180 s e remoção 240 s.

**v1 contra v2.** A versão 1 é *classful*: não envia máscara nas atualizações, resume sub-redes nos limites das classes A, B e C e usa *broadcast*. A versão 2 é *classless* (suporta VLSM e CIDR), envia a máscara e usa multicast. Com enlaces /30 e sub-redes de tamanhos diferentes, a v1 não funciona direito. Na prova, sempre `version 2`.

**Receita em 4 passos:**

1. `router rip` abre o processo (modo `config-router`).
2. `version 2` escolhe a versão.
3. `no auto-summary` impede o resumo automático de sub-redes para a rede classful. Esse comando não aparece no caderno, mas é prática padrão: sem ele, sub-redes de uma mesma rede classful separadas por outras redes podem sumir da tabela. Digitar nunca atrapalha.
4. `network <rede classful>`, uma linha para cada rede classful que tenha interface sua.

**Atenção ao `network`.** Ele diz ao processo RIP quais interfaces locais participam: as interfaces cujo IP pertence à rede informada passam a enviar e receber atualizações e a ter suas sub-redes anunciadas. O comando aceita apenas a rede classful. `network 10.0.0.0` cobre todas as interfaces 10.x.x.x (os dois enlaces /30). Se você digitar uma sub-rede (`network 10.0.12.0`), o IOS converte para `10.0.0.0`. Cada rede classful diferente (como `192.168.1.0` e `192.168.3.0`) exige a sua própria linha.

```text
! ===== R1 =====
router rip
 version 2
 no auto-summary
 network 192.168.1.0
 network 10.0.0.0
 passive-interface GigabitEthernet0/0

! ===== R2 =====
router rip
 version 2
 no auto-summary
 network 10.0.0.0

! ===== R3 (borda) =====
ip route 0.0.0.0 0.0.0.0 203.0.113.2
router rip
 version 2
 no auto-summary
 network 10.0.0.0
 network 192.168.3.0
 passive-interface GigabitEthernet0/1
 default-information originate
```

Não há `network 203.0.113.0` em R3 de propósito: o enlace com o provedor não deve falar RIP. O ISP é alcançado pela rota padrão, que o `default-information originate` entrega a R2 e R1.

**Resultado esperado em R1** (`show ip route rip`, formato simplificado):

```text
R    10.0.23.0/30 [120/1] via 10.0.12.2, 00:00:11, GigabitEthernet0/1
R    192.168.3.0/24 [120/2] via 10.0.12.2, 00:00:11, GigabitEthernet0/1
R*   0.0.0.0/0 [120/2] via 10.0.12.2, 00:00:11, GigabitEthernet0/1
```

Leitura: `R` = aprendida por RIP; `120` = AD; o segundo número é a quantidade de saltos (a LAN3 está a 2 saltos de R1); `via` = próximo salto; o relógio é o tempo desde a última atualização (zera a cada 30 s); no fim, a interface de saída.

**Como verificar.** `show ip protocols` mostra a versão, os temporizadores, se o resumo automático está desligado, as redes em `Routing for Networks`, as interfaces passivas e as fontes de informação (vizinhos). `show ip rip database` lista o que o RIP aprendeu. Em último caso, `debug ip rip` mostra as atualizações em tempo real (desligue com `undebug all`).

**Erros típicos:** esquecer `version 2`; esquecer `no auto-summary`; esquecer um `network` (a LAN fica fora e ninguém a enxerga); digitar `network` com a rede errada; deixar `passive-interface` numa interface que liga a outro roteador; usar `default-information originate` sem ter a rota padrão no roteador de borda.

## 9. Fase 4 — RIPng (RIP para IPv6)

**Como funciona.** A lógica é a mesma do RIP (saltos, AD 120, atualização a cada 30 s), mas com multicast `FF02::9` e UDP porta 521. O RIPng usa os endereços *link-local* (`FE80::`) como origem das mensagens e como próximo salto. Por isso, nas tabelas IPv6 dinâmicas, o próximo salto aparece como um `FE80::...`.

**Mudança de paradigma.** No RIPv2 a configuração é orientada a processo (`network`). No RIPng ela é orientada a interface: não existe `network` nem `version`. Você liga cada interface participante a uma instância nomeada do RIPng. O processo nasce automaticamente quando o primeiro comando de interface é digitado.

**Receita:**

1. `ipv6 unicast-routing` no modo global.
2. Em cada interface participante (LANs e enlaces): `ipv6 rip NOME enable`.
3. Opcional: `ipv6 router rip NOME` seguido de `passive-interface <lan>` nas LANs.
4. No roteador de borda: `ipv6 rip NOME default-information originate` na interface voltada para dentro.

O nome do processo é livre e diferencia maiúsculas de minúsculas (por exemplo, `RIPNG` ou `REDE_IPV6`). Ele tem significado local, mas padronize o mesmo em todos os roteadores. Cuidado: se você digitar nomes diferentes em duas interfaces do mesmo roteador, cria dois processos separados.

```text
! ===== R1 =====
ipv6 unicast-routing
interface GigabitEthernet0/0
 ipv6 rip RIPNG enable
interface GigabitEthernet0/1
 ipv6 rip RIPNG enable
ipv6 router rip RIPNG
 passive-interface GigabitEthernet0/0

! ===== R2 =====
ipv6 unicast-routing
interface GigabitEthernet0/0
 ipv6 rip RIPNG enable
interface GigabitEthernet0/1
 ipv6 rip RIPNG enable

! ===== R3 (borda) =====
ipv6 unicast-routing
ipv6 route ::/0 2001:DB8:A:FF::2
interface GigabitEthernet0/0
 ipv6 rip RIPNG enable
 ipv6 rip RIPNG default-information originate
interface GigabitEthernet0/1
 ipv6 rip RIPNG enable
ipv6 router rip RIPNG
 passive-interface GigabitEthernet0/1
```

**Correção em relação ao rascunho.** O `default-information originate` do RIPng é um comando de **interface** e anuncia a rota `::/0` pelas atualizações que saem **daquela interface**. Por isso ele vai na interface voltada para os roteadores internos que devem aprender a rota (aqui, `G0/0` de R3, em direção a R2) e não na interface voltada para o ISP. A interface do ISP (`G0/2`) não participa do RIPng.

**Como verificar.** `show ipv6 route rip` (próximo salto `FE80::...`), `show ipv6 protocols` e `show ipv6 rip database`.

**Erros típicos:** esquecer `ipv6 unicast-routing`; esquecer o `enable` em uma interface (a rede dela não é anunciada); nome de processo digitado de forma diferente na mesma máquina; `passive-interface` numa interface de enlace entre roteadores; esquecer o gateway IPv6 nos PCs.

## 10. Fase 5 — OSPFv2 (IPv4, estado de enlace)

**Como funciona.** No OSPF, cada roteador descreve seus próprios enlaces (os LSAs) e esses anúncios são distribuídos a todos os roteadores da área. Todos montam o mesmo mapa da rede, o banco de dados de estado de enlace (LSDB), e cada um calcula o menor caminho com o algoritmo SPF (Dijkstra). Por isso o OSPF converge mais rápido e escolhe caminhos melhores que o RIP, ao custo de mais CPU e memória. É o padrão de mercado, aceito por todos os fabricantes, e surgiu nos anos 90 com poucas mudanças desde então.

**Ideias do caderno que costumam cair em perguntas teóricas:**

- **Métrica:** custo, baseado na largura de banda (100 Mbps dividido pela banda do enlace, com mínimo 1). Por padrão, Fast Ethernet e Gigabit custam 1; uma serial T1 (1,544 Mbps) custa 64. Dá para personalizar com `ip ospf cost`. O RIP só conta saltos.
- **Áreas:** dividir a rede em áreas reduz o volume de *hello* e de LSAs, porque só os roteadores de borda de área trocam informação entre áreas. A área 0 é o *backbone*. Na prova, tudo é área 0.
- **Tipos de roteador:** interno, de borda de área (ABR), de borda de AS (ASBR) e de backbone. Um sistema autônomo é uma entidade com endereços IP públicos próprios, administrados por ela. Entre sistemas autônomos usa-se o protocolo externo BGP.
- **Quem recebe as atualizações:** no RIP, cada roteador fala só com o vizinho; no OSPF, a informação chega a todos os roteadores da área. Multicast `224.0.0.5` (todos os roteadores OSPF) e `224.0.0.6` (DR e BDR). O OSPF roda direto sobre o IP (protocolo 89), sem TCP nem UDP.
- **Pacotes:** *Hello* (descobre vizinhos e funciona como “ping”, a cada 10 s, com tempo morto de 40 s), *Database Description* (resume o banco), *Link State Request* (pede o que falta), *Link State Update* (envia os LSAs) e *Link State Ack* (confirma).
- **Estados de vizinhança:** Down → Init → 2-Way → ExStart → Exchange → Loading → Full. O objetivo é chegar em Full.
- **DR e BDR:** em segmentos multiacesso (como Ethernet), os roteadores elegem um *Designated Router* (DR), que recebe as atualizações e as redistribui, e um *Backup DR* (BDR), que assume se o DR cair. Vence a maior prioridade (padrão 1; `ip ospf priority` na interface); em empate, o maior *router ID*. A eleição não é preemptiva. O ideal é que o DR seja o roteador mais potente.
- **Router ID:** a identidade do roteador no OSPF. Ordem de escolha: valor configurado com `router-id`; senão, o maior IP de interface loopback; senão, o maior IP de interface ativa.

**Para formar vizinhança, dois roteadores precisam:** estar na mesma sub-rede (com a mesma máscara), na mesma área, ter os mesmos tempos de hello e dead, ter router IDs diferentes e ter a mesma autenticação (se houver).

**Máscara curinga (wildcard).** É a máscara invertida: `255.255.255.255 − máscara`. Bit 0 = precisa casar; bit 1 = ignora. Exemplos: /30 → `0.0.0.3`; /26 → `0.0.0.63`; /24 → `0.0.0.255`. A tabela completa está na seção 14.

**Receita:**

1. `router ospf <pid>`: o número do processo (1 a 65535) só vale localmente e não precisa coincidir entre vizinhos; use o mesmo em todos para não se confundir. Outro número cria outro processo.
2. `router-id <a.b.c.d>`: opcional, mas torna o resultado previsível.
3. `network <ip> <curinga> area 0`, para cada interface que deve participar.
4. `passive-interface <lan>` nas LANs.
5. `default-information originate` no roteador de borda.

```text
! ===== R1 =====
router ospf 1
 router-id 1.1.1.1
 network 192.168.1.0 0.0.0.255 area 0
 network 10.0.12.0 0.0.0.3 area 0
 passive-interface GigabitEthernet0/0

! ===== R2 =====
router ospf 1
 router-id 2.2.2.2
 network 10.0.12.0 0.0.0.3 area 0
 network 10.0.23.0 0.0.0.3 area 0

! ===== R3 (borda) =====
ip route 0.0.0.0 0.0.0.0 203.0.113.2
router ospf 1
 router-id 3.3.3.3
 network 10.0.23.0 0.0.0.3 area 0
 network 192.168.3.0 0.0.0.255 area 0
 passive-interface GigabitEthernet0/1
 default-information originate
```

**Como o `network` funciona no OSPF.** Assim como no RIP, ele serve para selecionar interfaces locais. `network 10.0.12.0 0.0.0.3 area 0` inclui no OSPF toda interface cujo IP esteja entre `10.0.12.0` e `10.0.12.3`, e a sub-rede dela passa a ser anunciada. Outra forma de ler: “do IP X até o limite que o curinga permite”. Com curinga `0.0.0.0`, como em `network 10.0.12.1 0.0.0.0 area 0`, só entra a interface que tem exatamente esse IP. Isso não cria túnel nem rota especial: é só uma seleção mais precisa da interface.

**Mudou o router ID depois?** O novo valor só vale depois de `clear ip ospf process` (confirme com `yes`) ou de um reload. Configurar `router-id` antes dos `network` evita esse passo.

**Resultado esperado em R1** (`show ip route ospf`, formato simplificado):

```text
O      10.0.23.0/30 [110/2] via 10.0.12.2, 00:03:40, GigabitEthernet0/1
O      192.168.3.0/24 [110/3] via 10.0.12.2, 00:03:40, GigabitEthernet0/1
O*E2   0.0.0.0/0 [110/1] via 10.0.12.2, 00:01:15, GigabitEthernet0/1
```

Leitura: `O` = intra-área; `110` = AD; o segundo número é o custo acumulado (3 enlaces Gigabit de custo 1 até a LAN3); `O*E2` é a rota padrão injetada por `default-information originate`, tratada como externa tipo 2.

**Como verificar.**

- `show ip ospf neighbor`: mostra os vizinhos, o estado (o desejado é `FULL`) e o papel do vizinho (`DR`, `BDR` ou `DROTHER`).
- `show ip ospf database`: o LSDB, ou seja, a tabela de estados de enlace.
- `show ip ospf`: router ID, áreas e temporizadores. `show ip ospf interface`: custo, prioridade, hello e dead por interface.
- `show ip protocols` e `show ip route ospf`.

Exemplo em R2 (os papéis DR e BDR mostrados são os do vizinho; no enlace R2–R3 vence R3, de maior router ID, e no enlace R1–R2 vence R2):

```text
Neighbor ID   Pri  State       Dead Time  Address     Interface
1.1.1.1         1  FULL/BDR    00:00:35   10.0.12.1   GigabitEthernet0/0
3.3.3.3         1  FULL/DR     00:00:33   10.0.23.2   GigabitEthernet0/1
```

**Erros típicos:** usar a máscara normal no lugar do curinga; áreas diferentes nas duas pontas; hello e dead diferentes; `passive-interface` numa interface que liga a outro roteador (a vizinhança não forma); router IDs repetidos; `default-information originate` sem rota padrão no borda (use `default-information originate always` se for o caso); testar cedo demais (o OSPF leva alguns segundos para chegar em Full).

**Comparativo para fixar:**

| Característica | RIPv2 / RIPng | OSPFv2 |
| --- | --- | --- |
| Tipo | Vetor de distância | Estado de enlace |
| Métrica | Saltos (máximo 15) | Custo (largura de banda) |
| AD | 120 | 110 |
| O que é enviado | Tabela inteira a cada 30 s, só aos vizinhos | LSAs a todos da área; Hello a cada 10 s |
| Convergência | Lenta | Rápida |
| Indicado para | Redes pequenas | Redes médias e grandes (com áreas) |
| Endereço de multicast | `224.0.0.9` (RIPv2), `FF02::9` (RIPng) | `224.0.0.5` e `224.0.0.6` |
| Transporte | UDP 520 (RIPv2), UDP 521 (RIPng) | IP protocolo 89 |
| Configuração | `network` com rede classful | `network` com curinga e área |

## 11. Modificadores transversais: passive-interface e default-information originate

Esses dois recursos se aplicam aos protocolos dinâmicos e aparecem em todos os scripts acima. Eles otimizam o tráfego de controle e integram a rede com o mundo externo.

|  | RIPv2 | RIPng | OSPFv2 |
| --- | --- | --- | --- |
| Modo onde fica o `passive-interface` | `config-router` | `ipv6 router rip NOME` | `config-router` |
| Rota padrão | `default-information originate` | `ipv6 rip NOME default-information originate` (na interface) | `default-information originate` |
| Pré-requisito | Rota padrão estática no borda | Rota padrão `::/0` no borda | Rota padrão na tabela (ou `always`) |

**`passive-interface <interface>`.** Aplique nas interfaces voltadas para LANs de usuários, onde não existem outros roteadores. Sem ele, o roteador envia *Hello* (OSPF) ou atualizações (RIP) para dentro da LAN: isso desperdiça banda e abre espaço para um atacante ligar um roteador falso e injetar rotas. A interface passiva **continua tendo sua sub-rede anunciada** aos outros roteadores. No RIP ela apenas deixa de enviar atualizações; no OSPF ela também não forma vizinhança. Nunca use em interface que liga a outro roteador, porque a vizinhança deixa de funcionar. Atalho para muitas LANs: `passive-interface default` e, depois, `no passive-interface <enlace>` nas interfaces entre roteadores.

**`default-information originate`.** Roda no roteador de borda, aquele que tem a rota padrão para o ISP. Ele injeta essa rota padrão nas atualizações do protocolo, de modo que todos os roteadores internos aprendem o caminho da Internet sem precisar de rota estática própria. Nos internos, ela aparece como `O*E2` (OSPF) ou `R*` (RIP), e o `Gateway of last resort` fica preenchido.

## 12. Lendo e verificando a tabela de roteamento

A ementa pede análise de tabela de roteamento. Toda linha de `show ip route` segue o mesmo padrão:

```text
O    192.168.3.0/24 [110/3] via 10.0.12.2, 00:03:40, GigabitEthernet0/1
```

Da esquerda para a direita: o código de origem (`O`), a rede de destino com o prefixo, o par `[AD/métrica]`, o próximo salto (`via`), há quanto tempo a rota existe e a interface de saída.

| Código | Significado | Observação |
| --- | --- | --- |
| `C` | Rede diretamente conectada | Nasce com `ip address` e `no shutdown` |
| `L` | Endereço local da interface (/32 ou /128) | É o IP do próprio roteador |
| `S` | Estática | AD 1 |
| `S*` | Estática candidata a rota padrão | Preenche o `Gateway of last resort` |
| `R` | RIP ou RIPng | AD 120 |
| `O` | OSPF intra-área | AD 110 |
| `O*E2` | OSPF externa tipo 2, candidata a padrão | Vem de `default-information originate` |

A linha `Gateway of last resort is 10.0.12.2 to network 0.0.0.0` indica que a rota padrão está ativa. Se disser `is not set`, não existe rota padrão. Nas tabelas IPv6 dinâmicas, o próximo salto é um endereço `FE80::`.

**Comandos de verificação:**

| Objetivo | IPv4 | IPv6 |
| --- | --- | --- |
| Estado das interfaces | `show ip interface brief` | `show ipv6 interface brief` |
| Tabela de roteamento | `show ip route` | `show ipv6 route` |
| Só um tipo de rota | `show ip route static`, `rip` ou `ospf` | `show ipv6 route static` ou `rip` |
| Protocolos em execução | `show ip protocols` | `show ipv6 protocols` |
| Banco do protocolo | `show ip rip database` | `show ipv6 rip database` |
| OSPF | `show ip ospf neighbor`, `database`, `interface` | (fora do escopo) |
| Configuração atual | `show running-config` | `show running-config` |

**Testes de conectividade.** No PC: `ping 192.168.3.10`, `tracert 192.168.3.10` e, em IPv6, `ping 2001:DB8:A:3::10`. No roteador: `ping` e `traceroute` com o IP de destino. No ping do roteador, `!` é resposta recebida, `.` é tempo esgotado e `U` é destino inalcançável (alguém no caminho não tem rota). Perder o primeiro pacote é normal: é o tempo do ARP. Repita o teste antes de concluir que há erro.

## 13. Roteiro de diagnóstico: o ping não funciona, e agora?

Siga esta ordem, do mais perto para o mais longe. Cada passo elimina uma categoria de erro.

1. **O PC pinga o próprio gateway?** Se não: confira IP, máscara e gateway do PC, o cabo e a cor do link no Packet Tracer, e se a interface do roteador está ligada.
2. **As interfaces estão `up/up`?** `show ip interface brief` e `show ipv6 interface brief`. `administratively down` significa que faltou `no shutdown`.
3. **O roteador pinga o vizinho direto?** Se não: os dois IPs precisam estar na mesma sub-rede, com a mesma máscara e sem IP duplicado.
4. **O roteador mais próximo da origem tem rota para o destino?** `show ip route`. Se faltar a linha (ou a rota padrão), falta rota estática ou o protocolo não aprendeu. Em protocolo dinâmico, confira `network`, `version 2`, `passive-interface` e `ipv6 rip NOME enable`.
5. **Repita nos roteadores do meio.** Em cada um, procure a rota de ida **e** a de volta, para a rede de origem.
6. **No último roteador,** confirme que ele conhece a rede de origem e que o PC de destino tem o gateway correto.
7. **Em IPv6,** confirme `ipv6 unicast-routing` em todos os roteadores e o gateway IPv6 nos PCs.
8. **Em protocolo dinâmico,** espere a convergência (RIP: até 30 s; OSPF: alguns segundos até `FULL`) e use `show ip protocols`.
9. **Compare** `show running-config` com a sua tabela de endereçamento.

**Como ler a resposta do ping:**

- `Request timed out`: o pacote saiu, mas a resposta não voltou. Suspeita número 1: falta rota de volta em algum roteador.
- `Reply from 10.0.12.2: Destination host unreachable`: quem respondeu foi o roteador `10.0.12.2`, e foi ele que não encontrou rota para o destino. É nele que você precisa configurar.
- Primeiro pacote perdido e os demais respondendo: comportamento normal (ARP).

## 14. Sub-redes e máscara curinga: revisão rápida

Para endereçar a topologia e escrever o curinga do OSPF, você precisa dominar esta tabela.

| Prefixo | Máscara | Curinga | Tamanho do bloco | Hosts úteis |
| --- | --- | --- | --- | --- |
| /22 | 255.255.252.0 | 0.0.3.255 | 1024 | 1022 |
| /23 | 255.255.254.0 | 0.0.1.255 | 512 | 510 |
| /24 | 255.255.255.0 | 0.0.0.255 | 256 | 254 |
| /25 | 255.255.255.128 | 0.0.0.127 | 128 | 126 |
| /26 | 255.255.255.192 | 0.0.0.63 | 64 | 62 |
| /27 | 255.255.255.224 | 0.0.0.31 | 32 | 30 |
| /28 | 255.255.255.240 | 0.0.0.15 | 16 | 14 |
| /29 | 255.255.255.248 | 0.0.0.7 | 8 | 6 |
| /30 | 255.255.255.252 | 0.0.0.3 | 4 | 2 |
| /32 | 255.255.255.255 | 0.0.0.0 | 1 | um único host |

**Método:**

- **Bloco** = 256 − o octeto “interessante” da máscara (o primeiro que não é 255 nem 0).
- **Endereço de rede:** o maior múltiplo do bloco que seja menor ou igual ao IP, naquele octeto. **Broadcast:** o último endereço da rede (a próxima rede menos 1; todos os bits de host em 1). **Hosts úteis:** 2^h − 2, onde h é o número de bits de host.
- **Curinga** = 255 menos a máscara, octeto a octeto.
- **VLSM:** ordene as sub-redes da maior para a menor. Para cada uma, ache o menor h tal que 2^h ≥ hosts + 2, calcule o prefixo (32 − h) e aloque em sequência, sem sobrepor.
- **Octeto incompleto:** `14.15.10.90/15` tem máscara `255.254.0.0`, bloco de 2 no segundo octeto, rede `14.14.0.0` e broadcast `14.15.255.255`.
- **Classes** (A: 1–126, /8; B: 128–191, /16; C: 192–223, /24; D: multicast; E: experimental) só definem a máscara padrão. Com VLSM, o tamanho da rede vem da máscara, não da classe: todo IP deve vir acompanhado de uma máscara. A classe ainda importa para o `network` do RIP, que é classful.
- Cada sub-rede precisa de uma interface no roteador, e dá para configurar quantas interfaces forem necessárias.

**Exercícios do caderno, conferidos:**

- **Questão 1.** `192.168.0.0/24` em 50, 25 e 10 hosts. 50 → `192.168.0.0/26` (255.255.255.192), broadcast 192.168.0.63, 62 hosts. 25 → `192.168.0.64/27` (255.255.255.224), broadcast 192.168.0.95, 30 hosts. 10 → `192.168.0.96/28` (255.255.255.240), broadcast 192.168.0.111, 14 hosts.
- **Questão 2.** `172.16.0.0` com `255.255.252.0` (/22), em duas sub-redes iguais. A nova máscara é /23 (`255.255.254.0`): `172.16.0.0/23` (broadcast 172.16.1.255, 510 hosts) e `172.16.2.0/23` (broadcast 172.16.3.255, 510 hosts).
- **Questão 3.** `10.0.0.0/16` em 1000, 500, 250 e 250 hosts. 1000 → `10.0.0.0/22` (255.255.252.0, broadcast 10.0.3.255, 1022 hosts). 500 → `10.0.4.0/23` (255.255.254.0, broadcast 10.0.5.255, 510 hosts). 250 → `10.0.6.0/24` (broadcast 10.0.6.255, 254 hosts). 250 → `10.0.7.0/24` (broadcast 10.0.7.255, 254 hosts).
- **Questão 4.** `192.168.10.0/26` (255.255.255.192) em 14, 10 e 6 hosts. 14 → `192.168.10.0/28` (255.255.255.240, broadcast 192.168.10.15). 10 → `192.168.10.16/28` (broadcast 192.168.10.31). 6 → `192.168.10.32/29` (255.255.255.248, broadcast 192.168.10.39, 6 hosts).

## 15. Cola de uma página (para copiar no caderno)

Como a prova permite consulta ao caderno, copie este bloco. Ele reúne o essencial, na ordem em que você usa.

```text
=== BASE ===
enable
configure terminal
hostname <nome>
ipv6 unicast-routing
interface <tipo> <slot/porta>
 ip address <ip> <máscara>
 ipv6 address <prefixo>/<tamanho>
 no shutdown

=== ESTÁTICO (no na frente desfaz) ===
ip route <rede> <máscara> <próximo_salto>
ip route 0.0.0.0 0.0.0.0 <próximo_salto>
ipv6 route <prefixo>/<tamanho> <próximo_salto>
ipv6 route ::/0 <próximo_salto>

=== RIPv2 ===
router rip
 version 2
 no auto-summary
 network <rede classful>        ! uma por rede classful
 passive-interface <lan>
 default-information originate  ! só no borda

=== RIPng ===
interface <tipo> <slot/porta>
 ipv6 rip <NOME> enable
 ipv6 rip <NOME> default-information originate   ! borda, interface voltada para dentro
ipv6 router rip <NOME>
 passive-interface <lan>

=== OSPF ===
router ospf <pid>
 router-id <a.b.c.d>
 network <ip> <curinga> area 0
 passive-interface <lan>
 default-information originate  ! borda; precisa de rota padrão
clear ip ospf process            ! depois de mudar o router-id

=== VERIFICAÇÃO ===
show ip interface brief | show ipv6 interface brief
show ip route [static|rip|ospf] | show ipv6 route [static|rip]
show ip protocols | show ipv6 protocols
show ip ospf neighbor | show ip ospf database
show ip rip database | show ipv6 rip database
ping | traceroute (tracert no PC)
copy running-config startup-config

=== LEMBRETES ===
Curinga = 255.255.255.255 - máscara   (/30 = 0.0.0.3, /26 = 0.0.0.63, /24 = 0.0.0.255)
Hosts úteis = 2^h - 2      Bloco = 256 - octeto da máscara
AD: Conectada 0 | Estática 1 | OSPF 110 | RIP 120
RIP: máx. 15 saltos, 30 s, 224.0.0.9 / FF02::9 | OSPF: hello 10 s, 224.0.0.5 e .6
```

## 16. Checklist final antes de entregar

1. Todas as interfaces em uso estão `up/up`?
2. Os PCs têm IP, máscara e gateway corretos (e IPv6, se pedido)?
3. `show ip route` e `show ipv6 route` mostram todas as redes remotas (ou a rota padrão)?
4. O ping PC a PC funciona em IPv4 e em IPv6, nos dois sentidos?
5. As LANs estão com `passive-interface` e o borda com `default-information originate`, se pedido?
6. `copy running-config startup-config` foi feito em cada roteador e o arquivo `.pkt` foi salvo?

## 17. Perguntas de autoteste

**Por que um roteador Cisco não encaminha IPv6 mesmo com os endereços configurados?** Falta `ipv6 unicast-routing` no modo global.

**O que significa uma interface `administratively down`?** Ela está desligada por configuração. Resolva com `no shutdown`.

**O que o `network` faz no RIP e no OSPF?** Seleciona quais interfaces locais participam do protocolo e quais sub-redes serão anunciadas. Não anuncia rotas remotas e não filtra destinos.

**Por que usar RIPv2 e não RIPv1?** A v1 é classful: não envia máscara, resume nos limites de classe e usa broadcast. A v2 é classless (VLSM e CIDR) e usa multicast `224.0.0.9`.

**Qual é o curinga de uma rede /26?** `0.0.0.63`, que é 255 menos 192.

**O que acontece com a rede de uma interface passiva?** Ela continua sendo anunciada aos outros roteadores. A interface só deixa de enviar *Hello* ou atualizações (e, no OSPF, de formar vizinhança).

**Quando o `default-information originate` do OSPF funciona?** Quando o roteador de borda já tem uma rota padrão na tabela. Sem ela, use `default-information originate always`.

**Qual a diferença de configuração entre RIPv2 e RIPng?** O RIPv2 usa `router rip`, `version 2` e `network`. O RIPng não tem `network`: cada interface é ativada com `ipv6 rip NOME enable`.

**OSPF e RIP anunciam a mesma rede. Qual é instalada?** A do OSPF, porque a AD 110 é menor que a AD 120.

**Existe uma rota `0.0.0.0/0` e uma rota para `192.168.3.0/24`. Para onde vai um pacote para `192.168.3.10`?** Pela rota de `192.168.3.0/24`, a mais específica (maior prefixo).

**O ping responde `Destination host unreachable` vindo de R2. O que isso diz?** Que R2 não tem rota para o destino. É R2 que precisa ser corrigido.

**Como o OSPF escolhe o router ID?** Primeiro o `router-id` configurado; depois o maior IP de loopback; depois o maior IP de interface ativa.

**Quantas rotas estáticas R2 precisa no cenário do guia, e por quê?** Duas por família de endereços: são 4 redes internas e R2 já tem 2 conectadas.

**Como é eleito o DR?** Pela maior prioridade; em empate, pelo maior router ID. A eleição não é preemptiva.

**Quais são as portas e os endereços de multicast do RIPv2 e do RIPng?** RIPv2: UDP 520 e `224.0.0.9`. RIPng: UDP 521 e `FF02::9`.

## 18. O que foi corrigido em relação ao rascunho e ao caderno

- **Cenários alternativos.** O rascunho juntava RIP, RIPng e OSPF no mesmo roteador. Aqui, estático, RIPv2, RIPng e OSPF são cenários alternativos sobre a mesma topologia. Se rodar dois protocolos ao mesmo tempo, a AD decide (OSPF 110 vence RIP 120). Para trocar de protocolo, remova o anterior (`no router rip`, `no router ospf 1`) ou refaça a topologia.
- **RIPv2:** acrescentado `no auto-summary`.
- **RIPng:** o `default-information originate` vai na interface voltada para dentro da rede, não na interface do ISP.
- **`passive-interface`:** no RIP ela só suprime o envio de atualizações; no OSPF, também impede a vizinhança.
- **OSPF:** o `network <ip> 0.0.0.0 area 0` seleciona a interface com aquele IP exato (não cria túnel); a regra completa do router ID e a eleição do DR (prioridade primeiro, router ID depois) foram detalhadas.
- **`ipv6 route`:** usa `prefixo/tamanho` em um só campo, não uma máscara separada.
- **Gabaritos de sub-rede:** a Questão 2 tinha prefixo e máscara trocados; a Questão 3 não listava a quarta sub-rede; a Questão 4 tinha a máscara da rede original e um endereço (`192.168.0.32`) digitados errado. A seção 14 traz as versões conferidas.

## Ligações

- Área: [[Redes]]
- [[Glossário de comandos Cisco IOS]]
- [[IPv4]]
- [[IPv6]]
- [[Packet Tracer no Distrobox]]
