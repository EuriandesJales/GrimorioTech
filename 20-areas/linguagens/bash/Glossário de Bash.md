---
tipo: nota
area: bash
status: rascunho
criado: 2026-04-30
revisar_em:
tags:
  - bash
  - sintaxe
---
# Glossário de Bash

Este glossário conecta conceitos de lógica de programação (que você já domina) com a sintaxe equivalente em Bash. A ideia é servir de "dicionário de tradução" para você começar a escrever scripts rapidamente.

---

## 1. Variáveis

**Lógica:** um espaço nomeado que guarda um valor.

```bash
nome="João"          # atribuição de valor  
idade=30
echo "$nome tem $idade anos"
```

- Não existe tipagem declarada (tudo é string por padrão, mas números são tratados como tais em contextos aritméticos).
- Para usar o valor, prefixe com `$`: `$nome` ou `${nome}` (a segunda forma evita =ambiguidade quando colado a outro texto: `${nome}s`).
- Variáveis de ambiente (globais do sistema): `$HOME`, `$PATH`, `$USER`.

---

## 2. Entrada e saída (I/O)

**Lógica:** ler dado do usuário / imprimir na tela.

```bash
echo "Digite seu nome:"
read nome
echo "Olá, $nome"
```

- `echo` = print
- `read` = input
- `printf` = print formatado (tipo `printf` do C), mais previsível que `echo`.

---

## 3. Condicionais (if/else)

**Lógica:** `if (condição) { } else { }`

```bash
if [ "$idade" -ge 18 ]; then
    echo "Maior de idade"
elif [ "$idade" -ge 13 ]; then
    echo "Adolescente"
else
    echo "Criança"
fi
```

Pontos-chave:

- `[ ]` é na verdade um comando (`test`). Precisa de espaços dentro dos colchetes.
- `[[ ]]` é uma versão mais moderna e segura (suporta `&&`, `||`, regex `=~`), prefira ela para strings.
- Bloco sempre fecha com `fi` (if invertido), assim como `do...done` e `case...esac`.

### Operadores de comparação

| Lógica      | Números (`[ ]`) | Strings (`[[ ]]`)       |
| ----------- | --------------- | ----------------------- |
| igual       | `-eq`           | `==`                    |
| diferente   | `-ne`           | `!=`                    |
| maior       | `-gt`           | `>` (dentro de `[[ ]]`) |
| menor       | `-lt`           | `<`                     |
| maior/igual | `-ge`           | —                       |
| menor/igual | `-le`           | —                       |
| E lógico    | `&&`            | `&&`                    |
| OU lógico   | `\|`            | `\|`                    |
| NÃO lógico  | `!`             | `!`                     |

### Testes de arquivo (muito usados em scripts)

```bash
[ -f "$arquivo" ]   # é um arquivo comum?
[ -d "$pasta" ]     # é um diretório?
[ -e "$caminho" ]   # existe?
[ -x "$arquivo" ]   # é executável?
```

---

## 4. Laços de repetição (loops)

### `for` — quando você sabe a coleção/intervalo

```bash
for i in 1 2 3 4 5; do
    echo "Número: $i"
done

for i in {1..10}; do echo "$i"; done      # range
for i in $(seq 1 2 10); do echo "$i"; done # range com passo (1,3,5...)

for arquivo in *.txt; do
    echo "Processando $arquivo"
done
```

C-like, se preferir:

```bash
for ((i=0; i<10; i++)); do
    echo "$i"
done
```

### `while` — enquanto condição for verdadeira

```bash
contador=0
while [ "$contador" -lt 5 ]; do
    echo "Contador: $contador"
    contador=$((contador + 1))
done
```

### `until` — o inverso do while (roda até a condição ser verdadeira)

```bash
until [ "$contador" -ge 5 ]; do
    contador=$((contador + 1))
done
```

### `break` e `continue`

Funcionam exatamente como você espera: `break` sai do loop, `continue` pula para a próxima iteração.

---

## 5. Estrutura de múltipla escolha (switch/case)

**Lógica:** `switch (x) { case 1: ... }`

```bash
case "$opcao" in
    1)
        echo "Opção 1"
        ;;
    2|3)
        echo "Opção 2 ou 3"
        ;;
    *)
        echo "Opção inválida"
        ;;
esac
```

- `;;` é o equivalente ao `break` do switch.
- `*` é o `default`.
- Aceita padrões (glob), ex: `*.txt)` casa qualquer coisa terminando em `.txt`.

---

## 6. Funções

**Lógica:** bloco reutilizável de código, com parâmetros e retorno.

```bash
saudacao() {
    local nome=$1        # $1 = primeiro argumento (local = variável local à função)
    echo "Olá, $nome!"
}

saudacao "Maria"
```

Pontos importantes:

- Não existe `function nome(params)` com parênteses de parâmetros — os "parâmetros" são acessados como `$1`, `$2`, `$3`... dentro da função, igual aos argumentos de linha de comando.
- `$#` = quantidade de argumentos recebidos.
- `$@` = todos os argumentos.
- **"Retorno":** funções em Bash não retornam valores como em outras linguagens — `return` só devolve um código numérico (0-255), usado tipicamente para indicar sucesso/erro. Para "retornar" um valor de verdade, use `echo` dentro da função e capture com `$(...)`:

```bash
dobro() {
    echo $(( $1 * 2 ))
}

resultado=$(dobro 5)
echo "$resultado"   # 10
```

---

## 7. Arrays (vetores/listas)

**Lógica:** estrutura indexada que guarda vários valores.

```bash
frutas=("maçã" "banana" "uva")

echo "${frutas[0]}"        # primeiro elemento
echo "${frutas[@]}"        # todos os elementos
echo "${#frutas[@]}"       # tamanho do array

frutas+=("manga")          # adicionar elemento

for fruta in "${frutas[@]}"; do
    echo "$fruta"
done
```

Arrays associativos (equivalente a dicionário/hash map):

```bash
declare -A idades
idades["João"]=30
idades["Maria"]=25

echo "${idades["João"]}"

for chave in "${!idades[@]}"; do
    echo "$chave -> ${idades[$chave]}"
done
```

---

## 8. Operações aritméticas

**Lógica:** cálculos matemáticos.

```bash
a=5
b=3

soma=$((a + b))
echo $((a * b))
echo $((a / b))     # divisão inteira: dá 1
echo $((a % b))     # resto (módulo): dá 2

# Incremento

a=$((a + 1))
((a++))             # equivalente, dentro de contexto aritmético
```

- Bash só trabalha com **inteiros** nativamente. Para float, use `bc` ou `awk`:

```bash
echo "5 / 3" | bc -l
```

---

## 9. Comparação e "verdade" no Bash (importante!)

Diferente de outras linguagens, em Bash:

- **Código de saída `0` = sucesso/verdadeiro**
- **Qualquer código diferente de `0` = falha/falso**

Isso é o oposto do `true/false` booleano que você está acostumado. Todo comando, ao terminar, retorna esse código em `$?`.

```bash
ls /pasta/existente
echo $?    # 0 = deu certo

ls /pasta/inexistente
echo $?    # diferente de 0 = deu erro
```

Isso é o que permite:

```bash
comando1 && comando2   # roda comando2 SE comando1 teve sucesso (AND lógico)
comando1 || comando2   # roda comando2 SE comando1 falhou (OR lógico)
```

---

## 10. Strings — manipulação comum

```bash
texto="Olá Mundo"

echo "${#texto}"            # tamanho da string: 9
echo "${texto:0:3}"         # substring (do índice 0, 3 caracteres): "Olá"
echo "${texto/Mundo/Bash}"  # substituição: "Olá Bash"
echo "${texto^^}"           # maiúsculas
echo "${texto,,}"           # minúsculas

# Concatenação: é só colar

saudacao="Olá"
nome="Ana"
mensagem="$saudacao, $nome!"
```

Comparação de strings sempre com `[[ ]]` e `==`/`!=` (não use `-eq` para strings).

---

## 11. Tratamento de erros

**Lógica:** try/catch equivalente.

Bash não tem try/catch nativo, mas você simula com checagem de código de saída:

```bash
if ! comando_arriscado; then
    echo "Erro ao executar comando" >&2
    exit 1
fi
```

Boas práticas de robustez no início do script:

```bash
#!/bin/bash
set -e          # aborta o script se qualquer comando falhar
set -u          # erro se usar variável não definida
set -o pipefail # erro se qualquer parte de um pipe falhar
```

`trap` funciona como um "finally" ou tratador de sinal:

```bash
trap 'echo "Script interrompido"; exit 1' SIGINT
```

---

## 12. Escopo e ambiente

- Variáveis são **globais por padrão** dentro do script.
- Dentro de funções, use `local nome=valor` para escopo local (evita efeitos colaterais).
- `export VAR=valor` torna a variável visível para subprocessos (herança de escopo para processos filhos).

---

## 13. Argumentos de linha de comando (parâmetros do "main")

```bash
#!/bin/bash
# uso: ./script.sh arg1 arg2

echo "Nome do script: $0"
echo "Primeiro argumento: $1"
echo "Segundo argumento: $2"
echo "Todos os argumentos: $@"
echo "Quantidade de argumentos: $#"
```

---

## 14. Pipes e redirecionamento (composição de funções)

**Lógica:** encadear a saída de uma função como entrada de outra.

```bash
comando1 | comando2      # saída de comando1 vira entrada de comando2 (pipe)

comando > arquivo.txt    # redireciona saída (sobrescreve)
comando >> arquivo.txt   # redireciona saída (acrescenta)
comando < arquivo.txt    # usa arquivo como entrada
comando 2> erros.txt     # redireciona só os erros (stderr)
comando &> tudo.txt      # redireciona saída + erros
```

---

## 15. Execução em segundo plano / concorrência básica

```bash
comando_demorado &   # roda em background
wait                 # espera todos os processos em background terminarem
```

---

## Tabela-resumo rápida (cola de referência)

|Conceito de lógica|Bash|
|---|---|
|Variável|`var=valor` / `$var`|
|If/else|`if [[ ]]; then ... else ... fi`|
|Switch/case|`case ... in ... esac`|
|For|`for x in lista; do ... done`|
|While|`while [[ ]]; do ... done`|
|Função|`nome() { ... }`|
|Array|`arr=(a b c)` / `${arr[i]}`|
|Dicionário|`declare -A map`|
|Booleano (sucesso/falha)|código de saída `$?` (0 = true)|
|AND / OR|`&&` / `\|`|
|Try/catch|checar `$?` ou `set -e` + `trap`|
|Retorno de valor|`echo` + `$(...)` (captura)|
|Comentário|`# isso é um comentário`|

---

## Referência rápida de sintaxe

Resumo focado em sintaxe, para quem já domina a lógica de programação.

### Variáveis e Escopo

O Bash trata tudo como string por padrão. Não use espaços ao redor do operador `=`.

```bash
# Declaração

nome="Gemini"
readonly CONSTANTE="Valor Fixo"

# Referência (Sempre use aspas duplas para evitar Word Splitting)

echo "$nome"

# Comando para variável (Command Substitution)

data_atual=$(date +%Y-%m-%d)
```

### Tipos de Dados: Arrays e Dicionários

Arrays no Bash são indexados (base 0). Dicionários (Associative Arrays) exigem declaração explícita.

#### Arrays (Listas)

```bash
lista=("A" "B" "C")
lista+=("D")              # Append
echo "${lista[0]}"        # Acessar índice
echo "${lista[@]}"        # Todos os itens
echo "${#lista[@]}"       # Comprimento do array
```

#### Dicionários (Maps)

```bash
declare -A config
config=( ["porta"]=8080 ["host"]="localhost" )
echo "${config["porta"]}"
```

### Condicionais (if/else)

Use `[[ ... ]]` (testes estendidos) em vez de `[ ... ]` para maior segurança e recursos (como Regex).

```bash
if [[ "$var" == "valor" ]]; then
    # código
elif [[ "$var" =~ ^[0-9]+$ ]]; then # Regex
    # código
else
    # código
fi
```

#### Operadores de Comparação

| Tipo | Operador |
| :--- | :--- |
| **String** | `==`, `!=`, `-z` (vazia), `-n` (não vazia) |
| **Inteiro** | `-eq`, `-ne`, `-lt`, `-le`, `-gt`, `-ge` |
| **Arquivo** | `-e` (existe), `-f` (é arquivo), `-d` (é diretório) |

### Loops (Estruturas de Repetição)

#### For Loop (Estilo Lista)

```bash
for item in "${lista[@]}"; do
    echo "Item: $item"
done
```

#### For Loop (Estilo C)

```bash
for ((i=0; i<10; i++)); do
    echo "Contagem: $i"
done
```

#### While Loop

```bash
while [[ "$condicao" == "true" ]]; do
    # código
done
```

### Funções e Retorno

Funções não retornam valores como em Python; elas retornam um **Exit Code** (0-255). Para "retornar" dados, use `echo` e capture com Command Substitution.

```bash
minha_funcao() {
    local arg1="$1"  # Escopo local é essencial
    local arg2="$2"
    
    if [[ -z "$arg1" ]]; then
        return 1 # Erro (Exit Status)
    fi
    
    echo "$((arg1 + arg2))" # "Retorno" de dado
}

# Chamada e Captura

resultado=$(minha_funcao 10 20)
status=$? # Captura o return da última função
```

### Input e Argumentos

Captura de entrada do usuário e argumentos de linha de comando.

```bash
# Argumentos de script: $1, $2, ..., $n

# $@ = todos os argumentos

# $# = número de argumentos

# Input do usuário

read -p "Digite seu nome: " username
read -s -p "Senha: " password # -s para silent (esconde o input)
```

### Aritmética

Bash nativo só suporta inteiros.

```bash
# Sintaxe $(( ))

soma=$((10 + 5))
((contador++))
```

---

### 💡 Dicas de padrões de mercado

* **Shebang:** Sempre use `#!/usr/bin/env bash` para portabilidade.
* **Fail Fast:** Use `set -euo pipefail` no início do script para encerrar em caso de erro ou variáveis não definidas.
* **Shellcheck:** Sempre passe seus scripts no utilitário `shellcheck` para validar boas práticas e segurança.

## Ligações

- Área: [[Bash]]
- [[Glossário de Python]]
- [[Scripts de Linux]]
- [[Scripts de redes]]
