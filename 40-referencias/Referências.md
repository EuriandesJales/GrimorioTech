---
tipo: mapa
---
# 🔗 Referências

Vídeos, textos, questões, cursos e materiais do NotebookLM. Crie uma nota pelo modelo **Referência** e ligue-a à nota que a usa.

> [!tip] NotebookLM
> Antes de publicar um link, confira em uma janela anônima se outra pessoa consegue abrir.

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
