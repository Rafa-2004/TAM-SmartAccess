# Diagramas (Mermaid)

Código Mermaid de todas as figuras do artigo científico do SmartAccess.

| Ficheiro | Figura no artigo | Tipo |
|---|---|---|
| `01-arquitetura.mmd` | Figura 1 · Arquitetura (porta, API, base de dados, app) | flowchart |
| `07-estados.mmd` | Figura 2 · Estados de cartão, porta e aula | stateDiagram |
| `08-modelo-dados.mmd` | Figura 3 · Modelo entidade-relacionamento (esquema `tam`) | erDiagram |
| `04-registo-dispositivo.mmd` | Figura 4 · Registo de uma porta nova pelo MAC | sequenceDiagram |
| `02-regra-decisao.mmd` | Figura 5 · Regra de decisão de `POST /api/access` | flowchart |
| `03-sequencia-aula.mmd` | Figura 6 · Aula aberta e fechada com cartão | sequenceDiagram |
| `06-contagem-passagens.mmd` | Figura 7 · Contagem com dois sensores | stateDiagram |
| `05-abertura-remota.mmd` | Figura 8 · Abertura remota pela app | sequenceDiagram |

## Como ver e exportar

- **No browser:** colar o conteúdo do ficheiro em https://mermaid.live e exportar em PNG ou SVG para o Word/LaTeX.
- **No VS Code:** instalar uma extensão de pré-visualização de Mermaid e abrir o `.mmd`.
- **Na linha de comandos:** `npx -p @mermaid-js/mermaid-cli mmdc -i 01-arquitetura.mmd -o 01-arquitetura.svg`
- **No GitHub:** o código Mermaid é desenhado automaticamente dentro de um bloco ` ```mermaid ` num ficheiro `.md`.
