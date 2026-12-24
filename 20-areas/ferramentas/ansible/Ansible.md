---
tipo: nota
area: ferramentas
status: rascunho
criado: 2026-09-23
revisar_em:
tags:
  - ansible
  - iac
  - devops
---
# Ansible para DevOps

é uma ferramenta que faz abstração de SO, ela permite que você escreva qual é o estado final que as maquinas da rede devem estra, e ela vai fazer os passos necessarios para chegar a o estado indicado.

ela opera por conexão ssh fazendo uso de chaves publicas compartilhadas com o computador administrador que deve ter a privada, para fazer ssh sem autenticação por senha facilitando a automação de processos, originalmente pensada em desenvolvimento no linux, mas com algumas modificações no sistema windowns consegue operar também neste sistema.

o controle opera via acervo de hostnames e mac address que torna possivel fazer conexão ssh alguns, seu arquivo de oconfiguração usa ymal, vamos ver um pouco da sintaxe de código desta ferramenta.

Referência prática das principais operações do Ansible — da estrutura básica aos comandos do dia a dia de um administrador/DevOps.

---

## 1. Conceitos fundamentais

|Termo|O que é|
|---|---|
|Control node|A máquina onde o Ansible é instalado e executado (não precisa de agente nas máquinas remotas)|
|Managed node (host)|As máquinas que o Ansible gerencia/configura|
|Inventory|Arquivo que lista os hosts gerenciados, organizados em grupos|
|Playbook|Arquivo YAML que descreve o estado desejado (uma sequência de tarefas)|
|Task|Uma ação individual dentro de um playbook (ex: instalar um pacote)|
|Module|A unidade que executa a ação de fato (ex: `apt`, `copy`, `service`)|
|Role|Forma organizada e reutilizável de agrupar tasks, variáveis, templates e handlers|
|Play|Um bloco dentro do playbook que mapeia um grupo de hosts a um conjunto de tasks|
|Handler|Task especial que só roda quando "notificada" por outra task (ex: reiniciar um serviço)|
|Fact|Informação coletada automaticamente sobre o host (IP, SO, memória, etc.)|
|Idempotência|Rodar o mesmo playbook várias vezes produz sempre o mesmo resultado, sem efeitos colaterais|
|Ad-hoc command|Comando único, sem playbook, para uma ação rápida e pontual|

**Fluxo mental:** `inventory` (quem) → `playbook` (o quê, em ordem) → `tasks/modules` (como) → `handlers` (reação a mudanças)

---

## 2. Instalação e configuração

```bash
pip install ansible                # instalação via pip
# ou

sudo apt install ansible           # Debian/Ubuntu
sudo dnf install ansible           # RHEL/Fedora
sudo pacman -S ansible  # Arch 

ansible --version                  # verificar versão e localizar arquivos de config
```

Arquivo de configuração principal: `ansible.cfg` (procurado na pasta atual, depois em `~/.ansible.cfg`, depois em `/etc/ansible/ansible.cfg`).

```ini
[defaults]
inventory = ./inventory/hosts.ini
remote_user = deploy
private_key_file = ~/.ssh/id_rsa
host_key_checking = False
```

---

## 3. Inventário (inventory)

### Formato INI

```ini
[web]
web1.exemplo.com
web2.exemplo.com ansible_host=192.168.1.10

[banco]
db1.exemplo.com

[producao:children]
web
banco

[web:vars]
ansible_user=deploy
ambiente=producao
```

### Formato YAML (alternativa mais estruturada)

```yaml
all:
  children:
    web:
      hosts:
        web1.exemplo.com:
        web2.exemplo.com:
      vars:
        ambiente: producao
    banco:
      hosts:
        db1.exemplo.com:
```

### Comandos úteis de inventário

```bash
ansible-inventory --list                 # mostra inventário processado em JSON
ansible-inventory --graph                # mostra hierarquia de grupos em árvore
ansible all --list-hosts                 # lista todos os hosts do inventário
```

- **Inventário dinâmico:** em vez de arquivo estático, um script/plugin busca hosts de uma fonte externa (AWS EC2, Azure, GCP, etc.) — muito usado em cloud, onde IPs mudam constantemente.

---

## 4. Comandos Ad-Hoc (ações rápidas sem playbook)

```bash
ansible all -m ping                              # testa conectividade
ansible web -m command -a "uptime"               # roda um comando remoto
ansible web -m shell -a "df -h | grep sda"       # comando com pipe/redirecionamento (precisa do shell)
ansible web -m apt -a "name=nginx state=present" --become   # instala pacote
ansible web -m service -a "name=nginx state=restarted" --become
ansible web -m copy -a "src=arquivo.conf dest=/etc/app/arquivo.conf" --become
ansible all -m setup                             # coleta e mostra os "facts" do host
```

`-m` = módulo | `-a` = argumentos do módulo | `--become` = executa como root (sudo) | `-i` = especifica um inventário diferente do padrão

---

## 5. Estrutura de um Playbook

```yaml
---
- name: Configurar servidores web
  hosts: web
  become: true
  vars:
    pacote_web: nginx

  tasks:
    - name: Instalar o Nginx
      apt:
        name: "{{ pacote_web }}"
        state: present
        update_cache: true

    - name: Copiar arquivo de configuração
      template:
        src: templates/nginx.conf.j2
        dest: /etc/nginx/nginx.conf
      notify: Reiniciar Nginx

    - name: Garantir que o Nginx está ativo
      service:
        name: nginx
        state: started
        enabled: true

  handlers:
    - name: Reiniciar Nginx
      service:
        name: nginx
        state: restarted
```

### Rodando o playbook

```bash
ansible-playbook site.yml                        # executa o playbook
ansible-playbook site.yml --check                # dry-run (simula, sem aplicar mudanças)
ansible-playbook site.yml --diff                 # mostra as diferenças que seriam aplicadas
ansible-playbook site.yml -i inventory/prod.ini  # especifica inventário
ansible-playbook site.yml --limit web1           # roda só num host específico
ansible-playbook site.yml -e "versao=1.2.3"      # passa variável extra via linha de comando
ansible-playbook site.yml -v / -vv / -vvv        # aumenta o nível de detalhe do log (verbose)
ansible-playbook site.yml --tags "deploy"        # roda só tasks marcadas com essa tag
ansible-playbook site.yml --skip-tags "debug"    # pula tasks com essa tag
ansible-playbook site.yml --syntax-check         # só valida a sintaxe, sem executar
ansible-playbook site.yml --step                 # confirma task por task antes de rodar
ansible-playbook site.yml --start-at-task="Nome" # retoma a partir de uma task específica
```

---

## 6. Módulos mais usados no dia a dia

|Categoria|Módulo|Exemplo de uso|
|---|---|---|
|Pacotes|`apt`, `yum`, `dnf`, `package`|instalar/remover pacotes (`package` é agnóstico de SO)|
|Serviços|`service`, `systemd`|iniciar, parar, reiniciar, habilitar no boot|
|Arquivos|`copy`, `template`, `file`, `lineinfile`, `blockinfile`|copiar arquivos, gerar a partir de template, criar diretórios, editar linhas|
|Usuários/grupos|`user`, `group`|criar/gerenciar contas do sistema|
|Execução de comando|`command`, `shell`, `raw`|rodar comandos (evite `shell`/`command` quando existir módulo específico)|
|Rede/download|`get_url`, `uri`|baixar arquivos, chamar APIs REST|
|Git|`git`|clonar/atualizar repositórios|
|Docker|`docker_container`, `docker_image`|gerenciar containers e imagens|
|Cloud|`amazon.aws.ec2_instance`, `azure.azcollection.*`, `google.cloud.*`|provisionar recursos em nuvem|
|Diversos|`debug`, `pause`, `wait_for`, `cron`, `mount`|imprimir valores, pausar execução, esperar porta abrir, agendar tarefas|

**Boa prática:** sempre prefira um módulo específico (`apt`, `copy`, `service`) a `shell`/`command`, porque módulos são idempotentes — rodar de novo não muda nada se já está no estado desejado. `shell`/`command` não têm essa garantia por padrão.

---

## 7. Variáveis

### Onde declarar (ordem de precedência, do menor para o maior peso, resumida)

```text
defaults da role  →  inventory (vars de grupo/host)  →  vars da play  →  vars da task  →  extra vars (-e na linha de comando)
```

```yaml
# Direto no playbook

vars:
  porta: 8080

# Em arquivo separado

vars_files:
  - vars/producao.yml
```

```ini
# No inventário

[web:vars]
ambiente=producao
```

```bash
# Via linha de comando (maior precedência)

ansible-playbook site.yml -e "ambiente=homologacao"
```

### Usando variáveis (Jinja2)

```yaml
- name: Exibir variável
  debug:
    msg: "Ambiente atual: {{ ambiente }}"
```

### Registrar saída de uma task em variável

```yaml
- name: Verificar versão instalada
  command: nginx -v
  register: resultado

- name: Mostrar resultado
  debug:
    var: resultado.stdout
```

---

## 8. Facts (informações coletadas automaticamente)

```yaml
- name: Mostrar sistema operacional
  debug:
    msg: "{{ ansible_facts['os_family'] }} - {{ ansible_facts['distribution'] }}"
```

```bash
ansible web -m setup                          # ver todos os facts disponíveis
ansible web -m setup -a "filter=ansible_eth*"  # filtrar por padrão
```

Facts comuns: `ansible_hostname`, `ansible_os_family`, `ansible_distribution`, `ansible_default_ipv4.address`, `ansible_memtotal_mb`.

---

## 9. Condicionais, loops e handlers

### Condicional (`when`)

```yaml
- name: Instalar pacote só no Debian/Ubuntu
  apt:
    name: nginx
    state: present
  when: ansible_facts['os_family'] == "Debian"
```

### Loop

```yaml
- name: Instalar múltiplos pacotes
  apt:
    name: "{{ item }}"
    state: present
  loop:
    - nginx
    - git
    - curl
```

```yaml
- name: Criar múltiplos usuários
  user:
    name: "{{ item.nome }}"
    groups: "{{ item.grupo }}"
  loop:
    - { nome: "ana", grupo: "devs" }
    - { nome: "bruno", grupo: "ops" }
```

### Handlers (executados só quando notificados, e só uma vez mesmo se notificado várias vezes)

```yaml
tasks:
  - name: Atualizar configuração
    template:
      src: app.conf.j2
      dest: /etc/app/app.conf
    notify: Reiniciar aplicação

handlers:
  - name: Reiniciar aplicação
    service:
      name: app
      state: restarted
```

---

## 10. Templates (Jinja2)

Arquivo `templates/nginx.conf.j2`:

```nginx
server {
    listen {{ porta }};
    server_name {{ ansible_facts['hostname'] }};

    {% if ambiente == "producao" %}
    access_log /var/log/nginx/access.log;
    {% endif %}

    {% for rota in rotas %}
    location {{ rota.caminho }} {
        proxy_pass {{ rota.destino }};
    }
    {% endfor %}
}
```

```yaml
- name: Gerar configuração a partir de template
  template:
    src: nginx.conf.j2
    dest: /etc/nginx/conf.d/app.conf
  notify: Reiniciar Nginx
```

- `template` processa Jinja2 (variáveis, `if`, `for`) — use para arquivos que mudam conforme o host/ambiente.
- `copy` apenas copia o arquivo como está — use para arquivos estáticos.

---

## 11. Roles (organização e reutilização)

### Estrutura padrão de uma role

```text
roles/
└── nginx/
    ├── tasks/
    │   └── main.yml          # tasks principais
    ├── handlers/
    │   └── main.yml          # handlers da role
    ├── templates/
    │   └── nginx.conf.j2
    ├── files/
    │   └── arquivo-estatico.txt
    ├── vars/
    │   └── main.yml          # variáveis fixas (alta precedência)
    ├── defaults/
    │   └── main.yml          # variáveis padrão (baixa precedência, sobrescrevíveis)
    └── meta/
        └── main.yml          # metadados e dependências de outras roles
```

### Criando uma role com scaffold automático

```bash
ansible-galaxy init roles/nginx
```

### Usando a role no playbook

```yaml
---
- name: Configurar servidores
  hosts: web
  become: true
  roles:
    - nginx
    - { role: firewall, vars: { porta_liberada: 443 } }
```

---

## 12. Ansible Galaxy (compartilhar e reutilizar código)

```bash
ansible-galaxy install geerlingguy.nginx          # instala uma role da comunidade
ansible-galaxy collection install community.docker  # instala uma collection
ansible-galaxy list                                # lista roles instaladas
ansible-galaxy init minha-role                     # cria esqueleto de uma role nova
```

Arquivo `requirements.yml` para versionar dependências do projeto:

```yaml
roles:
  - name: geerlingguy.nginx
    version: "3.1.0"
collections:
  - name: community.docker
    version: ">=3.0.0"
```

```bash
ansible-galaxy install -r requirements.yml
```

---

## 13. Ansible Vault (segredos e dados sensíveis)

```bash
ansible-vault create secrets.yml            # cria arquivo já criptografado
ansible-vault edit secrets.yml               # edita um arquivo criptografado
ansible-vault view secrets.yml                # visualiza sem editar
ansible-vault encrypt vars/producao.yml       # criptografa um arquivo existente
ansible-vault decrypt vars/producao.yml       # descriptografa
ansible-vault rekey secrets.yml               # troca a senha de criptografia

ansible-playbook site.yml --ask-vault-pass    # pede a senha na hora de rodar
ansible-playbook site.yml --vault-password-file ~/.vault_pass.txt  # lê senha de um arquivo
```

Criptografar só uma variável específica dentro de um arquivo normal:

```bash
ansible-vault encrypt_string 'senha-super-secreta' --name 'db_senha'
```

**Boa prática:** nunca commitar senhas em texto puro; sempre usar Vault para variáveis sensíveis (senhas de banco, chaves de API, tokens).

---

## 14. Tags

```yaml
tasks:
  - name: Instalar pacotes
    apt:
      name: nginx
      state: present
    tags:
      - instalacao

  - name: Configurar aplicação
    template:
      src: app.conf.j2
      dest: /etc/app/app.conf
    tags:
      - configuracao
      - deploy
```

```bash
ansible-playbook site.yml --tags "configuracao"       # roda só essas tasks
ansible-playbook site.yml --skip-tags "instalacao"    # pula essas tasks
ansible-playbook site.yml --list-tags                  # lista todas as tags do playbook
```

---

## 15. Estrutura de projeto recomendada (múltiplos ambientes)

```text
projeto-ansible/
├── ansible.cfg
├── inventory/
│   ├── producao/
│   │   ├── hosts.ini
│   │   └── group_vars/
│   │       └── all.yml
│   └── homologacao/
│       ├── hosts.ini
│       └── group_vars/
│           └── all.yml
├── group_vars/
│   └── all.yml               # variáveis globais para todos os grupos
├── host_vars/
│   └── web1.exemplo.com.yml  # variáveis específicas de um host
├── roles/
│   ├── nginx/
│   ├── banco-dados/
│   └── firewall/
├── site.yml                  # playbook principal, referencia as roles
├── requirements.yml
└── secrets.yml (criptografado com vault)
```

```bash
ansible-playbook -i inventory/producao site.yml
ansible-playbook -i inventory/homologacao site.yml
```

---

## 16. Depuração e boas práticas de troubleshooting

```bash
ansible-playbook site.yml --check --diff     # simula e mostra o que mudaria, sem aplicar
ansible-playbook site.yml -vvv                # log bem detalhado (útil para debugar conexão/módulos)
ansible-doc apt                                # documentação de um módulo direto no terminal
ansible-doc -l                                 # lista todos os módulos disponíveis
ansible-lint site.yml                          # analisa o playbook em busca de más práticas (ferramenta externa)
```

```yaml
- name: Debug de variável
  debug:
    var: minha_variavel

- name: Debug de mensagem customizada
  debug:
    msg: "Valor atual: {{ minha_variavel }}"

- name: Pausar execução manualmente
  pause:
    seconds: 10
```

---

## 17. Estratégias de execução (performance)

```yaml
- hosts: web
  strategy: free          # cada host avança nas tasks no seu próprio ritmo (padrão é "linear": espera todos)
  serial: 2                 # aplica em lotes de 2 hosts por vez (deploy gradual/rolling)
  forks: 10                 # quantidade de hosts processados em paralelo (padrão do ansible.cfg é 5)
```

- `serial` é essencial em deploys de produção para rolling updates (evitar derrubar todos os servidores ao mesmo tempo).
- `forks` no `ansible.cfg` controla o paralelismo global.

---

## Tabela-resumo rápida (cola de referência)

|Preciso de...|Comando/conceito|
|---|---|
|Testar se os hosts respondem|`ansible all -m ping`|
|Rodar comando rápido em vários hosts|`ansible web -m shell -a "comando"`|
|Rodar um playbook|`ansible-playbook site.yml`|
|Simular sem aplicar|`ansible-playbook site.yml --check --diff`|
|Rodar só em um host/grupo|`ansible-playbook site.yml --limit web1`|
|Rodar só tasks específicas|`ansible-playbook site.yml --tags "deploy"`|
|Ver documentação de um módulo|`ansible-doc nome_do_modulo`|
|Criar segredo criptografado|`ansible-vault create secrets.yml`|
|Rodar playbook com vault|`ansible-playbook site.yml --ask-vault-pass`|
|Criar estrutura de role|`ansible-galaxy init roles/nome`|
|Instalar role/collection da comunidade|`ansible-galaxy install nome` / `collection install`|
|Ver todos os facts de um host|`ansible host -m setup`|
|Fazer deploy gradual (rolling)|`serial: N` no playbook|
|Reiniciar serviço só se algo mudou|`notify:` + bloco `handlers:`|

---

**Dica final:** o ciclo mais comum de um DevOps no dia a dia é: escrever/ajustar roles em `roles/`, versionar segredos com `ansible-vault`, testar com `--check --diff` antes de aplicar de verdade, e rodar com `--limit` num host de teste antes de liberar para o `all` ou usar `serial` para rollout gradual em produção. Dominando isso, a maior parte do uso prático de Ansible em operação já está coberta.

## Exemplos nesta pasta

- [deploy_app.yml](deploy_app.yml)
- [patch_servers.yml](patch_servers.yml)

## Ligações

- Área: [[Ferramentas]]
- [[Terraform]]
- [[Automação de redes (NetDevOps)]]
- [[PoC - Esteira GitOps]]
