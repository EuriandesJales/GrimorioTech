---
tipo: nota
area: ferramentas
status: rascunho
criado: 2026-09-23
revisar_em:
tags:
  - terraform
  - iac
  - devops
---
# Terraform: infraestrutura como código

Referência técnica sobre o que é o Terraform, por que ele é usado, seus principais conceitos e as operações e estrutura de arquivos do dia a dia.

---

## 1. O que é e por que é usado

**Terraform** é uma ferramenta de **IaC (Infrastructure as Code — Infraestrutura como Código)**, criada pela HashiCorp. Em vez de criar servidores, redes, bancos de dados e outros recursos clicando em painéis (AWS Console, Azure Portal, etc.), você **descreve o estado desejado da infraestrutura em arquivos de texto** (linguagem própria, HCL), e o Terraform se encarrega de criar, alterar ou destruir os recursos reais para que correspondam a essa descrição.

### Por que usar Terraform (e não clicar direto no console)

|Problema sem IaC|Solução com Terraform|
|---|---|
|Infra criada manualmente não é rastreável|Código versionado no Git → histórico, revisão, rollback|
|Difícil replicar ambiente (dev, homolog, produção)|Mesmo código, variáveis diferentes → ambientes idênticos|
|Mudanças manuais geram "drift" (divergência) sem controle|`terraform plan` mostra exatamente o que vai mudar antes de aplicar|
|Multi-cloud exige aprender várias interfaces distintas|Mesma linguagem (HCL) para AWS, Azure, GCP, Kubernetes, etc.|
|Documentação da infraestrutura fica desatualizada|O próprio código É a documentação, sempre atual|

### Diferença importante: Terraform x Ansible

- **Terraform** é **declarativo e focado em provisionamento**: ele cria/gerencia o ciclo de vida de recursos de infraestrutura (VMs, redes, bancos, buckets) e mantém um "estado" de tudo que gerencia.
- **[[Ansible]]** é mais focado em **configuração** dentro dos servidores já existentes (instalar pacotes, subir serviços). É comum usar os dois juntos: Terraform cria a VM, Ansible a configura por dentro.

---

## 2. Conceitos fundamentais

|Termo|O que é|
|---|---|
|IaC|Prática de descrever infraestrutura como código, versionável e reproduzível|
|HCL (HashiCorp Configuration Language)|A linguagem de configuração usada nos arquivos `.tf`|
|Provider|Plugin que conecta o Terraform a uma plataforma (AWS, Azure, GCP, Kubernetes, Docker, GitHub...)|
|Resource|Um componente de infraestrutura gerenciado (uma VM, uma rede, um bucket, um banco de dados)|
|Data source|Consulta de informação **já existente** (não gerenciada pelo Terraform), usada como referência|
|State (estado)|Arquivo (`terraform.tfstate`) que guarda o mapeamento entre o código e os recursos reais criados|
|Backend|Onde o state é armazenado (local, S3, Terraform Cloud, Azure Blob, etc.)|
|Plan|Simulação do que vai ser criado/alterado/destruído, sem aplicar de fato|
|Apply|Execução real das mudanças planejadas|
|Module|Conjunto reutilizável de arquivos `.tf`, como uma "função" de infraestrutura|
|Variable (input)|Parâmetro configurável, evita hardcode de valores no código|
|Output|Valor exposto após o `apply` (ex: IP público de uma VM criada)|
|Workspace|Mecanismo para gerenciar múltiplos estados isolados a partir do mesmo código|
|Drift|Divergência entre o que está no código e o que realmente existe na infraestrutura|
|Provisioner|Mecanismo (menos recomendado hoje) para rodar scripts dentro do recurso recém-criado|
|Lock (state locking)|Trava que impede duas execuções simultâneas de mexerem no mesmo state ao mesmo tempo|

**Fluxo mental:** escrever código (`.tf`) → `terraform init` (baixa providers) → `terraform plan` (simula) → `terraform apply` (aplica) → estado é salvo/atualizado no `state`

---

## 3. Instalação e primeiros passos

```bash
# instalação (exemplo Linux via gerenciador de pacotes da HashiCorp, ou binário direto)

terraform version              # verifica versão instalada

mkdir meu-projeto && cd meu-projeto
touch main.tf
```

Estrutura mínima de um arquivo `main.tf`:

```hcl
terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = "us-east-1"
}

resource "aws_instance" "servidor_web" {
  ami           = "ami-0c55b159cbfafe1f0"
  instance_type = "t2.micro"

  tags = {
    Name = "servidor-web"
  }
}
```

---

## 4. Principais operações (workflow)

```bash
terraform init          # baixa os providers/módulos necessários; roda 1x por projeto (ou quando providers/backend mudam)
terraform validate      # valida a sintaxe dos arquivos .tf, sem consultar a cloud
terraform fmt           # formata o código no padrão oficial (indentação, espaçamento)
terraform plan          # mostra o que SERIA criado/alterado/destruído (não aplica nada)
terraform apply         # aplica as mudanças de fato (pede confirmação, a menos que use -auto-approve)
terraform destroy       # destrói todos os recursos gerenciados por aquele state
terraform show          # mostra o state atual de forma legível
terraform state list    # lista todos os recursos rastreados no state
terraform output        # mostra os valores de output definidos
```

### Variações úteis

```bash
terraform plan -out=plano.tfplan          # salva o plano em arquivo, para aplicar depois exatamente esse plano
terraform apply plano.tfplan               # aplica um plano salvo anteriormente (mais seguro em pipelines de CI/CD)
terraform apply -auto-approve              # aplica sem pedir confirmação (uso comum em automação/CI)
terraform destroy -target=aws_instance.servidor_web   # destrói só um recurso específico
terraform apply -target=aws_instance.servidor_web     # aplica só um recurso específico
terraform apply -var="ambiente=producao"   # passa uma variável pela linha de comando
terraform apply -var-file="producao.tfvars"  # usa um arquivo de variáveis específico
```

**Regra prática de segurança:** sempre rode `terraform plan` antes de `apply` e leia a saída com atenção — ela usa `+` (criar), `-` (destruir) e `~` (modificar) para indicar o que vai acontecer. Um `-/+` (destruir e recriar) em produção merece atenção redobrada.

---

## 5. Providers

Providers são os plugins que traduzem o HCL em chamadas de API de cada plataforma.

```hcl
terraform {
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
    google = {
      source  = "hashicorp/google"
      version = "~> 5.0"
    }
  }
  required_version = ">= 1.5.0"
}

provider "aws" {
  region = "us-east-1"
}
```

Exemplos comuns de providers: `hashicorp/aws`, `hashicorp/azurerm`, `hashicorp/google`, `hashicorp/kubernetes`, `hashicorp/helm`, `hashicorp/docker`, `cloudflare/cloudflare`, `hashicorp/github`.

Múltiplos providers da mesma plataforma (ex: multi-região) usam `alias`:

```hcl
provider "aws" {
  alias  = "oregon"
  region = "us-west-2"
}

resource "aws_instance" "servidor_oregon" {
  provider = aws.oregon
  # ...
}
```

---

## 6. Resources (o coração do Terraform)

```hcl
resource "<tipo_do_recurso>" "<nome_local>" {
  argumento1 = "valor"
  argumento2 = "valor"
}
```

```hcl
resource "aws_s3_bucket" "dados" {
  bucket = "meu-bucket-exemplo-2026"
}

resource "aws_security_group" "web_sg" {
  name = "permitir-http"

  ingress {
    from_port   = 80
    to_port     = 80
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }
}
```

- `tipo_do_recurso` é definido pelo provider (ex: `aws_instance`, `azurerm_virtual_machine`).
- `nome_local` é um apelido usado só dentro do código Terraform, para referenciar o recurso em outros lugares.

### Referenciando um recurso a partir de outro (dependência implícita)

```hcl
resource "aws_instance" "servidor" {
  ami                    = "ami-0c55b159cbfafe1f0"
  instance_type          = "t2.micro"
  vpc_security_group_ids = [aws_security_group.web_sg.id]
}
```

O Terraform detecta automaticamente que `servidor` depende de `web_sg` e cria na ordem correta.

### Dependência explícita (quando não há referência direta)

```hcl
resource "aws_instance" "servidor" {
  # ...
  depends_on = [aws_s3_bucket.dados]
}
```

---

## 7. Data Sources (consultar o que já existe)

Diferente de `resource` (que cria/gerencia algo), `data` apenas **lê** informação já existente, sem controlá-la.

```hcl
data "aws_ami" "ubuntu_mais_recente" {
  most_recent = true
  owners      = ["099720109477"]

  filter {
    name   = "name"
    values = ["ubuntu/images/hvm-ssd/ubuntu-jammy-*"]
  }
}

resource "aws_instance" "servidor" {
  ami           = data.aws_ami.ubuntu_mais_recente.id
  instance_type = "t2.micro"
}
```

---

## 8. Variáveis (input variables)

Arquivo `variables.tf`:

```hcl
variable "ambiente" {
  description = "Ambiente de deploy (dev, homolog, producao)"
  type        = string
  default     = "dev"
}

variable "instance_type" {
  type    = string
  default = "t2.micro"
}

variable "tags_padrao" {
  type = map(string)
  default = {
    projeto = "meu-app"
  }
}
```

Usando a variável no código:

```hcl
resource "aws_instance" "servidor" {
  instance_type = var.instance_type
  tags          = var.tags_padrao
}
```

### Formas de passar valores para as variáveis (ordem de precedência, do menor para o maior)

```text
default no bloco variable  →  arquivo terraform.tfvars (carregado automaticamente)  →  arquivo *.auto.tfvars  →  -var-file na linha de comando  →  -var na linha de comando  →  variável de ambiente TF_VAR_nome
```

Arquivo `terraform.tfvars`:

```hcl
ambiente      = "producao"
instance_type = "t3.medium"
```

Variável de ambiente:

```bash
export TF_VAR_instance_type="t3.large"
```

---

## 9. Outputs (valores de saída)

Arquivo `outputs.tf`:

```hcl
output "ip_publico" {
  description = "IP público do servidor criado"
  value       = aws_instance.servidor.public_ip
}

output "endpoint_banco" {
  value     = aws_db_instance.principal.endpoint
  sensitive = true    # esconde o valor no output padrão do terminal
}
```

```bash
terraform output                    # mostra todos os outputs
terraform output ip_publico          # mostra um output específico
terraform output -json               # em formato JSON (útil para consumir em scripts/CI)
```

---

## 10. State (o arquivo mais crítico do Terraform)

O `terraform.tfstate` guarda o mapeamento entre o código e os recursos reais — é como o Terraform "sabe" o que já existe.

```bash
terraform state list                          # lista recursos no state
terraform state show aws_instance.servidor    # detalhes de um recurso específico no state
terraform state mv aws_instance.antigo aws_instance.novo   # renomeia um recurso no state (sem recriar na cloud)
terraform state rm aws_instance.servidor       # remove do state SEM destruir o recurso real (ele "some" do controle do Terraform)
terraform import aws_instance.servidor i-0123456789   # traz um recurso já existente na cloud PARA dentro do state
```

**Cuidados importantes:**

- **Nunca edite o `.tfstate` manualmente.**
- **Nunca versione o `.tfstate` no Git** em texto puro — ele pode conter dados sensíveis (senhas, chaves) e gera conflitos entre pessoas do time.
- Em equipe, use sempre um **backend remoto** com **locking** (trava), para duas pessoas não aplicarem mudanças ao mesmo tempo.

### Backend remoto (exemplo com AWS S3 + DynamoDB para lock)

```hcl
terraform {
  backend "s3" {
    bucket         = "meu-bucket-terraform-state"
    key            = "projetos/app/terraform.tfstate"
    region         = "us-east-1"
    dynamodb_table = "terraform-locks"
    encrypt        = true
  }
}
```

Outras opções comuns de backend: Terraform Cloud/HCP Terraform, Azure Blob Storage, Google Cloud Storage.

---

## 11. Modules (reutilização de código)

Um módulo é uma pasta com arquivos `.tf` que pode ser reutilizada e parametrizada, como uma "função" de infraestrutura.

### Estrutura de um módulo

```text
modulos/
└── servidor-web/
    ├── main.tf          # resources do módulo
    ├── variables.tf      # inputs que o módulo aceita
    ├── outputs.tf        # valores que o módulo expõe
    └── README.md
```

`modulos/servidor-web/main.tf`:

```hcl
resource "aws_instance" "este" {
  ami           = var.ami
  instance_type = var.tipo_instancia
  tags          = { Name = var.nome }
}
```

### Usando o módulo no projeto principal

```hcl
module "web1" {
  source         = "./modulos/servidor-web"
  ami            = "ami-0c55b159cbfafe1f0"
  tipo_instancia = "t2.micro"
  nome           = "web1"
}

module "web2" {
  source         = "./modulos/servidor-web"
  ami            = "ami-0c55b159cbfafe1f0"
  tipo_instancia = "t2.small"
  nome           = "web2"
}
```

- `source` pode ser um caminho local, um repositório Git, ou o **Terraform Registry** (`source = "terraform-aws-modules/vpc/aws"`), que tem módulos prontos e mantidos pela comunidade para praticamente qualquer caso de uso comum.

```bash
terraform get           # baixa/atualiza módulos referenciados (também roda dentro do init)
```

---

## 12. Meta-argumentos: `count` e `for_each`

Usados para criar múltiplas instâncias de um mesmo recurso sem repetir código.

### `count` (baseado em índice numérico)

```hcl
resource "aws_instance" "servidor" {
  count         = 3
  ami           = "ami-0c55b159cbfafe1f0"
  instance_type = "t2.micro"
  tags = {
    Name = "servidor-${count.index}"
  }
}
```

### `for_each` (baseado em um mapa ou conjunto — mais seguro para evitar recriação acidental)

```hcl
variable "servidores" {
  type = map(string)
  default = {
    web = "t2.micro"
    api = "t2.small"
  }
}

resource "aws_instance" "servidor" {
  for_each      = var.servidores
  ami           = "ami-0c55b159cbfafe1f0"
  instance_type = each.value
  tags = {
    Name = each.key
  }
}
```

**Regra prática:** prefira `for_each` a `count` quando os itens têm identidade própria (nomes), porque remover um item do meio de uma lista com `count` pode fazer o Terraform recriar todos os recursos seguintes — com `for_each` isso não acontece.

---

## 13. Expressões condicionais e funções

```hcl
# Condicional (ternário)

instance_type = var.ambiente == "producao" ? "t3.large" : "t2.micro"

# Funções embutidas comuns

locals {
  nome_completo = "${var.projeto}-${var.ambiente}"
  lista_upper   = [for s in var.lista, upper(s)]
}
```

Funções úteis: `length()`, `join()`, `split()`, `lookup()`, `merge()`, `concat()`, `file()`, `templatefile()`, `coalesce()`.

### `locals` (valores computados/reutilizados dentro do código, não são inputs externos)

```hcl
locals {
  ambiente_tag = upper(var.ambiente)
}

resource "aws_instance" "servidor" {
  tags = {
    Ambiente = local.ambiente_tag
  }
}
```

---

## 14. Workspaces (múltiplos estados a partir do mesmo código)

```bash
terraform workspace list          # lista workspaces existentes
terraform workspace new homolog    # cria e muda para um novo workspace
terraform workspace select prod    # muda para um workspace existente
terraform workspace show           # mostra o workspace atual
```

```hcl
resource "aws_instance" "servidor" {
  tags = {
    Ambiente = terraform.workspace
  }
}
```

**Observação prática:** workspaces são úteis para variações pequenas do mesmo ambiente, mas para ambientes muito diferentes (dev/homolog/produção com configurações bem distintas), a prática mais comum no mercado é usar **pastas separadas por ambiente** com seus próprios arquivos `.tfvars` e backends, em vez de depender só de workspaces.

---

## 15. Estrutura de projeto recomendada

```text
projeto-terraform/
├── ambientes/
│   ├── dev/
│   │   ├── main.tf
│   │   ├── variables.tf
│   │   ├── terraform.tfvars
│   │   └── backend.tf
│   └── producao/
│       ├── main.tf
│       ├── variables.tf
│       ├── terraform.tfvars
│       └── backend.tf
├── modulos/
│   ├── vpc/
│   ├── servidor-web/
│   └── banco-dados/
├── .gitignore              # ignora .terraform/, *.tfstate, *.tfvars com segredo
└── README.md
```

`.gitignore` típico:

```text
.terraform/
*.tfstate
*.tfstate.backup
*.tfvars
!example.tfvars
.terraform.lock.hcl
```

(Obs: algumas equipes optam por versionar o `.terraform.lock.hcl` para travar versões de provider — nesse caso ele **não** entra no `.gitignore`.)

---

## 16. Segurança e boas práticas

- **Nunca** coloque senhas/chaves diretamente no código `.tf` — use variáveis marcadas como `sensitive`, um cofre de segredos (Vault, AWS Secrets Manager) ou variáveis de ambiente.
- Use `terraform plan` sempre antes de `apply`, principalmente em produção.
- Use backend remoto com **lock** em qualquer projeto com mais de uma pessoa.
- Fixe as versões de provider (`required_providers` com `version`) para evitar quebras inesperadas.
- Separe ambientes fisicamente (pastas/backends diferentes) para reduzir o risco de aplicar em produção por engano.
- Rode `terraform fmt` e `terraform validate` no CI antes de qualquer `plan`/`apply`.
- Considere ferramentas complementares: `tflint` (lint), `checkov`/`tfsec` (segurança), `terraform-docs` (documentação automática de módulos).

```hcl
variable "senha_banco" {
  type      = string
  sensitive = true
}
```

---

## Tabela-resumo rápida (cola de referência)

| Preciso de...                                | Comando/conceito                                                     |
| -------------------------------------------- | -------------------------------------------------------------------- |
| Iniciar um projeto / baixar providers        | `terraform init`                                                     |
| Ver o que vai mudar antes de aplicar         | `terraform plan`                                                     |
| Aplicar as mudanças                          | `terraform apply`                                                    |
| Destruir tudo que o Terraform gerencia       | `terraform destroy`                                                  |
| Formatar o código                            | `terraform fmt`                                                      |
| Validar sintaxe                              | `terraform validate`                                                 |
| Ver recursos no state                        | `terraform state list`                                               |
| Trazer recurso já existente para o Terraform | `terraform import`                                                   |
| Ver valores de saída                         | `terraform output`                                                   |
| Criar recurso do tipo X                      | `resource "tipo" "nome" { ... }`                                     |
| Consultar algo já existente (sem gerenciar)  | `data "tipo" "nome" { ... }`                                         |
| Parametrizar valores                         | `variable "nome" { ... }` + `var.nome`                               |
| Reutilizar bloco de infraestrutura           | `module "nome" { source = "./caminho" }`                             |
| Criar N recursos iguais                      | `count = N` ou `for_each = mapa`                                     |
| Guardar o state em equipe, com trava         | `backend "s3" { ... }` (ou Terraform Cloud, Azure Blob, etc.)        |
| Separar ambientes com o mesmo código         | `terraform workspace` (uso pontual) ou pastas separadas (mais comum) |

---

**Dica final:** o ciclo mais comum no dia a dia é: escrever/ajustar o código em módulos reutilizáveis, rodar `terraform fmt` + `terraform validate`, revisar com `terraform plan` (ou integrar isso no Pull Request via CI), e só então `terraform apply` — de preferência com backend remoto e lock ativado. Dominando `init → plan → apply → state → module`, a maior parte do uso prático do Terraform em operação já está coberta.

## Exemplos nesta pasta

- [backend.tf](backend.tf)
- [ec2-instance-module.tf](ec2-instance-module.tf)
- [terraform-pipeline.sh](terraform-pipeline.sh)

> [!warning]
> `terraform apply` cria recursos que podem gerar cobrança.

## Ligações

- Área: [[Ferramentas]]
- [[Ansible]]
- [[Automação de redes (NetDevOps)]]
- [[PoC - Esteira GitOps]]
