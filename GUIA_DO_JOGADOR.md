# Guia do jogador — Saint Seiya: Cosmo Awakening

## Instalação
1. Instale Minecraft Java 1.20.1 e Forge 47.x.
2. Compile o projeto com JDK 17 e Gradle 8.x (`gradle wrapper --gradle-version 8.8` e `gradlew.bat build`).
3. Copie `build/libs/cosmoawakening-0.1.0.jar` para `%appdata%\.minecraft\mods`.
4. Inicie o perfil Forge e crie um mundo.

## Começo
- `/cosmo help` — lista de comandos.
- `/cosmo status` — Cosmo, despertar, TP, atributos, Cloth ativa e campanha.
- Derrote cinco criaturas hostis e use `/cosmo quest`; depois `/cosmo quest claim` para receber 5 TP e o Token de Pégaso.
- Com despertar II, clique direito com o Token de Pégaso.
- `/cosmo meditate` inicia/encerra meditação. Fique parado e não receba dano por 60 segundos para ganhar TP, Cosmo e despertar.

## Treinamento e técnica
- `/cosmo train strength|resistance|speed|control|spirit` — custa 1 TP; limite de 20 por atributo.
- `/cosmo skill` — requisitos da técnica inicial.
- `/cosmo skill unlock meteor` — custa 5 TP e exige Pégaso + despertar II.
- `/cosmo cast meteor` — Meteoro de Pégaso; consome 30 Cosmo e atinge inimigos próximos.

## Campanhas
Escolha uma das quatro campanhas:
- `/cosmo saga start sanctuary`
- `/cosmo saga start asgard`
- `/cosmo saga start poseidon`
- `/cosmo saga start hades`

Veja o progresso com `/cosmo saga`. Cada campanha tem quatro capítulos. Para concluir cada capítulo, derrote três criaturas hostis e use `/cosmo saga advance`. Cada avanço concede 3 TP e 25 Cosmo.

## Arsenal
- `/cosmo armory` — consulta tiers e requisitos.
- A aba criativa `Saint Seiya: Cosmo Awakening` contém tokens das Cloths de Bronze, 12 Cloths de Ouro, Guerreiros Deuses, Generais Marinas, Surplice, God Cloth e Armadura de Atena.
- Também é possível obter tokens com `/give @s cosmoawakening:<id>`. Exemplo: `/give @s cosmoawakening:dragon_cloth_token`.
- Segure o token e clique direito. O despertar mínimo depende do tier: Bronze I-II, Ouro V, Asgard/Marinas VI, Surplice VII, God Cloth/Atena VIII. A Cloth ativa concede bônus de combate proporcionais ao tier.

## Comandos administrativos
`/cosmo admin tp <quantidade>` (OP nível 2) adiciona Training Points.

## Limitações conhecidas
As campanhas são progressão por combate, sem cenas/mapas específicos das sagas. As Cloths são tokens funcionais com bônus, ainda sem armadura 3D visível ou slots de equipamento. Ainda não foram implementados NPCs mestres, chefes exclusivos, estruturas/biomas, HUD/menus visuais, árvore de habilidades gráfica ou trilha sonora. O projeto precisa ser compilado e testado no Forge 1.20.1; esta entrega não contém JAR compilado.


## Situação desta build
Este pacote é código-fonte em desenvolvimento, não um `.jar` pronto. Os tokens de Cloth presentes nesta versão ainda não são armaduras 3D equipáveis. As campanhas atuais são protótipos de progressão por combate e não representam os capítulos narrativos completos. Consulte `docs/REFERENCIAS_E_ARQUITETURA.md` para o plano técnico e as referências públicas usadas sem copiar código ou assets.

## Atualização de armaduras vestíveis e técnicas

Os tokens de Cloth agora entregam um conjunto de quatro peças de armadura Minecraft: Elmo, Peitoral, Grevas e Botas. Clique com o botão direito segurando o token (e cumprindo o nível de despertar exigido), depois equipe as quatro peças no inventário. Os bônus de combate da Cloth só são aplicados enquanto o conjunto completo correspondente estiver equipado.

Conjuntos incluídos nesta etapa: Pégaso, Dragão, Cisne, Andrômeda, Fênix, Unicórnio, Lionet, as doze Cloths de Ouro, Robe de Asgard, Scale Marina, Surplice, God Cloth e Armadura de Atena. Cada conjunto possui material, resistência e textura próprios. A renderização usa o sistema padrão de armaduras do Minecraft, não um modelo animado customizado.

### Técnicas

- `/cosmo skill` — consulta os desbloqueios.
- `/cosmo skill unlock meteor` — 5 TP, conjunto Pégaso completo e despertar II.
- `/cosmo cast meteor` — 30 Cosmo; ataque em área.
- `/cosmo skill unlock dragon` — 5 TP, conjunto Dragão completo e despertar II.
- `/cosmo cast dragon` — 25 Cosmo; golpe frontal com dano e repulsão.
- `/cosmo skill unlock nebula` — 5 TP, conjunto Andrômeda completo e despertar II.
- `/cosmo cast nebula` — 35 Cosmo; corrente em área que causa lentidão.
- `/cosmo skill unlock plasma` — 8 TP e despertar V.
- `/cosmo cast plasma` — 45 Cosmo; explosão de energia em área.

O HUD simplificado mostra Cosmo, despertar, Training Points e se há um conjunto completo ativo na barra de ação.

**Limites desta versão:** ainda não existem modelos de personagem/armadura animados próprios, NPCs mestres, diálogos, dimensões customizadas, arenas geradas, chefes exclusivos, menus gráficos ou árvore visual de habilidades. As campanhas continuam sendo uma progressão inicial baseada em derrotas de monstros comuns; não representam ainda as histórias completas das sagas.

## Mestres e chefes (protótipo de encontro)

Com permissão de operador:

- `/cosmo admin master dohko` — invoca Mestre Dohko; ao conversar, treina Força.
- `/cosmo admin master mu` — invoca Mestre Mu; treina Controle de Cosmo.
- `/cosmo admin master marin` — invoca Mestra Marin; treina Velocidade.
- `/cosmo admin master shaka` — invoca Mestre Shaka; treina Espírito.

Clique com o botão direito no mestre. Cada treinamento custa 2 TP e aumenta o atributo correspondente em 1, até o limite atual de 20.

Chefes de teste (também exigem operador):

- `/cosmo admin boss sanctuary`
- `/cosmo admin boss asgard`
- `/cosmo admin boss poseidon`
- `/cosmo admin boss hades`

Cada encontro usa uma entidade-base do Minecraft com atributos ampliados e nome temático. Derrotá-la concede +12 TP e +30 Cosmo. São protótipos de combate, ainda sem modelos, IA ou animações exclusivos.

## Regiões exploráveis (protótipo de mundo)

A versão expandida inclui um construtor de arenas-templo diretamente no mundo atual. Ele prepara uma área de 49×49 blocos, com piso temático, altar, colunas, portais decorativos e uma primeira onda de guardiões hostis. Não são dimensões independentes nem biomas próprios nesta versão.

- `/cosmo region build sanctuary` — Santuário, com mármore e detalhes dourados.
- `/cosmo region build asgard` — Asgard, com gelo e pedra clara.
- `/cosmo region build poseidon` — Reino Submarino, com prismarina e iluminação aquática.
- `/cosmo region build hades` — Reino dos Mortos, com pedra-negra e obsidiana chorona.

Também é possível iniciar uma campanha e entrar na região correspondente:

1. `/cosmo saga start sanctuary` (ou `asgard`, `poseidon`, `hades`).
2. `/cosmo saga enter` para construir e entrar na arena da campanha atual.
3. Derrote os guardiões e avance os capítulos com `/cosmo saga advance` conforme os objetivos exibidos em `/cosmo saga`.

**Atenção:** a construção acontece ao redor da posição atual do jogador e substitui blocos numa área de 49×49, limpando até 12 blocos acima do piso. Faça backup do mundo e escolha uma área vazia antes de executar. As regiões ainda são arenas construídas no Overworld, não dimensões separadas.
