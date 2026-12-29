# Frente de sistemas — referência técnica e integração

Branch `systems-development`. Commit de referência das duas frentes: `4592388` (a 0.4.3 exatamente como recebida).
A frente visual deve criar `visual-development` a partir desse mesmo commit. Nada é mesclado automaticamente.

## Mecânicas novas da 0.5.0

### Nível do Cavaleiro (`CosmoProgression`, `CosmoRules`)
- XP total para estar no nível L: `5 × (L − 1) × (L + 4)`. Nível máximo 60.

| Nível | 2 | 5 | 10 | 20 | 30 | 40 | 50 | 60 |
|---|---|---|---|---|---|---|---|---|
| XP total | 30 | 180 | 630 | 2.280 | 4.930 | 8.580 | 13.230 | 18.880 |

- Ganhos por nível: +1 de Cosmo máximo; +1 TP a cada 2 níveis (30 no total); +2 de vida máxima a cada 10 níveis (+12 no 60).
- Fontes de XP:

| Fonte | XP |
|---|---|
| Criatura hostil comum | 2 |
| Guerreiro do mod | vida ÷ 4 (6, 8, 9, 10, 12) |
| Chefe (só quem participou) | 150, 250, 350, 450, 550 |
| Missão | 100 + 50 × capítulo |
| Prova de mestre | 50 |
| Meditação (3 primeiras do dia) | 10 |

A campanha completa dá cerca de 4.658 XP (nível 29). O restante fica para o conteúdo futuro.

### Sentidos (`CosmoSenses`, `CosmoCombat`)
| Despertar | Sentido | Efeito |
|---|---|---|
| VI | Sexto (intuição) | esquiva: recarga de 20 → 15 ticks e proteção de 8 → 12 ticks |
| VII | Sétimo | tecla **B** ou `/cosmo burn`: gasta 50 de Cosmo, +35% em todo o dano causado por 10 s, recarga de 90 s |
| VIII | Arayashiki | 1 vez por dia de jogo recusa um golpe fatal: fica com 30% da vida e Resistência V por 3 s; no Mundo dos Mortos, +2 de Cosmo por regeneração. Vazio e `/kill` continuam matando |

A campanha leva ao despertar VII (30 meditações equivalentes: 28 das recompensas e 2 pedidas pelas missões). O VIII pede 36: faltam 6, ou seja, dois dias de meditação.

### Meditação
Toda meditação devolve 10 de Cosmo e conta para missões e provas. TP, despertar e XP só nas 3 primeiras de cada dia de jogo (24.000 ticks do tempo total do mundo; dormir não adianta o contador).

## Dados persistidos (NBT do jogador, prefixo `saint_seiya_`)
Nenhuma chave existente mudou de nome ou de significado. Chaves novas:

| Chave | Tipo | Conteúdo | Sobrevive à morte |
|---|---|---|---|
| `saint_seiya_xp` | int | XP total; o nível é calculado dele | sim |
| `saint_seiya_data_version` | int | versão dos dados (atual: 1) | sim |
| `saint_seiya_meditation_day` / `_count` | int | meditações recompensadas no dia | sim |
| `saint_seiya_burn_until` | long | fim do Cosmo em chamas | não |
| `saint_seiya_burn_ready` | long | fim da recarga de queimar | sim |
| `saint_seiya_rebirth_day` | int | último dia em que o Arayashiki agiu | sim |

### Migração (`CosmoMigrations`, no login, uma vez)
Dados sem versão (0.4.x) recebem a versão 1:
- entrega as peças das Cloths do Dragão e de Andrômeda de missões já concluídas, se não estiverem no inventário nem no baú do End;
- reconhece o XP das missões concluídas e dos chefes dessas missões (vitórias comuns e provas antigas não eram registradas, então não contam).

Para mudar o formato no futuro: aumentar `CosmoMigrations.CURRENT` e acrescentar o passo; nunca reordenar listas ou enums gravados por índice.

Limite conhecido: quem jogou a 0.4.3 e guardou essas peças num baú comum recebe uma segunda cópia (uma única vez).

## Rede (protocolo `4`)
Cliente e servidor precisam da mesma versão do mod.
- `CosmoSnapshot` ganhou, **no fim**: `level`, `levelXp` (XP dentro do nível), `levelXpSize` (0 no máximo), `burnTicks` (quanto falta), `rebirthReady`.
- `CosmoActionPacket.Action` ganhou `BURN` **no fim** (o índice é enviado pela rede).
- Os demais pacotes e seus números não mudaram.

## Contrato com a frente visual

### O que já chega ao cliente e ainda não é desenhado
`ClientCosmoState.data()`:
- `level()`, `levelXp()`, `levelXpSize()` → barra de XP no HUD e nível na ficha;
- `burnTicks() > 0` → aura de Cosmo em chamas no próprio jogador;
- `rebirthReady()` → indicador do Arayashiki.

O pacote vai só para o dono dos dados. Uma aura visível para **outros** jogadores precisa de um pacote novo (próximo número livre: 6) ou de um dado sincronizado na entidade; combinar antes de criar.

Sons provisórios (do jogo base): `PLAYER_LEVELUP` ao subir de nível, `BLAZE_SHOOT` ao queimar o Cosmo, `TOTEM_USE` no Arayashiki.

### Arquivos compartilhados alterados por esta frente
| Arquivo | Por quê |
|---|---|
| `client/CosmoClientSetup.java` | registra a tecla `key.cosmoawakening.burn` (B) |
| `client/CosmoClientEvents.java` | envia `Action.BURN` |
| `network/CosmoSnapshot`, `CosmoSyncPacket`, `CosmoNetwork`, `CosmoActionPacket` | protocolo 4 |
| `command/CosmoCommands.java` | `/cosmo burn`, `/cosmo admin xp`, linhas de nível no `status` |
| `tools/generate_assets.py` | uma linha: `import lang_systems` |
| `assets/.../lang/en_us.json`, `pt_br.json` | gerados; chaves novas |
| `gametest/client/ClientSmokeTest.java` | passos `09a` (nível) e `09b` (tecla B) |
| `.github/workflows/teste-cliente.yml` | cada branch publica capturas no próprio lugar (`capturas-<branch>`) |

**Não foram alterados:** `ArmorGeometry.java`, `ArmorModels.java`, `ModeledArmorItem.java`, `ArmorLine.java`, geradores de geometria e textura, modelos, texturas, HUD e telas.

**Conflito provável ao juntar:** os arquivos de idioma. Cada frente escreve textos no próprio `tools/lang_*.py` e, depois de juntar, roda `python3 tools/generate_assets.py`; não resolver o JSON à mão.

## Próximas etapas (planejadas, não implementadas)
- **Mais de um chefe por região (Doze Casas).** Hoje há exatamente um chefe, um guerreiro e um mestre por `Region`: `BossType.forRegion`, `ChallengeSealBlock` e `ContentTest` assumem isso. É preciso que o selo guarde qual chefe chama e que a progressão das casas tenha chave própria. Guardiões com nomes e textos originais.
- **Encarnação divina (opcional).** Uma chave nova de origem (ausente = Cavaleiro, portanto saves atuais não mudam e não há migração), escolhida uma única vez com confirmação. A origem altera crescimento de atributos e caminhos de desbloqueio; ninguém é obrigado a escolher.
- **Textos fixos em português no código** (meditação, técnicas, comandos): passar para os arquivos de idioma.
- **Mestre ou selo removido** não volta sozinho.
- **Sagas do protótipo** (`/cosmo saga`) continuam separadas da campanha.

## Números ajustáveis
Todos em `system/CosmoRules.java`: curva de nível, XP por fonte, limite de meditação, custos, duração e recarga de queimar, vida e proteção do Arayashiki, esquiva do Sexto Sentido. `coreTest` e `contentTest` conferem os limites. Nenhum foi equilibrado jogando.
