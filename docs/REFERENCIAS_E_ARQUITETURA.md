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

## Conferência das páginas (24/12/2026)
Só as páginas públicas foram lidas; o código e os arquivos desses mods não foram examinados.

| Mod | Confirmado na página | Ideia útil (implementação própria) |
|---|---|---|
| [New Generation](https://modrinth.com/project/TUCXImI0) | Forge 1.20.1, cliente e servidor, ARR, depende de Curios API; teclas para sentidos e ataques | Curios é uma opção para acessórios e caixa da armadura |
| [The Golden Blocks](https://www.curseforge.com/minecraft/mc-mods/saint-seiya-the-golden-blocks) | Forge 1.20.1, LGPL-3.0, Cloths de Bronze e Ouro; tecla ativa o Cosmo e outra guarda a armadura na caixa | Ativação do Cosmo por tecla e armadura guardada em bloco |

As duas páginas não descrevem como renderizam as armaduras. A menção acima a HUD e árvore de habilidades em changelogs não foi reconferida.
Para a armadura 3D, a proposta é começar com modelo próprio via `IClientItemExtensions#getHumanoidArmorModel`, sem dependência, e avaliar GeckoLib quando houver animação.

## Estado atual e pendências
Veja `docs/AUDITORIA_E_TESTES.md` e `CHANGELOG.md`.
