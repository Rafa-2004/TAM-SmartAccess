# Artigo científico do SmartAccess: como está a ser feito

Este ficheiro explica **tudo** o que foi feito no artigo científico do projeto SmartAccess (UC Tecnologias e
Aplicações Móveis, ESTGOH / Politécnico de Coimbra, 2026/2027): ferramentas, decisões, etapas, estado atual e o que
falta. Quem pegar no artigo (pessoa ou IA) só precisa de ler este ficheiro para ficar a par.

Última atualização: 2026-12-10.

> **Alteração de 2026-12-10 (pedido da equipa):** o artigo passou a estar **em inglês**, com **7 páginas** e **apenas 6
> referências** (1 do professor Gonçalo Marques + as 5 mais semelhantes ao projeto). A estrutura e as 8 figuras mantêm-se.
> A versão anterior (português, 10 páginas, 32 referências) está no histórico do Git (commit `7e3761c`).
> As secções abaixo que falam em 10 páginas / 32 referências / português descrevem essa versão anterior.

---

## 1. Resumo rápido

| Item | Estado |
|---|---|
| Ficheiro principal | `artigo/main.tex` (LaTeX, classe IEEEtran, conferência, 2 colunas, A4) |
| Referências | `artigo/referencias.bib` (BibTeX, estilo IEEE): **15 referências revistas por pares** (sem preprints), 13 de 2019 ou mais recentes, 2 do professor (`marques2016indoor`, `marques2019lab`). Todas confirmadas no Crossref (DOI, volume, páginas, sem retratação) |
| Figuras | `artigo/figuras/en/*.pdf`: 8 diagramas em inglês, em **PDF vetorial** (nítidos em qualquer zoom), exportados de `docs/diagramas/en/*.mmd`. Os PNG em português em `artigo/figuras/` já não são usados |
| PDF compilado | `artigo/main.pdf`, **7 páginas** (referências incluídas) |
| Pacote para o Overleaf | `artigo/SmartAccess_Overleaf.zip` (main.tex + referencias.bib + figuras) |
| Língua | **Inglês** (pacote `babel` com `english`), incluindo as figuras |
| Falta | Criar a conta no Overleaf e carregar o zip; revisão final pela equipa; identificar o artigo do ResearchGate (ver secção 8) |

---

## 2. Requisitos do professor e da equipa

- Artigo em **LaTeX**, editado/compilado no **Overleaf** (sugestão do professor).
- **Exatamente 10 páginas.**
- **Mínimo de 20 referências** de artigos científicos semelhantes ao projeto (RFID, NFC, controlo de acesso,
  sensores, IoT).
- Diagramas em **Mermaid** (indicação do professor; os `.mmd` estão em `docs/diagramas/`).
- O artigo tem de explicar: **o projeto**, **porque o fizemos** (o problema: chaves físicas, ninguém sabe quem
  entrou), **porque usámos cartões**, **o que resolve** (segurança das salas, cada pessoa só abre a porta X no
  horário Y, registo de tudo) e **as falhas que ainda tem** (empréstimo de cartões, cópia do cartão, erros,
  dependência da rede...).
- Materiais de apoio do professor (na raiz do repositório): `How-to-write-a-great-research-paper.pptx` e
  `simonpjmwhpaper.ppt` (Simon Peyton Jones). São guias de boas práticas, não templates.
- Regra da equipa: **nunca inventar resultados**. Os testes de desempenho (T1–T3) estão como *planeados*, porque
  ainda não há medições registadas.

---

## 3. Ferramentas usadas

| Ferramenta | Para quê |
|---|---|
| **LaTeX** | Linguagem de formatação usada em artigos científicos. Escreve-se texto com comandos (`\section{...}`, `\cite{...}`) e o compilador gera o PDF com a formatação certa. |
| **IEEEtran** | Classe (template) oficial do IEEE para artigos de conferência. Dá as duas colunas, o tipo de letra, a numeração das secções e o estilo das referências `[1]`. Já vem incluída no Overleaf e no MiKTeX. |
| **BibTeX** | Gere as referências. Cada artigo está uma vez em `referencias.bib`; no texto escreve-se `\cite{chave}` e o BibTeX gera a lista numerada no fim, só com as referências citadas. |
| **Overleaf** (overleaf.com) | Editor de LaTeX online e gratuito. Permite à equipa editar o mesmo artigo ao mesmo tempo e compila sem instalar nada. |
| **MiKTeX** | Distribuição de LaTeX para Windows, instalada neste PC (`winget install MiKTeX.MiKTeX`, por utilizador) para compilar localmente e confirmar as 10 páginas. Fica em `%LOCALAPPDATA%\Programs\MiKTeX`. |
| **Mermaid** | Diagramas a partir de texto. Fontes em `docs/diagramas/*.mmd`, exportados para PNG. |
| **Pesquisa de referências** | Pesquisa web, Google Scholar, MDPI, IEEE Xplore, arXiv, Atlantis Press. Cada referência foi verificada (autores, revista, ano, DOI) na API do Crossref. Ver secção 6 para usar o Mendeley. |

---

## 4. Como abrir e compilar no Overleaf (passo a passo)

1. Criar conta gratuita em https://www.overleaf.com (pode ser com o email da escola).
2. **New Project → Upload Project** e escolher `artigo/SmartAccess_Overleaf.zip`.
3. O Overleaf abre o `main.tex` e compila sozinho (compilador **pdfLaTeX**, que é o predefinido). O PDF aparece à
   direita. Se não compilar: *Menu → Compiler → pdfLaTeX* e *Recompile*.
4. Para trabalhar em equipa: botão **Share** → convidar os colegas por email.
5. Depois de editar no Overleaf, descarregar o código (*Menu → Download → Source*) e substituir os ficheiros em
   `artigo/` no repositório, para o Git ficar atualizado. (Alternativa paga: ligação Overleaf ↔ GitHub.)

### Compilar localmente (neste PC, com o MiKTeX)

Na pasta `artigo/`, no PowerShell:

```powershell
$env:PATH = "$env:LOCALAPPDATA\Programs\MiKTeX\miktex\bin\x64;$env:PATH"; pdflatex main; bibtex main; pdflatex main; pdflatex main
```

São precisas as 4 passagens: a 1.ª gera a lista de citações, o `bibtex` cria a bibliografia, as outras duas
acertam os números `[n]` e as referências cruzadas. Os ficheiros temporários (`.aux`, `.bbl`, `.log`...) estão no
`artigo/.gitignore`.

---

## 5. Estrutura do artigo

Segue a estrutura IMRaD (Introdução, Métodos, Resultados e Discussão), a mesma dos artigos do professor
Gonçalo Marques sobre sistemas IoT (ex.: monitorização de ambientes interiores com Arduino + Web + app móvel).

| Secção | Conteúdo |
|---|---|
| Resumo + Palavras-chave | Problema, solução, validação e falhas, num parágrafo |
| I. Introdução | IoT e controlo de acesso; problema das chaves físicas; **A. Porquê cartões** (vantagens do RFID/NFC e comparação com PIN, QR e biometria, Tabela I); **B. O problema que fica por resolver** (exemplo da sala às 18h00); **C. Objetivo e contribuições** (QI1–QI3) |
| II. Trabalho Relacionado | RFID e NFC; sistemas de acesso com RFID/NFC; segurança dos cartões (MIFARE, relay); modelos de permissões (RBAC); contagem de pessoas; segurança IoT; Tabela II de comparação |
| III. Materiais e Métodos | Requisitos (RF1–RF8, RNF1–RNF6); hardware (Tabela III); software; arquitetura (Fig. 1); aula como entidade (Fig. 2); modelo de dados (Fig. 3); registo das portas (Fig. 4); regra de decisão (Fig. 5); ciclo de uma aula (Fig. 6); contagem (Fig. 7); abertura remota (Fig. 8); segurança (Tabela IV); aplicação Android; método de avaliação |
| IV. Resultados | Testes funcionais (54 testes, 27/32 rotas, Tabela V); 12 cenários integrados (Tabela VI); problemas de engenharia (Tabela VII); plano de testes de desempenho (Tabela VIII, ainda **sem resultados medidos**) |
| V. Discussão | Resposta a QI1–QI3; o que o sistema resolve; **falhas e limitações** (cartão emprestado, cópia do UID, sem rede, erros de contagem, falhas de hardware, sem fechadura física, admin único) + Tabela IX; ameaças à validade |
| VI. Conclusão e Trabalho Futuro | Síntese e 6 propostas (testes reais, 2.º fator, cartões DESFire/NFC, modo sem rede, fechadura, notificações) |
| Agradecimentos + Referências | |

**Página 10:** a coluna da direita das referências tem cerca de meia coluna livre. Dá para acrescentar
~6–8 referências (ex.: as do Discord) sem passar das 10 páginas. Se o texto crescer muito, a forma mais simples
de recuperar espaço é reduzir a largura das figuras largas (`0.78\textwidth` / `0.72\textwidth` no `main.tex`).

**Origem do conteúdo:** o texto foi adaptado do rascunho anterior `docs/SmartAccess_Artigo_Cientifico.pdf`
(32 páginas, gerado antes no Claude Docs) e confirmado contra o código: firmware 1051 linhas, API 1160 linhas e
32 rotas, 11 tabelas, coleção Postman com 54 pedidos.

---

## 6. Referências

Ficheiro `artigo/referencias.bib`, organizado por temas. As chaves (`want2006rfid`, ...) são as usadas no `\cite{}`.

| Tema | Chaves |
|---|---|
| RFID e NFC (fundamentos) | `want2006rfid`, `coskun2013nfc`, `juels2006survey` |
| Controlo de acesso com RFID/NFC | `kassim2023rfid`, `mansur2017nfc` (portão NFC num campus), `wu2023smartlocks`, `khabarlak2020mobile` (RFID + face), `ho2016smartlocks` |
| Segurança dos cartões | `garcia2008mifare`, `francis2010relay`, `hancke2005distance`, `klee2020nfcgate`, `jain2004biometric` |
| Permissões (RBAC) | `sandhu1996rbac`, `ferraiolo2001nist` |
| Contagem de pessoas | `gabl2019sensor`, `mohammadmoradi2017occupancy` |
| IoT | `atzori2010iot`, `alfuqaha2015iot`, `roman2013iotsec`, `sicari2015iotsec` |
| Prof. Gonçalo Marques | `marques2019review` (Electronics, 2019), `marques2016indoor` (IJERPH, 2016) |
| Indicados pela equipa (Unlucky, Discord) | `ng2023hotel` (porta NFC de hotel, MDPI ASI 2023), `vasanthamma2023nfclock` (fechadura NFC, IJNRD 2023) |
| Semelhantes acrescentados | `coskun2015survey` (visão geral do NFC, em vez do artigo do ResearchGate), `madlmayr2008nfcsec` (segurança NFC), `zhao2022classroom` (RFID em salas de aula) |
| Normas/técnicas usadas | `fielding2000rest` (REST), `provos1999bcrypt`, `rfc7519` (JWT), `fips1804` (SHA-256) |

### Como acrescentar uma referência (com Mendeley ou sem ele)

- **Mendeley Reference Manager** (ou Zotero, que é gratuito e semelhante): procurar o artigo, adicioná-lo à
  biblioteca e fazer *Export → BibTeX*. Copiar a entrada para o fim de `referencias.bib`.
- **Sem Mendeley:** no Google Scholar, clicar em *Citar → BibTeX*; ou em https://doi.org com o DOI.
- No texto, citar com `\cite{chave}`. Só as referências citadas aparecem na lista.
- Depois de acrescentar, recompilar e confirmar que o PDF continua com 10 páginas.

---

## 7. Etapas do trabalho (histórico)

| Data | Etapa |
|---|---|
| 2026-12-03 | Entrega 1 (diagnóstico) e diagramas Mermaid em `docs/diagramas/` (commit `artigo`). Rascunho longo em `docs/SmartAccess_Artigo_Cientifico.pdf` (32 pág., formato livre). |
| 2026-12-03 | Pesquisa de referências: artigos do prof. Gonçalo Marques (IoT, Arduino, monitorização de interiores) para seguir o estilo; artigos de RFID, NFC, segurança MIFARE/relay, RBAC, contagem de pessoas e IoT. Confirmadas no Crossref. |
| 2026-12-03 | Instalação do MiKTeX neste PC. Criação de `artigo/` com `main.tex` (IEEEtran), `referencias.bib`, figuras. |
| 2026-12-03 | Reescrita do rascunho em LaTeX, com mais ênfase no **porquê dos cartões** (Tabela I, alternativas PIN/QR/biometria) e nas **falhas** (Tabela IX). Ajuste até ficar com exatamente 10 páginas (figuras largas para o modelo de dados e a sequência da aula). |
| 2026-12-03 | Pacote `SmartAccess_Overleaf.zip` e este documento. |
| 2026-12-03 | Análise dos 3 artigos do Unlucky; +5 referências (32 no total); todas as referências confirmadas no Crossref. Continua com 10 páginas. |
| 2026-12-11 | Revisão (pontos 3–5): fotografia do protótipo (`figuras/prototype.jpg`); app Android traduzida para inglês e capturas no emulador; referências alargadas para 15 (arXiv removido) e Trabalho Relacionado reescrito em 3 subsecções; Tabela II sem células vazias; cabeçalho de conferência com emails institucionais (formato `a<n.º>@alunos.estgoh.ipc.pt`, a confirmar). Limite passa a 8 páginas. |
| 2026-12-11 | Diagramas traduzidos para inglês (`docs/diagramas/en/`), exportados em PDF vetorial e PNG 3×; o artigo passou a usá-los. Identificadores no texto alinhados com as figuras (`exit_not_detected`, ...). Continua com 7 páginas. |
| 2026-12-10 | Tradução para inglês (reescrita, não palavra a palavra), redução para 7 páginas e para 6 referências; tabelas encurtadas, figuras ligeiramente mais pequenas e menos espaço à volta das figuras. |

Próximas etapas (plano da equipa): Entrega 2 proposta científica, 3 investigação e metodologia, 4 artigo,
5 revisão crítica.

---

## 8. O que falta / pendente

1. **Artigos do Discord (Unlucky): feito.** Os 3 links foram analisados. O da MDPI (Ng et al., 2023) e o da IJNRD
   (Vasanthamma et al., 2023) estão citados na Secção II e na Tabela II. O terceiro (ResearchGate, "An Overview of
   Near Field Communication (NFC)") bloqueia o acesso automático e não foi encontrado no Crossref, por isso não há
   autores nem revista para o citar; foi substituído pelo artigo equivalente `coskun2015survey`. Se alguém abrir o
   link e copiar autores/ano/revista, pode acrescentá-lo. Nota: a IJNRD é uma revista de baixo impacto e sem DOI.
   Também se acrescentaram `madlmayr2008nfcsec` (citado pelo artigo da IJNRD) e `zhao2022classroom`.
2. **Revisão pela equipa:** ler o texto todo, confirmar os dados técnicos e o nome do docente nos agradecimentos.
3. **Resultados de desempenho (T1–T3):** quando forem medidos, substituir na Secção IV-D o texto "a executar na
   próxima fase" pelos valores reais (mediana, percentil 95, % de contagens corretas). Não inventar valores.
4. **Executar a coleção Postman** e registar o resultado (54/54 ou quais falharam) na Secção IV-A.
5. Confirmar com o professor se a página de referências conta para as 10 páginas (neste momento as referências
   estão **dentro** das 10).

---

## 9. Notas para quem continuar (pessoas ou IA)

- Editar só `artigo/main.tex` e `artigo/referencias.bib`; as figuras vêm de `docs/diagramas/` (se um `.mmd` mudar,
  reexportar o PNG em https://mermaid.live e copiá-lo para `artigo/figuras/`).
- Depois de qualquer alteração: compilar, confirmar **10 páginas**, e regenerar o zip do Overleaf.
- Caracteres especiais em LaTeX: `_` escreve-se `\_`, `%` escreve-se `\%`, `&` escreve-se `\&`.
- Comandos próprios no `main.tex`: `\code{...}` (texto em monoespaçado para nomes de rotas, tabelas e alertas).
- Figuras numa coluna: `\begin{figure}` com `width=\columnwidth`; nas duas colunas: `\begin{figure*}` com
  `width=0.xx\textwidth`. O LaTeX decide onde as põe (normalmente no topo da página).

---

## 10. Diagramas: Mermaid, não Mendeley

Os diagramas foram feitos com **Mermaid** (ficheiros `docs/diagramas/*.mmd`, exportados para PNG em `artigo/figuras/`).
O **Mendeley** é um gestor de referências bibliográficas e não faz diagramas, por isso não existe "código Mendeley"
para eles. No artigo, o Mendeley só pode servir para gerir/verificar o `referencias.bib`
(*File → Import → BibTeX*).
