---
tipo: nota
area: web
status: rascunho
criado: 2026-04-30
revisar_em:
tags:
  - html
  - css
---
# Curso de HTML5 e CSS3

## Módulos do curso

1. Primeiros passos em HTML+CSS

    Conhecimento básico, preparação do ambiente, semântica da HTML5, textos, títulos, ligações, multimídia, estilos.

2. Deixando as coisas mais bonitas

    Fundamentos do design, psicologia das cores, tipografia, elementos CSS, modelos de caixas, wireframe, responsividade

3. Colocando um protótipo no ar

    Versionamento de software, hospedagem de sites estáticos, tabelas.

4. Aprofundando os conhecimentos

    Quadros em linha, formulários, media queries, mobile first

5. Novas tecnologias

    Flexbox, grid layout, projeto final.

## Material Necessário

- Computador
- Celular
- Acesso à internet
- Caderno

## Material de Apoio/Links úteis

[https://github.com/gustavoguanabara/html-css](https://github.com/gustavoguanabara/html-css)

Referências: MDN (Mozilla Developer Network), WHATWG Living Standard, W3C Standards e W3Schools.

Livros sobre HTML e CSS:

- HTML5, Mark Pilgrim (O'Reilly)
- Flexbox in CSS, Estelle Weyl (O'Reilly)
- CSS e Grid Layout in CSS, Eric Meyer (O'Reilly)
- HTML5 e CSS3, Elizabeth Castro e Bruce Hyslop (Alta Books): se destaca por ser um livro mais teórico
- HTML e CSS, Elisabeth Robson e Eric Freeman (Alta Books)
- HTML&CSS, Jon Duckett (Alta Books)
- Crie seu próprio site, Nate Cooper e Kim Gee (Novatec)

Livros de design: Curso de design gráfico, A psicologia das cores e Pensar com tipos (Ellen Lupton).

### História do desenvolvimento da web

No início foi criada uma pequena rede chamada **ARPANET** com 4 computadores (1969).

Devido à variação de funcionamento dos mesmos, foi necessária a criação de um protocolo de transmissão de dados visando à consistência da informação, e assim se criou o **NCP**.

Porém, essa rede era muito limitada, pois, para um computador se comunicar, os outros tinham que parar, somente 1 computador conseguia fazer a transmissão por vez.

**Bob Kahn e Vint Cerf criaram os protocolos TCP e IP**. Usamos a junção de ambos os protocolos até hoje geralmente referidos como o protocolo TCP/IP.

Após a expansão desenfreada da ARPANET, foi necessário dividir a mesma em 3 partes:

- MILNET (Militar)
- NSFNET (Faculdades)
- COMERCIAIS (existiam várias)

Mas elas queriam conectar-se umas às outras, e assim foi criada a **INTERNETWORK**, que hoje conhecemos como internet.

Vídeo sobre como a internet funciona (Vox): <https://www.youtube.com/watch?v=TNQsmPf24go>

Tim Berners-Lee criou um novo protocolo, o HTTP, e a HTML, linguagem de marcação de texto, posteriormente criando o WWW. Marc Andreessen criou o primeiro navegador de internet como conhecemos hoje, um interpretador de HTML.

A web (HTTP) é só um dos serviços que rodam sobre a internet, ao lado de FTP, Gopher e e-mail (SMTP, POP3, IMAP).

## Algumas explicações técnicas

Os endereços IP são dinâmicos, tendo assim uma renovação para garantir mais segurança, porém como saber quem é quem nessa algazarra❓

DNS: lista de sites indexados com seus respectivos IPs, essencial para o funcionamento da internet como conhecemos hoje.

O cliente pergunta ao DNS qual é o IP do nome (ex.: `instagram.com`), recebe o endereço e só então fala com o servidor.

### O que são rotas?

As informações são “quebradas” em vários pacotes de bytes e transmitidas por diferentes trajetórias (Rotas) com o intuito de preservar a privacidade dos dados, dessa forma nenhum computador ou dispositivo possui a totalidade dos bytes, a não ser o que envia e o destinatário. As rotas são o “caminho” pré-determinado a ser utilizado na transferência de cada um desses pequenos pacotes de dados.

Para que o DNS consiga indicar o IP do servidor, é necessário indicar um domínio.

Site para adquirir informações sobre o IP:

[https://www.iplocation.net/myip](https://www.iplocation.net/myip)

### URL significa

**Uniform Resource Locator**, ou **Localizador Uniforme de Recursos** em português. É o endereço usado para localizar recursos na web, como páginas da internet, imagens, vídeos, entre outros.

Uma URL geralmente começa com "http://" ou "https://", seguido pelo nome do domínio (por exemplo, "[google.com](http://google.com)") e pode incluir outras informações, como pastas ou parâmetros de pesquisa.

Exemplo de URL:

`https://www.exemplo.com/pagina.html`

Nesse caso, `https://` é o protocolo, `www.exemplo.com` é o domínio, e `/pagina.html` é o caminho para um arquivo específico na web.

**gTLD** significa **Generic Top-Level Domain** (Domínio de Nível Superior Genérico).

Os **gTLDs** são a parte final de um nome de domínio na internet, depois do ponto, e são usados para categorizar ou classificar os tipos de sites. Os gTLDs não estão associados a um país ou região específica, ao contrário dos **ccTLDs** (Country Code Top-Level Domains), que são ligados a países (como `.br` para o Brasil ou `.us` para os Estados Unidos).

Exemplos de gTLDs incluem:

- **.com** – tradicionalmente usado para sites comerciais.
- **.org** – utilizado por organizações, especialmente sem fins lucrativos.
- **.net** – originalmente destinado a provedores de serviços de rede, mas agora usado de forma geral.
- **.edu** – reservado para instituições educacionais.

Nos últimos anos, muitos novos gTLDs foram lançados, permitindo maior flexibilidade, como **.tech**, **.shop**, **.app**, entre outros. Esses novos domínios ajudam a criar endereços de sites mais específicos e relevantes para diferentes áreas e interesses.

Curiosidade: HTML geralmente é referido como (a HTML) e CSS como (as CSS), pois HTML refere-se à linguagem HTML, portanto feminino, e CSS refere-se às folhas de estilo, portanto plural.

Curiosidade: o correto é afirmar que você desenvolve em HTML e não “eu programo em HTML”.

Glossário:

- HTML: Hypertext Markup Language (linguagem de marcação de hipertexto)
- CSS: Cascading Style Sheets (folhas de estilo em cascata)

## Capítulo 3 Aula 1 Diferença entre HTML, CSS e JavaScript

HTML: é todo o conteúdo da página: imagem, texto, vídeo, áudio, hiperlink. Um pequeno exemplo da estrutura de um código de marcação de texto:

```html
<h1>Exemplo de título</h1>        <!-- abertura da tag, conteúdo, fechamento -->
<img src="foto.png" alt="Foto">   <!-- parâmetro="valor" -->
```

CSS: é toda a estética da página, isto é, o design: blocos, cores, bordas, layout, posições, tamanhos, fontes, sombras e botões (ao menos a interface dos mesmos). Um exemplo de estrutura de código de CSS:

```css
h1 {                     /* seletor */
  font-family: Arial;    /* propriedade: valor; (uma declaração) */
  font-size: 20px;
  color: blue;
}
```

OBS: Toda declaração em CSS tem `;` no final

JavaScript: interações, menus interativos, popups, validações.

Extensão do Chrome para testar e exemplificar as diferenças entre as linguagens:

[https://chromewebstore.google.com/detail/web-developer/bfbameneiokkgbdmiekhjnmfkcnldhhm](https://chromewebstore.google.com/detail/web-developer/bfbameneiokkgbdmiekhjnmfkcnldhhm)

## Estrutura básica de documento HTML

```html
<!DOCTYPE html>
<html lang="pt-br">

    <head>
        <!-- área de configurações-->
        <meta charset="UTF-8"> <!--define o código de caracteres para UTF-8-->
        <meta name="viewport"
        content="width=device-width",
        initial-scale="1.0">  <!--"Cria" um objeto tamanho de tela e determina que o zoom dele será de 100% ou seja sua totalidade-->
        <title>Olá, Mundo!</title>
    </head>
    <body>
        <!-- Área de conteúdo do site-->
    </body>
</html>
```

## Front-end e Back end

- **Front-end:** client-side, tudo a que o cliente tem acesso, experiência do usuário; constantemente se une com o trabalho do design.
- **Back-end:** trabalha com as interações das tecnologias com o servidor, a comunicação. Exemplos de linguagens: PHP, JavaScript, C#, Python, Ruby, Java.

## Direitos autorais de imagem

Em tudo que tem o intuito de ser monetizado, é problemático não levar em conta os direitos autorais do conteúdo, pois ele pode ser não só passível de processo, mas também de ser retirado do ar, não somente pela empresa, mas até mesmo pela plataforma, que identifique isso e remaneje os royalties gerados com o conteúdo.

### Atenção: o seu site pode perder ranqueamento no Google e afins por possuir conteúdo autoral não licenciado

## Licenças de Uso de Imagens e Suas Características

Ao utilizar imagens na internet, é essencial entender os diferentes tipos de licenças disponíveis. Usar imagens sem permissão pode gerar penalizações legais e prejudicar o desempenho do seu site em mecanismos de busca. Abaixo, explicamos as principais licenças e suas características.

## 1. **Domínio Público (Public Domain)**

- As imagens estão **livres de direitos autorais**.
- Podem ser usadas para **qualquer propósito**, sem necessidade de atribuição.
- Exemplos: imagens do **Pixabay**, algumas obras antigas.

## 2. **Creative Commons (CC)**

A licença Creative Commons permite o uso gratuito, mas pode ter restrições. Os principais tipos são:

- **CC0 (Creative Commons Zero)**
    - Uso **totalmente livre**, sem necessidade de atribuição.
    - Ideal para projetos comerciais e pessoais.
- **CC BY (Atribuição)**
    - Pode ser usada para qualquer fim, **desde que o autor seja creditado**.
- **CC BY-SA (Atribuição-Compartilha Igual)**
    - Pode ser usada e modificada, **mas a obra derivada deve manter a mesma licença**.
- **CC BY-NC (Atribuição-Não Comercial)**
    - Uso **somente para fins não comerciais**.
    - Requer **crédito ao autor**.
- **CC BY-ND (Atribuição-Sem Derivações)**
    - Pode ser usada, **mas não pode ser modificada**.

## 3. **Licença Royalty-Free (RF)**

- Paga-se **uma vez** pela imagem e pode ser usada múltiplas vezes.
- **Não significa gratuita**, apenas que não há taxas adicionais por uso repetido.
- Bancos de imagens como **Shutterstock, Adobe Stock e iStock** oferecem esse tipo de licença.

## 4. **Direitos Gerenciados (RM - Rights Managed)**

- Licença exclusiva e restritiva.
- Uso específico (exemplo: **apenas para um site, em um país, por um período**).
- Normalmente, **mais cara** que outras licenças.

## 5. **Uso Justo (Fair Use)**

- Permite o uso de imagens protegidas **em certos casos**, como:
    - Educação e pesquisa.
    - Críticas e paródias.
    - Reportagens jornalísticas.
- **Não é uma licença oficial**, e o uso pode ser contestado legalmente.

## 📌 **Dicas para Usar Imagens Legalmente**

✅ Sempre **verifique a licença** antes de usar qualquer imagem.

✅ Se precisar de imagens gratuitas, use bancos como **Unsplash, Pexels e Pixabay**.

✅ Se for criar um site comercial, **considere comprar imagens em bancos pagos**.

✅ Sempre dê **crédito ao autor**, caso a licença exija.

Seguir essas diretrizes garante que seu site esteja em conformidade legal e evita problemas com direitos autorais. 🚀

Links úteis:

- [https://www.pexels.com/pt-br/](https://www.pexels.com/pt-br/)
- [https://unsplash.com/pt-br](https://unsplash.com/pt-br)

## Formatos de Imagens convencionalmente usados na web

- **JPEG:** funciona através de um algoritmo que agrupa pixels de cores parecidas ou iguais, diminuindo a densidade de pixels e, dessa forma, tornando a imagem compacta.
- **PNG:** imagem que permite transparência de fundo.
- **GIF:** imagem animada que permite transparência de fundo.
- **WebP:** criado pela Google visando unir as melhores características dos formatos de imagem do mercado, como compressão sem perdas, transparência, animação e compatibilidade.

### Uma pequena curiosidade:

### **📌 Por que existem duas versões?**

- Antigamente, o **Windows só permitia extensões de três letras**, então **.jpeg** foi abreviado para **.jpg**.
- No macOS e Linux, **.jpeg sempre foi suportado**.

## O que é semântica

**Semântica** é o estudo do **significado** das palavras, frases e símbolos em um determinado contexto. No desenvolvimento web, **semântica em HTML** significa usar as tags corretas para dar **significado ao conteúdo**, ajudando navegadores e mecanismos de busca a entenderem o propósito de cada parte da página.

## Por que é importante?

- **Acessibilidade:** Leitores de tela e outras tecnologias assistivas conseguem interpretar o conteúdo corretamente.
- **SEO (Otimização para Mecanismos de Busca):** O Google e outros motores de busca entendem melhor o que é importante na sua página, melhorando a classificação nos resultados de pesquisa.
- **Manutenção e colaboração:** O código fica mais organizado e fácil de entender para outros desenvolvedores.

### Exemplos:

- `<header>`: Cabeçalho da página ou seção.
- `<nav>`: Menu de navegação.
- `<article>`: Conteúdo independente, como uma postagem de blog.
- `<section>`: Agrupamento de conteúdo relacionado.
- `<footer>`: Rodapé da página ou seção.
- **`<strong>`** para **informações importantes**.
- **`<em>`** para **ênfase** ou **expressão emocional**.
- **`<u>`** só quando for **nome próprio** ou **termo especial**.
- `<address>`: indica um endereço

## DICA 💡

Utilize a função **Emmet: Envelope com a abreviatura** (*Emmet: Wrap with Abbreviation*), na paleta de comandos do VS Code, para envelopar um código, isto é, colocar um código dentro de outro sem a necessidade de dar CTRL+X CTRL+V.

## SEO

É a otimização do site para os algoritmos usados por mecanismos de busca para identificá-lo e indexá-lo.

## Ligações

- Área: [[Web]]
- [[Exercício 001 - Curso em Vídeo]]
- [[Apostilas do Curso em Vídeo]]
