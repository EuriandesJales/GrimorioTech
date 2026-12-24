# Como trabalhar neste repositório

Caderno público de estudos do Euriandes. É um vault do Obsidian, editado também no VS Code.

## Minha voz
- Escreva em português, em primeira pessoa e com palavras simples.
- Preserve o meu jeito de explicar. Não reescreva o que não pedi.
- Se não tiver certeza de algo, diga e indique onde conferir.

## Estudo
- Não resolva os meus exercícios. Dê pistas e revise a minha tentativa.
- Só mostre a solução se eu pedir.

## Formato de uma explicação
Ideia em uma frase, analogia, como funciona (Mermaid), exemplo que roda, armadilhas e perguntas para eu me testar.

## Obsidian
- Ligue notas com `[[wikilinks]]`.
- Toda nota nasce de um modelo em `_sistema/modelos/` e mantém as propriedades.
- Imagens ficam em `anexos/`, ao lado da nota.
- Destaques: `abstract`, `tip`, `warning`, `example`, `question`, `analogia`, `armadilha`.
- O código essencial aparece na nota; o arquivo executável fica ao lado.

## Cuidados (o repositório é público)
- Nunca incluir senhas, chaves, dados pessoais, livros ou apostilas de terceiros.
- Comandos que apagam ou alteram o sistema levam um aviso.
- Testes de segurança só em laboratório próprio ou autorizado.

## Público e privado
- `Estudos-privados/` é um repositório Git próprio e privado, ignorado pelo público. Guarda `livros` (PDFs) e as anotações privadas (daily, rotina, brainstorm).
- Nota privada pode apontar para pública. **Nunca o contrário**, nem em `Mapa.canvas` ou nos marcadores: o título já revela o conteúdo.
- Livro novo: PDF em `Estudos-privados/livros`, linha em `Livros.md`, na mesma pasta, e ficha pública em `referencias`, sem citar o arquivo.
- Ideia pessoal vai para `Estudos-privados/brainstorm`, não para o `inbox`, que é público.
- Buscas comuns pulam pastas ignoradas pelo Git. Para achar algo privado, procure direto em `Estudos-privados`.

## Organização
- Nota nova: ligue à área, às notas relacionadas e acrescente na lista "Por tema" da área.
- Nomes de nota são únicos no caderno inteiro.

## Git
- Confira em qual dos dois repositórios está antes do commit.
- Commit e push só quando eu pedir.
- Mensagem no formato `area: o que mudou`.
