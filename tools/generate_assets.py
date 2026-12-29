#!/usr/bin/env python3
"""Gera os recursos originais do mod a partir das definições em tools/. Rode: python3 tools/generate_assets.py"""
import json
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).parent))
import armor  # noqa: E402
import characters  # noqa: E402
import lang  # noqa: E402
import lang_story  # noqa: E402,F401  (registra os textos da campanha)
import lang_systems  # noqa: E402,F401  (registra os textos de progressão e sentidos)
import structures  # noqa: E402
import world  # noqa: E402
from geometry import cubes_of, java_class, java_model, pack, paint  # noqa: E402
from png import Canvas, rgb  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / 'src/main/resources'
JAVA = ROOT / 'src/main/java/com/cosmoawakening'
DATA = RES / 'data/cosmoawakening'
ASSETS = RES / 'assets/cosmoawakening'


def write_json(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def merge_lang():
    for index, code in enumerate(('pt_br', 'en_us')):
        path = ASSETS / 'lang' / (code + '.json')
        current = json.loads(path.read_text(encoding='utf-8'))
        for key, value in lang.ENTRIES.items():
            current[key] = value[index]
        write_json(path, current)


def build_armor_model(line):
    """Monta a geometria das quatro peças, empacota e pinta a textura da linha."""
    slots = armor.LINES[line]()
    cubes = [c for slot in armor.SLOTS for items in slots[slot].values() for c in cubes_of(items)]
    pack(cubes, *armor.TEXTURE)
    return slots, paint(cubes, *armor.TEXTURE)


def icon(line, slot):
    base, outline, detail = (rgb(c) for c in armor.ICON_COLORS[line])
    palette = {'o': outline, 'b': base, 'a': detail, 'd': tuple(int(c * 0.7) for c in base)}
    canvas = Canvas(16, 16)
    for y, row in enumerate(armor.ICON_ART[slot]):
        for x, ch in enumerate(row):
            if ch in palette:
                canvas.set(x, y, palette[ch])
    return canvas


def generate_armor():
    methods = []
    keys = ['%s_%s' % (line, slot) for line in armor.LINES for slot in armor.SLOTS]
    for line in armor.LINES:
        slots, texture = build_armor_model(line)
        texture.save(ASSETS / 'textures/models/armor' / (line + '.png'))
        for slot in armor.SLOTS:
            methods.append(java_model('%s_%s' % (line, slot), slots[slot], *armor.TEXTURE))
            name = '%s_%s' % (line, slot)
            icon(line, slot).save(ASSETS / 'textures/item' / (name + '.png'))
            write_json(ASSETS / 'models/item' / (name + '.json'),
                       {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'cosmoawakening:item/' + name}})
    path = JAVA / 'client/model/ArmorGeometry.java'
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(java_class('com.cosmoawakening.client.model', 'ArmorGeometry', methods, keys), encoding='utf-8')


def build_character(name):
    parts = characters.CHARACTERS[name]()
    cubes = [c for items in parts.values() for c in cubes_of(items)]
    pack(cubes, *characters.TEXTURE)
    return parts, paint(cubes, *characters.TEXTURE, seed=sum(map(ord, name)))


def generate_characters():
    methods = []
    for name in characters.CHARACTERS:
        parts, texture = build_character(name)
        texture.save(ASSETS / 'textures/entity' / (name + '.png'))
        methods.append(java_model(name, parts, *characters.TEXTURE))
    path = JAVA / 'client/model/CharacterGeometry.java'
    path.write_text(java_class('com.cosmoawakening.client.model', 'CharacterGeometry', methods,
                               list(characters.CHARACTERS)), encoding='utf-8')


def shaped(pattern, keys, result, count=1):
    return {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': pattern,
            'key': {k: {'item': v} for k, v in keys.items()},
            'result': {'item': result, 'count': count}}


def generate_recipes():
    keys = {'C': 'cosmoawakening:cosmo_shard', 'G': 'minecraft:copper_ingot'}
    for slot, pattern in {'helmet': ['CGC', 'G G'], 'chestplate': ['G G', 'CGC', 'GGG'],
                          'leggings': ['GCG', 'G G', 'G G'], 'boots': ['C C', 'G G']}.items():
        write_json(DATA / 'recipes' / ('alvorada_%s.json' % slot),
                   shaped(pattern, keys, 'cosmoawakening:alvorada_%s' % slot))
    write_json(DATA / 'recipes/cosmo_shard.json', {
        'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': [{'item': 'minecraft:amethyst_shard'}, {'item': 'minecraft:glowstone_dust'}],
        'result': {'item': 'cosmoawakening:cosmo_shard', 'count': 2}})


def generate_world():
    for region in world.DIMENSION_TYPES:
        write_json(DATA / 'dimension_type' / (region + '.json'), world.DIMENSION_TYPES[region])
        write_json(DATA / 'dimension' / (region + '.json'), world.dimension(region))
        write_json(DATA / 'worldgen/biome' / (region + '.json'), world.BIOMES[region])
        write_json(DATA / 'loot_tables/chests' / (region + '.json'), world.CHESTS[region])
    for region in world.TERRAIN:
        write_json(DATA / 'worldgen/noise_settings' / (region + '.json'), world.terrain_settings(region))
    for name, parameters in world.NOISES.items():
        write_json(DATA / 'worldgen/noise' / (name + '.json'), parameters)
    world.seal_top().save(ASSETS / 'textures/block/challenge_seal_top.png')
    world.seal_side().save(ASSETS / 'textures/block/challenge_seal_side.png')
    world.astrolabe().save(ASSETS / 'textures/item/astrolabe.png')
    side = 'cosmoawakening:block/challenge_seal_side'
    write_json(ASSETS / 'blockstates/challenge_seal.json',
               {'variants': {'': {'model': 'cosmoawakening:block/challenge_seal'}}})
    write_json(ASSETS / 'models/block/challenge_seal.json', {
        'parent': 'minecraft:block/cube_bottom_top',
        'textures': {'top': 'cosmoawakening:block/challenge_seal_top', 'bottom': side, 'side': side}})
    write_json(ASSETS / 'models/item/challenge_seal.json', {'parent': 'cosmoawakening:block/challenge_seal'})
    write_json(ASSETS / 'models/item/astrolabe.json',
               {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'cosmoawakening:item/astrolabe'}})


if __name__ == '__main__':
    generate_armor()
    generate_characters()
    generate_recipes()
    generate_world()
    merge_lang()
    structures.write(RES)
    print('idiomas: %d chaves geradas' % len(lang.ENTRIES))
