"""Escreve a estrutura vazia (piso e mureta) usada pelos testes dentro do jogo, no formato NBT."""
import gzip
import pathlib
import struct

DATA_VERSION = 3465  # Minecraft 1.20.1
SIZE = (33, 8, 33)


def _text(value):
    raw = value.encode('utf-8')
    return struct.pack('>H', len(raw)) + raw


def _named(tag_type, name, payload):
    return bytes([tag_type]) + _text(name) + payload


def _int(name, value):
    return _named(3, name, struct.pack('>i', value))


def _list(name, item_type, payloads):
    return _named(9, name, bytes([item_type]) + struct.pack('>i', len(payloads)) + b''.join(payloads))


def _compound(*tags):
    return b''.join(tags) + b'\x00'


def _ints(values):
    return [struct.pack('>i', v) for v in values]


def empty_arena():
    width, height, depth = SIZE
    blocks = []
    for x in range(width):
        for y in range(height):
            for z in range(depth):
                wall = y in (1, 2) and (x in (0, width - 1) or z in (0, depth - 1))
                state = 1 if y == 0 or wall else 0
                blocks.append(_compound(_list('pos', 3, _ints((x, y, z))), _int('state', state)))
    palette = [_compound(_named(8, 'Name', _text(name))) for name in ('minecraft:air', 'minecraft:smooth_stone')]
    root = _compound(_int('DataVersion', DATA_VERSION), _list('size', 3, _ints(SIZE)),
                     _list('palette', 10, palette), _list('blocks', 10, blocks), _list('entities', 10, []))
    return bytes([10]) + _text('') + root


def write(resources):
    target = pathlib.Path(resources) / 'data/cosmoawakening/structures/vazio.nbt'
    target.parent.mkdir(parents=True, exist_ok=True)
    # mtime=0 deixa o arquivo igual a cada execução.
    target.write_bytes(gzip.compress(empty_arena(), mtime=0))
    return target
