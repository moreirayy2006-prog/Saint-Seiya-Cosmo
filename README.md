# Saint Seiya: Cosmo Awakening — Forge 1.20.1

Projeto-fonte de um RPG de Cosmo para Minecraft Java 1.20.1 / Forge 47.2.0 / Java 17.

## Conteúdo implementado nesta versão
- Cosmo com regeneração, meditação interrompida por movimento/dano e níveis de despertar.
- Training Points e cinco atributos; Força, Resistência e Velocidade alteram atributos do jogador.
- Missão introdutória, recompensa da Cloth de Pégaso e técnica Meteoro de Pégaso.
- Arsenal de tokens para Cloths de Bronze, as 12 Cloths de Ouro, Guerreiros Deuses, Generais Marinas, Surplice, God Cloth e Armadura de Atena. Os tokens registram a Cloth ativa e aplicam bônus por tier.
- Quatro campanhas selecionáveis (Santuário, Asgard, Poseidon e Hades), cada uma com quatro capítulos de combate e recompensas.
- Aba criativa, ícones e nomes em português.

## Compilar
Requer JDK 17 e Gradle 8.x. Na pasta do projeto:

```bash
gradle wrapper --gradle-version 8.8
./gradlew build
```

No Windows, execute `gradlew.bat build`. O JAR será gerado em `build/libs/`.

## Instalar
Copie o JAR para `.minecraft/mods` e inicie Minecraft Java 1.20.1 com Forge 47.x.

## Importante: escopo real
Esta é uma versão de sistemas e progressão jogável, não uma adaptação completa do anime. As campanhas são desafios de combate com progresso, não mapas narrativos. Os tokens de Cloth são itens de progressão com bônus de atributos: ainda não há modelos 3D/peças de armadura visíveis. Também não há NPCs mestres com IA, biomas/estruturas próprios, chefes exclusivos, HUD/menus visuais ou trilha sonora. Esses recursos exigem implementação e validação adicionais.

O pacote entregue é código-fonte. Não foi possível compilar neste ambiente por ausência de Gradle/JDK 17 e indisponibilidade de rede para baixar as dependências do Forge. Não há JAR validado incluído.


## Referências e arquitetura
Consulte `docs/REFERENCIAS_E_ARQUITETURA.md` para as referências públicas de mods Forge 1.20.1, limites de licença, arquitetura independente e lista do escopo ainda necessário.

## Atualização de desenvolvimento

A camada de armaduras foi ampliada para conjuntos vestíveis de quatro peças por Cloth, com materiais e texturas de camada próprios. O bônus só se ativa com o conjunto completo equipado. Foram adicionadas as técnicas Cólera do Dragão, Corrente Nebulosa e Cápsula do Poder, além de um HUD de ação com os recursos principais. Consulte `GUIA_DO_JOGADOR.md` para os comandos.

A compilação ainda precisa ser executada em ambiente com JDK 17 e Gradle/ForgeGradle; esta entrega não deve ser tratada como JAR validado.

### NPCs e encontros de chefe — protótipo

Adicionados quatro mestres interativos (Dohko, Mu, Marin e Shaka), com diálogos curtos e treinamento de atributos por TP. Também foram adicionados quatro encontros de chefe de teste associados às sagas. Os NPCs/chefes ainda usam entidades-base do Minecraft; modelos, IA, arenas e diálogos narrativos completos seguem pendentes. Os comandos de invocação exigem operador.

### Região/arena procedural

Use `/cosmo region build <sanctuary|asgard|poseidon|hades>` em uma área vazia. O comando constrói um templo-arena temático e invoca guardiões associados à saga. Alternativamente, inicie uma saga e use `/cosmo saga enter`. O construtor modifica blocos no mundo atual; faça backup antes de testar.
