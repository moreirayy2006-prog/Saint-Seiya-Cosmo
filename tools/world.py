"""Dados das cinco regiões (dimensões, biomas e baús) e arte do selo e do astrolábio."""
from png import Canvas, rgb, scale

FLAT_LAYERS = {
    'submarino': [('minecraft:bedrock', 1), ('minecraft:stone', 10), ('minecraft:sand', 3), ('minecraft:air', 30),
                  ('minecraft:barrier', 1), ('minecraft:water', 10)],
    'submundo': [('minecraft:bedrock', 1), ('minecraft:blackstone', 20), ('minecraft:soul_soil', 2)],
    # Vazio: a praça, o jardim e as ilhas dos Elíseos são construídos pelo mod. Com o gerador de ilhas do
    # Minecraft a praça ficava soterrada dentro de uma ilha gigante.
    'eliseos': [('minecraft:air', 1)],
}


def dimension_type(natural=True, skylight=True, ambient=0.0, fixed_time=None, min_y=-64, height=384,
                   effects='minecraft:overworld'):
    data = {
        'ambient_light': ambient, 'bed_works': True, 'coordinate_scale': 1.0, 'effects': effects,
        'has_ceiling': False, 'has_raids': False, 'has_skylight': skylight, 'height': height,
        'infiniburn': '#minecraft:infiniburn_overworld', 'logical_height': height, 'min_y': min_y,
        'monster_spawn_block_light_limit': 0, 'monster_spawn_light_level': 7, 'natural': natural,
        'piglin_safe': False, 'respawn_anchor_works': False, 'ultrawarm': False,
    }
    if fixed_time is not None:
        data['fixed_time'] = fixed_time
    return data


DIMENSION_TYPES = {
    'santuario': dimension_type(),
    'asgard': dimension_type(fixed_time=13000),
    'submarino': dimension_type(natural=False, skylight=False, ambient=0.6, fixed_time=6000, min_y=0, height=128),
    # Efeitos do End: céu escuro sem a névoa fechada do Nether, que escondia a arena.
    'submundo': dimension_type(natural=False, skylight=False, ambient=0.1, fixed_time=18000, min_y=0, height=128,
                               effects='minecraft:the_end'),
    'eliseos': dimension_type(ambient=0.1, fixed_time=1000, min_y=0, height=256),
}


def noise_generator(region):
    return {'type': 'minecraft:noise', 'settings': 'minecraft:overworld',
            'biome_source': {'type': 'minecraft:fixed', 'biome': 'cosmoawakening:' + region}}


def flat_generator(region):
    return {'type': 'minecraft:flat', 'settings': {
        'biome': 'cosmoawakening:' + region, 'features': False, 'lakes': False, 'structure_overrides': [],
        'layers': [{'block': block, 'height': height} for block, height in FLAT_LAYERS[region]]}}


def dimension(region):
    generator = flat_generator(region) if region in FLAT_LAYERS else noise_generator(region)
    return {'type': 'cosmoawakening:' + region, 'generator': generator}


ORES = ['minecraft:ore_coal_upper', 'minecraft:ore_coal_lower', 'minecraft:ore_iron_upper',
        'minecraft:ore_iron_middle', 'minecraft:ore_iron_small', 'minecraft:ore_copper', 'minecraft:ore_gold']


def features(vegetation=(), top=()):
    steps = [[] for _ in range(11)]
    steps[6] = list(ORES)
    steps[9] = list(vegetation)
    steps[10] = list(top)
    return steps


def biome(sky, fog, water, grass=None, temperature=0.8, precipitation=False, downfall=0.4, particle=None,
          vegetation=(), top=(), generated=True, carvers=True):
    effects = {'sky_color': sky, 'fog_color': fog, 'water_color': water, 'water_fog_color': scale_int(water, 0.4),
               'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000, 'block_search_extent': 8,
                              'offset': 2.0}}
    if grass is not None:
        effects['grass_color'] = grass
        effects['foliage_color'] = grass
    if particle is not None:
        effects['particle'] = {'options': {'type': particle[0]}, 'probability': particle[1]}
    return {
        'has_precipitation': precipitation, 'temperature': temperature, 'downfall': downfall, 'effects': effects,
        'spawners': {'monster': [{'type': 'cosmoawakening:warrior', 'weight': 10, 'minCount': 1, 'maxCount': 2}]},
        # limita a densidade: sem isso os guerreiros ocupariam todo o limite de monstros
        'spawn_costs': {'cosmoawakening:warrior': {'charge': 0.7, 'energy_budget': 0.15}},
        'carvers': {'air': ['minecraft:cave']} if carvers and generated else {},
        'features': features(vegetation, top) if generated else [],
    }


def scale_int(color, factor):
    r, g, b = scale(rgb(color), factor)
    return r << 16 | g << 8 | b


BIOMES = {
    'santuario': biome(0x78B4FF, 0xD8E4F0, 0x3F76E4, grass=0xA4B45A, temperature=1.2, downfall=0.2,
                       vegetation=['minecraft:trees_savanna', 'minecraft:flower_warm', 'minecraft:patch_grass_savanna']),
    'asgard': biome(0x6B7FB8, 0x9DACD0, 0x3D57D6, grass=0x8AB689, temperature=-0.5, precipitation=True,
                    vegetation=['minecraft:trees_taiga', 'minecraft:patch_grass_taiga_2'],
                    top=['minecraft:freeze_top_layer']),
    'submarino': biome(0x1D5C8F, 0x0E4A70, 0x1F7FB8, temperature=0.5, particle=('minecraft:warped_spore', 0.006),
                       generated=False),
    'submundo': biome(0x14101E, 0x1D1428, 0x3A2A5E, temperature=2.0, downfall=0.0,
                      particle=('minecraft:ash', 0.008), generated=False),
    'eliseos': biome(0xBFD9FF, 0xFFF2CF, 0x5FD4FF, grass=0x8FD96A, temperature=0.9,
                     particle=('minecraft:end_rod', 0.0006), carvers=False,
                     vegetation=['minecraft:patch_grass_plain', 'minecraft:flower_meadow', 'minecraft:trees_meadow']),
}


def item(name, weight=1, count=None):
    entry = {'type': 'minecraft:item', 'name': name, 'weight': weight}
    if count is not None:
        entry['functions'] = [{'function': 'minecraft:set_count',
                               'count': {'type': 'minecraft:uniform', 'min': count[0], 'max': count[1]}}]
    return entry


def chest(*entries):
    return {'type': 'minecraft:chest', 'pools': [{'rolls': {'type': 'minecraft:uniform', 'min': 4, 'max': 6},
                                                  'entries': list(entries)}]}


SHARD = 'cosmoawakening:cosmo_shard'
CHESTS = {
    'santuario': chest(item(SHARD, 6, (1, 4)), item('minecraft:bread', 5, (2, 5)), item('minecraft:copper_ingot', 4, (2, 6)),
                       item('minecraft:iron_ingot', 3, (1, 4)), item('minecraft:golden_apple', 1)),
    'asgard': chest(item(SHARD, 6, (2, 5)), item('minecraft:cooked_beef', 5, (2, 5)), item('minecraft:iron_ingot', 4, (2, 5)),
                    item('minecraft:sweet_berries', 3, (3, 6)), item('minecraft:diamond', 1, (1, 2))),
    'submarino': chest(item(SHARD, 6, (2, 6)), item('minecraft:prismarine_crystals', 4, (2, 6)),
                       item('minecraft:golden_carrot', 4, (2, 5)), item('minecraft:nautilus_shell', 2),
                       item('minecraft:heart_of_the_sea', 1)),
    'submundo': chest(item(SHARD, 6, (3, 7)), item('minecraft:gold_ingot', 4, (2, 6)), item('minecraft:ender_pearl', 3, (1, 3)),
                      item('minecraft:experience_bottle', 3, (2, 6)), item('minecraft:netherite_scrap', 1)),
    'eliseos': chest(item(SHARD, 6, (4, 9)), item('minecraft:golden_apple', 4, (1, 3)), item('minecraft:diamond', 3, (1, 4)),
                     item('minecraft:experience_bottle', 3, (4, 8)), item('minecraft:enchanted_golden_apple', 1)),
}


def seal_top():
    """Selo: anel dourado e estrela de quatro pontas sobre pedra escura."""
    stone, gold, glow = rgb(0x34323E), rgb(0xE0B64A), rgb(0x9FF3EA)
    canvas = Canvas(16, 16)
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            radius = (dx * dx + dy * dy) ** 0.5
            color = scale(stone, 1.0 + ((x * 7 + y * 13) % 5 - 2) * 0.03)
            if 5.6 <= radius <= 6.8:
                color = gold
            if (abs(dx) < 1 and abs(dy) < 5) or (abs(dy) < 1 and abs(dx) < 5) or (abs(dx) + abs(dy) < 3):
                color = gold
            if abs(dx) < 1 and abs(dy) < 1:
                color = glow
            if x in (0, 15) or y in (0, 15):
                color = scale(stone, 0.7)
            canvas.set(x, y, color)
    return canvas


def seal_side():
    stone, gold = rgb(0x34323E), rgb(0xE0B64A)
    canvas = Canvas(16, 16)
    for y in range(16):
        for x in range(16):
            color = scale(stone, 1.0 + ((x * 11 + y * 5) % 7 - 3) * 0.025)
            if y in (2, 3):
                color = gold if (x // 2) % 2 == 0 else scale(gold, 0.8)
            if y in (0, 15) or x in (0, 15):
                color = scale(stone, 0.7)
            canvas.set(x, y, color)
    return canvas


ASTROLABE_ART = [
    '................',
    '.......oo.......',
    '......oggo......',
    '....oooggooo....',
    '...ogggoogggo...',
    '..oggobbbboggo..',
    '..ogobbbwbbogo..',
    '.oggobbwnbboggo.',
    '.oggobbnwbboggo.',
    '..ogobnbbbbogo..',
    '..oggobbbboggo..',
    '...ogggoogggo...',
    '....oooggooo....',
    '.......oo.......',
    '................',
    '................',
]


def astrolabe():
    palette = {'o': rgb(0x5A3F12), 'g': rgb(0xF2C84B), 'b': rgb(0x1E3A72), 'w': rgb(0xF4F7FF), 'n': rgb(0xFF6B5A)}
    canvas = Canvas(16, 16)
    for y, row in enumerate(ASTROLABE_ART):
        for x, ch in enumerate(row):
            if ch in palette:
                canvas.set(x, y, palette[ch])
    return canvas
