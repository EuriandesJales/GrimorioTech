---
tipo: mapa
---
# 🔗 Referências

Vídeos, textos, questões, cursos e materiais do NotebookLM. Crie uma nota pelo modelo **Referência** e ligue-a à nota que a usa.

> [!tip] NotebookLM
> Antes de publicar um link, confira em uma janela anônima se outra pessoa consegue abrir.

**Livros:** [[Criptografia e Segurança de Redes]] · [[Pentest em redes sem fio]] · [[LPIC-1 101-500 - material oficial]] · [[LPIC-1 102-500 - material oficial]] · [[LPI Linux Pro]] · [[Guia de boas práticas da LGPD]]

**Cursos:** [[Apostilas do Curso em Vídeo]]

## Todas

```base
filters:
  and:
    - 'tipo == "referencia"'
    - not:
        - file.inFolder("_sistema")
views:
  - type: table
    name: Referências
    order:
      - file.name
      - formato
      - area
      - link
```
