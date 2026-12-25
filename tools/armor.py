"""Cinco armaduras originais do mod: geometria e cores próprias. Uma textura 128x128 por linha."""
from geometry import Cube as C, Group as G, Material as M, mirror
from png import rgb

CLEAR = (0, 0, 0, 0)


def window(rows, cols):
    """Abre o rosto no elmo (pixels transparentes na face frontal)."""
    def draw(put, w, h):
        for j in rows:
            for i in cols:
                put(i, j, CLEAR)
    return draw


def clear(put, w, h):
    for j in range(h):
        for i in range(w):
            put(i, j, CLEAR)


def clear_rows(first):
    """Deixa a parte de baixo transparente para o cinto das grevas aparecer."""
    def draw(put, w, h):
        for j in range(first, h):
            for i in range(w):
                put(i, j, CLEAR)
    return draw


def sprite(art, palette, left, top):
    """Desenha um emblema a partir de linhas de texto; '.' não altera o pixel."""
    def draw(put, w, h):
        for j, row in enumerate(art):
            for i, ch in enumerate(row):
                if ch != '.':
                    put(left + i, top + j, palette[ch])
    return draw


def both(*fns):
    def draw(put, w, h):
        for fn in fns:
            fn(put, w, h)
    return draw


def head_shell(mat, face_window, extra=None):
    front = face_window if extra is None else both(face_window, extra)
    return C(-4, -8, -4, 8, 8, 8, mat, 0.75, {'north': front, 'bottom': clear})


def chest_shell(mat, emblem=None):
    front = clear_rows(10) if emblem is None else both(clear_rows(10), emblem)
    return C(-4, 0, -2, 8, 12, 4, mat, 0.8,
             {'north': front, 'south': clear_rows(10), 'east': clear_rows(10), 'west': clear_rows(10), 'bottom': clear})


def thigh(mat):
    return C(-2, 0, -2, 4, 9, 4, mat, 0.55, {'top': clear, 'bottom': clear})


def greave(mat):
    return C(-2, 7, -2, 4, 5, 4, mat, 0.85, {'top': clear})


def sides(right_items):
    """Braço ou perna direita e a versão espelhada para o lado esquerdo."""
    return right_items, mirror(right_items)


def alvorada():
    bronze, dark = M(rgb(0xB86B3A), edge=rgb(0x6E3A20)), M(rgb(0x8A4A28))
    gold, cloth = M(rgb(0xF2B632), edge=rgb(0x9C6A14)), M(rgb(0x4A2F48), 'cloth')
    ray = lambda x, ang: G('ray', (x, -10.0, -5.0), (0, 0, ang), [C(-0.5, -3, -0.5, 1, 3, 1, gold)])
    helmet = {'head': [
        head_shell(bronze, window(range(3, 8), range(1, 7))),
        C(-3, -10, -5.6, 6, 3, 1, gold), C(-0.5, -13, -5.6, 1, 3, 1, gold), ray(-2.0, -35), ray(2.0, 35),
        C(-5.6, -6, -2, 1, 4, 3, dark), C(4.6, -6, -2, 1, 4, 3, dark), C(-1, -9.6, -3, 2, 1, 7, dark)]}
    sun = sprite(['.o..o.', '..oo..', 'oowwoo', 'oowwoo', '..oo..', '.o..o.'],
                 {'o': rgb(0xF2B632), 'w': rgb(0xFFF3C4)}, 1, 2)
    r_arm, l_arm = sides([
        C(-4.5, -3.5, -3, 6, 4, 6, bronze), G('rim', (-4.0, 0.0, 0.0), (0, 0, 14), [C(-1.5, -0.5, -3, 3, 2, 6, gold)]),
        C(-3, -4.6, -2, 4, 1, 4, gold), C(-3, 4, -2, 4, 6, 4, dark, 0.5), C(-3.5, 6, -2.5, 5, 1, 5, gold, 0.15)])
    chest = {'body': [chest_shell(bronze, sun), C(-1.5, 2.5, -3.6, 3, 3, 1, gold),
                      C(-4, -0.6, -3.4, 8, 1, 1, gold), C(-1, 1, 2.4, 2, 8, 1, dark)],
             'right_arm': r_arm, 'left_arm': l_arm}
    r_leg, l_leg = sides([thigh(cloth), C(-1.5, 4.5, -3.4, 3, 3, 1, gold), C(-2.8, 0, -2, 1, 5, 4, bronze)])
    legs = {'body': [C(-4, 9, -2, 8, 3, 4, dark, 0.65), C(-2, 11, -3.4, 4, 5, 1, bronze), C(-1, 12, -3.8, 2, 2, 1, gold),
                     C(-3, 11, 2.4, 6, 4, 1, bronze)], 'right_leg': r_leg, 'left_leg': l_leg}
    r_boot, l_boot = sides([greave(bronze), C(-2, 10, -3.6, 4, 2, 1, gold), C(-2.5, 8, -2.5, 5, 1, 5, dark, 0.45),
                            C(-1, 6.5, -3.4, 2, 3, 1, gold)])
    return {'helmet': helmet, 'chestplate': chest, 'leggings': legs, 'boots': {'right_leg': r_boot, 'left_leg': l_boot}}


def geada():
    ice, steel = M(rgb(0x8CC8E8), edge=rgb(0x3F6C94)), M(rgb(0x5A87B0))
    fur, crystal = M(rgb(0xEAF4FF), 'fur'), M(rgb(0xBDEBFF), 'crystal')
    cloth = M(rgb(0x2F4F7A), 'cloth')
    horn = G('horn', (-3.5, -7.0, 0.0), (-40, 0, -25), [C(-1, -5, -1, 2, 5, 2, crystal), C(-0.5, -8, -0.5, 1, 3, 1, crystal)])
    helmet = {'head': [
        head_shell(ice, window(range(3, 8), range(1, 7))),
        C(-5, -6.4, -5.2, 10, 1, 1, fur), C(-5.2, -6.4, -4, 1, 1, 8, fur), C(4.2, -6.4, -4, 1, 1, 8, fur),
        horn, horn.mirrored(), G('gem', (0.0, -8.0, -4.8), (0, 0, 45), [C(-1, -2, -0.5, 2, 2, 1, crystal)])]}
    flake = sprite(['..w..', 'w.w.w', '.www.', 'wwcww', '.www.', 'w.w.w', '..w..'],
                   {'w': rgb(0xFFFFFF), 'c': rgb(0x3F6C94)}, 1, 2)
    shard = lambda x, h, ang: G('shard', (x, -3.0, 0.0), (0, 0, ang), [C(-0.5, -h, -0.5, 1, h, 1, crystal)])
    r_arm, l_arm = sides([
        C(-4, -3, -2.5, 5, 3, 5, ice), shard(-3.0, 4, -35), shard(-1.0, 3, -10), C(-3.5, -0.4, -3, 5, 1, 6, fur),
        C(-3, 6, -2, 4, 4, 4, steel, 0.6), C(-4.8, 7, -1, 1, 2, 2, crystal)])
    chest = {'body': [chest_shell(ice, flake), C(-5, -1, -3.4, 10, 2, 1, fur), C(-5, -1, 2.4, 10, 2, 1, fur),
                      G('gem', (0.0, 4.5, -3.2), (0, 0, 45), [C(-1, -1, -0.5, 2, 2, 1, crystal)]),
                      C(-2, 3, 2.4, 4, 5, 1, steel)], 'right_arm': r_arm, 'left_arm': l_arm}
    r_leg, l_leg = sides([thigh(cloth), C(-1, 4, -3.4, 2, 3, 1, crystal), C(-2.8, 0, -2, 1, 6, 4, ice)])
    legs = {'body': [C(-4, 9, -2, 8, 2, 4, fur, 0.7), C(-3, 11, -3.3, 6, 7, 1, cloth), C(-3, 17, -3.5, 6, 1, 1, fur),
                     C(-3, 11, 2.3, 6, 6, 1, cloth)], 'right_leg': r_leg, 'left_leg': l_leg}
    r_boot, l_boot = sides([greave(steel), C(-2.5, 7, -2.5, 5, 2, 5, fur, 0.5), C(-1.5, 10, -4.4, 1, 1, 2, crystal),
                            C(0.5, 10, -4.4, 1, 1, 2, crystal)])
    return {'helmet': helmet, 'chestplate': chest, 'leggings': legs, 'boots': {'right_leg': r_boot, 'left_leg': l_boot}}


def mare():
    teal, deep = M(rgb(0x1E8C8C), edge=rgb(0x0F4A55)), M(rgb(0x14505F))
    coral, pearl = M(rgb(0xF2785C), edge=rgb(0xA8432E)), M(rgb(0xE8F7F2))
    scales, fin = M(rgb(0x27A39B), 'scale'), M(rgb(0x7FD8C8), 'ridge')
    side_fin = G('fin', (-4.8, -4.0, 0.0), (0, -28, 0), [C(-0.5, -3, -1, 1, 5, 4, fin), C(-0.5, -5, 1, 1, 2, 2, fin)])
    helmet = {'head': [
        head_shell(teal, window(range(4, 8), range(1, 7))),
        C(-0.5, -11.8, -4, 1, 3, 7, coral), C(-0.5, -10, 3, 1, 4, 3, coral), side_fin, side_fin.mirrored(),
        C(-5, -5.4, -5, 10, 1, 1, pearl)]}
    wave = sprite(['.ww...', 'w..w..', 'w...ww', '......', '.cc...', 'c..c..', 'c...cc'],
                  {'w': rgb(0xE8F7F2), 'c': rgb(0xF2785C)}, 1, 2)
    r_arm, l_arm = sides([
        C(-6, -3.4, -3, 7, 2, 6, scales), C(-5, -1.4, -2.5, 5, 1, 5, coral), C(-3, -4.4, -2, 4, 1, 4, teal),
        C(-3, 4, -2, 4, 6, 4, scales, 0.5), C(-4.6, 4, 0, 1, 6, 3, fin), C(-4.6, 6, 3, 1, 3, 1, fin)])
    chest = {'body': [chest_shell(teal, wave), C(-1, 0.6, -3.6, 2, 2, 1, pearl), C(-4, 5, -3.4, 8, 1, 1, scales),
                      C(-4, 8, -3.4, 8, 1, 1, scales), C(-0.5, 0, 2.5, 1, 9, 2, coral),
                      C(-0.5, 2, 4.4, 1, 4, 1, coral)], 'right_arm': r_arm, 'left_arm': l_arm}
    r_leg, l_leg = sides([thigh(scales), C(-1.5, 4.5, -3.4, 3, 2, 1, coral), C(-2.8, 0, -2, 1, 7, 4, teal)])
    strip = lambda x, h: C(x, 11, -3.4, 2, h, 1, scales)
    legs = {'body': [C(-4, 9, -2, 8, 3, 4, deep, 0.65), strip(-4, 5), strip(-1, 7), strip(2, 5),
                     C(-4, 11, 2.4, 8, 5, 1, scales)], 'right_leg': r_leg, 'left_leg': l_leg}
    r_boot, l_boot = sides([greave(teal), C(-2.5, 11, -4.6, 5, 1, 2, coral), C(-3.8, 7, -0.5, 1, 4, 2, fin),
                            C(-2.5, 7.5, -2.5, 5, 1, 5, pearl, 0.45)])
    return {'helmet': helmet, 'chestplate': chest, 'leggings': legs, 'boots': {'right_leg': r_boot, 'left_leg': l_boot}}


def eclipse():
    night, violet = M(rgb(0x2A2040), edge=rgb(0x5B3A8C)), M(rgb(0x5B3A8C))
    glow, cloth = M(rgb(0xE04CFF), 'glow'), M(rgb(0x351B52), 'cloth')
    visor = sprite(['gg..gg'], {'g': rgb(0xF08BFF)}, 1, 4)
    ring = G('halo', (0.0, -6.0, 6.0), (0, 0, 45), [C(-5, -5, 0, 10, 1, 1, glow), C(-5, 4, 0, 10, 1, 1, glow),
                                                    C(-5, -4, 0, 1, 8, 1, glow), C(4, -4, 0, 1, 8, 1, glow)])
    helmet = {'head': [
        head_shell(night, window(range(4, 5), range(1, 7)), visor), ring,
        C(-5.2, -9, -3, 1, 5, 2, violet), C(4.2, -9, -3, 1, 5, 2, violet), C(-1, -9.6, -4.6, 2, 2, 1, glow)]}
    moon = sprite(['.vvv..', 'vvg...', 'vg....', 'vg....', 'vvg...', '.vvv..'],
                  {'v': rgb(0xC9B8E8), 'g': rgb(0xE04CFF)}, 1, 2)
    claws = [C(-3, 4, -2, 4, 6, 4, violet, 0.5), C(-3.6, 9, -2.6, 1, 4, 1, glow), C(-3.6, 9, 1.6, 1, 4, 1, glow)]
    small = [C(-4, -3, -2.5, 5, 3, 5, night), C(-4.4, -1, -3, 3, 1, 6, violet)] + claws
    big = [C(-1, -4.5, -3.5, 6, 5, 7, night), C(0, -5.5, -3, 4, 1, 6, violet),
           G('spike', (3.5, -5.0, 0.0), (0, 0, 24), [C(-0.5, -5, -1, 1, 5, 2, glow)])] + mirror(claws)
    chest = {'body': [chest_shell(night, moon),
                      G('sash', (0.0, 5.0, -3.4), (0, 0, 38), [C(-0.5, -6, 0, 1, 12, 1, glow)]),
                      G('cape', (0.0, 0.0, 3.0), (8, 0, 0), [C(-4, 0, 0, 8, 16, 1, cloth), C(-4, 15, 0.2, 8, 1, 1, glow)])],
             'right_arm': small, 'left_arm': big}
    r_leg, l_leg = sides([thigh(night), C(-0.5, 2, -3.2, 1, 6, 1, glow), C(-2.8, 0, -2, 1, 8, 4, violet)])
    legs = {'body': [C(-4, 9, -2, 8, 3, 4, violet, 0.65), C(-2, 11, -3.4, 4, 10, 1, cloth), C(-2, 20, -3.6, 4, 1, 1, glow),
                     C(-1, 9.5, -3.8, 2, 2, 1, glow)], 'right_leg': r_leg, 'left_leg': l_leg}
    r_boot, l_boot = sides([greave(night), C(-1, 10, -4.6, 2, 2, 2, violet), C(-0.5, 10.5, -5.4, 1, 1, 1, glow),
                            C(-2.5, 7, -2.5, 5, 1, 5, violet, 0.45)])
    return {'helmet': helmet, 'chestplate': chest, 'leggings': legs, 'boots': {'right_leg': r_boot, 'left_leg': l_boot}}


def firmamento():
    night, gold = M(rgb(0x26397A), edge=rgb(0xC79B3A)), M(rgb(0xF6C95B), edge=rgb(0xA87B22))
    star, sky = M(rgb(0xFFF8D8), 'glow'), M(rgb(0x5F7FE8), edge=rgb(0xC79B3A))
    helmet = {'head': [
        head_shell(night, window(range(3, 8), range(1, 7)), sprite(['s..', '...', '..s'], {'s': rgb(0xFFF8D8)}, 0, 0)),
        C(-4.5, -7, -5.4, 9, 1, 1, gold), C(-0.5, -15, -4.4, 1, 7, 1, gold), C(-2.5, -13, -4.4, 5, 1, 1, gold),
        C(-1, -13.5, -4.9, 2, 2, 1, star), C(-5.4, -4, -4.6, 1, 4, 2, gold), C(4.4, -4, -4.6, 1, 4, 2, gold),
        G('crest', (0.0, -8.6, 1.0), (-22, 0, 0), [C(-0.5, -3, -1, 1, 3, 6, sky)])]}
    core = sprite(['..g..', '..g..', 'ggwgg', '..g..', '..g..'], {'g': rgb(0xF6C95B), 'w': rgb(0xFFFFFF)}, 1, 2)
    dots = sprite(['s.....s', '.......', '...s...', '.......', '.......', '.......', '.......', '.s...s.'],
                  {'s': rgb(0xFFF8D8)}, 0, 1)
    r_arm, l_arm = sides([
        C(-4.5, -3, -3, 6, 2, 6, night), C(-5.5, -1.4, -2.5, 5, 2, 5, gold), C(-3.5, -4, -2, 4, 1, 4, sky),
        C(-3, 4, -2, 4, 6, 4, night, 0.5), C(-4.2, 5, -1, 1, 4, 2, gold), C(-3.5, 9, -2.5, 5, 1, 5, gold, 0.15)])
    orbit = G('orbit', (-3.0, 3.0, 3.0), (0, 0, -35), [C(-6, 0, 0, 7, 1, 1, gold), C(-7, -0.5, -0.5, 2, 2, 2, star)])
    chest = {'body': [chest_shell(night, both(dots, core)), C(-0.5, 2, -3.6, 1, 5, 1, gold), C(-2.5, 4, -3.7, 5, 1, 1, gold),
                      orbit, orbit.mirrored(), C(-8.5, -4, 1, 2, 2, 2, star), C(6.5, -4, 1, 2, 2, 2, star),
                      C(-2, 1, 2.4, 4, 4, 1, sky)], 'right_arm': r_arm, 'left_arm': l_arm}
    r_leg, l_leg = sides([thigh(night), C(-1, 5, -3.4, 2, 2, 1, star), C(-2.8, 0, -2, 1, 6, 4, gold)])
    legs = {'body': [C(-4, 9, -2, 8, 3, 4, gold, 0.65), C(-4, 11, -3.4, 3, 8, 1, sky), C(1, 11, -3.4, 3, 8, 1, sky),
                     C(-4, 11, 2.4, 8, 9, 1, sky), C(-1, 9.5, -3.9, 2, 2, 1, star)],
            'right_leg': r_leg, 'left_leg': l_leg}
    r_boot, l_boot = sides([greave(night), C(-1.5, 6.5, -3.6, 3, 4, 1, gold), C(-0.5, 7.5, -4, 1, 1, 1, star),
                            C(-2, 10.5, -3.6, 4, 1, 1, gold), C(-2.5, 7, -2.5, 5, 1, 5, gold, 0.45)])
    return {'helmet': helmet, 'chestplate': chest, 'leggings': legs, 'boots': {'right_leg': r_boot, 'left_leg': l_boot}}


LINES = {'alvorada': alvorada, 'geada': geada, 'mare': mare, 'eclipse': eclipse, 'firmamento': firmamento}
SLOTS = ('helmet', 'chestplate', 'leggings', 'boots')
TEXTURE = (128, 128)

# cores dos ícones de inventário: (base, contorno, detalhe)
ICON_COLORS = {'alvorada': (0xB86B3A, 0x5A2E18, 0xF2B632), 'geada': (0x8CC8E8, 0x2F567C, 0xFFFFFF),
               'mare': (0x1E8C8C, 0x0A3540, 0xF2785C), 'eclipse': (0x3A2A58, 0x140C22, 0xE04CFF),
               'firmamento': (0x26397A, 0x101A40, 0xF6C95B)}
ICON_ART = {
    'helmet': ['................', '......oooo......', '....ooddddoo....', '...odddaaddbo...', '..odbbbaabbbbo..',
               '..obbbbbbbbbbo..', '.oabbbbbbbbbbao.', '.oabooooooooabo.', '.obbo......obbo.', '.obbo......obbo.',
               '..obo......obo..', '..ooo......ooo..', '................', '................', '................',
               '................'],
    'chestplate': ['................', '..ooo......ooo..', '.oaaaoo..ooaaao.', '.oabbbboobbbbao.', '.obbbbbbbbbbbbo.',
                   '.oboobbaabboobo.', '..o.obaaaabo.o..', '....obbaabbo....', '....obbbbbbo....', '....odbbbbdo....',
                   '....oddddddo....', '....oaaaaaao....', '.....oooooo.....', '................', '................',
                   '................'],
    'leggings': ['................', '....oooooooo....', '....oaaaaaao....', '....obbbbbbo....', '...obbbaabbbo...',
                 '...obbo..obbo...', '...obbo..obbo...', '...oaao..oaao...', '...obbo..obbo...', '...obbo..obbo...',
                 '...oddo..oddo...', '...oooo..oooo...', '................', '................', '................',
                 '................'],
    'boots': ['................', '................', '................', '................', '..oooo....oooo..',
              '..oaao....oaao..', '..obbo....obbo..', '..obbo....obbo..', '..obbo....obbo..', '.oobbo....obboo.',
              '.oabbo....obbao.', '.oddddo..oddddo.', '.oooooo..oooooo.', '................', '................',
              '................'],
}
