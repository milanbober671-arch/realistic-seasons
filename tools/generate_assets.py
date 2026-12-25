#!/usr/bin/env python3
"""Regenerates every texture, sound, model and language file of Realistic Seasons.

All art and audio is procedural, so the mod ships no third party assets.
Requirements: Python 3, Pillow, NumPy and ffmpeg with libvorbis.
Run from anywhere: python3 tools/generate_assets.py
"""
import json
import math
import random
import shutil
import subprocess
import wave
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
ASSETS = RES / "assets/realisticseasons"
DATA = RES / "data/realisticseasons"
MC_DATA = RES / "data/minecraft"
NS = "realisticseasons"
RATE = 44100


def write_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def save(image, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)


def blank(w=16, h=16):
    return Image.new("RGBA", (w, h), (0, 0, 0, 0))


def pixels(rows, palette):
    """Builds an image from a picture drawn with characters."""
    height = len(rows)
    width = len(rows[0])
    image = blank(width, height)
    for y, row in enumerate(rows):
        assert len(row) == width, (rows, row)
        for x, char in enumerate(row):
            if char != ".":
                colour = palette[char]
                image.putpixel((x, y), colour if len(colour) == 4 else colour + (255,))
    return image


def shade(colour, factor):
    return tuple(max(0, min(255, int(c * factor))) for c in colour)


# ---------------------------------------------------------------- textures

LEAF_SHAPES = [
    [".ab.", "aaab", "abaa", ".a.."],
    ["..a..", ".aba.", "aabaa", ".aba.", "..s.."],
    ["aa..", "abaa", ".aba", "..as"],
    [".a.a.", "aabaa", ".aba.", "a.s.a"],
]

LEAF_COLOURS = {
    "yellow": [(222, 178, 38), (236, 196, 62), (198, 146, 30), (176, 152, 44)],
    "orange": [(208, 110, 30), (228, 134, 40), (176, 86, 26), (204, 140, 36)],
    "red": [(166, 50, 30), (190, 68, 34), (132, 38, 28), (182, 92, 32)],
    "brown": [(122, 84, 46), (100, 68, 40), (144, 104, 58), (90, 62, 36)],
}


def litter(colours, count, seed):
    rng = random.Random(seed)
    image = blank()
    for _ in range(count):
        shape = rng.choice(LEAF_SHAPES)
        for _ in range(rng.randrange(4)):
            shape = ["".join(row) for row in zip(*shape[::-1])]
        base = rng.choice(colours)
        ox, oy = rng.randrange(16), rng.randrange(16)
        for y, row in enumerate(shape):
            for x, char in enumerate(row):
                if char == ".":
                    continue
                factor = {"a": 1.0, "b": 0.72, "s": 0.5}[char] * rng.uniform(0.93, 1.07)
                image.putpixel(((ox + x) % 16, (oy + y) % 16), shade(base, factor) + (255,))
    return image


def block_textures():
    out = ASSETS / "textures/block"
    for index, (name, colours) in enumerate(LEAF_COLOURS.items()):
        save(litter(colours, 17, 100 + index), out / f"fallen_leaves_{name}_thin.png")
        save(litter(colours, 40, 200 + index), out / f"fallen_leaves_{name}_thick.png")

    rng = random.Random(7)
    ice = blank()
    for y in range(16):
        for x in range(16):
            v = rng.uniform(0.96, 1.04)
            ice.putpixel((x, y), shade((188, 220, 248), v) + (80,))
    for start, length in ((3, 7), (9, 5), (20, 9), (26, 4)):
        for i in range(length):
            x, y = (start - i) % 16, (i + start // 3) % 16
            ice.putpixel((x, y), (240, 250, 255, 165))
    save(ice, out / "ice_glaze.png")

    puddle = blank()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            angle = math.atan2(dy, dx)
            radius = 6.2 + 1.2 * math.sin(angle * 3 + 0.7) + 0.6 * math.sin(angle * 5 + 2)
            d = math.hypot(dx, dy)
            if d < radius:
                edge = d > radius - 1.1
                puddle.putpixel((x, y), (96, 134, 186, 95) if edge else (58, 98, 162, 140))
    for x, y in ((5, 5), (6, 4), (7, 4), (10, 10), (11, 9)):
        puddle.putpixel((x, y), (190, 216, 244, 170))
    save(puddle, out / "puddle.png")

    snowdrop = [
        "................",
        "................",
        "......ss........",
        ".....s..s.......",
        "....ww..ss......",
        "...wwww..s..ss..",
        "...wgwg..s.s..s.",
        "...w..w..s.s..ww",
        ".........ss..www",
        "..l......s...wgw",
        "..ll.....s...w.w",
        "...l.....s..l...",
        "...ll..l.s..l...",
        "....ll.l.s.ll...",
        ".....llllslll...",
        "......lllsll....",
    ]
    save(pixels(snowdrop, {"w": (244, 248, 250), "g": (168, 208, 150), "s": (92, 138, 60),
                           "l": (70, 122, 52)}), out / "snowdrop.png")

    crocus = [
        "................",
        "................",
        "................",
        "...p...p........",
        "..ppp.ppp.......",
        "..pqpopqp...p.p.",
        "..pqpopqp..pp.pp",
        "..ppqqqpp..pqoqp",
        "...ppqpp...pqqqp",
        "....ppp....ppqpp",
        "..l..s......ppp.",
        "..l..s..l....s..",
        "...l.s..l.l..s..",
        "...l.s.l..l.ss..",
        "....lsl....lsl..",
        ".....ls.....sl..",
    ]
    save(pixels(crocus, {"p": (138, 82, 190), "q": (170, 122, 216), "o": (240, 160, 40),
                         "s": (196, 214, 168), "l": (66, 118, 56)}), out / "crocus.png")

    lupine = [
        ".......q........",
        "......qp........",
        "......pqp.......",
        ".....qpsq.......",
        ".....pqsqp......",
        "....ppqspp...q..",
        ".....qpsqq..qp..",
        "....pqqspp..pqp.",
        "....qpps.qp.qsq.",
        ".......s....ps..",
        "..l.l..s..l..s..",
        "...lll.s.lll.s..",
        "..llxllsllxlls..",
        "....lll.slll.s..",
        "...l.l.ss.l.ss..",
        ".......sssssl...",
    ]
    save(pixels(lupine, {"p": (86, 92, 196), "q": (138, 124, 224), "s": (84, 132, 56),
                         "l": (78, 138, 60), "x": (48, 96, 42)}), out / "lupine.png")

    aster = [
        "................",
        "................",
        "....p...........",
        "..p.p.p.........",
        "...qqq......p...",
        "..pqyqp...p.p.p.",
        "...qqq.....qqq..",
        "..p.p.p...pqyqp.",
        "....ps.....qqq..",
        ".....s....p.p.p.",
        "..ll.s......s...",
        "...lls...l..s...",
        ".....s...ll.s...",
        ".....ss...lls...",
        "......ss...ss...",
        ".......ssssl....",
    ]
    save(pixels(aster, {"p": (146, 108, 204), "q": (182, 148, 232), "y": (244, 196, 52),
                        "s": (80, 124, 52), "l": (72, 130, 54)}), out / "aster.png")


def item_textures():
    out = ASSETS / "textures/item"
    straw_icon = [
        "................",
        "................",
        "................",
        "................",
        ".....oooooo.....",
        "....oyyYyyyo....",
        "....oyYyyyYo....",
        "....oyyyYyyo....",
        "....orrrrrro....",
        "..oooRRRRRRooo..",
        ".oyyYyyyYyyyYyo.",
        "oyYyyyYyyyYyyyyo",
        ".ooyyYyyyYyyyoo.",
        "...oooooooooo...",
        "................",
        "................",
    ]
    save(pixels(straw_icon, {"o": (128, 92, 34), "y": (222, 188, 92), "Y": (244, 214, 124),
                             "r": (178, 54, 42), "R": (132, 38, 32)}), out / "straw_hat.png")
    fur_icon = [
        "................",
        "................",
        "................",
        ".....oooooo.....",
        "...oobbBbbboo...",
        "..obBbbbbBbbbo..",
        "..obbbbBbbbbBo..",
        "..offFfffFfffo..",
        "..oFffffffffFo..",
        "..offo....offo..",
        "..ofFo....oFfo..",
        "..offo....offo..",
        "...oo......oo...",
        "................",
        "................",
        "................",
    ]
    save(pixels(fur_icon, {"o": (54, 36, 24), "b": (116, 80, 50), "B": (140, 100, 64),
                           "f": (214, 198, 172), "F": (240, 228, 206)}), out / "fur_hat.png")

    def noisy(base, spread, seed, weave=False):
        rng = random.Random(seed)
        image = blank()
        for y in range(16):
            for x in range(16):
                factor = rng.uniform(1 - spread, 1 + spread)
                if weave and ((x // 2 + y // 2) % 2):
                    factor *= 0.86
                image.putpixel((x, y), shade(base, factor) + (255,))
        return image

    save(noisy((226, 192, 98), 0.07, 11, weave=True), out / "straw_hat_weave.png")
    save(noisy((170, 52, 40), 0.06, 12), out / "straw_hat_band.png")
    save(noisy((118, 82, 52), 0.16, 13), out / "fur_hat_leather.png")
    save(noisy((226, 212, 188), 0.13, 14), out / "fur_hat_fur.png")


def particle_textures():
    out = ASSETS / "textures/particle"
    # Leaves are light grey so the season colour can tint them.
    leaves = [
        ["...aa...", "..abaa..", ".aabaaa.", ".aaabaa.", "..aabaa.", "..aaba..", "...as...", "..s....."],
        ["........", ".....aa.", "...aaab.", "..aaba..", ".aabaa..", ".abaa...", ".baa....", "s......."],
        ["..a..a..", "..aaaa..", "aaabbaaa", ".aabbaa.", "..abba..", ".aabbaa.", "....s...", "....s..."],
    ]
    for i, rows in enumerate(leaves):
        save(pixels(rows, {"a": (236, 236, 236), "b": (196, 196, 196), "s": (150, 130, 110)}),
             out / f"leaf_{i}.png")

    snow = [
        ["........", "..a.....", ".aaa....", "..a..a..", "....aaa.", ".....a..", "..a.....", "........"],
        ["........", ".....a..", "..aa....", ".aaaa...", "..aa..a.", "........", "....a...", "........"],
    ]
    for i, rows in enumerate(snow):
        save(pixels(rows, {"a": (248, 252, 255, 225)}), out / f"snow_gust_{i}.png")

    hail = ["........", "...aa...", "..abaa..", ".abbaac.", ".aaaaac.", "..aacc..", "...cc...", "........"]
    save(pixels(hail, {"a": (214, 232, 246), "b": (255, 255, 255), "c": (160, 190, 216)}), out / "hail.png")

    open_wings = ["........", "aa....aa", "abas.aba", "abbasbba", ".aaasaa.", ".abasab.", "..aas.a.", "........"]
    closed_wings = ["........", "...a..a.", "..aas.a.", "..abasa.", "...asaa.", "..abas..", "...asa..", "........"]
    for i, rows in enumerate((open_wings, closed_wings)):
        save(pixels(rows, {"a": (255, 255, 255), "b": (206, 206, 206), "s": (60, 50, 44)}),
             out / f"butterfly_{i}.png")

    boot = [
        "................",
        "......aaaa......",
        ".....abbbba.....",
        ".....abbbba.....",
        ".....abccba.....",
        ".....abbbba.....",
        ".....abccba.....",
        "......abba......",
        "......abba......",
        "................",
        "......aaaa......",
        ".....abbbba.....",
        ".....abccba.....",
        "......aaaa......",
        "................",
        "................",
    ]
    save(pixels(boot, {"a": (104, 122, 150, 150), "b": (84, 100, 130, 220), "c": (66, 82, 110, 240)}),
         out / "footprint.png")

    haze = blank()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) / 8
            alpha = int(max(0.0, 1 - d) ** 1.5 * 255)
            haze.putpixel((x, y), (255, 238, 206, alpha))
    save(haze, out / "heat_haze.png")


def gui_textures():
    out = ASSETS / "textures/gui"
    spring = [
        "................",
        "......pPp.......",
        ".....pPPPp......",
        ".....pPPPp......",
        "..pp..pPp..pp...",
        ".pPPp.pPp.pPPp..",
        ".pPPPppyppPPPp..",
        "..pPPPyyyPPPp...",
        "...pppyyyppp....",
        "..pPPppypPPPp...",
        ".pPPPp.g.pPPPp..",
        "..pPp..g..pPp...",
        "......lg........",
        ".....llgll......",
        "......lgll......",
        ".......g........",
    ]
    summer = [
        ".......y........",
        ".......y........",
        "..y....y....y...",
        "...y.......y....",
        "....y.ooo.y.....",
        "......oYYo......",
        ".....oYYYYo.....",
        "yyy..oYYYYo..yyy",
        ".....oYYYYo.....",
        "......oYYo......",
        "....y.ooo.y.....",
        "...y.......y....",
        "..y....y....y...",
        ".......y........",
        ".......y........",
        "................",
    ]
    autumn = [
        "................",
        ".......o........",
        "......ooo.......",
        "..o..ooOoo..o...",
        "..oo.oOOoo.oo...",
        "..oOooOroOoOo...",
        "ooooOorooOooooo.",
        ".oOOOrrrrrOOOo..",
        "..ooOOrrrOOoo...",
        "...oOOrrrOOo....",
        "..oooorroooooo..",
        "......or........",
        ".......r........",
        ".......r........",
        "........r.......",
        "................",
    ]
    winter = [
        ".......b........",
        ".....b.b.b......",
        "......bbb.......",
        "..b....b....b...",
        "..bb.b.b.b.bb...",
        "....bb.b.bb.....",
        ".b...bbwbb...b..",
        "bbbbbbwwwbbbbbb.",
        ".b...bbwbb...b..",
        "....bb.b.bb.....",
        "..bb.b.b.b.bb...",
        "..b....b....b...",
        "......bbb.......",
        ".....b.b.b......",
        ".......b........",
        "................",
    ]
    sheet = blank(64, 16)
    palettes = [
        {"p": (228, 112, 160), "P": (250, 164, 196), "y": (248, 210, 70), "g": (94, 150, 60), "l": (126, 200, 80)},
        {"y": (255, 200, 61), "o": (232, 140, 30), "Y": (255, 226, 96)},
        {"o": (232, 121, 43), "O": (246, 160, 52), "r": (150, 62, 28)},
        {"b": (143, 211, 255), "w": (255, 255, 255)},
    ]
    for i, (rows, palette) in enumerate(zip((spring, summer, autumn, winter), palettes)):
        sheet.paste(pixels(rows, palette), (i * 16, 0))
    save(sheet, out / "season_icons.png")

    icons = [
        # calendar, next season, time left, temperature, weather, body temperature
        ([".r....r.", "rrrrrrrr", "wwwwwwww", "w.w.w.ww", "wwwwwwww", "w.w.w.ww", "wwwwwwww", "........"],
         {"r": (224, 90, 80), "w": (225, 228, 232)}),
        (["........", "....g...", "....gg..", "ggggggg.", "gggggggg", "ggggggg.", "....gg..", "....g..."],
         {"g": (140, 220, 120)}),
        (["..yyyy..", ".y....y.", "y..w...y", "y..w...y", "y..www.y", "y......y", ".y....y.", "..yyyy.."],
         {"y": (240, 200, 90), "w": (250, 250, 250)}),
        (["...ww...", "..w..w..", "..w.rw..", "..wrrw..", "..wrrw..", ".wrrrrw.", ".wrrrrw.", "..wwww.."],
         {"w": (228, 232, 236), "r": (232, 80, 62)}),
        (["........", "...ww...", "..wwww..", ".wwwwww.", "wwwwwwww", "wwwwwwww", ".b..b..b", "b..b..b."],
         {"w": (214, 224, 236), "b": (96, 168, 236)}),
        ([".pp..pp.", "pppppppp", "pppwpppp", "ppwwwppp", "pppwpppp", ".pppppp.", "..pppp..", "...pp..."],
         {"p": (232, 92, 116), "w": (255, 235, 238)}),
    ]
    strip = blank(48, 8)
    for i, (rows, palette) in enumerate(icons):
        strip.paste(pixels(rows, palette), (i * 8, 0))
    save(strip, out / "hud_icons.png")

    # Mod icon: the same tree crown in four seasons.
    size = 128
    icon = Image.new("RGBA", (size, size), (20, 26, 34, 255))
    draw = ImageDraw.Draw(icon)
    quadrants = [
        ((0, 0, 64, 64), (170, 214, 240), (118, 190, 84), [(250, 170, 200), (255, 255, 255)]),
        ((64, 0, 128, 64), (110, 186, 240), (46, 138, 52), [(255, 206, 70)]),
        ((0, 64, 64, 128), (232, 196, 150), (214, 112, 32), [(182, 56, 32), (232, 186, 48)]),
        ((64, 64, 128, 128), (138, 166, 200), (224, 236, 248), [(255, 255, 255), (184, 208, 232)]),
    ]
    rng = random.Random(3)
    for box, sky, _, _ in quadrants:
        draw.rectangle((box[0], box[1], box[2] - 1, box[3] - 1), fill=sky + (255,))
    for y in range(0, size, 4):
        for x in range(0, size, 4):
            cx, cy = x + 2, y + 2
            box, sky, crown, dots = quadrants[(1 if cx >= 64 else 0) + (2 if cy >= 64 else 0)]
            colour = None
            if math.hypot(cx - 64, (cy - 52) * 1.15) < 42:
                colour = rng.choice(dots) if rng.random() < 0.18 else shade(crown, rng.uniform(0.9, 1.1))
            if 56 <= cx < 72 and 82 <= cy < 112:
                colour = shade((104, 70, 42), rng.uniform(0.9, 1.1))
            if cy >= 112:
                ground = (232, 240, 250) if cx >= 64 else (150, 110, 60)
                colour = shade(ground, rng.uniform(0.94, 1.06))
            if colour:
                draw.rectangle((x, y, x + 3, y + 3), fill=colour + (255,))
    draw.line((64, 0, 64, 127), fill=(255, 255, 255, 120))
    draw.line((0, 64, 127, 64), fill=(255, 255, 255, 120))
    save(icon, ASSETS / "icon.png")


# ---------------------------------------------------------------- models

def block_models():
    blockstates = ASSETS / "blockstates"
    models = ASSETS / "models/block"
    variants = {}
    heights = [0.25, 1.5, 2.75, 3.9]
    uvs = [0, 90, 180, 270]
    for colour in LEAF_COLOURS:
        for layers in range(1, 5):
            name = f"fallen_leaves_{colour}_{layers}"
            thickness = "thin" if layers <= 2 else "thick"
            elements = []
            for i in range(layers):
                face = {"uv": [0, 0, 16, 16], "texture": "#leaves", "rotation": uvs[i]}
                elements.append({"from": [0, heights[i], 0], "to": [16, heights[i], 16], "faces": {"up": face}})
            if layers > 1:
                top = heights[layers - 1]
                side = {"uv": [0, 16 - top, 16, 16], "texture": "#leaves"}
                elements.append({"from": [0.05, 0, 0.05], "to": [15.95, top, 15.95],
                                 "faces": {d: side for d in ("north", "south", "east", "west")}})
            write_json(models / f"{name}.json", {
                "ambientocclusion": False,
                "textures": {"leaves": f"{NS}:block/fallen_leaves_{colour}_{thickness}",
                             "particle": f"{NS}:block/fallen_leaves_{colour}_thick"},
                "elements": elements,
            })
            model = f"{NS}:block/{name}"
            variants[f"layers={layers},shade={colour}"] = [
                {"model": model}, {"model": model, "y": 90}, {"model": model, "y": 180}, {"model": model, "y": 270}]
    write_json(blockstates / "fallen_leaves.json", {"variants": variants})

    for name, height in (("ice_glaze", 0.15), ("puddle", 0.2)):
        write_json(models / f"{name}.json", {
            "ambientocclusion": False,
            "textures": {"top": f"{NS}:block/{name}", "particle": f"{NS}:block/{name}"},
            "elements": [{"from": [0, height, 0], "to": [16, height, 16],
                          "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#top"}}}],
        })
        model = f"{NS}:block/{name}"
        write_json(blockstates / f"{name}.json", {"variants": {"": [{"model": model}, {"model": model, "y": 90},
                                                                  {"model": model, "y": 180}]}})

    for flower in ("snowdrop", "crocus", "lupine", "aster"):
        write_json(models / f"{flower}.json", {"parent": "minecraft:block/cross",
                                               "textures": {"cross": f"{NS}:block/{flower}"}})
        write_json(blockstates / f"{flower}.json", {"variants": {"": {"model": f"{NS}:block/{flower}"}}})


def cuboid(start, end, texture):
    faces = {}
    dx, dy, dz = (end[i] - start[i] for i in range(3))
    sizes = {"north": (dx, dy), "south": (dx, dy), "east": (dz, dy), "west": (dz, dy), "up": (dx, dz), "down": (dx, dz)}
    for face, (w, h) in sizes.items():
        faces[face] = {"uv": [0, 0, min(16, round(w, 2)), min(16, round(h, 2))], "texture": texture}
    return {"from": start, "to": end, "faces": faces}


def item_models():
    items = ASSETS / "items"
    models = ASSETS / "models/item"

    def simple(name, model):
        write_json(items / f"{name}.json", {"model": {"type": "minecraft:model", "model": model}})

    simple("fallen_leaves", f"{NS}:block/fallen_leaves_orange_2")
    simple("ice_glaze", f"{NS}:block/ice_glaze")
    simple("puddle", f"{NS}:block/puddle")
    for flower in ("snowdrop", "crocus", "lupine", "aster"):
        write_json(models / f"{flower}.json", {"parent": "minecraft:item/generated",
                                               "textures": {"layer0": f"{NS}:block/{flower}"}})
        simple(flower, f"{NS}:item/{flower}")

    worn = {
        "straw_hat": {
            "textures": {"main": f"{NS}:item/straw_hat_weave", "band": f"{NS}:item/straw_hat_band",
                         "particle": f"{NS}:item/straw_hat_weave"},
            "elements": [cuboid([-3, 12, -3], [19, 13, 19], "#main"),
                         cuboid([1, 13, 1], [15, 18, 15], "#main"),
                         cuboid([0.8, 13, 0.8], [15.2, 14.6, 15.2], "#band")],
        },
        "fur_hat": {
            "textures": {"main": f"{NS}:item/fur_hat_leather", "fur": f"{NS}:item/fur_hat_fur",
                         "particle": f"{NS}:item/fur_hat_leather"},
            "elements": [cuboid([0, 11, 0], [16, 17, 16], "#main"),
                         cuboid([0.5, 11, -0.8], [15.5, 14.5, 0.2], "#fur"),
                         cuboid([-0.8, 3, 3], [0.8, 11, 13], "#fur"),
                         cuboid([15.2, 3, 3], [16.8, 11, 13], "#fur"),
                         cuboid([0.5, 6, 15.2], [15.5, 11, 16.8], "#fur")],
        },
    }
    for hat, model in worn.items():
        write_json(models / f"{hat}.json", {"parent": "minecraft:item/generated",
                                            "textures": {"layer0": f"{NS}:item/{hat}"}})
        write_json(models / f"{hat}_worn.json", model)
        write_json(items / f"{hat}.json", {"model": {
            "type": "minecraft:select",
            "property": "minecraft:display_context",
            "cases": [{"when": "head", "model": {"type": "minecraft:model", "model": f"{NS}:item/{hat}_worn"}}],
            "fallback": {"type": "minecraft:model", "model": f"{NS}:item/{hat}"},
        }})


def particle_definitions():
    definitions = {
        "falling_leaf": ["leaf_0", "leaf_1", "leaf_2"],
        "snow_gust": ["snow_gust_0", "snow_gust_1"],
        "hail": ["hail"],
        "butterfly": ["butterfly_0", "butterfly_1"],
        "footprint": ["footprint"],
        "heat_haze": ["heat_haze"],
    }
    for name, textures in definitions.items():
        write_json(ASSETS / f"particles/{name}.json", {"textures": [f"{NS}:{t}" for t in textures]})


# ---------------------------------------------------------------- sounds

def filtered_noise(seconds, low, high, seed, tilt=0.0):
    """Band limited noise built in the frequency domain, so it loops without a seam."""
    n = int(RATE * seconds)
    rng = np.random.default_rng(seed)
    freqs = np.fft.rfftfreq(n, 1 / RATE)
    gain = 1 / (1 + (low / np.maximum(freqs, 1)) ** 4) / (1 + (freqs / high) ** 4)
    gain *= np.maximum(freqs, 20) ** (-tilt)
    spectrum = gain * np.exp(2j * np.pi * rng.random(len(freqs)))
    signal = np.fft.irfft(spectrum, n)
    return signal / np.max(np.abs(signal))


def periodic(seconds, cycles, phase=0.0):
    t = np.arange(int(RATE * seconds)) / int(RATE * seconds)
    return np.sin(2 * np.pi * (cycles * t + phase))


def envelope(n, attack, release):
    env = np.ones(n)
    a, r = max(1, int(RATE * attack)), max(1, int(RATE * release))
    env[:a] *= np.linspace(0, 1, a)
    env[-r:] *= np.linspace(1, 0, r)
    return env


def write_ogg(name, signal, peak):
    path = ASSETS / f"sounds/{name}.ogg"
    path.parent.mkdir(parents=True, exist_ok=True)
    data = (signal / np.max(np.abs(signal)) * peak * 32767).astype(np.int16)
    wav = path.with_suffix(".wav")
    with wave.open(str(wav), "wb") as out:
        out.setnchannels(1)
        out.setsampwidth(2)
        out.setframerate(RATE)
        out.writeframes(data.tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav), "-c:a", "libvorbis", "-qscale:a", "3",
                    "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", str(path)], check=True)
    wav.unlink()


def sounds():
    duration = 8.0
    wind = (filtered_noise(duration, 90, 500, 1, 0.4) * (0.65 + 0.35 * periodic(duration, 2))
            + 0.45 * filtered_noise(duration, 400, 1100, 2, 0.3) * np.maximum(0, periodic(duration, 3, 0.2)))
    write_ogg("ambient/wind", wind, 0.6)

    blizzard = (filtered_noise(duration, 80, 900, 3, 0.4) * (0.75 + 0.25 * periodic(duration, 3))
                + 0.5 * filtered_noise(duration, 1500, 5000, 4) * (0.6 + 0.4 * periodic(duration, 7, 0.4))
                + 0.35 * filtered_noise(duration, 620, 760, 5) * np.maximum(0, periodic(duration, 2, 0.6)) ** 2)
    write_ogg("ambient/blizzard", blizzard, 0.8)

    def birds(seed):
        rng = random.Random(seed)
        out = np.zeros(int(RATE * 2.6))
        cursor = 0.05
        while cursor < 2.2:
            length = rng.uniform(0.05, 0.16)
            n = int(RATE * length)
            t = np.arange(n) / RATE
            start, end = rng.uniform(2600, 4800), rng.uniform(2600, 5200)
            freq = np.linspace(start, end, n) + 180 * np.sin(2 * np.pi * rng.uniform(20, 45) * t)
            note = np.sin(2 * np.pi * np.cumsum(freq) / RATE) * envelope(n, 0.012, length * 0.5)
            at = int(cursor * RATE)
            out[at:at + n] += note * rng.uniform(0.4, 1.0)
            cursor += length + rng.uniform(0.03, 0.3)
        return out

    for i in range(3):
        write_ogg(f"ambient/birds{i + 1}", birds(20 + i), 0.5)

    def crickets(seed):
        rng = random.Random(seed)
        n = int(RATE * 3.0)
        t = np.arange(n) / RATE
        out = np.zeros(n)
        for voice in range(3):
            freq = rng.uniform(4100, 4900)
            chirp_rate = rng.uniform(1.6, 2.4)
            offset = rng.random()
            gate = ((t * chirp_rate + offset) % 1.0 < 0.3).astype(float)
            pulses = 0.5 - 0.5 * np.cos(2 * np.pi * 32 * t)
            out += np.sin(2 * np.pi * freq * t) * gate * pulses * (1 - voice * 0.25)
        return out * envelope(n, 0.4, 0.6)

    for i in range(2):
        write_ogg(f"ambient/crickets{i + 1}", crickets(30 + i), 0.35)

    def bursts(seed, seconds, count, low, high, grain):
        rng = random.Random(seed)
        out = np.zeros(int(RATE * seconds))
        for i in range(count):
            n = int(RATE * grain * rng.uniform(0.5, 1.5))
            piece = filtered_noise(n / RATE, low, high, seed * 100 + i)[:n]
            piece = piece * np.exp(-np.linspace(0, 5, len(piece)))
            at = rng.randrange(0, len(out) - len(piece))
            out[at:at + len(piece)] += piece * rng.uniform(0.3, 1.0)
        return out * envelope(len(out), 0.005, 0.05)

    for i in range(3):
        write_ogg(f"weather/hail{i + 1}", bursts(40 + i, 0.8, 26, 1200, 7000, 0.025), 0.7)
        write_ogg(f"step/snow_crunch{i + 1}", bursts(50 + i, 0.28, 22, 700, 3800, 0.022), 0.7)
        write_ogg(f"step/leaves_rustle{i + 1}", bursts(60 + i, 0.32, 16, 1800, 8000, 0.04), 0.55)

    def entry(key, files, stream=False):
        names = [{"name": f"{NS}:{f}", "stream": True} if stream else f"{NS}:{f}" for f in files]
        return {"subtitle": f"subtitles.{NS}.{key}", "sounds": names}

    write_json(ASSETS / "sounds.json", {
        "ambient.wind": entry("ambient.wind", ["ambient/wind"], True),
        "ambient.blizzard": entry("ambient.blizzard", ["ambient/blizzard"], True),
        "ambient.birds": entry("ambient.birds", [f"ambient/birds{i}" for i in (1, 2, 3)]),
        "ambient.crickets": entry("ambient.crickets", [f"ambient/crickets{i}" for i in (1, 2)]),
        "weather.hail": entry("weather.hail", [f"weather/hail{i}" for i in (1, 2, 3)]),
        "step.snow_crunch": entry("step.snow_crunch", [f"step/snow_crunch{i}" for i in (1, 2, 3)]),
        "step.leaves_rustle": entry("step.leaves_rustle", [f"step/leaves_rustle{i}" for i in (1, 2, 3)]),
    })


# ---------------------------------------------------------------- languages

LANG = {
    # key: (English, Polish)
    "block.realisticseasons.fallen_leaves": ("Fallen Leaves", "Opadłe liście"),
    "block.realisticseasons.ice_glaze": ("Glaze Ice", "Gołoledź"),
    "block.realisticseasons.puddle": ("Puddle", "Kałuża"),
    "block.realisticseasons.snowdrop": ("Snowdrop", "Przebiśnieg"),
    "block.realisticseasons.crocus": ("Crocus", "Krokus"),
    "block.realisticseasons.lupine": ("Lupine", "Łubin"),
    "block.realisticseasons.aster": ("Aster", "Aster"),
    "item.realisticseasons.straw_hat": ("Straw Hat", "Słomkowy kapelusz"),
    "item.realisticseasons.fur_hat": ("Fur Hat", "Futrzana czapka"),
    "tag.item.realisticseasons.warm_clothing": ("Warm Clothing", "Ciepła odzież"),
    "tag.item.realisticseasons.cooling_clothing": ("Cooling Clothing", "Przewiewna odzież"),
    "season.realisticseasons.spring": ("Spring", "Wiosna"),
    "season.realisticseasons.summer": ("Summer", "Lato"),
    "season.realisticseasons.autumn": ("Autumn", "Jesień"),
    "season.realisticseasons.winter": ("Winter", "Zima"),
    "weather.realisticseasons.clear": ("Clear", "Bezchmurnie"),
    "weather.realisticseasons.cloudy": ("Cloudy", "Pochmurno"),
    "weather.realisticseasons.fog": ("Fog", "Mgła"),
    "weather.realisticseasons.drizzle": ("Drizzle", "Mżawka"),
    "weather.realisticseasons.rain": ("Rain", "Deszcz"),
    "weather.realisticseasons.downpour": ("Downpour", "Ulewa"),
    "weather.realisticseasons.thunderstorm": ("Thunderstorm", "Burza"),
    "weather.realisticseasons.hail": ("Hail", "Grad"),
    "weather.realisticseasons.freezing_rain": ("Freezing rain", "Marznący deszcz"),
    "weather.realisticseasons.snow": ("Snow", "Śnieg"),
    "weather.realisticseasons.blizzard": ("Blizzard", "Śnieżyca"),
    "weather.realisticseasons.heatwave": ("Heatwave", "Fala upałów"),
    "hud.realisticseasons.no_data": ("Waiting for season data from the server", "Czekam na dane o porze roku z serwera"),
    "hud.realisticseasons.day": ("Day %s/%s", "Dzień %s/%s"),
    "hud.realisticseasons.next": ("Next: %s", "Następna: %s"),
    "hud.realisticseasons.change_in": ("Changes in %s days (%s)", "Zmiana za %s dni (%s)"),
    "hud.realisticseasons.temperature": ("Temperature: %s°C", "Temperatura: %s°C"),
    "hud.realisticseasons.weather": ("Weather: %s", "Pogoda: %s"),
    "hud.realisticseasons.body": ("Body: %s°C", "Ciało: %s°C"),
    "message.realisticseasons.season_started": ("%s has begun", "Nowa pora roku: %s"),
    "command.realisticseasons.set": ("Season set to: %s", "Ustawiono porę roku: %s"),
    "command.realisticseasons.weather": ("Weather set to: %s", "Ustawiono pogodę: %s"),
    "command.realisticseasons.skip": ("Skipped %s days", "Pominięto dni: %s"),
    "command.realisticseasons.reload": ("Realistic Seasons config reloaded", "Wczytano ponownie konfigurację Realistic Seasons"),
    "command.realisticseasons.reload_failed": ("Could not read the config, see the server log",
                                              "Nie udało się wczytać konfiguracji, sprawdź log serwera"),
    "command.realisticseasons.info.season": ("Season: %s (year %s)", "Pora roku: %s (rok %s)"),
    "command.realisticseasons.info.wind": ("Wind %s%%, soil moisture %s%%, snow layers %s",
                                           "Wiatr %s%%, wilgotność gleby %s%%, warstwy śniegu %s"),
    "screen.realisticseasons.title": ("Realistic Seasons settings", "Ustawienia Realistic Seasons"),
    "screen.realisticseasons.hud": ("HUD: %s", "HUD: %s"),
    "screen.realisticseasons.quality": ("Effects: %s", "Efekty: %s"),
    "screen.realisticseasons.sounds": ("Sounds: %s", "Dźwięki: %s"),
    "screen.realisticseasons.colors": ("Colours: %s", "Kolory: %s"),
    "screen.realisticseasons.fog": ("Fog: %s", "Mgła: %s"),
    "screen.realisticseasons.footprints": ("Footprints: %s", "Ślady: %s"),
    "screen.realisticseasons.smaller": ("Smaller", "Mniejszy"),
    "screen.realisticseasons.bigger": ("Bigger", "Większy"),
    "screen.realisticseasons.done": ("Done", "Gotowe"),
    "screen.realisticseasons.on": ("on", "wł."),
    "screen.realisticseasons.off": ("off", "wył."),
    "screen.realisticseasons.help": ("Drag the panel to move it, scroll to resize",
                                    "Przeciągnij panel, kółkiem myszy zmień rozmiar"),
    "key.category.realisticseasons.general": ("Realistic Seasons", "Realistic Seasons"),
    "key.realisticseasons.toggle_hud": ("Show/hide season HUD", "Pokaż/ukryj HUD pór roku"),
    "key.realisticseasons.hud_settings": ("HUD and effect settings", "Ustawienia HUD i efektów"),
    "death.attack.realisticseasons.hypothermia": ("%1$s froze to death", "%1$s zamarzł na śmierć"),
    "death.attack.realisticseasons.hypothermia.player": ("%1$s froze while fighting %2$s",
                                                        "%1$s zamarzł, walcząc z %2$s"),
    "death.attack.realisticseasons.heatstroke": ("%1$s died of heatstroke", "%1$s zmarł od udaru cieplnego"),
    "death.attack.realisticseasons.heatstroke.player": ("%1$s collapsed from the heat while fighting %2$s",
                                                       "%1$s padł z gorąca, walcząc z %2$s"),
    "death.attack.realisticseasons.hail": ("%1$s was battered by hail", "%1$s zginął od gradu"),
    "death.attack.realisticseasons.hail.player": ("%1$s was battered by hail while fighting %2$s",
                                                 "%1$s zginął od gradu, walcząc z %2$s"),
    "subtitles.realisticseasons.ambient.wind": ("Wind howls", "Wieje wiatr"),
    "subtitles.realisticseasons.ambient.blizzard": ("Blizzard roars", "Huczy śnieżyca"),
    "subtitles.realisticseasons.ambient.birds": ("Birds sing", "Śpiewają ptaki"),
    "subtitles.realisticseasons.ambient.crickets": ("Crickets chirp", "Cykają świerszcze"),
    "subtitles.realisticseasons.weather.hail": ("Hail clatters", "Stuka grad"),
    "subtitles.realisticseasons.step.snow_crunch": ("Snow crunches", "Skrzypi śnieg"),
    "subtitles.realisticseasons.step.leaves_rustle": ("Leaves rustle", "Szeleszczą liście"),
}


def languages():
    write_json(ASSETS / "lang/en_us.json", {key: value[0] for key, value in LANG.items()})
    write_json(ASSETS / "lang/pl_pl.json", {key: value[1] for key, value in LANG.items()})


# ---------------------------------------------------------------- data pack

def data():
    for name in ("hypothermia", "heatstroke", "hail"):
        write_json(DATA / f"damage_type/{name}.json", {
            "message_id": f"{NS}.{name}", "scaling": "when_caused_by_living_non_player", "exhaustion": 0.0})
    write_json(MC_DATA / "tags/damage_type/bypasses_armor.json",
               {"values": [f"{NS}:hypothermia", f"{NS}:heatstroke"]})
    write_json(MC_DATA / "tags/damage_type/no_knockback.json",
               {"values": [f"{NS}:hypothermia", f"{NS}:heatstroke", f"{NS}:hail"]})

    write_json(DATA / "tags/item/warm_clothing.json", {"values": [
        f"{NS}:fur_hat", "minecraft:leather_helmet", "minecraft:leather_chestplate",
        "minecraft:leather_leggings", "minecraft:leather_boots"]})
    write_json(DATA / "tags/item/cooling_clothing.json", {"values": [f"{NS}:straw_hat"]})

    flowers = [f"{NS}:{f}" for f in ("snowdrop", "crocus", "lupine", "aster")]
    for kind in ("block", "item"):
        write_json(MC_DATA / f"tags/{kind}/small_flowers.json", {"values": flowers})
    write_json(MC_DATA / "tags/block/combination_step_sound_blocks.json", {"values": [f"{NS}:fallen_leaves"]})
    write_json(MC_DATA / "tags/block/mineable/hoe.json", {"values": [f"{NS}:fallen_leaves"]})

    for name in ("fallen_leaves", "snowdrop", "crocus", "lupine", "aster"):
        write_json(DATA / f"loot_table/blocks/{name}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{name}"}],
                       "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

    write_json(DATA / "recipe/straw_hat.json", {
        "type": "minecraft:crafting_shaped", "category": "equipment",
        "pattern": [" W ", "WWW"], "key": {"W": "minecraft:wheat"},
        "result": {"id": f"{NS}:straw_hat", "count": 1}})
    write_json(DATA / "recipe/fur_hat.json", {
        "type": "minecraft:crafting_shaped", "category": "equipment",
        "pattern": ["LLL", "W W"], "key": {"L": "minecraft:leather", "W": "#minecraft:wool"},
        "result": {"id": f"{NS}:fur_hat", "count": 1}})
    for dye, flower in (("white_dye", "snowdrop"), ("purple_dye", "crocus"), ("blue_dye", "lupine"),
                        ("magenta_dye", "aster")):
        write_json(DATA / f"recipe/{dye}_from_{flower}.json", {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [f"{NS}:{flower}"], "result": {"id": f"minecraft:{dye}", "count": 1}})


def main():
    for stale in (ASSETS, RES / "data"):
        if stale.exists():
            shutil.rmtree(stale)
    block_textures()
    item_textures()
    particle_textures()
    gui_textures()
    block_models()
    item_models()
    particle_definitions()
    sounds()
    languages()
    data()


if __name__ == "__main__":
    main()
