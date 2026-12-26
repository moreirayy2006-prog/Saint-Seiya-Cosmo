# Auditoria e testes — versão 0.4.1 (26/12/2026)

**Resumo honesto:** o mod **compila** com o ForgeGradle e o Forge 47.2.0 e **passou nos 15 testes dentro do jogo** num servidor de Minecraft sem tela (GitHub Actions). **Ninguém jogou**: o cliente nunca foi aberto, então nada visual foi conferido.

## O que foi validado
| Verificação | Resultado |
|---|---|
| Compilação com ForgeGradle, Forge 47.2.0 e Java 17 (workflow `build`) | Sem erros; o único aviso é o uso de APIs marcadas como antigas |
| Testes dentro do jogo, servidor sem tela (workflow `teste-servidor`, código do commit `1053449`) | 15 de 15 aprovados |
| JAR gerado (`cosmoawakening-0.4.1.jar`) | 97 classes e 386 arquivos de recursos e dados; sem os arquivos de teste |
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

## Testes dentro do jogo (15 de 15 aprovados em 26/12/2026)
Ficam em `src/main/java/com/cosmoawakening/gametest` e não entram no JAR. Rodam num servidor sem tela e chamam as funções do servidor diretamente, sem teclado nem pacotes de um cliente:

| Teste | O que confere |
|---|---|
| regiões | as cinco dimensões existem; selo, chegada livre, mestre e baú com a tabela certa |
| surgimento | cada região tem um lugar onde o guerreiro pode surgir sozinho |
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
- Abrir o cliente ou jogar de fato.
- Qualquer teste visual: modelos, telas, HUD, teclas e animações.
- Servidor dedicado comum, com o JAR na pasta `mods` (os testes rodam no ambiente de desenvolvimento).
- Multiplayer com clientes reais e equilíbrio.

## Roteiro de teste humano
Use um mundo novo, com cheats.

### Base
1. Baixar o JAR do GitHub Actions (ou `gradlew.bat build` / `./gradlew build`, que cria `build/libs/cosmoawakening-0.4.1.jar`).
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
11. `/cosmo travel <região>` nas outras quatro: conferir relevo, templo e mestre. No Reino Submarino a água fica suspensa e os Guardiões aparecem; nos Elíseos os Vigias aparecem no jardim.
12. `/cosmo admin spawn boss <id>` para os cinco: ataques, arena e recompensa.
13. `/cosmo admin campaign skip` até o fim: as cinco armaduras chegam e a campanha termina.

### Aparência
14. Vestir as cinco armaduras originais: modelo alinhado ao andar, agachar e nadar.
15. Mestres, guerreiros e chefes com textura e proporções corretas.

### Multiplayer
16. Servidor dedicado com o JAR na pasta `mods` (aceitando o EULA): inicia sem erro e um cliente consegue entrar.
17. Dois jogadores: progresso separado, chefe recompensa os dois, jogador sem OP não usa `travel` nem `admin`.

Se algo falhar, envie o final da saída do Gradle ou o arquivo `logs/latest.log` / relatório em `crash-reports/`.

## Diferenças em relação ao pedido original
- **Conteúdo novo é original.** No lugar das armaduras do anime há cinco linhas próprias com modelo 3D; no lugar dos arcos (Guerra Galáctica a Elíseos) há a campanha "Os Selos do Firmamento", com uma região por capítulo. As 9 técnicas novas têm nomes e efeitos próprios.
- **Armaduras do protótipo** (Bronze, Ouro etc.) continuam com o modelo padrão do Minecraft; só a de Pégaso é obtida em sobrevivência.
- **Mestres** dão conversa e prova diária; as missões vêm do sistema de campanha, não da conversa com eles.
- **Sons, partículas e animações** são os do jogo base; não há sons próprios nem animações de golpe.
- **Estruturas** são simples (praça, arena, templo); não há cidades nem blocos decorativos próprios.
- **Sistemas do protótipo** (mestres aldeões, sagas por abates, arenas no Overworld) continuam ao lado dos novos. Removê-los ou integrá-los é uma decisão sua.
- **Equilíbrio** de dano, custos e vida dos chefes não foi ajustado jogando.
