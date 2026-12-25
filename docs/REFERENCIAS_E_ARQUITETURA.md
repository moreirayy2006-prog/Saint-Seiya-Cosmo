# Referências técnicas e arquitetura independente

Data da pesquisa: 24/12/2026
Alvo do projeto: Minecraft Java 1.20.1, Forge 47.x, Java 17.

## Referências públicas consultadas

### Saint Seiya New Generation
- Página do projeto: https://modrinth.com/project/TUCXImI0
- Versão 3.1.9: https://modrinth.com/mod/saint-seiya-la-nouvelle-gnration/version/SVhYMtDr
- Distribuição CurseForge: https://www.curseforge.com/minecraft/mc-mods/saint-seiya-new-generation
- Compatibilidade listada: Minecraft 1.20.1 / Forge.
- Recursos anunciados em changelogs públicos: armaduras com modelos 3D, HUD, árvore de habilidades, técnicas de Cosmo, diálogos, inimigos e mestres, estruturas, biomas e dimensões/áreas narrativas.
- Licença indicada na página: ARR (All Rights Reserved). Este projeto não copia código, modelos, texturas, sons ou arquivos desse mod. A página serve somente como referência pública de escopo e de compatibilidade do ecossistema.

### Saint Seiya: The Golden Blocks
- Página do projeto: https://www.curseforge.com/minecraft/mc-mods/saint-seiya-the-golden-blocks
- Arquivo 0.2.7 para Forge 1.20.1: https://www.curseforge.com/minecraft/mc-mods/saint-seiya-the-golden-blocks/files/5703170
- A página lista a licença LGPL-3.0 e descreve Cloths, poderes e interface de Cosmo.
- Este projeto também não incorpora código ou assets de terceiros; é uma segunda referência pública para entender convenções de item, equipamento e UI em mods do tema.

## Princípios de implementação do Cosmo Awakening

1. Independência: código Java, nomes, progressão, modelos, texturas, diálogos e trilhas originais. Não reutilizar assets de mods de terceiros.
2. Compatibilidade verificável: manter Minecraft 1.20.1, Forge 47.x e Java 17; não declarar compatibilidade com base apenas no fato de outro mod funcionar nessa versão.
3. Servidor como autoridade: Cosmo, atributos, missões, drops, chefes e desbloqueios calculados no servidor; HUD e telas recebem estado sincronizado por pacotes.
4. Equipamento real: Cloths devem ocupar slots de armadura e ter atributos/efeitos próprios. Tokens são apenas itens de obtenção/caixa, não substitutos de armadura vestível.
5. Conteúdo data-driven sempre que possível: definições de sagas, capítulos, técnicas, requisitos e recompensas separadas da lógica de execução.
6. Mundo: dimensões próprias para Asgard, Atlântida/Reino Submarino e Yomotsu; Santuário como região/estrutura de progressão no mundo principal ou dimensão própria conforme o desenho final. Estruturas com templates e regras de geração, não teleporte para coordenadas fixas.
7. Validação: compilar com Gradle Wrapper e JDK 17; iniciar cliente Forge; iniciar servidor dedicado; testar criação de mundo, entrada/saída, morte, multiplayer e persistência antes de chamar qualquer build de final.

## Escopo de produto

### Núcleo já presente no projeto-fonte
- Persistência de Cosmo, despertar, Training Points, atributos e estado de Cloth por PersistentData.
- Regeneração de Cosmo e meditação interrompida por movimento/dano.
- Treino de atributos, missão inicial e técnica Meteoro de Pégaso.
- Tokens de várias categorias de Cloth e seleção de campanhas simplificada.

### Trabalho necessário antes de uma versão completa
- Refatorar progressão para dados/estados de campanha consistentes e objetivos narrativos reais.
- Armaduras vestíveis nos quatro slots, materiais e atributos por categoria; modelos 3D próprios e renderização de acessórios/caixa de Pandora.
- Rede cliente-servidor para sincronizar estado e executar habilidades com cooldown, custo, alcance, dano, efeitos e validação anticheat.
- HUD e telas próprias: status, árvore visual, missões, inventário/arsenal e diálogos.
- NPCs mestres com interação, diálogos ramificados, requisitos e treinamento.
- Mobs e chefes próprios, IA, ataques, fases, drops e arenas.
- Dimensões/biomas/estruturas e geração de mundo para os arcos.
- Conteúdo narrativo completo: Guerra Galáctica, Cavaleiros Negros, Prata, Doze Casas, Asgard, Poseidon e Hades/Elíseos.
- Sons e trilhas originais ou licenciados; não empacotar músicas oficiais sem autorização.

## Limitação de validação atual
O ambiente de trabalho usado para a versão anterior não tinha Gradle instalado, executava Java 21 em vez de JDK 17 e não conseguia acessar o serviço de distribuição do Gradle. Portanto, o fonte não foi compilado nem executado. Consultar mods compatíveis ajuda a desenhar integrações plausíveis, mas não comprova que este código compila: somente o Gradle/Forge real pode fazê-lo.
