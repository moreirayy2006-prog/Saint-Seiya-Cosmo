# Auditoria e testes — versão 0.2.0 (24/12/2026)

## Defeitos encontrados na 0.1.0
| Gravidade | Problema | Situação |
|---|---|---|
| Não compilava | `ClothArmorMaterial` e `ModItems` usavam `EquipmentSlot` onde a 1.20.1 exige `ArmorItem.Type` | Corrigido |
| Não compilava | `CosmoEvents`: `instanceof` de padrão com o próprio tipo | Corrigido |
| Não compilava | `Blocks.BLACKSTONE_BRICKS` não existe | Corrigido |
| Travava ao iniciar | `ModItems.ARMOR_SETS` usado antes de ser criado | Corrigido |
| Abuso | Construtor de arenas sem permissão apagava 49x49x12 blocos | Só operador |
| Abuso | Técnicas e Foco Cósmico sem recarga | Corrigido |
| Abuso | Trocar de saga permitia repetir recompensas | Corrigido |
| Regra | Técnicas atingiam aldeões, mestres e pets | Corrigido |
| Regra | Despertar VIII inalcançável | Corrigido |
| Regra | Bônus de armadura dependia do último token usado | Corrigido |
| Regra | Controle e Espírito não tinham efeito | Corrigido |
| Regra | Token da missão sumia com inventário cheio | Corrigido |
| Compatibilidade | Atributos sobrescreviam o valor base | Corrigido |
| Menor | Nomes faltando em `en_us`, classe sem uso, sem Gradle Wrapper | Corrigido |

## O que foi validado neste ambiente
| Verificação | Resultado |
|---|---|
| Regras de Cosmo, despertar e técnicas (JDK 17) | 39 verificações aprovadas |
| Checagem de tipos de todo o código contra substitutos das classes do Minecraft/Forge (JDK 17) | Sem erros; o mesmo teste acusa 6 erros na 0.1.0 |
| Tarefas Gradle numa cópia sem o ForgeGradle (`check`, `jar`, `mods.toml`) | Sem erros |
| Arquivos JSON e paridade de idiomas | 125 arquivos válidos, mesmas chaves |

**Limite da checagem de tipos:** os substitutos foram escritos a partir do conhecimento das assinaturas da 1.20.1.
Ela pega erros de Java, imports e coerência interna, mas só o ForgeGradle confirma as assinaturas reais.

## O que NÃO foi feito
- Compilação com ForgeGradle e geração do JAR (os servidores do Forge, Mojang e Gradle são bloqueados aqui).
- Execução do cliente, do servidor dedicado ou do workflow do GitHub.
- Qualquer teste visual (HUD, teclas, armaduras) ou multiplayer.

## Roteiro de teste humano
Use um mundo novo, com cheats.
1. `gradlew.bat build` (Windows) ou `./gradlew build` termina sem erro e cria `build/libs/cosmoawakening-0.2.0.jar`.
2. O Forge 47.2.x chega ao menu principal com o JAR na pasta `mods`.
3. O HUD aparece no canto superior esquerdo. F1 e F3 o escondem.
4. Tecla M: a barra roxa enche em 60 s e dá 1 TP. Andar ou levar dano interrompe.
5. `/cosmo admin awaken 5`, `/cosmo admin tp 50`, `/give @s cosmoawakening:pegasus_cloth_token`; clique direito e vista as 4 peças.
6. `/cosmo skill unlock meteor`, depois tecla R perto de um zumbi; conferir custo e recarga no HUD.
7. Morrer e renascer: atributos, TP e desbloqueios continuam.
8. Com vida acima de 10 corações, ir ao End e voltar: a vida não é cortada.
9. Sair e entrar no mundo: tudo continua.
10. Servidor dedicado (`gradlew runServer`, aceitando o EULA em `run/eula.txt`): HUD sincroniza; jogador sem OP não usa `/cosmo region`.

Se algo falhar, envie o final da saída do Gradle ou o arquivo `logs/latest.log` / relatório em `crash-reports/`.

## Pendências em relação ao escopo pedido
- Armaduras usam o modelo padrão do Minecraft; não há modelos 3D próprios. Só a de Pégaso é obtida em sobrevivência.
- Mestres são aldeões; não há diálogos com opções. Mestre cobra 2 TP e `/cosmo train` cobra 1 (decisão de design pendente).
- Chefes são mobs do jogo base, sem fases, barra própria ou arena.
- Regiões são plataformas no Overworld; não há dimensões nem Elíseos.
- Campanhas contam abates; não há narrativa.
- Faltam bloqueio, esquiva, partículas, animações, árvore visual, telas e boa parte das técnicas.
