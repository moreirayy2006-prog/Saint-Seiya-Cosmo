# Saint Seiya: Cosmo Awakening — Forge 1.20.1

RPG de Cosmo (mod de fã) para Minecraft Java 1.20.1, Forge 47.2.x e Java 17.

**Versão 0.4.0:** em desenvolvimento, **ainda não compilada com ForgeGradle nem testada no jogo**.

## Compilar
JDK 17 instalado, na pasta do projeto:

```bash
./gradlew build        # Linux/macOS
gradlew.bat build      # Windows
```

O JAR sai em `build/libs/`. A tarefa `build` também roda os testes `coreTest` (regras) e `contentTest` (campanha e traduções).

## Documentos
- `GUIA_DO_JOGADOR.md` — instalação, teclas, regiões, campanha e comandos
- `CHANGELOG.md` — mudanças por versão
- `docs/AUDITORIA_E_TESTES.md` — o que foi validado, o que falta e roteiro de teste
- `docs/GAME_DESIGN_DOCUMENT.md` — visão planejada (não é o que já está pronto)
- `docs/REFERENCIAS_E_ARQUITETURA.md` — referências e arquitetura

## Organização do código (`src/main/java/com/cosmoawakening`)
| Pacote | Conteúdo |
|---|---|
| `content` | dados puros: missões, regiões, mestres, guerreiros, chefes, armaduras, diálogos |
| `system` | dados do jogador, regras (`CosmoRules`), eventos, treino, meditação |
| `ability` | técnicas |
| `campaign` | progresso, recompensas, provas e conversas |
| `entity`, `block` | mestres, guerreiros, chefes e o Selo do Desafio |
| `world` | dimensões, construção das regiões e viagens |
| `network` | pacotes cliente-servidor |
| `client` | HUD, telas, teclas, modelos e renderização |
| `item`, `registry`, `command`, `quest` | itens, registros, comandos, missão inicial do protótipo |

`tools/` tem os geradores dos modelos, texturas, ícones, receitas, dimensões e textos (Python puro; só a pré-visualização `render_preview.py` usa Pillow e numpy).
