# GAME DESIGN DOCUMENT — Saint Seiya: Cosmo Awakening
## Direção de produto e arquitetura de conteúdo
**Alvo:** Minecraft Java 1.20.1 · Forge 47.x · Java 17  
**Filosofia:** RPG de progressão longa, inspirado na clareza de progressão de Dragon Block C e Naruto C, com identidade própria de Saint Seiya.

> Este documento define o escopo desejado. Nem todos os sistemas descritos abaixo estão implementados na versão 0.1.0.

---

## 1. Pilares de experiência

1. **Progressão visível:** atributos, Training Points, árvore de habilidades, sentidos e domínio de Cosmo.
2. **Treinamento com propósito:** meditação, mestres, provas, treinamento físico e combate.
3. **Mundo de sagas:** regiões temáticas, estruturas, NPCs, inimigos, chefes e linhas de quests.
4. **Armaduras como marcos:** Cloths têm identidade, estágios, requisitos e técnicas próprias.
5. **Combate cinematográfico, legível e balanceável:** ataques básicos, técnicas, defesa, esquiva, Cosmo e estados especiais.
6. **Exploração recompensadora:** templos, ruínas, arenas, santuários, caixas de Pandora e relíquias.

## 2. Tela de personagem / treinamento

A tecla configurável abre o menu principal do cavaleiro, com páginas:

- Status: nível, classe, Cosmo atual/máximo, TP disponíveis, pontos de atributo e progresso.
- Atributos: Força, Resistência, Velocidade, Cosmo, Controle de Cosmo e Espírito.
- Skills: árvore com pré-requisitos, custos, categorias e técnicas equipadas.
- Treinamento: meditação, treino físico, sparring e treinamento com mestre.
- Sagas: capítulos, objetivos ativos, requisitos e recompensas.
- Armadura: Cloth atual, estágio, condição, domínio e técnicas associadas.

### Training Points (TP)
Fontes de TP:
- Conclusão de quests e capítulos.
- Treinamento concluído com sucesso.
- Provas de mestres e desafios de arena.
- Descoberta de locais e relíquias especiais.
- Derrotar chefes e rivais relevantes.

Evitar farm infinito: recompensas de treino devem ter limite/retorno decrescente por sessão; quests importantes são a fonte principal de marcos de progressão.

### Atributos
- **Força:** dano físico e impacto de ataques corpo a corpo.
- **Resistência:** redução de dano, vida/tenacidade e resistência a interrupção.
- **Velocidade:** mobilidade, esquiva e ritmo de ataques.
- **Cosmo:** reserva máxima de energia.
- **Controle de Cosmo:** eficiência, custo e estabilidade das técnicas.
- **Espírito:** concentração, resistência a efeitos e desempenho em meditação.

Atributos não devem substituir equipamentos, técnica e habilidade do jogador. Usar limites e curvas de crescimento para evitar escalada descontrolada.

## 3. Meditação e treinamento

### Meditação
- Iniciada por ação/tecla configurável, com animação/pose e estado do jogador.
- Pode ser realizada em locais calmos ou pontos de energia especiais.
- Progride em ciclos; movimento, dano ou inimigos próximos podem interromper.
- Concede domínio/controle de Cosmo e progresso de requisitos; não deve conceder TP ilimitado por ficar AFK.
- Níveis avançados exigem mestres, locais especiais, quests ou provas.
- Eventos raros durante meditação podem oferecer visões, desafios ou encontros.

### Outras modalidades
- Treino físico: força e resistência.
- Treino de velocidade: percursos, reflexos e esquiva.
- Controle de Cosmo: alvos de precisão e gasto eficiente de energia.
- Sparring: combate não letal contra NPCs/mestres.
- Provas: desafios com regras e metas próprias.

## 4. Sentidos e marcos de Cosmo

Progressão proposta:
- Cosmo adormecido.
- Primeiro despertar.
- Sexto Sentido: percepção e domínio básico.
- Sétimo Sentido: marco narrativo e mecânico de alto nível.
- Oitavo Sentido: acesso a conteúdo específico do submundo e desafios avançados.

Os marcos não são apenas níveis numéricos: exigem quests, treinamento, domínio e uma prova. A terminologia e os requisitos serão ajustados ao cânone escolhido para o mod.

## 5. Mundo, regiões e biomas

O mundo será dividido em regiões/biomas e estruturas. A geração deve ser modular e configurável, com opção de mundo novo recomendado e possibilidade de integração em mundos existentes.

### Regiões prioritárias
- **Grécia / Santuário:** montanhas, ruínas, vilas, arena, campos de treinamento e as Doze Casas.
- **Asgard:** tundra, montanhas nevadas, florestas geladas, palácio e locais ligados aos Guerreiros Deuses de Odin.
- **Domínio de Poseidon:** oceano profundo, ruínas submersas, pilares, santuário marítimo e áreas de respiração/pressão especiais.
- **Submundo de Hades:** campos sombrios, rios e passagens, prisões, tribunais, templos e regiões de progressão até áreas finais.
- **Campos Elíseos:** região de endgame, acessível após requisitos narrativos e de poder.

### Estruturas e pontos de interesse
- Doze Casas do Zodíaco, cada uma com guardião/chefe e prova.
- Coliseu/Guerra Galáctica.
- Ilha da Rainha da Morte e locais de treinamento.
- Palácio de Valhalla e arenas de Asgard.
- Pilares do oceano e templo de Poseidon.
- Portões, prisões e tribunais do Hades.
- Santuários, cavernas, ruínas e locais de meditação.

A geração de estruturas deve evitar colocar todos os templos aleatoriamente sem coerência geográfica. Campanhas podem usar uma dimensão/região dedicada ou estruturas coordenadas em uma área de aventura.

## 6. Campanhas e sagas

Cada saga é uma linha de capítulos com:
- Pré-requisitos e desbloqueios.
- NPCs e diálogos.
- Objetivos principais e opcionais.
- Inimigos e encontros.
- Chefes com fases e padrões de ataque.
- Recompensas, TP, itens, técnicas e progressão narrativa.

### Campanhas planejadas
1. **Prólogo e treinamento:** origem do personagem, mestre, treinamento, despertar e escolha/obtenção da primeira Cloth.
2. **Guerra Galáctica:** torneio, rivais, provas e eventos.
3. **Cavaleiros Negros:** investigação, confrontos e recuperação de peças/relíquias.
4. **Cavaleiros de Prata:** caçadas, duelos e escalada de ameaça.
5. **Doze Casas:** campanha principal de subida pelas casas, guardiões e provas.
6. **Asgard / Odin:** exploração gelada, guerreiros deuses, relíquias e confrontos.
7. **Poseidon:** exploração oceânica, pilares, generais marinas e templo.
8. **Hades:** submundo, espectros, prisões, juízes e progressão até o endgame.
9. **Elíseos / deuses:** conteúdo final, provas extremas e equipamentos divinos.

A ordem pode ser configurada para respeitar a cronologia selecionada ou oferecer campanhas como capítulos independentes.

## 7. Armaduras (Cloths) e equipamentos

### Categorias
- Cloths de Bronze.
- Cloths de Prata.
- Cloths de Ouro.
- Cloths especiais e de personagens aliados.
- Armaduras/vestimentas de guerreiros de Asgard.
- Escamas (Marinas) de Poseidon.
- Surplices e equipamentos do exército de Hades.
- God Cloths e equipamentos divinos.

### Primeira leva de conteúdo
- Cinco Bronze Cloths principais: Pégaso, Dragão, Cisne, Andrômeda e Fênix.
- Doze Gold Cloths do Zodíaco.
- Armaduras importantes dos Generais Marinas, incluindo Kraken e Leviatã quando aplicável à continuidade/seleção de conteúdo adotada.
- Armadura de Atena.
- Armaduras e vestimentas divinas relevantes.

Cada conjunto deverá ter:
- Modelo 3D próprio e silhueta reconhecível.
- Peças equipáveis ou conjunto completo, conforme decisão de gameplay.
- Atributos e bônus temáticos.
- Estágios/evoluções quando aplicável.
- Técnicas desbloqueadas ou modificadas.
- Caixa de Pandora/relíquia de obtenção.
- Requisitos de quest, mestre, saga ou domínio.

**Nota de nomenclatura:** o catálogo será validado contra a continuidade escolhida; nomes como Leviatã podem variar entre adaptações, jogos e materiais derivados. Evitar inventar armaduras como se fossem canônicas.

## 8. Armas divinas e relíquias

Sistema de relíquias com raridade, origem, requisitos e habilidades:
- Armas e tesouros associados aos deuses.
- Relíquias de Atena.
- Itens ligados a Poseidon e seus generais.
- Artefatos do submundo e de Hades.
- Itens de treinamento, caixas de Pandora, fragmentos e materiais de reparo.

Armas divinas devem ser itens raros de progressão, não drops comuns. Cada uma precisa de identidade visual, efeitos e uma habilidade temática.

## 9. Combate e habilidades

- Ataque básico, combo e ataque carregado.
- Defesa, esquiva, bloqueio e contra-ataque.
- Técnicas com custo de Cosmo, recarga e requisitos.
- Estados de concentração e aumento temporário de poder.
- Resistências, interrupção, atordoamento e knockback controlados.
- Chefes com fases, telegraphing e janelas de punição.
- PvE como foco inicial; PvP opcional e balanceado separadamente.

Exemplos de árvores:
- Pégaso: Meteoro de Pégaso, Cometa de Pégaso e evolução de domínio.
- Dragão: defesa, escudo/contra-ataque e Cólera do Dragão.
- Cisne: controle de área e técnicas de gelo.
- Andrômeda: correntes, alcance e controle.
- Fênix: fogo, pressão ofensiva e retorno/renascimento como mecânica especial.

## 10. Áudio, visual e direitos

- Efeitos sonoros e trilhas originais com atmosfera épica.
- Não incluir gravações ou trilhas oficiais do anime sem licença.
- Não extrair modelos, sprites, logos ou artes oficiais.
- Criar modelos, texturas, ícones, animações e música próprios ou licenciados.
- Para distribuição pública/comercial, revisar direitos de propriedade intelectual da franquia.

## 11. Arquitetura técnica

Pacotes sugeridos:
- `registry`: itens, blocos, entidades, efeitos, sons, tabs.
- `capability`: dados persistentes do cavaleiro, atributos e progressão.
- `progression`: TP, níveis, sentidos, requisitos e curvas.
- `training`: meditação, treino, mestres e provas.
- `skill`: árvore, nós, técnicas, custos e cooldowns.
- `quest`: definições, objetivos, estado e recompensas.
- `saga`: capítulos, desbloqueios e eventos.
- `world`: biomas, dimensões, estruturas e pontos de interesse.
- `entity`: NPCs, cavaleiros, inimigos e chefes.
- `combat`: dano, técnicas, estados, IA e fases de chefes.
- `cloth`: catálogo, modelos, peças, estágios e bônus.
- `client`: telas, HUD, keybindings, renderização e animações.
- `network`: sincronização cliente/servidor.

Dados de quests, habilidades, armaduras e sagas devem ser data-driven (JSON quando viável), para permitir expansão sem reescrever a lógica central.

## 12. Plano de implementação

### Fase 1 — Fundação jogável
- Corrigir e validar projeto Forge.
- Capability persistente para personagem.
- Atributos, TP, Cosmo e HUD.
- Teclas e menu de personagem.
- Primeira skill tree funcional.
- Meditação e treino básico.
- Uma missão tutorial.

### Fase 2 — Primeiro arco vertical
- Cinco Bronze Cloths.
- Mestre/NPC e arena.
- Combate e três técnicas funcionais.
- Uma região grega pequena com estrutura de missão.
- Um chefe completo com fases.

### Fase 3 — Santuário
- Doze Casas, campanha e doze guardiões.
- Gold Cloths.
- Requisitos de Sétimo Sentido.
- Recompensas e progressão do arco.

### Fase 4 — Asgard e Poseidon
- Regiões, estruturas, inimigos e campanhas.
- Guerreiros de Asgard e Generais Marinas.
- Escamas, relíquias e técnicas.

### Fase 5 — Hades e endgame
- Submundo e progressão por regiões.
- Espectros, juízes e chefes.
- Surplices, Oitavo Sentido e conteúdo final.
- God Cloths e equipamentos divinos.

### Fase 6 — Polimento
- Animações e VFX.
- Áudio original/licenciado.
- Balanceamento, otimização, compatibilidade e testes em servidor.

## 13. Critério de qualidade

Uma funcionalidade só será marcada como concluída quando:
1. Compilar no Forge 1.20.1.
2. Funcionar em mundo single-player.
3. Sincronizar corretamente em multiplayer quando aplicável.
4. Persistir após salvar/sair/reentrar.
5. Ter feedback visual e/ou sonoro.
6. Ter requisitos e recompensas verificáveis.
7. Não quebrar funcionalidades anteriores.
