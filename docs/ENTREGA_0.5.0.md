# Entrega 0.5.0: frente de sistemas, etapa 1 (29/12/2026)

**O mod não está pronto.** Esta etapa compila e passa nos testes automáticos, mas ninguém jogou à mão e várias sagas pedidas ainda não existem.

| Item | Valor |
|---|---|
| Repositório | <https://github.com/moreirayy2006-prog/Saint-Seiya-Cosmo> |
| Branch | `systems-development` (a `main` não foi alterada) |
| Commit de referência das duas frentes | `4592388`, a 0.4.3 exatamente como recebida |
| Commit do código desta entrega | `61fd4fe` (os commits seguintes só mudam documentação) |
| JAR | [execução do `build`](https://github.com/moreirayy2006-prog/Saint-Seiya-Cosmo/actions/runs/52462541660), em **Artifacts**, `cosmoawakening-jar`. O ZIP desta entrega leva só o código-fonte |

## 1. Diagnóstico da base 0.4.3

Antes de qualquer mudança, a base foi compilada e testada: `build` sem erros, `contentTest` 1.869, `coreTest` 167, 15 de 15 no servidor e 43 verificações no cliente.

### Já implementado
- Cosmo, TP, 5 atributos, despertar I a VIII e meditação.
- Esquiva, defesa e combo; 13 técnicas com árvore, validadas no servidor.
- 5 armaduras originais com modelo 3D; 24 conjuntos herdados com o modelo padrão do Minecraft.
- Campanha original de 11 missões em 5 dimensões, com viagem pelo Astrolábio.
- 5 mestres com conversa e prova diária, 5 tipos de guerreiro e 5 chefes com fases.
- Sincronização com o cliente, HUD, ficha, diário e mapa.

### Incompleto
- Não havia nível nem XP; os "sentidos" eram só um número.
- Nenhuma das sagas pedidas existe como saga. No lugar há a campanha original, com um capítulo por região; `/cosmo saga` é um protótipo ("derrote 3 monstros").
- Bronze, Ouro e os demais conjuntos herdados são itens sem sistema próprio; não há Cloths de Prata.
- A encarnação divina não existe.
- Muitas mensagens fixas em português; sem sons nem animações próprios.

### Quebrado ou arriscado

| Problema na 0.4.3 | Situação agora |
|---|---|
| Quem já tinha passado das missões das Cloths do Dragão e de Andrômeda não as recebia | corrigido (migração no login) |
| Meditar parado rendia TP e despertar sem limite | limitado a 3 recompensas por dia |
| Chefe que recuperava a vida não esquecia quem tinha lutado | corrigido |
| Técnicas aplicavam a lentidão do conjunto da Geada | corrigido |
| Recompensa de chefe se repete sem limite (3 TP, fragmentos e agora XP) | **continua; a decisão é sua** |
| Combo e prova de golpes contam em animais; técnica no vazio conta para missão | continua |
| Mestre morto ou selo quebrado não voltam | continua |
| Bônus de atributo ficam no jogador se o mod for removido | continua |
| Nada testado em servidor dedicado com o JAR nem com dois clientes | continua |

### O que dá para fazer sem tocar na frente visual
Progressão, sentidos, missões e sagas, IA dos chefes, persistência, rede, diálogos, comandos e tradução: vivem no servidor e em `content/`.

### Próxima etapa proposta
As Doze Casas. Antes é preciso permitir mais de um chefe por região (hoje o selo, os chefes e os testes assumem um só). Guardiões, nomes e textos serão originais, sem personagens nem roteiro da franquia.

## 2. O que esta etapa entrega
- Nível do Cavaleiro de 1 a 60, com XP de criaturas, guerreiros, chefes, missões, provas e meditação.
- Sexto Sentido (esquiva melhor), Sétimo (queimar o Cosmo, tecla **B**) e Arayashiki (recusa um golpe fatal por dia).
- Limite diário de meditação.
- Versão dos dados salvos, com migração.
- Correções do chefe abandonado e do conjunto da Geada.

Números e detalhes técnicos em `docs/SISTEMAS.md`; uso no jogo em `GUIA_DO_JOGADOR.md`.

## 3. Arquivos, em relação a `4592388`

### Adicionados (6)
| Arquivo | Conteúdo |
|---|---|
| `src/main/java/com/cosmoawakening/system/CosmoProgression.java` | XP e nível |
| `src/main/java/com/cosmoawakening/system/CosmoSenses.java` | queimar o Cosmo e Arayashiki |
| `src/main/java/com/cosmoawakening/system/CosmoMigrations.java` | atualização de saves |
| `tools/lang_systems.py` | textos desta frente |
| `docs/SISTEMAS.md` | referência técnica e integração |
| `docs/ENTREGA_0.5.0.md` | este documento |

### Modificados (31)
Os caminhos Java abaixo partem de `src/main/java/com/cosmoawakening/`.

| Arquivo | Mudança |
|---|---|
| `CosmoAwakening.java` | registra `CosmoSenses` |
| `system/CosmoRules.java` | curva de nível, XP, limites e custos |
| `system/CosmoData.java` | XP, nível, Cosmo máximo, aviso dos sentidos |
| `system/CosmoEvents.java` | XP por criatura, vida por nível, migração no login |
| `system/CosmoMeditation.java` | conclusão da meditação e limite diário |
| `system/CosmoCombat.java` | Sexto Sentido na esquiva |
| `system/CosmoSetBonuses.java` | técnica não congela |
| `campaign/Campaign.java`, `campaign/MasterTrials.java` | XP de missão, chefe e prova |
| `entity/CosmoBossEntity.java` | esquece os participantes ao recuperar a vida |
| `command/CosmoCommands.java` | `/cosmo burn`, `/cosmo admin xp`, nível no `status` |
| `network/CosmoActionPacket.java`, `CosmoNetwork.java`, `CosmoSnapshot.java`, `CosmoSyncPacket.java` | protocolo 4 |
| `client/CosmoClientSetup.java`, `client/CosmoClientEvents.java` | tecla B |
| `gametest/CosmoGameTests.java`, `gametest/client/ClientSmokeTest.java` | testes novos |
| `src/test/java/.../CosmoRulesTest.java`, `ContentTest.java` | testes novos |
| `assets/cosmoawakening/lang/en_us.json`, `pt_br.json` (em `src/main/resources`) | gerados, chaves novas |
| `tools/generate_assets.py` | uma linha: importa `lang_systems` |
| `build.gradle` | versão 0.5.0 |
| `.github/workflows/teste-cliente.yml` | capturas separadas por branch |
| `README.md`, `CHANGELOG.md`, `GUIA_DO_JOGADOR.md`, `BUILD_NOTES.txt`, `docs/AUDITORIA_E_TESTES.md` | documentação da 0.5.0 |

### Removidos
Nenhum.

## 4. IDs e contratos
- **Registros** (itens, blocos, entidades, dimensões, técnicas): nenhum novo, renomeado ou removido. Nenhum enum ou lista gravada por índice mudou de ordem.
- **Tecla nova:** `key.cosmoawakening.burn` (B).
- **Comandos novos:** `/cosmo burn` (todos) e `/cosmo admin xp <1 a 100000>` (operador).
- **Dados do jogador novos:** `saint_seiya_xp`, `saint_seiya_data_version` (1), `saint_seiya_meditation_day`, `saint_seiya_meditation_count`, `saint_seiya_burn_until`, `saint_seiya_burn_ready`, `saint_seiya_rebirth_day`. Nenhuma chave antiga mudou.
- **Rede:** protocolo `3` → `4`. Cinco campos no fim de `CosmoSnapshot` e a ação `BURN` no fim do enum. Cliente e servidor precisam da mesma versão.
- **Traduções:** 21 chaves novas (uma de tecla e 20 `msg.cosmoawakening.*`), nos dois idiomas; nenhuma alterada ou removida.
- **Regras que mudaram:** o Cosmo máximo soma o nível; a vida máxima soma o nível; a meditação tem limite diário.

## 5. Testes executados

| Verificação | Resultado |
|---|---|
| [`build`](https://github.com/moreirayy2006-prog/Saint-Seiya-Cosmo/actions/runs/52462541660): ForgeGradle, Forge 47.2.0, Java 17 | sem erros; `cosmoawakening-0.5.0.jar` com 100 classes e 391 arquivos de recursos e dados |
| `coreTest` (regras), dentro do `build` | 378 verificações aprovadas |
| `contentTest` (campanha e traduções), dentro do `build` | 2.703 verificações aprovadas |
| [`teste-servidor`](https://github.com/moreirayy2006-prog/Saint-Seiya-Cosmo/actions/runs/52462555063): GameTests num servidor sem tela | 23 de 23, sendo 8 novos |
| [`teste-cliente`](https://github.com/moreirayy2006-prog/Saint-Seiya-Cosmo/actions/runs/52462558146): roteiro com o jogo aberto em tela virtual | 45 verificações, 0 falhas; capturas do aviso de nível e do Cosmo em chamas conferidas |

Os testes dentro do jogo usam jogadores simulados no servidor. Nada disso mede se o jogo é divertido ou equilibrado.

## 6. Dependências adicionadas
Nenhuma.

## 7. Pendências
- **Teste por uma pessoa:** ritmo, equilíbrio, som, animações, armaduras agachando e nadando, servidor dedicado com o JAR e dois jogadores. O roteiro está em `docs/AUDITORIA_E_TESTES.md`.
- **Visual do que é novo:** não há barra de XP no HUD, aura ao queimar o Cosmo nem indicador do Arayashiki; os sons são provisórios, do jogo base.
- **Conteúdo:** as Doze Casas e as sagas de Asgard, Poseidon, Hades, dos Deuses, Mythos, Ares e o Mundo dos Sonhos não foram construídas; a encarnação divina está só planejada.
- **Equilíbrio:** nenhum número foi ajustado jogando; a recompensa repetível de chefe permite juntar TP e XP sem limite.
- **Código:** parte das mensagens segue fixa em português; há dois comandos de chefe (o do protótipo e o novo).
- **Migração:** quem guardou as Cloths do Dragão ou de Andrômeda num baú comum recebe uma segunda cópia, uma única vez.

## 8. Integração com a frente visual
1. Criar `visual-development` a partir de `4592388`, **não** da `main` (ela está na 0.4.2): `git fetch origin && git checkout -b visual-development 4592388`. Para ter capturas por branch, `git cherry-pick c5db1f3`.
2. Desenhar o que já chega ao cliente em `ClientCosmoState.data()`: `level()`, `levelXp()`, `levelXpSize()`, `burnTicks()` e `rebirthReady()`.
3. Uma aura visível para outros jogadores precisa de pacote novo (próximo número: 6) ou dado sincronizado na entidade; combinar antes.
4. Textos num arquivo próprio (`tools/lang_visual.py`, importado em `generate_assets.py`). Ao juntar, não resolver o JSON à mão: rodar `python3 tools/generate_assets.py`.
5. Conflitos prováveis: os JSON de idioma, `generate_assets.py`, `build.gradle` e `CosmoClientSetup.java`.
6. Nada é mesclado automaticamente. Depois de juntar, rodar `build`, `teste-servidor` e `teste-cliente`.
