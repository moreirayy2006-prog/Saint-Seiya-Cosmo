# Saint Seiya: Cosmo Awakening — Forge 1.20.1

RPG de Cosmo (mod de fã) para Minecraft Java 1.20.1, Forge 47.2.x e Java 17.

**Versão 0.5.0:** em desenvolvimento (branch `systems-development`). **Compila** com o Forge 47.2.0, **passa nos 23 testes num servidor de Minecraft sem tela** e num **roteiro automático com o cliente aberto** numa tela virtual, com capturas de tela. **Ninguém jogou à mão ainda**: ritmo do combate, equilíbrio, som e multiplayer não foram testados.

## Baixar o JAR
No GitHub: aba **Actions** → execução mais recente de **build** → **Artifacts** → `cosmoawakening-jar` (é preciso estar logado; o download vem em um ZIP com o JAR).

## Compilar
JDK 17 instalado, na pasta do projeto:

```bash
./gradlew build        # Linux/macOS
gradlew.bat build      # Windows
```

O JAR sai em `build/libs/`. A tarefa `build` também roda os testes `coreTest` (regras) e `contentTest` (campanha e traduções).

## Testes dentro do jogo
O pacote `gametest` liga um servidor sem tela, carrega o mod e confere regiões, chefes, combate, técnicas, campanha, mestres e viagem. Ligar o servidor exige aceitar o [EULA do Minecraft](https://aka.ms/MinecraftEULA).

- No GitHub: aba **Actions** → **teste-servidor** → **Run workflow**, marcando o aceite.
- No computador: crie `run/eula.txt` com `eula=true` e rode `gradlew runGameTestServer`.

### Cliente
O roteiro em `gametest/client` abre o jogo, cria um mundo, usa as teclas e telas do mod, visita as cinco regiões e tira capturas.

- No GitHub: aba **Actions** → **teste-cliente** → **Run workflow**. As capturas e o relatório (`roteiro.txt`) vão para a branch `capturas` (a partir da main) ou `capturas-<branch>`.
- No computador: `gradlew runClient -PclientTest=true` (o jogo abre, roda o roteiro e fecha). O mundo de teste é criado na pasta `run`.

## Documentos
- `GUIA_DO_JOGADOR.md` — instalação, teclas, regiões, campanha e comandos
- `CHANGELOG.md` — mudanças por versão
- `docs/AUDITORIA_E_TESTES.md` — o que foi validado, o que falta e roteiro de teste
- `docs/SISTEMAS.md` — nível, sentidos, dados salvos, rede e integração com a frente visual
- `docs/GAME_DESIGN_DOCUMENT.md` — visão planejada (não é o que já está pronto)
- `docs/REFERENCIAS_E_ARQUITETURA.md` — referências e arquitetura

## Organização do código (`src/main/java/com/cosmoawakening`)
| Pacote | Conteúdo |
|---|---|
| `content` | dados puros: missões, regiões, mestres, guerreiros, chefes, armaduras, diálogos |
| `system` | dados do jogador, regras (`CosmoRules`), eventos, treino, meditação, nível, sentidos e migrações |
| `ability` | técnicas |
| `campaign` | progresso, recompensas, provas e conversas |
| `entity`, `block` | mestres, guerreiros, chefes e o Selo do Desafio |
| `world` | dimensões, construção das regiões e viagens |
| `network` | pacotes cliente-servidor |
| `client` | HUD, telas, teclas, modelos e renderização |
| `item`, `registry`, `command`, `quest` | itens, registros, comandos, missão inicial do protótipo |
| `gametest` | testes dentro do jogo (não entram no JAR) |

`tools/` tem os geradores dos modelos, texturas, ícones, receitas, dimensões e textos (Python puro; só a pré-visualização `render_preview.py` usa Pillow e numpy).
