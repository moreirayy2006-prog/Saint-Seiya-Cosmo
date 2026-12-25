# Saint Seiya: Cosmo Awakening — Forge 1.20.1

Projeto-fonte de um RPG de Cosmo (mod de fã) para Minecraft Java 1.20.1, Forge 47.2.x e Java 17.

**Versão 0.2.0:** em desenvolvimento, ainda não compilada com ForgeGradle nem testada no jogo.

## Compilar
JDK 17 instalado, na pasta do projeto:

```bash
./gradlew build        # Linux/macOS
gradlew.bat build      # Windows
```

O JAR sai em `build/libs/`.

## Documentos
- `GUIA_DO_JOGADOR.md` — instalação, teclas e comandos
- `CHANGELOG.md` — mudanças por versão
- `docs/AUDITORIA_E_TESTES.md` — defeitos, validações e roteiro de teste
- `docs/GAME_DESIGN_DOCUMENT.md` — visão planejada (não é o que já está pronto)
- `docs/REFERENCIAS_E_ARQUITETURA.md` — referências e arquitetura

## Organização do código
| Pacote | Conteúdo |
|---|---|
| `system` | dados do jogador, regras (`CosmoRules`), eventos, mestres, arenas |
| `ability` | técnicas |
| `network` | pacotes cliente-servidor |
| `client` | HUD e teclas |
| `item`, `registry`, `command`, `quest` | itens, registros, comandos, missões |
