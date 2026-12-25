# Guia do jogador — Cosmo Awakening 0.2.0

## Instalação
1. Instale o JDK 17 e compile: `gradlew.bat build` (Windows) ou `./gradlew build`. A primeira vez precisa de internet e demora.
2. Instale o Forge 47.2.x para Minecraft 1.20.1.
3. Copie `build/libs/cosmoawakening-0.2.0.jar` para a pasta `mods`.

Sem JDK local: envie o conteúdo da pasta do projeto para um repositório no GitHub; o workflow `build` gera o JAR como artefato `cosmoawakening-jar`.

## Teclas (Opções > Controles > Cosmo Awakening)
| Tecla | Ação |
|---|---|
| M | Iniciar ou encerrar meditação |
| R | Usar a técnica selecionada |
| V | Selecionar a próxima técnica |

## Cosmo e despertar
- Cosmo máximo: 100 + 5 por ponto de Controle. Regenera a cada 4 s.
- Meditação: 60 s parado, sem sofrer dano. Dá 1 TP e 10 de Cosmo.
- Despertar I a VIII após 1, 3, 4, 6, 10, 16, 24 e 36 meditações.

## Atributos (`/cosmo train <nome>`, 1 TP, máximo 20)
| Nome | Efeito por ponto |
|---|---|
| strength | +1 de dano corpo a corpo |
| resistance | +2 de vida máxima |
| speed | +2% de velocidade |
| control | +5 de Cosmo máximo; +1 de regeneração a cada 5 pontos |
| spirit | meditação 1,5% mais curta; técnicas com +2% de dano |

## Técnicas (`/cosmo skill unlock <id>`)
| id | Nome | Exige | TP | Cosmo | Recarga |
|---|---|---|---|---|---|
| meteor | Meteoro de Pégaso | Despertar II, conjunto Pégaso | 5 | 30 | 5 s |
| dragon | Cólera do Dragão | Despertar II, conjunto Dragão | 5 | 25 | 4 s |
| nebula | Corrente Nebulosa | Despertar II, conjunto Andrômeda | 5 | 35 | 7 s |
| plasma | Cápsula do Poder | Despertar V | 8 | 45 | 10 s |

Também dá para usar `/cosmo cast <id>`.

## Armaduras
Clique direito num token para receber as quatro peças. O bônus vale com o conjunto completo vestido e despertar suficiente.

| Conjuntos | Nível |
|---|---|
| Unicórnio, Lionet | I |
| Pégaso, Dragão, Cisne, Andrômeda, Fênix | II |
| 12 de Ouro | V |
| Guerreiro Deus, Marina | VI |
| Surplice | VII |
| God Cloth, Atena | VIII |

Em sobrevivência, só o token de Pégaso é obtido (missão). Os demais vêm da aba criativa ou de `/give @s cosmoawakening:<id>_token` (ex.: `dragon_cloth_token`).
O item Foco Cósmico (criativo) devolve 35 de Cosmo, com recarga de 30 s.

## Missão e campanhas
- `/cosmo quest` e `/cosmo quest claim`: derrote 5 criaturas hostis e ganhe 5 TP e o token de Pégaso.
- `/cosmo saga start <sanctuary|asgard|poseidon|hades>`: quatro capítulos de 3 abates.
- `/cosmo saga advance`: +3 TP e +25 de Cosmo. O progresso de cada saga fica salvo.

## Outros comandos
`/cosmo help`, `/cosmo status`, `/cosmo armory`, `/cosmo meditate`.

## Somente operador (nível 2)
| Comando | Efeito |
|---|---|
| `/cosmo admin tp <n>` | Dá Training Points |
| `/cosmo admin awaken <0-8>` | Define o despertar |
| `/cosmo admin master <dohko\|mu\|marin\|shaka>` | Invoca um mestre (treino custa 2 TP) |
| `/cosmo admin boss <saga>` | Invoca um chefe de teste |
| `/cosmo region build <saga>` | Constrói uma arena |
| `/cosmo saga enter` | Constrói a arena da saga atual |

**Atenção:** a arena substitui os blocos de uma área 49x49 (12 de altura) ao redor de você. Faça backup.
