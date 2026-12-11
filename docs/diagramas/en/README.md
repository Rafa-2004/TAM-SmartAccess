# Diagrams (English)

English translation of the Mermaid diagrams in `../` (Portuguese originals), used in the article.

| File | Article figure |
|---|---|
| `01-architecture` | Fig. 1 · Architecture (door, API, database, app) |
| `07-states` | Fig. 2 · States of a card, a door and a session |
| `08-data-model` | Fig. 3 · Entity-relationship model (identifiers translated from the Portuguese schema) |
| `04-device-registration` | Fig. 4 · Registration of a new door by MAC address |
| `02-decision-rule` | Fig. 5 · Decision rule of `POST /api/access` |
| `03-session-sequence` | Fig. 6 · Session opened and closed with a card |
| `06-passage-counting` | Fig. 7 · Counting with two sensors |
| `05-remote-opening` | Fig. 8 · Remote opening from the app |

Each diagram exists in three formats:

- `.mmd`: Mermaid source (edit this one).
- `.pdf`: **vector** export, used in the LaTeX article (`artigo/figuras/en/`). Stays sharp at any zoom level.
- `.png`: raster export at 3× scale (300 %), for Word, slides or the README.

## How to re-export after editing a `.mmd`

- **Simplest:** paste the file into https://mermaid.live and export as SVG/PNG.
- **Same output as the article (Windows, needs Microsoft Edge and Python):**
  1. Download `mermaid.min.js` (e.g. `curl -L -o mermaid.min.js https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.min.js`).
  2. `python exportar_diagramas.py docs/diagramas/en <output folder> mermaid.min.js`
  3. Copy the new `.pdf` files to `artigo/figuras/en/` and recompile the article.
