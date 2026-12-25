"""Personagens originais do mod (mestres, guerreiros e chefes). Uma textura 128x128 por personagem."""
from geometry import Cube as C, Group as G, Material as M, mirror
from png import rgb, scale

TEXTURE = (128, 128)
CLEAR = (0, 0, 0, 0)


def cloth(code):
    return M(rgb(code), 'cloth')


def plate(code, edge=None):
    return M(rgb(code), 'plate', rgb(edge) if edge is not None else None)


def fur(code):
    return M(rgb(code), 'fur')


def hair(code):
    return M(rgb(code), 'hair')


def skin(code):
    return M(rgb(code), 'skin')


def glow(code):
    return M(rgb(code), 'glow')


def crystal(code):
    return M(rgb(code), 'crystal')


def fishscale(code):
    return M(rgb(code), 'scale')


def face(skin_code, eye_code, brow_code, mouth=True, glowing=False):
    """Pinta olhos, sobrancelhas e boca na face frontal de 8x8 da cabeça."""
    skin_rgb, eye, brow = rgb(skin_code), rgb(eye_code), rgb(brow_code)

    def draw(put, w, h):
        for x0 in (1, 5):
            put(x0, 3, brow)
            put(x0 + 1, 3, brow)
            if glowing:
                put(x0, 4, eye)
                put(x0 + 1, 4, eye)
            else:
                put(x0 if x0 == 1 else x0 + 1, 4, (235, 235, 240))
                put(x0 + 1 if x0 == 1 else x0, 4, eye)
        put(3, 5, scale(skin_rgb, 0.86))
        put(4, 5, scale(skin_rgb, 0.86))
        if mouth:
            put(3, 6, scale(skin_rgb, 0.66))
            put(4, 6, scale(skin_rgb, 0.66))
    return draw


def open_face(first_row, cols=range(8)):
    """Deixa o rosto aparecer na camada de cabelo ou capuz."""
    def draw(put, w, h):
        for j in range(first_row, h):
            for i in cols:
                put(i, j, CLEAR)
    return draw


def clear(put, w, h):
    for j in range(h):
        for i in range(w):
            put(i, j, CLEAR)


def band(row, color_code, height=1):
    color = rgb(color_code)

    def draw(put, w, h):
        for j in range(row, row + height):
            for i in range(w):
                put(i, j, color)
    return draw


def sides(row, color_code, height=1):
    fn = band(row, color_code, height)
    return {'north': fn, 'south': fn, 'east': fn, 'west': fn}


def emblem(art, color_code, left, top):
    color = rgb(color_code)

    def draw(put, w, h):
        for j, row in enumerate(art):
            for i, ch in enumerate(row):
                if ch == '#':
                    put(left + i, top + j, color)
    return draw


def base(skin_mat, eyes, brows, tunic, sleeve, pants, boots_code, mouth=True, glowing=False, chest=None, belt=None):
    """Corpo humanoide: cabeça com rosto, tronco, braços e pernas com botas."""
    head = C(-4, -8, -4, 8, 8, 8, skin_mat, overlays={'north': face(code_of(skin_mat), eyes, brows, mouth, glowing)})
    torso_front = {'north': chest} if chest else {}
    torso = C(-4, 0, -2, 8, 12, 4, tunic, overlays=torso_front)
    parts = {'head': [head], 'hat': [], 'body': [torso]}
    arm_low = sides(9, boots_code, 3) if boots_code is not None else {}
    parts['right_arm'] = [C(-3, -2, -2, 4, 12, 4, sleeve, overlays=arm_low)]
    parts['left_arm'] = [C(-1, -2, -2, 4, 12, 4, sleeve, overlays=arm_low)]
    for leg in ('right_leg', 'left_leg'):
        parts[leg] = [C(-2, 0, -2, 4, 12, 4, pants, overlays=sides(8, boots_code, 4))]
    if belt is not None:
        parts['body'].append(C(-4, 9, -2, 8, 2, 4, belt, 0.25))
    return parts


def code_of(material):
    r, g, b = material.base
    return r << 16 | g << 8 | b


def add(parts, part, *items):
    parts[part].extend(items)


def both_arms(parts, *items):
    """Itens modelados no braço direito são espelhados no esquerdo."""
    add(parts, 'right_arm', *items)
    add(parts, 'left_arm', *mirror(list(items)))


def short_hair(parts, mat, fringe=2):
    add(parts, 'hat', C(-4, -8, -4, 8, 8, 8, mat, 0.45, {'north': open_face(fringe), 'bottom': clear,
                                                          'east': open_face(5), 'west': open_face(5)}))


def long_hair(parts, mat, length=10):
    short_hair(parts, mat)
    add(parts, 'head', C(-4, -5, 3.2, 8, length, 2, mat, 0.1))


def hood(parts, mat):
    add(parts, 'hat', C(-4, -8, -4, 8, 8, 8, mat, 0.9, {'north': open_face(2, range(1, 7)), 'bottom': clear}))
    add(parts, 'body', C(-4.5, -0.5, -2.5, 9, 3, 5, mat, 0.2, {'north': open_face(1, range(2, 7))}))


def cape(parts, mat, length=17, angle=8):
    add(parts, 'body', G('cape', (0, 0.5, 2.4), (angle, 0, 0), [C(-4.5, 0, 0, 9, length, 1, mat)]))


def tabard(parts, mat, length=7, trim=None):
    overlays = {'north': band(length - 2, trim)} if trim is not None else {}
    add(parts, 'body', G('tabard', (0, 10, -2.4), (-4, 0, 0), [C(-3, 0, -0.5, 6, length, 1, mat, overlays=overlays)]))
    add(parts, 'body', G('tail', (0, 10, 2.4), (4, 0, 0), [C(-3, 0, -0.5, 6, length, 1, mat)]))


def pauldrons(parts, mat, w=5, h=3, spike=None, tilt=0):
    items = [C(-w + 1.5, -3.2, -2.5, w, h, 5, mat, 0.15)]
    if spike is not None:
        items.append(G('spike', (-w + 2.5, -3, 0), (0, 0, -30 - tilt), [C(-1, -4, -1, 2, 4, 2, spike)]))
    both_arms(parts, *items)


def fur_collar(parts, mat):
    add(parts, 'body', C(-5, -0.8, -3, 10, 3, 6, mat, 0.1))


def horns(parts, mat, length=5, out=35, back=0):
    horn = G('horn', (-3.5, -7, -1), (back, 0, -out), [C(-1, -length, -1, 2, length, 2, mat),
                                                       G('tip', (0, -length, 0), (0, 0, out * 0.7), [C(-0.5, -3, -0.5, 1, 3, 1, mat)])])
    add(parts, 'head', horn, horn.mirrored())


def crest(parts, mat, height=4, depth=8):
    add(parts, 'head', C(-0.5, -8 - height, -depth / 2, 1, height, depth, mat, 0.05))


def circlet(parts, mat, gem=None):
    add(parts, 'head', C(-4, -7, -4, 8, 1, 8, mat, 0.62, {'top': clear, 'bottom': clear}))
    if gem is not None:
        add(parts, 'head', C(-1, -7.5, -5, 2, 2, 1, gem, 0.05))


def halo(parts, mat, star):
    ring = [C(-6, -13, 3, 12, 1, 1, mat), C(-7, -12, 3, 1, 8, 1, mat), C(6, -12, 3, 1, 8, 1, mat),
            C(-6, -4, 3, 1, 1, 1, mat), C(5, -4, 3, 1, 1, 1, mat),
            C(-1, -15, 2.8, 2, 2, 1, star), C(-9, -9, 2.8, 2, 2, 1, star), C(7, -9, 2.8, 2, 2, 1, star)]
    add(parts, 'head', *ring)


def beard(parts, mat):
    add(parts, 'head', C(-3, -2.4, -4.9, 6, 3, 1, mat, 0.05), C(-2, 0.4, -4.8, 4, 2, 1, mat))


def mask(parts, mat, rows=(4, 7)):
    def draw(put, w, h):
        for j in range(0, h):
            for i in range(w):
                if not rows[0] <= j < rows[1]:
                    put(i, j, CLEAR)
    add(parts, 'head', C(-4, -8, -4, 8, 8, 8, mat, 0.2,
                         {'north': draw, 'south': draw, 'east': draw, 'west': draw, 'top': clear, 'bottom': clear}))


# ---------------------------------------------------------------- mestres

def bento():
    p = base(skin(0xB98058), 0x4A2E1A, 0xCFCBC2, cloth(0xB07A2E), cloth(0xB07A2E), cloth(0x5A4630), 0x6B4224,
             belt=cloth(0x9E2B25))
    short_hair(p, hair(0xD9D6CD), 2)
    beard(p, hair(0xD9D6CD))
    tabard(p, cloth(0x9E2B25), 6, 0xE0B64A)
    both_arms(p, C(-3, 4, -2, 4, 4, 4, plate(0x7A4E2B), 0.3))
    return p


def yrsa():
    p = base(skin(0xE8C3A8), 0x2F6FB0, 0xB9A36A, cloth(0x244A7A), cloth(0x244A7A), cloth(0x2B2F3A), 0x5B4A3A,
             belt=plate(0xB9C4CF))
    long_hair(p, hair(0xD8CFA8), 11)
    fur_collar(p, fur(0xE9EEF2))
    cape(p, cloth(0x1E5A62), 16)
    tabard(p, cloth(0x1B355A), 7, 0xB9C4CF)
    return p


def anselmo():
    p = base(skin(0x6E4630), 0x1E1712, 0x2A1D14, cloth(0x1F8F8B), cloth(0x1F8F8B), cloth(0x14575A), 0xC9A14A,
             chest=emblem(['.##.', '#..#', '#..#', '.##.'], 0xE7C766, 2, 2), belt=plate(0xC9A14A))
    circlet(p, plate(0x39B7AE), glow(0x9FF3EA))
    tabard(p, cloth(0x17706E), 9, 0xE7C766)
    beard(p, hair(0x2A1D14))
    return p


def celeste():
    p = base(skin(0xC89470), 0x6A3FB0, 0x3A2418, cloth(0x3C2A66), cloth(0x3C2A66), cloth(0x221A3C), 0x8C86A6,
             chest=emblem(['..#..', '.###.', '#####', '.###.', '.#.#.'], 0xD9DCEF, 1, 1), belt=cloth(0xD9DCEF))
    hood(p, cloth(0x52388A))
    cape(p, cloth(0x2C1F50), 18)
    tabard(p, cloth(0x52388A), 9, 0xD9DCEF)
    return p


def ilan():
    p = base(skin(0xD29A6E), 0x2E7D46, 0x8A3E1C, cloth(0x6FAE6A), skin(0xD29A6E), cloth(0xE6E2D3), 0x7A5232,
             belt=cloth(0xF2EFE4))
    short_hair(p, hair(0xC4602A), 2)
    for index, (x, z, tilt) in enumerate(((-3, -2, -18), (0, -1, 6), (2, 1, 22), (-2, 2, -8))):
        add(p, 'head', G('tuft%d' % index, (x, -8, z), (-10, 0, tilt), [C(-1, -3, -1, 2, 3, 2, hair(0xD2702F))]))
    both_arms(p, C(-3, 5, -2, 4, 4, 4, cloth(0xF2EFE4), 0.3))
    add(p, 'body', G('scarf', (2, 0.5, 2.5), (22, -8, 0), [C(-1.5, 0, 0, 3, 11, 1, cloth(0xF2EFE4))]))
    return p


# ---------------------------------------------------------------- guerreiros

def renegado():
    p = base(skin(0xB98A6A), 0x7A1F16, 0x241712, cloth(0x4B3A34), cloth(0x3B2D29), cloth(0x2E2724), 0x1E1714,
             belt=plate(0x6E6A66))
    short_hair(p, hair(0x241712), 1)
    mask(p, cloth(0x6E1D18), (5, 8))
    add(p, 'head', C(-4, -7, -4, 8, 1, 8, cloth(0x8E261E), 0.6, {'top': clear, 'bottom': clear}))
    add(p, 'right_arm', C(-3.5, -3.2, -2.5, 5, 4, 5, plate(0x7B736C), 0.1))
    add(p, 'body', G('strap', (0, 0, -2.3), (0, 0, 33), [C(-0.5, 0, -0.2, 2, 13, 1, plate(0x6E4A2E))]))
    return p


def sentinela():
    p = base(skin(0xD9B59C), 0x3F7FA8, 0x8B7A60, cloth(0x6E8CA8), cloth(0x55708C), cloth(0x33404F), 0x4A3A2E,
             belt=plate(0x8FA3B5))
    add(p, 'hat', C(-4, -8, -4, 8, 8, 8, plate(0x9AAFC2, 0xD8E6F2), 0.6,
                    {'north': open_face(3, range(1, 7)), 'bottom': clear}))
    add(p, 'head', C(-4.5, -6.2, -4.5, 9, 2, 9, fur(0xE6EDF2), 0.2, {'top': clear, 'bottom': clear, 'north': open_face(1, range(2, 7))}))
    both_arms(p, C(-4, -3, -2.5, 5, 3, 5, fur(0xE6EDF2), 0.35))
    cape(p, cloth(0x33506E), 13)
    return p


def guardiao():
    p = base(skin(0xC39A7E), 0x146E68, 0x1C3A40, fishscale(0x1C8A86), fishscale(0x17706E), fishscale(0x14585E), 0x0E3B42,
             belt=plate(0xC7B46A))
    add(p, 'hat', C(-4, -8, -4, 8, 8, 8, plate(0x1F9A94, 0xC7B46A), 0.6, {'north': open_face(3, range(1, 7)), 'bottom': clear}))
    crest(p, fishscale(0x55D6C8), 3, 9)
    for side in (-1, 1):
        add(p, 'head', G('fin%d' % (side + 1), (side * 4.6, -5, 0), (0, side * 25, side * 18),
                         [C(-0.5, -4, -1, 1, 5, 3, fishscale(0x55D6C8))]))
    pauldrons(p, fishscale(0x23A39B), 5, 3)
    return p


def sombra():
    p = base(skin(0x3A3045), 0xC78CFF, 0x1B1426, cloth(0x1D1730), cloth(0x1D1730), cloth(0x120E1F), 0x2B2145,
             mouth=False, glowing=True, belt=cloth(0x3A2A5E))
    hood(p, cloth(0x251C3D))
    cape(p, cloth(0x161025), 19, 12)
    tabard(p, cloth(0x2B2145), 8)
    both_arms(p, C(-3, 6, -2, 4, 3, 4, glow(0x8E5BD9), 0.15))
    return p


def vigia():
    p = base(skin(0xE4BFA0), 0xC99A2C, 0xC9A86A, cloth(0xEDE7D6), cloth(0xEDE7D6), cloth(0xCFC6AC), 0xC9A14A,
             mouth=False, chest=band(2, 0xC9A14A), belt=plate(0xD9B24C))
    short_hair(p, hair(0xE3CE8E), 1)
    mask(p, plate(0xE0BE55, 0xF5E3A0), (3, 6))
    circlet(p, plate(0x7FA65A))
    tabard(p, cloth(0xD8CFB4), 9, 0xC9A14A)
    pauldrons(p, plate(0xD9B24C, 0xF5E3A0), 4, 2)
    return p


# ---------------------------------------------------------------- chefes

def varek():
    p = base(skin(0xB57F62), 0xFF8A2A, 0x1C0D0A, plate(0x5A1713, 0x1E0C0A), cloth(0x2A1412), plate(0x33110F, 0x180807), 0x1A0B09,
             glowing=True, chest=emblem(['#...#', '.#.#.', '..#..', '.#.#.'], 0xE0662F, 1, 2), belt=plate(0x8C3A22))
    short_hair(p, hair(0x1C0D0A), 2)
    crest(p, plate(0xE0662F), 4, 7)
    horns(p, plate(0x2A1412, 0xE0662F), 4, 55, 0)
    pauldrons(p, plate(0x6E1D17, 0xE0662F), 6, 4, plate(0xC4461F), 8)
    cape(p, cloth(0x7A1712), 18, 12)
    tabard(p, cloth(0x2A1412), 8, 0xE0662F)
    both_arms(p, C(-3, 5, -2, 4, 5, 4, plate(0x6E1D17, 0xE0662F), 0.35))
    return p


def hrolf():
    p = base(skin(0xCFA98F), 0xBFF2FF, 0xD6E4EC, plate(0x6F93B2, 0xDCEFFF), cloth(0x44607C), plate(0x4A6785, 0xBFDCF2), 0x2E4358,
             glowing=True, chest=emblem(['.##.', '####', '####', '.##.'], 0xDCF6FF, 2, 2), belt=plate(0xC4D6E4))
    long_hair(p, hair(0xE8EFF4), 9)
    beard(p, hair(0xE8EFF4))
    horns(p, crystal(0xAEE6FF), 7, 45, -12)
    fur_collar(p, fur(0xF1F5F8))
    pauldrons(p, plate(0x84AAC9, 0xE6F6FF), 6, 4, crystal(0x9FE0FF), 0)
    cape(p, fur(0xC9D8E4), 19, 9)
    both_arms(p, C(-3, 5, -2, 4, 5, 4, crystal(0x8FD4F5), 0.35))
    return p


def nerida():
    p = base(skin(0xB9C9B8), 0x0E8F86, 0x0C4A55, fishscale(0x14807E), fishscale(0x10696D), fishscale(0x0E5560), 0x0A3B46,
             chest=emblem(['#.#.#', '#.#.#', '.###.', '..#..'], 0xF0DFA0, 1, 2), belt=plate(0xE3CB7A))
    long_hair(p, hair(0x1F6FA8), 14)
    circlet(p, plate(0xE3CB7A), glow(0x7DF7E8))
    for index, (x, height, tilt) in enumerate(((-3, 4, -20), (0, 6, 0), (3, 4, 20))):
        add(p, 'head', G('spine%d' % index, (x, -8, 0), (0, 0, tilt), [C(-0.5, -height, -1, 1, height, 2, fishscale(0x4FD9C9))]))
    pauldrons(p, fishscale(0x2FC4B8), 5, 3, plate(0xE08A7A), 14)
    cape(p, cloth(0x0F5F7A), 18, 14)
    tabard(p, fishscale(0x2AAFA8), 9, 0xE3CB7A)
    both_arms(p, G('fin', (-3, 4, 0), (0, 0, 22), [C(-1, 0, -1, 1, 6, 2, fishscale(0x4FD9C9))]))
    return p


def remador():
    p = base(skin(0x4A4356), 0xD6A8FF, 0x221B33, cloth(0x231A38), cloth(0x231A38), cloth(0x17112A), 0x0F0B1C,
             mouth=False, glowing=True, chest=emblem(['.##.', '#..#', '#..#', '#..#', '.##.'], 0xB784FF, 2, 2),
             belt=cloth(0x5B4A32))
    hood(p, cloth(0x34264F))
    mask(p, plate(0xD8D2C4), (6, 8))
    cape(p, cloth(0x1B1330), 21, 7)
    tabard(p, cloth(0x34264F), 10, 0x8E5BD9)
    pauldrons(p, plate(0x3D3352, 0x8E5BD9), 5, 3)
    oar = G('oar', (0, 5, 4.2), (0, 0, 34), [C(-0.5, -15, -0.5, 1, 26, 1, cloth(0x6B5236)),
                                             C(-2, 11, -0.5, 4, 7, 1, cloth(0x7E6242))])
    add(p, 'body', oar)
    add(p, 'body', C(-1.5, 3, -3.4, 3, 4, 1, glow(0xB784FF), 0.1))
    return p


def aster():
    p = base(skin(0xE3BC9E), 0xFFE27A, 0xEDE6D0, plate(0x1C2452, 0xE3BB52), cloth(0x161D42), plate(0x161D42, 0xC79F3E), 0xC79F3E,
             mouth=True, glowing=True, chest=emblem(['..#..', '..#..', '#####', '..#..', '..#..'], 0xFFE27A, 1, 2),
             belt=plate(0xE3BB52))
    long_hair(p, hair(0xEDE6D0), 8)
    circlet(p, plate(0xE3BB52), glow(0xFFF2B0))
    halo(p, plate(0xE3BB52), glow(0xFFF2B0))
    pauldrons(p, plate(0xD9B24C, 0xFFF2B0), 6, 3, glow(0xFFE27A), 18)
    cape(p, cloth(0x0F1433), 20, 10)
    tabard(p, cloth(0x1C2452), 10, 0xFFE27A)
    both_arms(p, C(-3, 5, -2, 4, 5, 4, plate(0xD9B24C, 0xFFF2B0), 0.3))
    return p


CHARACTERS = {
    'bento': bento, 'yrsa': yrsa, 'anselmo': anselmo, 'celeste': celeste, 'ilan': ilan,
    'renegado': renegado, 'sentinela': sentinela, 'guardiao': guardiao, 'sombra': sombra, 'vigia': vigia,
    'varek': varek, 'hrolf': hrolf, 'nerida': nerida, 'remador': remador, 'aster': aster,
}
