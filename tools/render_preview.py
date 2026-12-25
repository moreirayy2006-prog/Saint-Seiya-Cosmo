#!/usr/bin/env python3
"""Renderizador ortográfico de conferência dos modelos gerados (ferramenta de desenvolvimento; requer numpy e Pillow)."""
import math

import numpy as np
from PIL import Image

from geometry import Cube, PIVOTS, face_rects
from png import rgb


def rot_matrix(rx, ry, rz):
    """Mesma ordem do ModelPart do Minecraft: Rz * Ry * Rx."""
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    mx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    my = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    mz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return mz @ my @ mx


def collect(parts, texture):
    """Converte um modelo em lista de quadriláteros no espaço do modelo."""
    quads = []

    def walk(items, matrix, offset):
        for item in items:
            if isinstance(item, Cube):
                emit(item, matrix, offset)
            else:
                pivot = np.array(item.pivot, float)
                r = rot_matrix(*[math.radians(a) for a in item.rot])
                walk(item.items, matrix @ r, offset + matrix @ pivot)

    def emit(c, matrix, offset):
        g = c.inflate
        x0, y0, z0, x1, y1, z1 = c.x - g, c.y - g, c.z - g, c.x + c.w + g, c.y + c.h + g, c.z + c.d + g
        corners = {'north': [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)],
                   'south': [(x1, y0, z1), (x0, y0, z1), (x0, y1, z1), (x1, y1, z1)],
                   'west': [(x0, y0, z1), (x0, y0, z0), (x0, y1, z0), (x0, y1, z1)],
                   'east': [(x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0)],
                   'top': [(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)],
                   'bottom': [(x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0)]}
        for face, rect in face_rects(c).items():
            points = [offset + matrix @ np.array(p, float) for p in corners[face]]
            quads.append((points, rect, texture))

    for part, items in parts.items():
        walk(items, np.eye(3), np.array(PIVOTS[part], float))
    return quads


def mannequin():
    """Corpo cinza simples para vestir a armadura."""
    skin, shirt, legs = (176, 160, 150), (96, 98, 108), (74, 76, 88)
    boxes = [('head', (-4, -8, -4, 8, 8, 8), skin), ('body', (-4, 0, -2, 8, 12, 4), shirt),
             ('right_arm', (-3, -2, -2, 4, 12, 4), skin), ('left_arm', (-1, -2, -2, 4, 12, 4), skin),
             ('right_leg', (-2, 0, -2, 4, 12, 4), legs), ('left_leg', (-2, 0, -2, 4, 12, 4), legs),
             ('head', (-2.5, -5, -4.05, 1, 1, 0.1), (40, 40, 60)), ('head', (1.5, -5, -4.05, 1, 1, 0.1), (40, 40, 60))]
    quads = []
    for part, (x, y, z, w, h, d), color in boxes:
        parts = {part: [Cube(x, y, z, w, h, d, None)]}
        quads += [(pts, rect, color) for pts, rect, _ in collect(parts, None)]
    return quads


def texture_array(canvas):
    return np.array(canvas.px, dtype=np.uint8)


def draw(quads, yaw, size=(240, 400), scale=9.0, origin=(120, 150), background=(34, 36, 48)):
    w, h = size
    image = np.zeros((h, w, 3), np.uint8)
    image[:] = background
    depth = np.full((h, w), np.inf)
    a = math.radians(yaw)
    turn = np.array([[math.cos(a), 0, -math.sin(a)], [0, 1, 0], [math.sin(a), 0, math.cos(a)]])
    tilt = rot_matrix(math.radians(-10), 0, 0)
    light = np.array([-0.35, -0.55, -0.76])
    light /= np.linalg.norm(light)
    for points, (u, v, tw, th), texture in quads:
        p = [tilt @ (turn @ q) for q in points]
        normal = np.cross(p[1] - p[0], p[3] - p[0])
        length = np.linalg.norm(normal)
        shade = 1.0 if length == 0 else 0.62 + 0.38 * abs(float(normal @ light) / length)
        screen = [(origin[0] + q[0] * scale, origin[1] + q[1] * scale, q[2]) for q in p]
        uvs = [(u, v), (u + tw, v), (u + tw, v + th), (u, v + th)]
        for tri in ((0, 1, 2), (0, 2, 3)):
            (x0, y0, z0), (x1, y1, z1), (x2, y2, z2) = (screen[i] for i in tri)
            area = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0)
            if abs(area) < 1e-6:
                continue
            xmin, xmax = max(0, int(min(x0, x1, x2))), min(w - 1, int(math.ceil(max(x0, x1, x2))))
            ymin, ymax = max(0, int(min(y0, y1, y2))), min(h - 1, int(math.ceil(max(y0, y1, y2))))
            if xmin > xmax or ymin > ymax:
                continue
            gx, gy = np.meshgrid(np.arange(xmin, xmax + 1) + 0.5, np.arange(ymin, ymax + 1) + 0.5)
            l1 = ((gx - x0) * (y2 - y0) - (x2 - x0) * (gy - y0)) / area
            l2 = ((x1 - x0) * (gy - y0) - (gx - x0) * (y1 - y0)) / area
            l0 = 1 - l1 - l2
            inside = (l0 >= -1e-6) & (l1 >= -1e-6) & (l2 >= -1e-6)
            z = l0 * z0 + l1 * z1 + l2 * z2
            region = depth[ymin:ymax + 1, xmin:xmax + 1]
            mask = inside & (z < region)
            if not mask.any():
                continue
            if isinstance(texture, tuple):
                colors = np.empty(mask.shape + (4,), np.uint8)
                colors[:] = texture + (255,)
            else:
                tu = l0 * uvs[tri[0]][0] + l1 * uvs[tri[1]][0] + l2 * uvs[tri[2]][0]
                tv = l0 * uvs[tri[0]][1] + l1 * uvs[tri[1]][1] + l2 * uvs[tri[2]][1]
                tu = np.clip(np.floor(tu).astype(int), u, u + tw - 1)
                tv = np.clip(np.floor(tv).astype(int), v, v + th - 1)
                colors = texture[tv, tu]
                mask &= colors[..., 3] > 0
            region[mask] = z[mask]
            image[ymin:ymax + 1, xmin:xmax + 1][mask] = np.clip(colors[..., :3][mask] * shade, 0, 255).astype(np.uint8)
    return Image.fromarray(image)


def sheet(quads, path, views=(25, -65, 155), size=(240, 400), **kw):
    images = [draw(quads, yaw, size=size, **kw) for yaw in views]
    out = Image.new('RGB', (size[0] * len(images), size[1]))
    for i, im in enumerate(images):
        out.paste(im, (i * size[0], 0))
    out.save(path)
    return out
