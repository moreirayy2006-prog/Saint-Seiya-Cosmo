"""Textos do mod (pt_br, en_us). O gerador mescla estas chaves nos arquivos de idioma existentes."""

ENTRIES = {}


def add(key, pt, en):
    ENTRIES[key] = (pt, en)


# Teclas, HUD e telas
add('key.cosmoawakening.dodge', 'Esquivar', 'Dodge')
add('key.cosmoawakening.guard', 'Defender (segurar)', 'Guard (hold)')
add('key.cosmoawakening.character', 'Ficha do personagem', 'Character sheet')
add('hud.cosmoawakening.combo', 'Combo x%s', 'Combo x%s')
add('hud.cosmoawakening.guarding', 'Defendendo', 'Guarding')
add('screen.cosmoawakening.character', 'Personagem', 'Character')
add('screen.cosmoawakening.tree', 'Árvore de técnicas', 'Technique tree')
add('screen.cosmoawakening.meditate', 'Meditar', 'Meditate')
add('screen.cosmoawakening.awakening', 'Despertar: %s', 'Awakening: %s')
add('screen.cosmoawakening.cosmo', 'Cosmo: %s/%s', 'Cosmo: %s/%s')
add('screen.cosmoawakening.points', 'Training Points: %s', 'Training Points: %s')
add('screen.cosmoawakening.cost', 'Cosmo %s · recarga %ss', 'Cosmo %s · cooldown %ss')
add('screen.cosmoawakening.requires_awakening', 'Requer despertar %s', 'Requires awakening %s')
add('screen.cosmoawakening.requires_set', 'Requer o conjunto completo: %s', 'Requires the full set: %s')
add('screen.cosmoawakening.requires_technique', 'Requer a técnica: %s', 'Requires technique: %s')
add('screen.cosmoawakening.click_select', 'Clique para selecionar', 'Click to select')
add('screen.cosmoawakening.click_unlock', 'Clique para desbloquear (%s TP)', 'Click to unlock (%s TP)')

for sid, pt, en in [('strength', 'Força', 'Strength'), ('resistance', 'Resistência', 'Resistance'),
                    ('speed', 'Velocidade', 'Speed'), ('control', 'Controle de Cosmo', 'Cosmo control'),
                    ('spirit', 'Espírito', 'Spirit')]:
    add('stat.cosmoawakening.' + sid, pt, en)

# Técnicas: nome e descrição
for tid, pt, en, dpt, den in [
    ('meteor', 'Meteoro de Pégaso', 'Pegasus Meteor', 'Atinge e empurra inimigos próximos.', 'Hits and pushes nearby enemies.'),
    ('dragon', 'Cólera do Dragão', "Dragon's Fury", 'Investida de Cosmo à frente.', 'A surge of Cosmo ahead of you.'),
    ('nebula', 'Corrente Nebulosa', 'Nebula Chain', 'Atinge e atrasa quem está em volta.', 'Hits and slows everyone around you.'),
    ('plasma', 'Cápsula do Poder', 'Power Capsule', 'Descarga forte em área.', 'A strong area discharge.'),
    ('dawn_lance', 'Lança da Alvorada', 'Dawn Lance', 'Raio em linha reta que incendeia.', 'A straight ray that sets foes on fire.'),
    ('aegis', 'Muralha de Cosmo', 'Cosmo Bulwark', 'Resistência e absorção por 8 segundos.', 'Resistance and absorption for 8 seconds.'),
    ('star_fall', 'Queda Estelar', 'Star Fall', 'Fragmentos de luz caem onde você mira.', 'Shards of light fall where you aim.'),
    ('silence', 'Círculo do Silêncio', 'Circle of Silence', 'Enfraquece e atrasa inimigos numa área.', 'Weakens and slows enemies in an area.'),
    ('nova', 'Supernova', 'Supernova', 'Explosão enorme à sua volta.', 'A huge blast around you.'),
    ('frost_crown', 'Coroa de Geada', 'Frost Crown', 'Congela quem está por perto.', 'Freezes those nearby.'),
    ('tide_grasp', 'Abraço da Maré', 'Tide Grasp', 'Puxa os inimigos até você.', 'Drags enemies toward you.'),
    ('eclipse_step', 'Passo do Eclipse', 'Eclipse Step', 'Avanço instantâneo que fere o caminho.', 'A blink that cuts everything in its path.'),
    ('firmament_rain', 'Chuva do Firmamento', 'Firmament Rain', 'Grande chuva de estrelas na mira.', 'A wide rain of stars where you aim.'),
]:
    add('technique.cosmoawakening.' + tid, pt, en)
    add('technique.cosmoawakening.%s.desc' % tid, dpt, den)

for sid, pt, en in [('pegasus_cloth', 'Pégaso', 'Pegasus'), ('dragon_cloth', 'Dragão', 'Dragon'),
                    ('andromeda_cloth', 'Andrômeda', 'Andromeda'), ('alvorada', 'da Alvorada', 'Dawn'),
                    ('geada', 'da Geada', 'Frost'), ('mare', 'da Maré', 'Tide'), ('eclipse', 'do Eclipse', 'Eclipse'),
                    ('firmamento', 'do Firmamento', 'Firmament')]:
    add('set.cosmoawakening.' + sid, pt, en)

# Armaduras originais
for line, pt, en in [('alvorada', 'da Alvorada', 'Dawn'), ('geada', 'da Geada', 'Frost'), ('mare', 'da Maré', 'Tide'),
                     ('eclipse', 'do Eclipse', 'Eclipse'), ('firmamento', 'do Firmamento', 'Firmament')]:
    for slot, spt, sen in [('helmet', 'Elmo', 'Helmet'), ('chestplate', 'Peitoral', 'Chestplate'),
                           ('leggings', 'Grevas', 'Greaves'), ('boots', 'Botas', 'Boots')]:
        add('item.cosmoawakening.%s_%s' % (line, slot), '%s %s' % (spt, pt), '%s %s' % (en, sen))
for line, pt, en in [
    ('alvorada', 'Conjunto: regenera com pouca vida (despertar II)', 'Set: regeneration at low health (awakening II)'),
    ('geada', 'Conjunto: imune a congelar, resiste ao fogo e seus golpes atrasam (despertar III)',
     'Set: no freezing, fire resistance, your hits slow (awakening III)'),
    ('mare', 'Conjunto: respirar na água e nado veloz (despertar V)', 'Set: water breathing and fast swimming (awakening V)'),
    ('eclipse', 'Conjunto: visão noturna e força no escuro (despertar VI)', 'Set: night vision, strength in darkness (awakening VI)'),
    ('firmamento', 'Conjunto: queda lenta e absorção periódica (despertar VII)', 'Set: slow falling and periodic absorption (awakening VII)'),
]:
    add('tooltip.cosmoawakening.set.' + line, pt, en)

# Continuidade da campanha
add('msg.cosmoawakening.astrolabe_restored', 'O Astrolábio foi restaurado para você. Sua jornada não será interrompida.', 'Your Astrolabe has been restored. Your journey will not be interrupted.')
