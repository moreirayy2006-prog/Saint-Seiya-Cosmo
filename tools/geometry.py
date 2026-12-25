"""Modelos de caixas no formato do Minecraft: empacotamento de UV, pintura e geração de Java."""
import random

from png import Canvas, mix, scale

PARTS = ('head', 'hat', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg')
PIVOTS = {'head': (0, 0, 0), 'hat': (0, 0, 0), 'body': (0, 0, 0), 'right_arm': (-5, 2, 0),
          'left_arm': (5, 2, 0), 'right_leg': (-1.9, 12, 0), 'left_leg': (1.9, 12, 0)}
FACES = ('top', 'bottom', 'west', 'north', 'east', 'south')


class Cube:
    """Caixa em unidades de modelo (y para baixo, frente em -z). overlays: face -> função(x, y, w, h, cor)."""

    def __init__(self, x, y, z, w, h, d, mat, inflate=0.0, overlays=None):
        self.x, self.y, self.z, self.w, self.h, self.d = x, y, z, w, h, d
        self.mat, self.inflate, self.overlays = mat, inflate, overlays or {}
        self.u = self.v = 0

    def mirrored(self):
        return Cube(-(self.x + self.w), self.y, self.z, self.w, self.h, self.d, self.mat, self.inflate, self.overlays)


class Group:
    """Parte filha com pivô e rotação em graus."""

    def __init__(self, name, pivot, rot, items):
        self.name, self.pivot, self.rot, self.items = name, pivot, rot, items

    def mirrored(self):
        px, py, pz = self.pivot
        rx, ry, rz = self.rot
        return Group(self.name + '_m', (-px, py, pz), (rx, -ry, -rz), mirror(self.items))


def mirror(items):
    return [item.mirrored() for item in items]


def cubes_of(items):
    for item in items:
        if isinstance(item, Cube):
            yield item
        else:
            yield from cubes_of(item.items)


def face_rects(c):
    """Regiões da textura de cada face no mapeamento de caixa do Minecraft."""
    u, v, w, h, d = c.u, c.v, c.w, c.h, c.d
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'west': (u, v + d, d, h),
            'north': (u + d, v + d, w, h), 'east': (u + d + w, v + d, d, h), 'south': (u + d + w + d, v + d, w, h)}


def pack(cubes, width, height):
    """Empacota as caixas em prateleiras; falha se não couber."""
    x = y = shelf = 0
    for c in sorted(cubes, key=lambda c: (-(c.d + c.h), -(2 * (c.w + c.d)))):
        cw, ch = 2 * (c.w + c.d), c.d + c.h
        if x + cw > width:
            x, y, shelf = 0, y + shelf, 0
        if y + ch > height or cw > width:
            raise ValueError('textura %dx%d pequena demais' % (width, height))
        c.u, c.v = x, y
        x, shelf = x + cw, max(shelf, ch)


class Material:
    def __init__(self, base, style='plate', edge=None):
        self.base, self.style, self.edge = base, style, edge

    def color(self, i, j, w, h, face, rng):
        b = self.base
        light, dark = scale(b, 1.28), scale(b, 0.68)
        s = self.style
        if s == 'glow':
            return mix(b, (255, 255, 255), 0.45) if 0 < i < w - 1 and 0 < j < h - 1 else b
        if s == 'skin':
            return scale(b, 1.0 + rng.uniform(-0.03, 0.03))
        if s == 'cloth':
            fold = 0.86 if (i % 3) == 2 else 1.0
            return scale(b, fold * (1.05 - 0.18 * j / max(1, h)))
        if s == 'fur':
            return scale(b, rng.uniform(0.86, 1.08))
        if s == 'hair':
            return scale(b, (0.85 if i % 2 else 1.05) * rng.uniform(0.92, 1.06))
        if s == 'crystal':
            return mix(b, (255, 255, 255), 0.65) if (i + j) % 4 == 0 else (dark if (i - j) % 5 == 0 else b)
        if s == 'scale':
            row, col = j % 3, (i + (j // 3) % 2 * 2) % 4
            return dark if row == 2 and col in (1, 2) else (light if row == 0 else b)
        if s == 'ridge':
            return light if j % 2 == 0 else scale(b, 0.82)
        # placa metálica: brilho no alto e à esquerda, sombra embaixo e à direita
        if self.edge is not None and w > 2 and h > 2 and (i in (0, w - 1) or j in (0, h - 1)):
            return self.edge
        if j == 0 or (i == 0 and w > 2):
            return light
        if j == h - 1 or (i == w - 1 and w > 2):
            return dark
        return scale(b, 1.10 - 0.22 * j / max(1, h) + rng.uniform(-0.025, 0.025))


def paint(cubes, width, height, seed=7):
    canvas = Canvas(width, height)
    rng = random.Random(seed)
    for c in cubes:
        for face, (x, y, w, h) in face_rects(c).items():
            shade = {'top': 1.08, 'bottom': 0.72, 'south': 0.9}.get(face, 1.0)
            for j in range(h):
                for i in range(w):
                    canvas.set(x + i, y + j, scale(c.mat.color(i, j, w, h, face, rng), shade) + (255,))
            if face in c.overlays:
                def put(i, j, color, x=x, y=y, w=w, h=h):
                    if 0 <= i < w and 0 <= j < h:
                        canvas.set(x + i, y + j, color if len(color) == 4 else color + (255,))
                c.overlays[face](put, w, h)
    return canvas


def num(value):
    return '%sF' % (int(value) if float(value).is_integer() else round(float(value), 3))


def java_model(method, parts, tex_w, tex_h):
    """Método estático que devolve a LayerDefinition de um modelo humanoide."""
    lines = ['    public static LayerDefinition %s() {' % method,
             '        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);',
             '        PartDefinition root = mesh.getRoot();']
    counter = [0]

    def builder(items):
        out = 'CubeListBuilder.create()'
        for c in items:
            if isinstance(c, Cube):
                out += '\n                .texOffs(%d, %d).addBox(%s, %s, %s, %d, %d, %d%s)' % (
                    c.u, c.v, num(c.x), num(c.y), num(c.z), c.w, c.h, c.d,
                    ', new CubeDeformation(%s)' % num(c.inflate) if c.inflate else '')
        return out

    def emit(parent, name, items, pose):
        children = [g for g in items if isinstance(g, Group)]
        var = 'p%d' % counter[0]
        counter[0] += 1
        head = '%s.addOrReplaceChild("%s", %s, %s);' % (parent, name, builder(items), pose)
        lines.append('        %s%s' % ('PartDefinition %s = ' % var if children else '', head))
        for index, g in enumerate(children):
            rx, ry, rz = ('(float) Math.toRadians(%s)' % r if r else '0.0F' for r in g.rot)
            emit(var, '%s_%d' % (g.name, index), g.items, 'PartPose.offsetAndRotation(%s, %s, %s, %s, %s, %s)' % (
                num(g.pivot[0]), num(g.pivot[1]), num(g.pivot[2]), rx, ry, rz))

    for part in PARTS:
        px, py, pz = PIVOTS[part]
        emit('root', part, parts.get(part, []), 'PartPose.offset(%s, %s, %s)' % (num(px), num(py), num(pz)))
    lines.append('        return LayerDefinition.create(mesh, %d, %d);' % (tex_w, tex_h))
    lines.append('    }')
    return '\n'.join(lines)


def java_class(package, name, methods, keys=()):
    if keys:
        cases = '\n'.join('            case "%s" -> %s();' % (k, k) for k in keys)
        methods = ['    public static final String[] KEYS = {%s};' % ', '.join('"%s"' % k for k in keys),
                   '''    public static LayerDefinition create(String key) {
        return switch (key) {
%s
            default -> throw new IllegalArgumentException(key);
        };
    }''' % cases] + methods
    return '''package %s;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** GERADO por tools/generate_assets.py. Edite as definições em tools/, não este arquivo. */
public final class %s {
    private %s() {}

%s
}
''' % (package, name, name, '\n\n'.join(methods))
