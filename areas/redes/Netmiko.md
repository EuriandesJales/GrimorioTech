---
tipo: nota
area: redes
status: rascunho
criado: 2026-09-23
revisar_em:
tags:
  - netmiko
  - python
  - automacao
---
# Netmiko: automação de redes com Python

Referência técnica sobre o que é o Netmiko, por que é usado, seus principais conceitos e as operações e estrutura de código mais comuns em automação de rede (roteadores, switches, firewalls).

---

## 1. O que é e por que é usado

**Netmiko** é uma biblioteca Python multi-vendor (multi-fabricante) que simplifica conexões **SSH/Telnet/Serial com equipamentos de rede** (roteadores, switches, firewalls) para enviar comandos e coletar/alterar configurações via linha de comando (CLI).

Ela é construída **em cima do Paramiko** (biblioteca SSH genérica de Python), mas resolve problemas específicos de dispositivos de rede que o Paramiko puro não trata bem:

|Problema com SSH "cru" (Paramiko puro) em equipamento de rede|Solução do Netmiko|
|---|---|
|Cada fabricante (Cisco, Juniper, Huawei, Arista...) tem prompts, modos e comandos diferentes|Uma classe por `device_type`, com o comportamento específico já tratado|
|A saída do comando vem "suja" (eco do comando, paginação, prompt no final)|Netmiko detecta o prompt automaticamente, desabilita paginação e limpa a saída|
|Entrar em modo de configuração exige sequência de comandos (`configure terminal`, depois cada linha, depois `end`)|`send_config_set()` faz isso automaticamente|
|Equipamentos legados usam Telnet ou até console serial, não só SSH|Netmiko suporta os três: SSH, Telnet e Serial, com a mesma interface|
|Timeout/erro de autenticação exige tratamento específico|Exceções próprias (`NetmikoTimeoutException`, `NetmikoAuthenticationException`)|

### Por que usar Netmiko (contexto de automação de rede)

- É a ferramenta mais usada para automação **baseada em CLI** (em vez de API) em ambientes de rede tradicionais, muito comuns em datacenters e provedores de internet.
- Funciona onde não há API estruturada (NETCONF/RESTCONF) disponível — muitos equipamentos legados só têm CLI via SSH.
- É a base de ferramentas maiores como **Nornir** (orquestrador de automação de rede) e é frequentemente combinada com **TextFSM** ou **Genie parsers** para transformar saída de texto em dados estruturados (JSON/dicionário).

---

## 2. Conceitos fundamentais

|Termo|O que é|
|---|---|
|`ConnectHandler`|Função de entrada da biblioteca — recebe os dados do dispositivo e retorna um objeto de conexão|
|`device_type`|String que identifica o fabricante/SO do equipamento (ex: `cisco_ios`, `juniper_junos`)|
|Enable mode (modo privilegiado)|Nível de acesso elevado em equipamentos Cisco-like, exige senha extra (`secret`)|
|Config mode (modo de configuração)|Estado onde comandos alteram a configuração do equipamento, em vez de apenas consultá-la|
|Prompt|O texto que o equipamento mostra esperando comando (ex: `router#`) — o Netmiko usa isso para saber quando um comando terminou|
|Paging (paginação)|Comportamento padrão de CLIs de mostrar a saída "página por página" — o Netmiko desabilita isso automaticamente|
|Session log|Registro bruto de tudo que trafegou na sessão SSH, útil para depuração|
|TextFSM / Genie parser|Ferramentas usadas junto ao Netmiko para transformar saída de texto (ex: `show ip route`) em dados estruturados|
|Netmiko Exceptions|Classes de erro específicas para timeout, falha de autenticação, etc.|

**Fluxo mental:** definir dicionário do dispositivo → `ConnectHandler(**dispositivo)` (conecta) → `send_command()` / `send_config_set()` (executa) → tratar/parsear saída → `disconnect()` (encerra)

---

## 3. Instalação

```bash
pip install netmiko
```

Dependências que o Netmiko já traz junto: Paramiko (SSH), scp (transferência de arquivo), pyserial (conexão serial), textfsm (opcional, para parsing estruturado).

---

## 4. Conectando a um dispositivo

### Estrutura básica (dicionário + ConnectHandler)

```python
from netmiko import ConnectHandler

dispositivo = {
    "device_type": "cisco_ios",
    "host": "192.168.1.1",
    "username": "admin",
    "password": "minha_senha",
    "secret": "senha_enable",   # senha do modo privilegiado, se houver
    "port": 22,                  # opcional, padrão 22
}

conexao = ConnectHandler(**dispositivo)
print(conexao.find_prompt())     # mostra o prompt atual, confirma que conectou
conexao.disconnect()             # sempre feche a conexão ao terminar
```

### Usando `with` (fecha a conexão automaticamente, boa prática)

```python
from netmiko import ConnectHandler

dispositivo = {
    "device_type": "cisco_ios",
    "host": "192.168.1.1",
    "username": "admin",
    "password": "minha_senha",
}

with ConnectHandler(**dispositivo) as conexao:
    saida = conexao.send_command("show version")
    print(saida)
# conexão já foi fechada automaticamente aqui

```

### Principais parâmetros do dicionário de conexão

|Parâmetro|Uso|
|---|---|
|`device_type`|Obrigatório — define qual "driver" o Netmiko usa (ver seção 5)|
|`host` / `ip`|Endereço do equipamento|
|`username` / `password`|Credenciais de login|
|`secret`|Senha do modo enable (privilegiado), se diferente da senha de login|
|`port`|Porta SSH/Telnet (padrão 22 para SSH, 23 para Telnet)|
|`timeout`|Tempo máximo de espera por resposta|
|`session_log`|Caminho de arquivo para gravar tudo que trafegou na sessão (debug)|
|`use_keys` / `key_file`|Autenticação via chave SSH em vez de senha|
|`fast_cli`|Acelera conexões em massa reduzindo delays internos (usar com cautela)|
|`global_delay_factor`|Multiplica os tempos de espera internos — aumente em links lentos/VPN|

---

## 5. `device_type` (o "driver" de cada fabricante)

O `device_type` é o que diz ao Netmiko como aquele fabricante específico se comporta (prompts, comandos de paginação, sintaxe de config).

Exemplos comuns:

|Fabricante/SO|`device_type`|
|---|---|
|Cisco IOS / IOS-XE|`cisco_ios`|
|Cisco IOS-XR|`cisco_xr`|
|Cisco NX-OS|`cisco_nxos`|
|Cisco ASA|`cisco_asa`|
|Juniper Junos|`juniper_junos`|
|Arista EOS|`arista_eos`|
|HP/Aruba ProCurve|`hp_procurve`|
|Huawei|`huawei`|
|Palo Alto PAN-OS|`paloalto_panos`|
|Fortinet FortiOS|`fortinet`|
|Linux (host genérico via SSH)|`linux`|
|Genérico (fallback)|`terminal_server` / `generic_termserver`|

```bash
# ver a lista completa e atualizada de device_types suportados

python -c "from netmiko import platforms; print(platforms)"
```

**Boa prática:** sempre confira o `device_type` correto na documentação/lista atual do Netmiko, pois novas plataformas são adicionadas com frequência e nomes específicos podem variar (ex: `cisco_ios` vs `cisco_ios_telnet`).

### Autodetecção de dispositivo (quando não se sabe o `device_type`)

```python
from netmiko import SSHDetect, ConnectHandler

dispositivo = {
    "device_type": "autodetect",
    "host": "192.168.1.1",
    "username": "admin",
    "password": "minha_senha",
}

detector = SSHDetect(**dispositivo)
tipo_detectado = detector.autodetect()
print(tipo_detectado)  # ex: 'cisco_ios'

dispositivo["device_type"] = tipo_detectado
conexao = ConnectHandler(**dispositivo)
```

---

## 6. Enviando comandos de consulta (modo `show`)

```python
saida = conexao.send_command("show ip interface brief")
print(saida)
```

- Netmiko detecta o prompt final automaticamente e retorna só a saída "limpa" (sem eco do comando, sem o prompt no fim).
- Desabilita paginação automaticamente (não precisa se preocupar com `--More--`).

### Parâmetros úteis de `send_command`

```python
saida = conexao.send_command(
    "show running-config",
    read_timeout=30,          # tempo máximo de espera pela resposta completa
    expect_string=r"#",        # string específica que indica fim da resposta
    strip_prompt=True,          # remove o prompt do final (padrão)
    strip_command=True,         # remove o eco do comando enviado (padrão)
)
```

### `send_command_timing` (baseado em tempo, não em detecção de prompt)

```python
saida = conexao.send_command_timing("show version")
```

Usado quando o dispositivo tem comportamento de prompt não padrão, ou quando um comando interativo pede confirmação (`[y/n]`) no meio da execução.

---

## 7. Enviando comandos de configuração (modo `config`)

```python
comandos = [
    "interface GigabitEthernet0/1",
    "description Conectado-ao-Switch-Core",
    "no shutdown",
]

saida = conexao.send_config_set(comandos)
print(saida)
```

- `send_config_set()` entra automaticamente em `configure terminal`, envia cada linha, e sai do modo de configuração ao final.
- Aceita lista de strings (mais comum) ou um único comando.

### A partir de um arquivo de configuração

```python
saida = conexao.send_config_from_file("configuracoes/interface_gi01.txt")
```

### Entrando/saindo do modo privilegiado (enable) manualmente

```python
conexao.enable()             # entra em modo privilegiado (usa a senha 'secret')
conexao.exit_enable_mode()   # sai do modo privilegiado
conexao.check_enable_mode()  # retorna True/False se já está em modo enable
```

---

## 8. Salvando a configuração

Cada fabricante tem sua própria forma de "gravar" a configuração em execução como configuração permanente:

```python
# Cisco IOS

conexao.save_config()               # atalho equivalente a enviar 'write memory' / 'copy run start'
```

Para fabricantes sem um método padrão embutido, envia-se o comando manualmente:

```python
conexao.send_command("write memory")
```

---

## 9. Tratamento de erros (exceções específicas)

```python
from netmiko import (
    ConnectHandler,
    NetmikoTimeoutException,
    NetmikoAuthenticationException,
)

try:
    conexao = ConnectHandler(**dispositivo)
except NetmikoTimeoutException:
    print("Não foi possível conectar: timeout (dispositivo inacessível)")
except NetmikoAuthenticationException:
    print("Falha de autenticação: usuário/senha incorretos")
```

- `NetmikoTimeoutException` — dispositivo inacessível ou porta fechada.
- `NetmikoAuthenticationException` — usuário/senha inválidos.
- Boa prática: sempre envolver a conexão em `try/except` quando o script roda contra múltiplos dispositivos, para que uma falha em um não interrompa os demais.

---

## 10. Parsing estruturado da saída (TextFSM e Genie)

Por padrão, `send_command` retorna **texto puro**. Para transformar isso em dados estruturados (listas/dicionários), usa-se um parser.

### TextFSM (via `use_textfsm=True`)

```python
saida = conexao.send_command("show ip interface brief", use_textfsm=True)
# saida agora é uma lista de dicionários, ex:

# [{'interface': 'GigabitEthernet0/1', 'ip_address': '192.168.1.1', 'status': 'up', ...}, ...]

```

Requer que o pacote `ntc-templates` (templates TextFSM da comunidade) esteja instalado e configurado via variável de ambiente `NET_TEXTFSM`.

### Genie (parsers oficiais da Cisco, via `use_genie=True`)

```python
saida = conexao.send_command("show ip interface brief", use_genie=True)
```

Requer os pacotes `genie` e `pyats` instalados; funciona muito bem especificamente para saídas Cisco.

**Regra prática:** sem parser, você recebe texto para tratar manualmente (regex, split); com TextFSM/Genie, você recebe dados prontos para usar em lógica de programação (loops, condicionais, comparações) sem parsing manual.

---

## 11. Automatizando múltiplos dispositivos

### Sequencial simples (loop)

```python
from netmiko import ConnectHandler

dispositivos = [
    {"device_type": "cisco_ios", "host": "192.168.1.1", "username": "admin", "password": "senha"},
    {"device_type": "cisco_ios", "host": "192.168.1.2", "username": "admin", "password": "senha"},
]

for dispositivo in dispositivos:
    with ConnectHandler(**dispositivo) as conexao:
        saida = conexao.send_command("show version")
        print(f"--- {dispositivo['host']} ---")
        print(saida)
```

### Em paralelo (threading — Netmiko não é assíncrono nativamente, mas suporta multithreading)

```python
from concurrent.futures import ThreadPoolExecutor
from netmiko import ConnectHandler

def coletar_versao(dispositivo):
    with ConnectHandler(**dispositivo) as conexao:
        return dispositivo["host"], conexao.send_command("show version")

with ThreadPoolExecutor(max_workers=10) as executor:
    resultados = executor.map(coletar_versao, dispositivos)

for host, saida in resultados:
    print(host, saida)
```

**Observação:** para orquestração mais robusta em escala (inventário, grupos, execução paralela nativa, plugins), a ferramenta mais usada junto/acima do Netmiko é o **Nornir**, que usa o Netmiko como um dos seus "plugins de conexão".

---

## 12. Transferência de arquivos (SCP)

```python
from netmiko import ConnectHandler, file_transfer

conexao = ConnectHandler(**dispositivo)

resultado = file_transfer(
    conexao,
    source_file="novo_firmware.bin",
    dest_file="novo_firmware.bin",
    file_system="flash:",
    direction="put",     # 'put' envia do computador pro equipamento, 'get' faz o inverso
)
print(resultado)
```

Usado tipicamente para upload de imagens de sistema operacional (upgrade de firmware) ou backup/restauração de configuração completa.

---

## 13. Estrutura de projeto recomendada

```text
automacao-rede/
├── inventario/
│   └── dispositivos.yaml        # lista de equipamentos e credenciais (não versionar senha em texto puro!)
├── scripts/
│   ├── coletar_versao.py
│   ├── configurar_interface.py
│   └── backup_configuracao.py
├── templates_config/
│   └── interface_padrao.j2      # templates Jinja2 para gerar configuração dinâmica
├── backups/
│   └── (arquivos de configuração salvos, por data/host)
├── utils/
│   └── conexao.py               # função reutilizável para criar conexões a partir do inventário
├── requirements.txt              # netmiko, textfsm, pyyaml, etc.
└── .env / vault (segredos, nunca em texto puro no repositório)
```

Exemplo de `inventario/dispositivos.yaml`:

```yaml
dispositivos:
  - nome: switch-core-01
    device_type: cisco_ios
    host: 192.168.1.1
  - nome: switch-acesso-01
    device_type: cisco_ios
    host: 192.168.1.2
```

Exemplo de `utils/conexao.py` (carregando credenciais de variável de ambiente, não hardcoded):

```python
import os
import yaml
from netmiko import ConnectHandler

def carregar_inventario(caminho="inventario/dispositivos.yaml"):
    with open(caminho) as arquivo:
        return yaml.safe_load(arquivo)["dispositivos"]

def conectar(dispositivo):
    return ConnectHandler(
        device_type=dispositivo["device_type"],
        host=dispositivo["host"],
        username=os.environ["NET_USUARIO"],
        password=os.environ["NET_SENHA"],
        secret=os.environ.get("NET_ENABLE_SENHA", ""),
    )
```

---

## 14. Gerando configuração dinâmica com Jinja2 (comum junto ao Netmiko)

```python
from jinja2 import Template

template = Template("""
interface {{ interface }}
 description {{ descricao }}
 ip address {{ ip }} {{ mascara }}
 no shutdown
""")

config_gerada = template.render(
    interface="GigabitEthernet0/1",
    descricao="Link-Uplink",
    ip="10.0.0.1",
    mascara="255.255.255.0",
)

comandos = config_gerada.strip().splitlines()
conexao.send_config_set(comandos)
```

Esse padrão (dados em YAML + template Jinja2 + Netmiko para aplicar) é a base de praticamente toda automação de configuração de rede em Python, e é o mesmo princípio usado por ferramentas maiores como [[Ansible]] (módulos `ios_config`, etc., usam Netmiko por baixo dos panos em vários casos).

---

## 15. Boas práticas e segurança

- **Nunca** deixe usuário/senha direto no código-fonte — use variáveis de ambiente, arquivos `.env` (fora do Git) ou um cofre de segredos.
- Sempre feche a conexão (`disconnect()` ou use `with`), especialmente em loops com muitos dispositivos — conexões deixadas abertas consomem sessões no equipamento.
- Use `try/except` com as exceções específicas do Netmiko ao rodar contra múltiplos equipamentos, para que um dispositivo fora do ar não pare o script inteiro.
- Prefira `send_config_set()` a montar strings de comando manualmente — reduz erro de sintaxe e de sequência de modos.
- Ative `session_log` durante o desenvolvimento/depuração para ver exatamente o que foi trocado na sessão SSH.
- Para escala (dezenas/centenas de dispositivos), migre de loops simples para **Nornir** ou paralelismo com `ThreadPoolExecutor`.
- Combine com TextFSM/Genie sempre que for **processar** a saída (comparar, gerar relatório) em vez de só exibir texto — parsear manualmente com regex é mais frágil e trabalhoso.

---

## Tabela-resumo rápida (cola de referência)

| Preciso de...                                   | Código/conceito                                                     |
| ----------------------------------------------- | ------------------------------------------------------------------- |
| Conectar a um dispositivo                       | `ConnectHandler(**dispositivo)`                                     |
| Descobrir automaticamente o tipo de dispositivo | `SSHDetect(**dispositivo).autodetect()`                             |
| Rodar um comando de consulta (`show`)           | `conexao.send_command("comando")`                                   |
| Rodar comando com timing/interação (`[y/n]`)    | `conexao.send_command_timing("comando")`                            |
| Enviar comandos de configuração                 | `conexao.send_config_set([lista_de_comandos])`                      |
| Enviar configuração a partir de arquivo         | `conexao.send_config_from_file("caminho.txt")`                      |
| Entrar em modo privilegiado (enable)            | `conexao.enable()`                                                  |
| Salvar configuração em memória permanente       | `conexao.save_config()`                                             |
| Obter dados estruturados (não texto puro)       | `send_command(..., use_textfsm=True)` ou `use_genie=True`           |
| Tratar erro de timeout/autenticação             | `except NetmikoTimeoutException` / `NetmikoAuthenticationException` |
| Automatizar vários dispositivos em paralelo     | `ThreadPoolExecutor` (ou migrar para Nornir)                        |
| Transferir arquivo (firmware/config) via SCP    | `file_transfer(conexao, ...)`                                       |
| Fechar a conexão corretamente                   | `conexao.disconnect()` ou bloco `with`                              |

---

**Dica final:** o ciclo mais comum de quem faz automação de rede no dia a dia é: definir o inventário (YAML/CSV com host + `device_type`), conectar via `ConnectHandler` dentro de um `with`, usar `send_command(..., use_textfsm=True)` para coletar dados estruturados de auditoria, e `send_config_set()` (muitas vezes gerado a partir de um template Jinja2) para aplicar mudanças em lote. Dominando esse ciclo — conectar → coletar/parsear → configurar → desconectar — cobre a maior parte do uso prático do Netmiko em operação.

## Ligações

- Área: [[Redes]]
- [[Automação de redes (NetDevOps)]]
- [[Scripts de redes]]
- [[Bibliotecas Python para automação]]
- [[Glossário de comandos Cisco IOS]]
- [[Ansible]]
