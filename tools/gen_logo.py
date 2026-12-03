#!/usr/bin/env python3
"""AZBounty Modrinth logo generator (fallback: Pillow-built, AI image gen was out of credits).

Builds on the ItsAzStudio brand identity sampled from /home/eren/Desktop/work/personal/brand:
  ink   #0D0D0F  (13,13,15)  — background
  gold  #E7B558  (231,181,88) — WANTED accent
  cream (245,238,226)         — headlines

Outputs:
  /home/eren/Desktop/work/Minecraft-Plugins/AZBounty/icon.png   -> 512x512  (Modrinth listing icon)
  /home/eren/Desktop/work/Minecraft-Plugins/AZBounty/logo.png   -> 1536x432 (Modrinth page banner / wide lockup)

Design: WANTED-poster bounty mark — a gold rhombus (diamond) with a cream star,
headline "AZBounty", tagline "Put bounties on your players.".
"""
import math
import os

from PIL import Image, ImageDraw, ImageFont

FONT_DIR = "/usr/share/fonts/truetype/dejavu"
FONT_BOLD = os.path.join(FONT_DIR, "DejaVuSans-Bold.ttf")
FONT_REG = os.path.join(FONT_DIR, "DejaVuSans.ttf")

INK = (13, 13, 15, 255)
GOLD = (231, 181, 88, 255)
GOLD_EDGE = (186, 131, 47, 255)
CREAM = (245, 238, 226, 255)
CREAM_SOFT = (205, 190, 160, 255)

AZ_MARK = "/home/eren/Desktop/work/personal/brand/az-mark.png"


def star_points(cx, cy, r_outer, r_inner, points=5, rot_deg=-90.0):
    pts = []
    for i in range(2 * points):
        r = r_outer if i % 2 == 0 else r_inner
        ang = math.radians(rot_deg + i * 180.0 / points)
        pts.append((cx + r * math.cos(ang), cy + r * math.sin(ang)))
    return pts


def diamond(cx, cy, h):
    return [(cx, cy - h), (cx + h, cy), (cx, cy + h), (cx - h, cy)]


def draw_star(draw, pts, fill):
    draw.polygon(pts, fill=fill)


def fit_font(text, base_size, max_width):
    """Scale font size down until text width fits max_width."""
    size = base_size
    font = ImageFont.truetype(FONT_BOLD, size)
    while font.getbbox(text)[2] - font.getbbox(text)[0] > max_width and size > 20:
        size -= 2
        font = ImageFont.truetype(FONT_BOLD, size)
    return font


def center(draw, text, cx, cy, size, fill, max_width=None):
    font = fit_font(text, size, max_width or 10 ** 9)
    x0, y0, x1, y1 = font.getbbox(text)
    w, h = x1 - x0, y1 - y0
    x = cx - w / 2.0 - x0
    y = cy - h / 2.0 - y0
    draw.text((x, y), text, font=font, fill=fill)


def make_icon():
    S = 512
    img = Image.new("RGBA", (S, S), INK)
    d = ImageDraw.Draw(img)

    # Gold WANTED rhombus + cream star
    cx, cy, h = 256, 200, 118
    d.polygon(diamond(cx, cy, h), fill=GOLD)
    d.polygon(star_points(cx, cy, h * 0.62, h * 0.30), fill=CREAM)
    # gold rim for depth
    d.polygon(diamond(cx, cy, h), outline=GOLD_EDGE, width=3)

    # Headline
    center(d, "AZBounty", S / 2, 372, 104, CREAM, max_width=430)

    # ItsAzStudio mark, bottom-right
    mark = Image.open(AZ_MARK).convert("RGBA")
    mark = mark.resize((60, 60), Image.LANCZOS)
    img.alpha_composite(mark, (S - 60 - 8, S - 60 - 8))

    return img


def make_banner():
    W, H = 1536, 432
    img = Image.new("RGBA", (W, H), INK)
    d = ImageDraw.Draw(img)

    # Left cluster: WANTED diamond + headline + tagline
    cx, cy, h = 300, 196, 86
    d.polygon(diamond(cx, cy, h), fill=GOLD)
    d.polygon(star_points(cx, cy, h * 0.60, h * 0.28), fill=CREAM)
    center(d, "AZBounty", cx, 352, 92, CREAM, max_width=640)
    center(d, "Put bounties on your players.", cx, 398, 26, CREAM_SOFT, max_width=640)

    # Right cluster: cream WANTED badge + gold star + WANTED wordmark
    bx, by, br = 1230, 196, 88
    d.ellipse([bx - br, by - br, bx + br, by + br], fill=CREAM)
    d.ellipse([bx - br, by - br, bx + br, by + br], outline=GOLD, width=4)
    d.polygon(star_points(bx, by, 40, 15), fill=GOLD)
    center(d, "WANTED", 1360, 196, 38, GOLD, max_width=150)

    return img


def validate(img, name):
    small = img.convert("RGB").resize((64, 64), Image.LANCZOS)
    colors = small.getcolors(64 * 64)
    total = sum(n for n, _ in colors)
    gold = sum(n for n, c in colors if c[0] > 150 and c[1] > 100 and c[2] < 160)
    cream = sum(n for n, c in colors if c[0] > 200 and c[1] > 190 and c[2] > 160)
    ink = sum(n for n, c in colors if abs(c[0] - 13) < 12 and abs(c[1] - 13) < 12 and abs(c[2] - 15) < 12)
    print(f"{name}: {img.size} colors={len(colors)} ink%={100*ink/total:.1f} gold%={100*gold/total:.1f} cream%={100*cream/total:.1f}")

    r = img.convert("RGB")
    px = r.load()
    W, H = r.size
    corner = px[2, 2]
    edge = px[W // 2, H - 3]
    print(f"{name}: corner={corner} edge_mid_bottom={edge}")
    assert all(abs(corner[i] - 13) < 12 for i in range(3)), "corner not ink"
    assert all(abs(edge[i] - 13) < 12 for i in range(3)), "edge not ink"


def main():
    icon = make_icon()
    validate(icon, "icon")

    banner = make_banner()
    validate(banner, "banner")

    icon.save("/home/eren/Desktop/work/Minecraft-Plugins/AZBounty/icon.png")
    logo = banner.convert("RGBA")
    bg = Image.new("RGBA", logo.size, INK)
    bg.alpha_composite(logo)
    bg.convert("RGB").save("/home/eren/Desktop/work/Minecraft-Plugins/AZBounty/logo.png")
    print("saved icon.png + logo.png")


if __name__ == "__main__":
    main()
