# Changelog

## 0.5.0 — 29/12/2026 (nível do Cavaleiro e sentidos)

Frente de sistemas (branch `systems-development`). Detalhes técnicos e integração em `docs/SISTEMAS.md`.

### Adicionado
- Nível do Cavaleiro de 1 a 60, com XP de criaturas, guerreiros, chefes, missões, provas e meditação. Cada nível dá Cosmo máximo; a cada 2 níveis, 1 TP; a cada 10, um coração.
- Sexto Sentido (despertar VI): esquiva recarrega mais rápido e protege por mais tempo.
- Sétimo Sentido (VII): queimar o Cosmo com **B** ou `/cosmo burn` (+35% de dano por 10 s).
- Arayashiki (VIII): uma vez por dia recusa um golpe fatal; recuperação maior no Mundo dos Mortos.
- Versão dos dados salvos com migração: quem já jogava recebe as Cloths do Dragão e de Andrômeda que faltavam e o XP da campanha feita.
- `/cosmo admin xp <quantidade>`; nível e Arayashiki no `/cosmo status`.

### Alterado
- A meditação dá TP e despertar só 3 vezes por dia de jogo (antes, sem limite). O Cosmo continua voltando sempre.
- Protocolo de rede `4`: cliente e servidor precisam da mesma versão.

### Corrigido
- O chefe que recupera a vida por falta de adversário agora também esquece quem tinha lutado.
- Técnicas não aplicam mais a lentidão do conjunto da Geada, que é só do golpe corpo a corpo.

## 0.4.3 — 28/12/2026 (continuidade da progressão)

### Corrigido
- O Astrolábio é restaurado no login/renascimento de quem já concluiu o prólogo e não possui outro. A chave de viagem deixa de ser perdida definitivamente em mortes em dimensões perigosas.
- As missões `inverno` e `mare_sobe` agora entregam, respectivamente, os conjuntos completos do Dragão e de Andrômeda, criando fontes de sobrevivência para `dragon` e `nebula` e, por pré-requisito, `aegis` e `silence`.

### Validação
- Alterações ainda aguardam compilação Forge 1.20.1/47.2.0, GameTests e teste no cliente. Não considerar esta versão testada no Minecraft até esses passos serem executados.

## 0.4.2 — 27/12/2026 (primeiro teste com o cliente aberto e relevo próprio)

**Situação:** compila com o ForgeGradle (Forge 47.2.0), passa nos 15 testes num servidor sem tela e no roteiro do cliente numa tela virtual (43 verificações, capturas conferidas, sem som). Ninguém jogou à mão ainda.

### Corrigido
- Elíseos: a praça ficava soterrada dentro de uma ilha gigante. A dimensão passa a ser vazia e o mod constrói o jardim em volta da praça e ilhas ao longe; os Vigias continuam surgindo só no jardim.
- Santuário e Asgard: conforme o mundo sorteado, a praça podia ficar sem terra firme em volta, e os guerreiros não surgiam. As duas ganharam relevo próprio, sem mares, e a praça assenta na altura do terreno.
- Mundo dos Mortos: escuro demais, com a névoa do Nether. Agora usa o céu do End.
- HUD: não fica mais por cima das barras de vida dos chefes em telas estreitas.
- Ficha: o botão da árvore de técnicas estava apertado.

### Adicionado
- Roteiro de teste com o cliente aberto (`gametest/client`, fluxo `teste-cliente`), com capturas de tela.
- O teste de surgimento exige chão seco em volta da praça e informa a semente do mundo.

### Atenção
- O que já foi gerado num mundo de versão anterior não muda (inclusive a praça soterrada dos Elíseos). Use um mundo novo.

## 0.4.1 — 26/12/2026 (correção da recompensa dos chefes)

**Situação:** compila com o ForgeGradle (Forge 47.2.0) e passa nos 15 testes num servidor de Minecraft sem tela (fluxo `teste-servidor`). Ainda não foi jogada no cliente.

### Corrigido
- Quem desse só o golpe final num chefe não recebia fragmentos, TP nem progresso de campanha.

### Adicionado
- Teste com três jogadores: a recompensa vai para quem lutou e não para quem só olhou.

## 0.4.0 — 26/12/2026 (mestres, inimigos, chefes, regiões e campanha)

**Situação:** compila com o ForgeGradle (Forge 47.2.0) no GitHub Actions e gera o JAR. Na primeira execução em servidor, as 5 lutas de chefe falharam (corrigido na 0.4.1).

### Adicionado
- Cinco regiões como dimensões próprias: Santuário, Asgard, Reino Submarino, Mundo dos Mortos e Elíseos.
  Na primeira visita cada uma ganha praça, arena com o Selo do Desafio e templo do mestre com baú.
- Campanha original "Os Selos do Firmamento": 11 missões (prólogo e 5 capítulos), pré-requisitos,
  recompensas entregues pelo servidor e diário (tecla J).
- Cinco mestres com modelo próprio, conversa com opções e uma prova por dia.
- Cinco guerreiros regionais com modelo próprio e disparo de Cosmo.
- Cinco chefes com modelo próprio, três fases, barra de vida, ataques anunciados e recompensa para quem lutou.
- Astrolábio e tela de viagem.
- Comandos `/cosmo journey`, `/cosmo travel`, `/cosmo admin spawn` e `/cosmo admin campaign`.
- Testes de consistência da campanha, personagens, diálogos e traduções (tarefa `contentTest`).
- Testes dentro do jogo (GameTest) e o fluxo manual `teste-servidor` para rodá-los.

### Alterado
- Protocolo de rede `3`: cliente e servidor precisam da mesma versão do mod.
- Técnicas não atingem os mestres novos.
- Meditações e recompensas de missão alimentam o mesmo contador de despertar.

## 0.3.0 — 25/12/2026 (combate, árvore de técnicas e armaduras 3D)

**Situação:** ainda não compilada com ForgeGradle nem testada no jogo.

### Adicionado
- Esquiva (G), defesa (H, segurar), combo corpo a corpo e custos de Cosmo, validados no servidor.
- Árvore visual de 13 técnicas: as 4 do projeto e 9 novas, com nomes e efeitos próprios.
- Ficha do personagem (K) com gasto de Training Points.
- 5 armaduras originais com modelo 3D, textura e bônus de conjunto: Alvorada, Geada, Maré, Eclipse e Firmamento.
- Receitas: armadura da Alvorada e Fragmento de Cosmo.
- `/cosmo admin set <conjunto>` para testes.
- `tools/generate_assets.py`: fonte das geometrias, texturas, ícones, receitas e textos.

## 0.2.0 — 24/12/2026 (estabilização e núcleo de RPG)

**Situação:** ainda não compilada com ForgeGradle nem testada no jogo. Veja `docs/AUDITORIA_E_TESTES.md`.

### Corrigido
- Quatro erros de compilação: assinaturas de armadura da 1.20.1, `instanceof` inválido no Java 17 e o bloco inexistente `BLACKSTONE_BRICKS`.
- Travamento na inicialização por `ARMOR_SETS` usado antes de ser criado.
- `/cosmo region build` e `/cosmo saga enter` agora exigem operador (apagavam uma área grande para qualquer jogador).
- Técnicas e Foco Cósmico ganharam recarga.
- Trocar de saga não zera mais o progresso nem repete recompensas.
- Técnicas não atingem mais aldeões, mestres, aliados, pets próprios ou suportes de armadura, nem alvos atrás de paredes.
- Despertar VIII passou a ser alcançável (36 meditações).
- Bônus de armadura segue o conjunto vestido, não o último token usado.
- Token da missão cai no chão se o inventário estiver cheio.
- Mensagem de chefe não afirma mais que a saga avançou.
- Nomes em inglês que faltavam.

### Adicionado
- HUD próprio (Cosmo, despertar, TP, técnica, recarga, meditação).
- Sincronização cliente-servidor por pacotes; o servidor valida tudo.
- Teclas M (meditar), R (usar técnica) e V (trocar técnica).
- `/cosmo admin awaken <0-8>` para testes.
- Gradle Wrapper 8.8, workflow do GitHub Actions e testes das regras (`coreTest`).

### Alterado
- Atributos usam modificadores próprios em vez de sobrescrever o valor base.
- Controle aumenta Cosmo máximo e regeneração; Espírito acelera a meditação e aumenta o dano das técnicas.
- Meditação é interrompida comparando a posição (a velocidade no servidor não é confiável para isso).
- `build.gradle`: plugin `java` declarado e `finalizedBy 'reobfJar'`, como no modelo oficial do Forge.
- Removida a classe sem uso `PegasusClothTokenItem`.

## 0.1.0
Protótipo recebido: comandos, tokens de Cloth, mestres e chefes de teste, arenas e campanhas por abates.
