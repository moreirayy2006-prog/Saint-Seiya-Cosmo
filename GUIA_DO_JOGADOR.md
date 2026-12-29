# Guia do jogador — Cosmo Awakening 0.5.0

> Esta versão compila, passou nos testes num servidor sem tela e num roteiro automático com o cliente aberto, mas ainda não foi jogada à mão: ritmo do combate, equilíbrio, som e multiplayer não foram testados. Use um mundo novo ou faça backup.

## Instalação
1. Pegue o JAR: no GitHub, aba **Actions** → execução mais recente de **build** → **Artifacts** → `cosmoawakening-jar` (extraia o ZIP). Ou compile no computador com o JDK 17: `gradlew.bat build` (Windows) ou `./gradlew build`; o JAR sai em `build/libs/`.
2. Instale o Forge 47.2.x para Minecraft 1.20.1.
3. Copie `cosmoawakening-0.5.0.jar` para a pasta `mods`. Em servidor, o mesmo JAR vai no servidor e em cada cliente.

O mod cria dimensões novas, por isso o Minecraft deve avisar que o mundo usa **configurações experimentais**. É o esperado.

## Teclas (Opções > Controles > Cosmo Awakening)
| Tecla | Ação |
|---|---|
| M | Iniciar ou encerrar meditação |
| R | Usar a técnica selecionada |
| V | Selecionar a próxima técnica desbloqueada |
| G | Esquivar |
| H (segurar) | Defender |
| B | Queimar o Cosmo (Sétimo Sentido) |
| K | Ficha do personagem e árvore de técnicas |
| J | Diário da campanha |

## Primeiros passos
1. Ao entrar no mundo, o chat apresenta a campanha **Os Selos do Firmamento** e a primeira missão.
2. Aperte **M** e fique parado até a meditação terminar (60 s).
3. Você recebe o **Astrolábio** e o acesso ao Santuário.
4. Segure o Astrolábio, clique com o botão direito e escolha o destino.
5. O diário (**J** ou `/cosmo journey`) mostra a missão atual e o que falta.

## Cosmo e despertar
- Cosmo máximo: 100 + 5 por ponto de Controle + 1 por nível acima do primeiro. Regenera a cada 4 s.
- Meditação: 60 s parado, sem sofrer dano. Sempre devolve 10 de Cosmo; dá 1 TP e conta para o despertar só nas **3 primeiras de cada dia de jogo**.
- Despertar I a VIII após 1, 3, 4, 6, 10, 16, 24 e 36 meditações. Algumas missões também somam a esse contador.

## Nível do Cavaleiro (1 a 60)
Você ganha XP derrotando criaturas (2) e guerreiros (6 a 12), vencendo chefes (150 a 550), cumprindo missões (100 a 350) e provas de mestre (50) e nas meditações do dia (10).

| Recompensa | Quando |
|---|---|
| +1 de Cosmo máximo | a cada nível |
| +1 TP | a cada 2 níveis |
| +1 coração | a cada 10 níveis |

Veja o nível em `/cosmo status`. Quem já jogava uma versão anterior recebe no primeiro login o XP das missões e chefes já vencidos.

## Sentidos
| Despertar | O que libera |
|---|---|
| VI — Sexto Sentido | a esquiva recarrega mais rápido (0,75 s) e protege por mais tempo (0,6 s) |
| VII — Sétimo Sentido | **queimar o Cosmo** (**B** ou `/cosmo burn`): 50 de Cosmo, +35% de dano por 10 s, recarga de 90 s |
| VIII — Arayashiki | uma vez por dia de jogo um golpe fatal deixa você com 30% da vida e protegido por 3 s (não vale para o vazio); no Mundo dos Mortos o Cosmo volta mais rápido |

## Atributos (ficha ou `/cosmo train <nome>`, 1 TP, máximo 20)
| Nome | Efeito por ponto |
|---|---|
| strength | +1 de dano corpo a corpo |
| resistance | +2 de vida máxima |
| speed | +2% de velocidade |
| control | +5 de Cosmo máximo; +1 de regeneração a cada 5 pontos |
| spirit | meditação 1,5% mais curta; técnicas com +2% de dano |

## Técnicas (árvore na tecla K ou `/cosmo skill unlock <id>`)
| id | Nome | Exige | TP | Cosmo | Recarga |
|---|---|---|---|---|---|
| meteor | Meteoro de Pégaso | Despertar II, conjunto Pégaso | 5 | 30 | 5 s |
| dragon | Cólera do Dragão | Despertar II, conjunto Dragão | 5 | 25 | 4 s |
| nebula | Corrente Nebulosa | Despertar II, conjunto Andrômeda | 5 | 35 | 7 s |
| plasma | Cápsula do Poder | Despertar V | 8 | 45 | 10 s |
| dawn_lance | Lança da Alvorada | Despertar II, conjunto da Alvorada | 4 | 20 | 3 s |
| frost_crown | Coroa de Geada | Despertar III, conjunto da Geada, Lança da Alvorada | 6 | 35 | 8 s |
| tide_grasp | Abraço da Maré | Despertar IV, conjunto da Maré, Coroa de Geada | 6 | 35 | 9 s |
| eclipse_step | Passo do Eclipse | Despertar V, conjunto do Eclipse, Abraço da Maré | 7 | 30 | 5 s |
| star_fall | Queda Estelar | Despertar III, Meteoro de Pégaso | 5 | 30 | 6 s |
| firmament_rain | Chuva do Firmamento | Despertar VI, conjunto do Firmamento, Queda Estelar | 10 | 60 | 25 s |
| aegis | Muralha de Cosmo | Despertar IV, Cólera do Dragão | 5 | 30 | 20 s |
| silence | Círculo do Silêncio | Despertar V, Corrente Nebulosa | 6 | 40 | 15 s |
| nova | Supernova | Despertar VII, Cápsula do Poder | 10 | 80 | 40 s |

Também dá para usar `/cosmo cast <id>`.

## Combate
- **G**: esquiva na direção das teclas de movimento (sem tecla, para trás). 10 de Cosmo, sem dano por uma fração de segundo.
- **H** (segurar): defesa frontal. Gasta Cosmo conforme o golpe, reduz de 60% a 80% e cancela o empurrão. Sem Cosmo, a defesa quebra por 3 s.
- Golpes corpo a corpo seguidos (com a arma carregada) formam combo de até +20% de dano e devolvem 2 de Cosmo.

## Regiões
Cada região é uma dimensão. Na primeira visita são construídos uma praça com o ponto de chegada, a arena com o **Selo do Desafio** no centro e o templo do mestre, com um baú.

| Região | Ambiente | Liberada por | Mestre | Inimigo | Chefe |
|---|---|---|---|---|---|
| Santuário | colinas e serras secas, praça de quartzo branco | 1ª missão | Bento | Renegado | Varek |
| Asgard | montanhas nevadas em fim de tarde | derrotar Varek | Yrsa | Sentinela Boreal | Hrolf |
| Reino Submarino | fundo plano sob um mar suspenso | derrotar Hrolf | Anselmo | Guardião das Marés | Nerida |
| Mundo dos Mortos | planície de pedra negra, noite fixa | derrotar Nerida | Celeste | Sombra Errante | O Remador sem Nome |
| Elíseos | jardim flutuando no vazio, com ilhas ao longe | derrotar o Remador | Ilan | Vigia do Jardim | Aster |

- **Viajar:** com o Astrolábio na mão, botão direito. A opção de retorno leva de volta ao ponto de onde você saiu.
- **Inimigos:** surgem sozinhos longe da praça (cerca de 48 blocos; nos Elíseos, no anel de jardim em volta dela). Não surgem no modo pacífico. Deixam Fragmentos de Cosmo.

## Mestres
Converse com o botão direito. Cada mestre propõe uma **prova por dia** (dia do jogo), que dá +1 no atributo dele (até 20) e 1 TP. Só uma prova fica ativa por vez.

| Mestre | Onde | Ensina | Prova |
|---|---|---|---|
| Bento | Santuário | strength | 20 golpes corpo a corpo |
| Yrsa | Asgard | resistance | 5 bloqueios |
| Anselmo | Reino Submarino | control | 6 técnicas |
| Celeste | Mundo dos Mortos | spirit | 1 meditação |
| Ilan | Elíseos | speed | 8 esquivas sob ataque |

## Chefes
- Para chamar, clique no **Selo do Desafio** da região. O selo recusa fora das regiões, no modo pacífico, antes de a campanha chegar àquele chefe (exceto no criativo) ou se já houver um chefe por perto.
- Cada chefe tem barra de vida, três fases (abaixo de 66% e de 33% de vida) e ataques anunciados por partículas antes de acertar. Na última fase chama reforços.
- O chefe volta para a arena se for levado a mais de 32 blocos e recupera a vida depois de 20 s sem adversário.
- Quem causou dano e está a até 96 blocos quando ele cai recebe Fragmentos de Cosmo e 3 TP.

| Chefe | Vida | Fragmentos |
|---|---|---|
| Varek, o Renegado | 200 | 4 |
| Hrolf, Coração de Geada | 280 | 6 |
| Nerida, a Maré Viva | 360 | 8 |
| O Remador sem Nome | 440 | 10 |
| Aster, o Colecionador de Estrelas | 560 | 12 |

## Campanha "Os Selos do Firmamento"
| Cap. | Missão | Objetivo | Recompensa |
|---|---|---|---|
| Prólogo | Primeira Centelha | 1 meditação | 3 TP, Astrolábio, libera o Santuário |
| 1 | A Escadaria em Cinzas | ir ao Santuário e derrotar 5 Renegados | 5 TP |
| 1 | O Renegado | derrotar Varek | 8 TP, despertar +3, armadura da Alvorada, libera Asgard |
| 2 | Inverno sem Fim | 6 Sentinelas e 3 bloqueios | 6 TP |
| 2 | Coração de Geada | derrotar Hrolf | 10 TP, despertar +4, armadura da Geada, libera o Reino Submarino |
| 3 | A Maré Sobe | 6 Guardiões e 5 técnicas | 6 TP |
| 3 | A Maré Viva | derrotar Nerida | 12 TP, despertar +5, armadura da Maré, libera o Mundo dos Mortos |
| 4 | Nomes Esquecidos | 8 Sombras e 1 meditação | 8 TP |
| 4 | O Remador | derrotar o Remador | 14 TP, despertar +6, armadura do Eclipse, libera os Elíseos |
| 5 | O Jardim Imóvel | 8 Vigias e 10 esquivas sob ataque | 10 TP |
| 5 | O Colecionador de Estrelas | derrotar Aster | 30 TP, despertar +10, armadura do Firmamento |

"Despertar +N" soma N ao contador de meditações. As missões são feitas em ordem e cada jogador tem o próprio progresso.

## Armaduras originais (modelo 3D)
| Conjunto | Despertar | Bônus completo | Como obter |
|---|---|---|---|
| Alvorada | II | regenera com menos de 40% de vida | campanha (Varek) ou receita com Fragmentos de Cosmo e cobre |
| Geada | III | não congela, resiste ao fogo, golpes atrasam | campanha (Hrolf) |
| Maré | V | respira na água e nada rápido | campanha (Nerida) |
| Eclipse | VI | visão noturna, força no escuro | campanha (Remador) |
| Firmamento | VII | queda lenta e absorção periódica | campanha (Aster) |

Fragmento de Cosmo: ametista + pó de glowstone (rende 2), inimigos, chefes e baús dos templos.

## Armaduras do protótipo
Continuam como estavam, com o modelo de armadura padrão do Minecraft. Clique direito num token para receber as quatro peças; o bônus vale com o conjunto completo vestido e despertar suficiente.

| Conjuntos | Nível |
|---|---|
| Unicórnio, Lionet | I |
| Pégaso, Dragão, Cisne, Andrômeda, Fênix | II |
| 12 de Ouro | V |
| Guerreiro Deus, Marina | VI |
| Surplice | VII |
| God Cloth, Atena | VIII |

Em sobrevivência, só o token de Pégaso é obtido (missão `/cosmo quest`). Os demais vêm da aba criativa ou de `/give @s cosmoawakening:<id>_token` (ex.: `dragon_cloth_token`).
O item Foco Cósmico (criativo) devolve 35 de Cosmo, com recarga de 30 s.

## Missão e sagas do protótipo
São separadas da campanha nova e continuam funcionando:
- `/cosmo quest` e `/cosmo quest claim`: derrote 5 criaturas hostis e ganhe 5 TP e o token de Pégaso.
- `/cosmo saga start <sanctuary|asgard|poseidon|hades>`: quatro capítulos de 3 abates.
- `/cosmo saga advance`: +3 TP e +25 de Cosmo.

## Outros comandos
`/cosmo help`, `/cosmo status`, `/cosmo journey`, `/cosmo armory`, `/cosmo meditate`, `/cosmo burn`.

## Somente operador (nível 2)
| Comando | Efeito |
|---|---|
| `/cosmo travel <santuario\|asgard\|submarino\|submundo\|eliseos\|home>` | Viaja sem Astrolábio e sem liberação |
| `/cosmo admin spawn master <bento\|yrsa\|anselmo\|celeste\|ilan>` | Cria um mestre (use se um se perder) |
| `/cosmo admin spawn warrior <renegado\|sentinela\|guardiao\|sombra\|vigia>` | Cria um guerreiro |
| `/cosmo admin spawn boss <varek\|hrolf\|nerida\|remador\|aster>` | Chama um chefe perto de você, em qualquer lugar |
| `/cosmo admin campaign skip` | Conclui a missão atual, com a recompensa |
| `/cosmo admin campaign reset` | Volta a campanha ao começo (itens e TP ficam) |
| `/cosmo admin tp <n>` | Dá Training Points |
| `/cosmo admin xp <n>` | Dá XP de Cavaleiro |
| `/cosmo admin awaken <0-8>` | Define o despertar |
| `/cosmo admin set <conjunto>` | Entrega uma armadura original |
| `/cosmo admin master <dohko\|mu\|marin\|shaka>` | Mestre do protótipo (treino custa 2 TP) |
| `/cosmo admin boss <saga>` | Chefe de teste do protótipo |
| `/cosmo region build <saga>` | Arena do protótipo |
| `/cosmo saga enter` | Arena da saga atual |

**Atenção:** as arenas do protótipo (`region build` e `saga enter`) substituem os blocos de uma área 49x49 (12 de altura) ao seu redor. Faça backup.
