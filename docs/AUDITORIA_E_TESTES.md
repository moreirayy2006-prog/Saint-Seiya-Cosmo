# Auditoria e testes — versão 0.5.0 (29/12/2026)

**Resumo honesto:** o código da 0.5.0 **compila** com o ForgeGradle e o Forge 47.2.0, **passa nos 23 testes dentro do jogo** num servidor sem tela e no **roteiro com o cliente aberto** numa tela virtual (GitHub Actions, commit `61fd4fe`). **Ninguém jogou à mão**: ritmo, equilíbrio, som e multiplayer com clientes reais continuam sem teste.

| Verificação | Resultado |
|---|---|
| `build` (ForgeGradle, Java 17) | sem erros; `cosmoawakening-0.5.0.jar`, 100 classes e 391 arquivos de recursos e dados, sem os de teste |
| `coreTest` (regras) | 378 verificações aprovadas |
| `contentTest` (campanha, chaves de tradução usadas no código) | 2.703 verificações aprovadas |
| `teste-servidor` | 23 de 23 |
| `teste-cliente` | 45 verificações, 0 falhas; capturas `09a-nivel` e `09b-queimando` conferidas |

## Base recebida (0.4.3)
Antes de qualquer mudança, o commit `4592388` (a 0.4.3 exatamente como recebida) foi validado: compilação sem erros (`contentTest` 1.869, `coreTest` 167), 15 de 15 no servidor e 43 verificações no cliente.

## Testes novos dentro do jogo
| Teste | O que confere |
|---|---|
| migração | um save antigo recebe as Cloths que faltavam (sem repetir o que está no baú do End) e o XP, uma única vez |
| nível | o XP sobe o nível, paga TP, Cosmo máximo e vida, com teto no 60 |
| meditação | uma meditação termina pelo ciclo normal do jogo; TP, despertar e XP param na 3ª do dia |
| Sexto Sentido | recarga e proteção da esquiva antes e depois do despertar VI |
| queimar o Cosmo | exige o Sétimo Sentido, cobra o Cosmo, não repete e aumenta o dano |
| Arayashiki e persistência | recusa um golpe fatal por dia; dados mantidos ao renascer e ao sair e entrar (lidos do disco) |
| chefe abandonado | recupera a vida e esquece quem lutou |
| Geada | a técnica não aplica a lentidão do golpe corpo a corpo |

Os testes antigos de campanha, mestre, chefe e guerreiros passaram a conferir também o XP e o TP dos níveis.

Limites destes testes: os jogadores são simulados no servidor, sem um cliente real conectado; nada aqui mede se os números são divertidos.

## Histórico de validação da versão 0.4.2


**Resumo honesto:** o mod **compila** com o ForgeGradle e o Forge 47.2.0, **passou nos 15 testes dentro do jogo** num servidor de Minecraft sem tela e num **roteiro automático com o cliente aberto** numa tela virtual (tudo no GitHub Actions). **Ninguém jogou à mão**: ritmo, equilíbrio, som e multiplayer continuam sem teste.

## O que foi validado
| Verificação | Resultado |
|---|---|
| Compilação com ForgeGradle, Forge 47.2.0 e Java 17 (workflow `build`) | Sem erros; o único aviso é o uso de APIs marcadas como antigas |
| Testes dentro do jogo, servidor sem tela (workflow `teste-servidor`, código da 0.4.2) | 15 de 15 aprovados em três execuções, cada uma com um mundo sorteado diferente |
| Roteiro com o cliente aberto (workflow `teste-cliente`) | 43 verificações sem falha; capturas conferidas por mim, não por uma pessoa jogando |
| JAR gerado (`cosmoawakening-0.4.2.jar`) | 97 classes e 391 arquivos de recursos e dados; sem os arquivos de teste |
| Regras de Cosmo, despertar, técnicas e armaduras (`coreTest`, JDK 17) | 167 verificações aprovadas |
| Consistência da campanha, personagens, diálogos e traduções (`contentTest`, JDK 17) | 1857 verificações aprovadas |
| Checagem de tipos de todo o código contra substitutos das classes do Minecraft/Forge | Sem erros |
| Membros do Minecraft/Forge usados no bytecode, comparados com o Parchment e com dois mods abertos para 1.20.1 | Nenhum problema real encontrado; alguns poucos nomes padrão não aparecem nas referências |
| Nomes de blocos, itens, partículas, efeitos, entidades, sons e tipos de dano contra os registros da 1.20.1 | Todos existem |
| Arquivos JSON de recursos e dados; IDs referenciados | Válidos |
| Formato das dimensões, biomas e tabelas de saque comparado com os dados originais da 1.20.1 | Coerente |
| Chaves de tradução usadas no código, nos dois idiomas, com o número certo de espaços | Sem problemas |
| Modelos das armaduras e dos 15 personagens | Pré-visualizados fora do jogo (não é o renderizador do Minecraft) |

As checagens locais (substitutos e comparação de nomes) foram feitas antes de existir a compilação real; ela confirmou as assinaturas.

## Roteiro com o cliente aberto
O código fica em `gametest/client` (fora do JAR). Ele abre o jogo numa tela virtual de 854x480 (renderização por software, sem placa de som), cria um mundo, aperta as teclas de verdade, clica nos botões das telas, conversa com um mestre, viaja pelo mapa do Astrolábio para as cinco regiões e luta contra um chefe.

Conferido nas capturas: HUD, ficha, árvore de técnicas, diário, conversa, mapa, as cinco armaduras originais (de frente e de costas), mestres, guerreiros, chefes, barras de vida e as cinco regiões, sem textura ou modelo faltando.

Problemas que só apareceram com o cliente aberto, corrigidos na 0.4.2:
1. A praça dos Elíseos estava soterrada dentro de uma ilha gigante do gerador de ilhas.
2. O Mundo dos Mortos ficava quase preto por causa da névoa do Nether.
3. O HUD cobria as barras de vida dos chefes em telas estreitas.
4. O botão da árvore de técnicas estava apertado.

Limites: as capturas são imagens paradas, então animações e movimento não foram avaliados; agachar e nadar de armadura também não.

## Erros achados depois pelo teste de servidor (0.4.2)
- Num dos mundos sorteados não houve lugar para os guerreiros surgirem no Santuário. A causa provável era o relevo padrão do Minecraft deixar a praça cercada de mar; a semente daquela execução não ficou registrada. Santuário e Asgard ganharam relevo próprio, sem mares, e o teste agora exige chão seco em volta da praça e informa a semente.
- Um teste de chefe falhava às vezes por procurar o chefe no mesmo instante em que ele surgia. Era defeito do teste, não do jogo.

## Erro achado pelo teste de servidor (corrigido na 0.4.1)
Quem desse só o golpe final num chefe não recebia fragmentos, TP nem progresso: o jogo processa a morte antes de o mod anotar o atacante. Na primeira execução, 9 de 14 testes passaram e as 5 lutas de chefe falharam por isso. Depois da correção, e com um teste novo de recompensa, 15 de 15 passaram.

## Problemas achados na revisão do código novo (corrigidos antes da entrega)
Vale conferir estes pontos com atenção no jogo:
1. Os guerreiros nunca surgiriam no Reino Submarino nem nos Elíseos (a regra de monstros recusa lugar claro), e a campanha travaria.
2. Nos Elíseos, os Vigias surgiriam em ilhas inalcançáveis. Agora há um anel de jardim em volta da praça.
3. O chefe continuava perseguindo durante o aviso do ataque.
4. O puxão da Nerida era anulado pelo empurrão do próprio dano.
5. A praça do Santuário e de Asgard podia ficar soterrada no relevo.

## Defeitos encontrados na 0.1.0 (corrigidos na 0.2.0)
| Gravidade | Problema |
|---|---|
| Não compilava | `ClothArmorMaterial` e `ModItems` usavam `EquipmentSlot` onde a 1.20.1 exige `ArmorItem.Type` |
| Não compilava | `CosmoEvents`: `instanceof` de padrão com o próprio tipo |
| Não compilava | `Blocks.BLACKSTONE_BRICKS` não existe |
| Travava ao iniciar | `ModItems.ARMOR_SETS` usado antes de ser criado |
| Abuso | Construtor de arenas sem permissão apagava 49x49x12 blocos |
| Abuso | Técnicas e Foco Cósmico sem recarga; trocar de saga repetia recompensas |
| Regra | Técnicas atingiam aldeões, mestres e pets; despertar VIII inalcançável; bônus de armadura dependia do último token; Controle e Espírito sem efeito; token da missão sumia com inventário cheio |
| Compatibilidade | Atributos sobrescreviam o valor base |
| Menor | Nomes faltando em `en_us`, classe sem uso, sem Gradle Wrapper |

## Testes dentro do jogo (15 de 15 aprovados em 27/12/2026)
Ficam em `src/main/java/com/cosmoawakening/gametest` e não entram no JAR. Rodam num servidor sem tela e chamam as funções do servidor diretamente, sem teclado nem pacotes de um cliente:

| Teste | O que confere |
|---|---|
| regiões | as cinco dimensões existem; selo, chegada livre, mestre e baú com a tabela certa |
| surgimento | cada região tem um lugar onde o guerreiro pode surgir sozinho; no Santuário e em Asgard o chão em volta da praça é seco |
| chefes (5) | surgem com a vida certa, ficam em campo com a vida cheia, em 50% e em 20% sem erro, morrem e entregam a recompensa |
| recompensa | com três jogadores: quem lutou recebe, inclusive o do golpe final; quem só olhou não |
| guerreiros | atacam o jogador e contam para a missão |
| defesa | esquiva evita o golpe; defesa reduz de frente e não protege as costas |
| técnicas | as 13 desbloqueiam, gastam Cosmo, respeitam a recarga e ferem (a Muralha protege) |
| campanha | com os objetivos registrados direto, as 11 missões entregam regiões, armaduras, Astrolábio, TP e despertar |
| mestres | prova dá o atributo uma vez por dia e o servidor recusa conversa à distância |
| viagem | exige Astrolábio e região liberada; o retorno volta ao ponto de partida |
| dados | receitas e tabelas de saque carregam |

Para rodar de novo é preciso aceitar o EULA do Minecraft: fluxo `teste-servidor` no GitHub ou `run/eula.txt` + `gradlew runGameTestServer`.

## O que NÃO foi feito
- Jogar à mão: ritmo do combate, sensação dos controles, dificuldade dos chefes e equilíbrio.
- Som: o cliente de teste roda sem dispositivo de áudio.
- Animações em movimento e armaduras ao agachar e nadar.
- Servidor dedicado comum, com o JAR na pasta `mods` (os testes rodam no ambiente de desenvolvimento).
- Multiplayer com clientes reais.

## Roteiro de teste humano
Use um mundo novo, com cheats.

### Base
1. Baixar o JAR do GitHub Actions (ou `gradlew.bat build` / `./gradlew build`, que cria `build/libs/cosmoawakening-0.5.0.jar`).
2. O Forge 47.2.x chega ao menu principal com o JAR na pasta `mods` e o mundo abre.
3. O chat apresenta a campanha; o HUD aparece no canto superior esquerdo; J abre o diário.
4. M: a barra enche em 60 s, a primeira missão conclui e você recebe o Astrolábio.
5. K abre a ficha; G, H, R e V respondem; o HUD mostra custo e recarga.
6. Morrer, renascer, sair e entrar: atributos, TP, técnicas e campanha continuam.

### Regiões e campanha
7. Astrolábio → Santuário: praça, arena, templo com Bento e baú, nada soterrado. O retorno leva ao ponto de origem.
8. Renegados surgem a cerca de 48 blocos, atiram Cosmo e deixam fragmentos; derrotar 5 conclui a missão.
9. Conversar com Bento: opções, prova, progresso, +1 de força; só uma vez por dia.
10. Selo do Desafio: Varek aparece com barra de vida, avisa os ataques, muda de fase em 66% e 33% e chama reforços no fim. A recompensa inclui a armadura da Alvorada e libera Asgard.
11. `/cosmo travel <região>` nas outras quatro: conferir relevo (no Santuário e em Asgard, terra firme em volta da praça), templo e mestre. No Reino Submarino a água fica suspensa e os Guardiões aparecem; nos Elíseos os Vigias aparecem no jardim.
12. `/cosmo admin spawn boss <id>` para os cinco: ataques, arena e recompensa.
13. `/cosmo admin campaign skip` até o fim: as cinco armaduras chegam e a campanha termina.

### Aparência
14. Vestir as cinco armaduras originais: modelo alinhado ao andar, agachar e nadar (parado já foi conferido).
15. Mestres, guerreiros e chefes com textura e proporções corretas.

### Multiplayer
16. Servidor dedicado com o JAR na pasta `mods` (aceitando o EULA): inicia sem erro e um cliente consegue entrar.
17. Dois jogadores: progresso separado, chefe recompensa os dois, jogador sem OP não usa `travel` nem `admin`.

### Nível e sentidos (0.5.0)
18. `/cosmo admin xp 700`: avisos de nível 10 e TP; `/cosmo status` mostra o nível.
19. `/cosmo admin awaken 7`: **B** queima o Cosmo; o dano sobe por 10 s; repetir avisa a recarga.
20. `/cosmo admin awaken 8`: tomar um golpe fatal (sem `/kill`): fica vivo uma vez; o segundo no mesmo dia mata.
21. Meditar quatro vezes no mesmo dia: só as três primeiras dão TP.
22. Abrir um mundo salvo na 0.4.2 ou 0.4.3 com a campanha adiantada: chegam as Cloths que faltavam e o XP.

Se algo falhar, envie o final da saída do Gradle ou o arquivo `logs/latest.log` / relatório em `crash-reports/`.

## Diferenças em relação ao pedido original
- **Conteúdo novo é original.** No lugar das armaduras do anime há cinco linhas próprias com modelo 3D; no lugar dos arcos (Guerra Galáctica a Elíseos) há a campanha "Os Selos do Firmamento", com uma região por capítulo. As 9 técnicas novas têm nomes e efeitos próprios.
- **Armaduras do protótipo** (Bronze, Ouro etc.) continuam com o modelo padrão do Minecraft; só a de Pégaso é obtida em sobrevivência.
- **Mestres** dão conversa e prova diária; as missões vêm do sistema de campanha, não da conversa com eles.
- **Sons, partículas e animações** são os do jogo base; não há sons próprios nem animações de golpe.
- **Estruturas** são simples (praça, arena, templo); não há cidades nem blocos decorativos próprios.
- **Sistemas do protótipo** (mestres aldeões, sagas por abates, arenas no Overworld) continuam ao lado dos novos. Removê-los ou integrá-los é uma decisão sua.
- **Equilíbrio** de dano, custos e vida dos chefes não foi ajustado jogando.
