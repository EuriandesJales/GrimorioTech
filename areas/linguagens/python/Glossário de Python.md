---
tipo: nota
area: python
status: rascunho
criado: 2026-09-23
revisar_em:
tags:
  - python
  - sintaxe
---
# Glossário de Python

Mesma ideia do glossário de Bash: um "dicionário de tradução" entre lógica de programação e a sintaxe do Python. Boa notícia — Python é a linguagem que mais se parece com pseudocódigo, então essa tradução costuma ser bem direta.

---

## 1. Variáveis

**Lógica:** um espaço nomeado que guarda um valor.

```python
nome = "João"
idade = 30
print(nome, idade)
```

- Não precisa declarar tipo (tipagem dinâmica) — mas cada valor tem um tipo internamente (`str`, `int`, `float`, `bool`, `list`, `dict`, etc).
- Descobrir o tipo: `type(idade)` → `<class 'int'>`.
- Conversão de tipo: `int("10")`, `str(10)`, `float("3.14")`.

---

## 2. Entrada e saída (I/O)

```python
nome = input("Digite seu nome: ")
print(f"Olá, {nome}")       # f-string: forma moderna de formatar texto
```

- `print()` = saída
- `input()` = entrada (sempre retorna **string** — se quiser número, converta: `idade = int(input("Idade: "))`)

---

## 3. Condicionais (if/elif/else)

```python
if idade >= 18:
    print("Maior de idade")
elif idade >= 13:
    print("Adolescente")
else:
    print("Criança")
```

Pontos-chave:

- **Sem chaves `{}`** — o bloco é definido por indentação (geralmente 4 espaços). Isso é obrigatório, não estético.
- Sempre termina a linha da condição com `:`.
- `elif` = "else if".

### Operadores de comparação e lógicos

|Lógica|Python|
|---|---|
|igual|`==`|
|diferente|`!=`|
|maior|`>`|
|menor|`<`|
|maior/igual|`>=`|
|menor/igual|`<=`|
|E lógico|`and`|
|OU lógico|`or`|
|NÃO lógico|`not`|
|pertence a|`in`|

```python
if idade >= 18 and idade < 65:
    print("Adulto")

if nome in ["João", "Maria"]:
    print("Nome conhecido")
```

---

## 4. Laços de repetição (loops)

### `for` — quando você itera sobre uma coleção/intervalo

```python
for i in range(5):          # 0,1,2,3,4
    print(i)

for i in range(1, 11, 2):   # de 1 a 10, passo 2 → 1,3,5,7,9
    print(i)

frutas = ["maçã", "banana", "uva"]
for fruta in frutas:
    print(fruta)

for i, fruta in enumerate(frutas):   # com índice
    print(i, fruta)
```

### `while` — enquanto condição for verdadeira

```python
contador = 0
while contador < 5:
    print(contador)
    contador += 1
```

### `break` e `continue`

Idênticos ao conceito geral: `break` sai do loop, `continue` pula para a próxima iteração.

### List comprehension (atalho muito usado em Python para "loop + condição + criação de lista")

```python
pares = [x for x in range(10) if x % 2 == 0]
# equivale a:

pares = []
for x in range(10):
    if x % 2 == 0:
        pares.append(x)
```

---

## 5. Estrutura de múltipla escolha (switch/case)

Python (a partir da versão 3.10) tem `match/case`:

```python
match opcao:
    case 1:
        print("Opção 1")
    case 2 | 3:
        print("Opção 2 ou 3")
    case _:
        print("Opção inválida")
```

- `_` é o `default`.
- Em versões antigas (<3.10), o padrão era simular com `if/elif` encadeado, ou usar um dicionário de funções.

---

## 6. Funções

```python
def saudacao(nome):
    return f"Olá, {nome}!"

resultado = saudacao("Maria")
print(resultado)
```

Pontos importantes:

- `def nome(parâmetros):` + corpo indentado.
- `return` devolve **qualquer tipo de valor** (diferente do Bash, que só devolve código numérico).
- Parâmetros com valor padrão: `def saudacao(nome="visitante"):`
- Argumentos nomeados: `saudacao(nome="Ana")`
- Número variável de argumentos: `def soma(*args): return sum(args)`
- Funções são "cidadãs de primeira classe" — podem ser passadas como variáveis:

```python
def dobro(x):
    return x * 2

operacao = dobro
print(operacao(5))   # 10
```

---

## 7. Estruturas de dados (listas, tuplas, dicionários, conjuntos)

### Lista (array/vetor — mutável, ordenada)

```python
frutas = ["maçã", "banana", "uva"]
frutas.append("manga")
frutas[0]              # "maçã"
frutas[-1]             # último elemento: "manga"
len(frutas)            # tamanho: 4
frutas[1:3]            # fatiamento (slice): ["banana", "uva"]
```

### Tupla (como lista, mas imutável)

```python
coordenada = (10, 20)
x, y = coordenada       # desempacotamento
```

### Dicionário (mapa/hash map chave-valor)

```python
idades = {"João": 30, "Maria": 25}
idades["Pedro"] = 40          # adicionar
print(idades["João"])         # acessar
for chave, valor in idades.items():
    print(chave, valor)
```

### Conjunto (set — coleção sem duplicatas)

```python
numeros = {1, 2, 3, 3, 2}     # vira {1, 2, 3}
numeros.add(4)
```

---

## 8. Operações aritméticas

```python
a, b = 5, 3

print(a + b)     # soma
print(a - b)     # subtração
print(a * b)     # multiplicação
print(a / b)     # divisão real: 1.666...
print(a // b)    # divisão inteira: 1
print(a % b)     # módulo (resto): 2
print(a ** b)    # potência: 125

a += 1           # incremento (não existe a++ em Python!)
```

Python já trabalha nativamente com float — sem precisar de ferramentas externas como no Bash.

---

## 9. Booleanos e "verdade" em Python

Diferente do Bash, Python tem um tipo booleano de verdade: `True` e `False` (com maiúscula inicial).

```python
ativo = True
if ativo:
    print("Está ativo")
```

Valores considerados "falsy" (equivalem a `False` em contexto booleano): `0`, `0.0`, `""` (string vazia), `[]`, `{}`, `None`. Todo o resto é "truthy".

```python
lista = []
if not lista:
    print("Lista vazia")
```

---

## 10. Strings — manipulação comum

```python
texto = "Olá Mundo"

len(texto)                  # tamanho: 9
texto[0:3]                  # fatiamento: "Olá"
texto.replace("Mundo", "Python")   # substituição
texto.upper()                # maiúsculas
texto.lower()                # minúsculas
texto.split(" ")             # divide em lista: ["Olá", "Mundo"]
" ".join(["Olá", "Mundo"])   # junta lista em string
texto.strip()                 # remove espaços nas pontas

# Concatenação e formatação

nome = "Ana"
mensagem = f"Olá, {nome}!"    # f-string (recomendado)
mensagem2 = "Olá, " + nome + "!"
```

---

## 11. Tratamento de erros (try/except)

```python
try:
    resultado = 10 / 0
except ZeroDivisionError as e:
    print(f"Erro: {e}")
except Exception as e:
    print(f"Erro inesperado: {e}")
else:
    print("Deu tudo certo")        # roda se NÃO houve erro
finally:
    print("Sempre executa")        # roda sempre, com ou sem erro
```

- `raise Exception("mensagem")` — lançar um erro manualmente.
- Isso é conceitualmente idêntico ao try/catch de outras linguagens.

---

## 12. Escopo

```python
x = 10   # escopo global

def funcao():
    y = 5           # escopo local — só existe dentro da função
    print(x)         # pode LER variável global
    # mas para MODIFICAR a global, precisa declarar:

def outra_funcao():
    global x
    x = 20
```

---

## 13. Argumentos de linha de comando

```python
import sys

print(sys.argv)        # lista de argumentos, sys.argv[0] é o nome do script
print(sys.argv[1])     # primeiro argumento
```

Para scripts mais robustos, usa-se o módulo `argparse`.

---

## 14. Classes e Orientação a Objetos

```python
class Pessoa:
    def __init__(self, nome, idade):   # construtor
        self.nome = nome
        self.idade = idade

    def saudacao(self):                # método
        return f"Olá, meu nome é {self.nome}"

p = Pessoa("Ana", 25)
print(p.saudacao())
```

- `self` = referência ao próprio objeto (equivalente ao `this` de outras linguagens).
- `__init__` = construtor.
- Herança: `class Aluno(Pessoa):`

---

## 15. Módulos e organização de código

```python
# arquivo utilitarios.py

def somar(a, b):
    return a + b
```

```python
# outro arquivo

import utilitarios
print(utilitarios.somar(2, 3))

# ou

from utilitarios import somar
print(somar(2, 3))
```

```python
if __name__ == "__main__":
    # só roda se o arquivo for executado diretamente,
    # não quando importado por outro módulo
    main()
```

---

## 16. Concorrência básica / execução assíncrona (visão geral)

```python
import threading

def tarefa():
    print("Rodando em paralelo")

t = threading.Thread(target=tarefa)
t.start()
t.join()   # espera terminar
```

Para I/O assíncrono moderno, Python usa `async`/`await` (mais avançado, mas vale saber que existe):

```python
import asyncio

async def tarefa():
    await asyncio.sleep(1)
    print("Concluído")

asyncio.run(tarefa())
```

---

## Tabela-resumo rápida (cola de referência)

|Conceito de lógica|Python|
|---|---|
|Variável|`var = valor`|
|If/else|`if x: ... elif y: ... else: ...`|
|Switch/case|`match x: case 1: ...`|
|For|`for x in colecao: ...`|
|While|`while condicao: ...`|
|Função|`def nome(params): return valor`|
|Lista/array|`[1, 2, 3]`|
|Tupla (imutável)|`(1, 2, 3)`|
|Dicionário/mapa|`{"chave": "valor"}`|
|Conjunto|`{1, 2, 3}`|
|Booleano|`True` / `False`|
|AND / OR / NOT|`and` / `or` / `not`|
|Try/catch|`try: ... except Exception as e: ...`|
|Classe|`class Nome: def __init__(self): ...`|
|Comentário|`# isso é um comentário`|
|Bloco de código|indentação (sem chaves)|

## Ligações

- Área: [[Python]]
- [[Glossário de Bash]]
- [[uv]]
- [[Bibliotecas Python para automação]]
