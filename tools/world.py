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
    return {'type': 'minecraft:noise', 'settings': 'cosmoawakening:' + region,
            'biome_source': {'type': 'minecraft:fixed', 'biome': 'cosmoawakening:' + region}}


# ---------------------------------------------------------------- relevo do Santuário e de Asgard
# Relevo próprio, sempre em terra firme. Com o relevo padrão do Minecraft, sorteado a cada mundo, a praça
# podia cair no meio do mar, sem lugar para os guerreiros surgirem.

MIN_Y, HEIGHT = -64, 384
SCALE = 32.0  # quantos blocos valem 1 de densidade

# Ruídos próprios: colinas largas, serras e a aspereza das encostas.
NOISES = {
    'relevo': {'firstOctave': -7, 'amplitudes': [1.0, 0.5, 0.25, 0.125]},
    'serra': {'firstOctave': -8, 'amplitudes': [1.0, 1.0, 0.5]},
    'rocha': {'firstOctave': -4, 'amplitudes': [1.0, 0.5]},
}


def add(a, b):
    return {'type': 'minecraft:add', 'argument1': a, 'argument2': b}


def mul(a, b):
    return {'type': 'minecraft:mul', 'argument1': a, 'argument2': b}


def noise(name, y_scale=0.0):
    return {'type': 'minecraft:noise', 'noise': 'cosmoawakening:' + name, 'xz_scale': 1.0, 'y_scale': y_scale}


def flat_noise(name):
    """Ruído que só depende de x e z, calculado uma vez por coluna."""
    return {'type': 'minecraft:flat_cache', 'argument': {'type': 'minecraft:cache_2d', 'argument': noise(name)}}


def density(base, hills, mountains, threshold, rough):
    """Positiva abaixo do chão: (altura do terreno - y) / SCALE."""
    gradient = {'type': 'minecraft:y_clamped_gradient', 'from_y': MIN_Y, 'to_y': MIN_Y + HEIGHT,
                'from_value': (base - MIN_Y) / SCALE, 'to_value': (base - MIN_Y - HEIGHT) / SCALE}
    ridge = {'type': 'minecraft:max', 'argument1': 0.0, 'argument2': add(flat_noise('serra'), -threshold)}
    return add(gradient, add(mul(hills / SCALE, flat_noise('relevo')),
                             add(mul(mountains / SCALE, ridge), mul(rough / SCALE, noise('rocha', 1.0)))))


def block(name, **properties):
    state = {'Name': 'minecraft:' + name}
    if properties:
        state['Properties'] = properties
    return {'type': 'minecraft:block', 'result_state': state}


def when(condition, rule):
    return {'type': 'minecraft:condition', 'if_true': condition, 'then_run': rule}


def sequence(*rules):
    return {'type': 'minecraft:sequence', 'sequence': list(rules)}


def floor_depth(add_surface_depth):
    """Só o bloco de cima (False) ou também a camada logo abaixo dele (True)."""
    return {'type': 'minecraft:stone_depth', 'surface_type': 'floor', 'offset': 0,
            'add_surface_depth': add_surface_depth, 'secondary_depth_range': 0}


def above(y):
    return {'type': 'minecraft:y_above', 'anchor': {'absolute': y}, 'surface_depth_multiplier': 0,
            'add_stone_depth': False}


def patch(low, high):
    return {'type': 'minecraft:noise_threshold', 'noise': 'minecraft:surface', 'min_threshold': low,
            'max_threshold': high}


def vertical_gradient(name, solid_below, gone_above):
    return {'type': 'minecraft:vertical_gradient', 'random_name': name, 'true_at_and_below': solid_below,
            'false_at_and_above': gone_above}


STEEP = {'type': 'minecraft:steep'}

TERRAIN = {
    # Encostas secas e rochosas: relva, terra batida e pedra.
    'santuario': {'shape': density(76, 22, 80, 0.15, 6),
                  'top': [(STEEP, 'stone'), (above(112), 'stone'), (patch(0.3, 10.0), 'coarse_dirt'),
                          (patch(-10.0, -0.4), 'stone')]},
    # Terras altas geladas: neve nos picos, placas de gelo e paredões de pedra.
    'asgard': {'shape': density(80, 26, 110, 0.1, 8),
               'top': [(STEEP, 'stone'), (above(104), 'snow_block'), (patch(0.45, 10.0), 'packed_ice'),
                       (patch(-10.0, -0.45), 'stone')]},
}


def surface_rule(top):
    cover = sequence(*[when(condition, block(name)) for condition, name in top], block('grass_block'))
    return sequence(
        when(vertical_gradient('minecraft:bedrock_floor', {'above_bottom': 0}, {'above_bottom': 5}), block('bedrock')),
        when({'type': 'minecraft:above_preliminary_surface'},
             sequence(when(floor_depth(False), cover), when(floor_depth(True), block('dirt')))),
        when(vertical_gradient('minecraft:deepslate', {'absolute': 0}, {'absolute': 8}), block('deepslate', axis='y')))


def terrain_settings(region):
    shape = TERRAIN[region]['shape']
    router = {key: 0.0 for key in (
        'barrier', 'fluid_level_floodedness', 'fluid_level_spread', 'lava', 'temperature', 'vegetation',
        'continents', 'erosion', 'depth', 'ridges', 'vein_toggle', 'vein_ridged', 'vein_gap')}
    router['initial_density_without_jaggedness'] = mul(4.0, shape)
    router['final_density'] = {'type': 'minecraft:interpolated',
                               'argument': {'type': 'minecraft:blend_density', 'argument': shape}}
    return {
        # Nível do mar no fundo: nada de oceanos nem lagos, só a lava das profundezas.
        'sea_level': -54, 'disable_mob_generation': False, 'aquifers_enabled': False, 'ore_veins_enabled': False,
        'legacy_random_source': False, 'default_block': {'Name': 'minecraft:stone'},
        'default_fluid': {'Name': 'minecraft:water', 'Properties': {'level': '0'}},
        'noise': {'min_y': MIN_Y, 'height': HEIGHT, 'size_horizontal': 1, 'size_vertical': 2},
        'noise_router': router, 'spawn_target': [], 'surface_rule': surface_rule(TERRAIN[region]['top'])}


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
