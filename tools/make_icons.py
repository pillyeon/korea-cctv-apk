#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""전국 CCTV 앱 런처 아이콘 생성 (하늘색→짙은 파랑 그라데이션 스쿼클 + 흰색 CCTV 카메라 + 빨간 LIVE 점).

- 레거시 아이콘: mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png (48/72/96/144/192)
- 어댑티브 아이콘 전경: 같은 폴더의 ic_launcher_foreground.png (108dp 기준 108/162/216/324/432)
- 미리보기: <OUT_DIR>/icon-preview-512.png, icon-adaptive-preview-512.png, icon-sizes.png
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFilter

ROOT = sys.argv[1] if len(sys.argv) > 1 else '/workspace/work/korea-cctv-apk/app/src/main/res'
OUT_DIR = sys.argv[2] if len(sys.argv) > 2 else '/workspace/work/korea-cctv-apk-build'
DENSITIES = {'mdpi': 1.0, 'hdpi': 1.5, 'xhdpi': 2.0, 'xxhdpi': 3.0, 'xxxhdpi': 4.0}
SS = 4  # 슈퍼샘플링 배율

BG_TOP = (43, 155, 255)     # #2B9BFF
BG_MID = (14, 132, 255)     # #0E84FF
BG_BOT = (2, 98, 196)       # #0262C4
BLUE = (14, 132, 255)
RED = (255, 77, 79, 255)
WHITE = (255, 255, 255, 255)


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(len(a)))


def diag_gradient(S, c0, c1, c2):
    """왼쪽 위 → 오른쪽 아래 대각선 그라데이션 (c0 → c1 → c2). 작은 판을 키워서 빠르게 만든다."""
    N = 96
    small = Image.new('RGB', (N, N))
    px = small.load()
    for y in range(N):
        for x in range(N):
            u = (x + y) / float(2 * (N - 1))
            px[x, y] = lerp(c0, c1, u * 2) if u < 0.5 else lerp(c1, c2, (u - 0.5) * 2)
    return small.resize((S, S), Image.BICUBIC).convert('RGBA')


def vgrad(S, top, bot):
    col = Image.new('RGB', (1, 256))
    px = col.load()
    for y in range(256):
        px[0, y] = lerp(top, bot, y / 255.0)
    return col.resize((S, S), Image.BILINEAR).convert('RGBA')


def squircle_mask(S, radius_ratio=0.235):
    """둥근 사각형(스쿼클 느낌) 마스크."""
    m = Image.new('L', (S, S), 0)
    d = ImageDraw.Draw(m)
    r = int(round(S * radius_ratio))
    d.rounded_rectangle((0, 0, S - 1, S - 1), radius=r, fill=255)
    return m


def rounded_poly(draw, pts, radius, fill):
    """꼭짓점이 둥근 다각형."""
    draw.polygon(pts, fill=fill)
    for (x, y) in pts:
        draw.ellipse((x - radius, y - radius, x + radius, y + radius), fill=fill)


def draw_glyph(size, scale=0.70, shadow=True):
    """투명 배경에 CCTV(캠코더) 글리프 — 100단위 좌표계.
    흰색 카메라 본체 + 파란 렌즈 + 오른쪽 렌즈 콘 + 오른쪽 위 빨간 LIVE 점."""
    S = int(round(size * SS))
    img = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    u = S * scale / 100.0
    cx = cy = S / 2.0

    def P(x, y):
        return (cx + (x - 50) * u, cy + (y - 50) * u)

    # 그림자 (본체·콘 아래로 살짝)
    if shadow:
        sh = Image.new('RGBA', (S, S), (0, 0, 0, 0))
        sd = ImageDraw.Draw(sh)
        body = [P(15, 38), P(62, 38), P(62, 75), P(15, 75)]
        sd.rounded_rectangle((body[0][0], body[0][1], body[2][0], body[2][1]), radius=8 * u, fill=(6, 60, 130, 90))
        sd.polygon([P(62, 49), P(85, 38), P(85, 78), P(62, 66)], fill=(6, 60, 130, 90))
        sh = sh.filter(ImageFilter.GaussianBlur(radius=2.2 * u))
        img = Image.alpha_composite(img, sh)

    d = ImageDraw.Draw(img)

    # 본체 (흰색 둥근 사각형)
    d.rounded_rectangle((P(15, 38)[0], P(15, 38)[1], P(62, 75)[0], P(62, 75)[1]), radius=8.5 * u, fill=WHITE)

    # 렌즈 콘 (오른쪽으로 퍼지는 사다리꼴)
    d.polygon([P(61, 48.5), P(85, 37.5), P(85, 79.5), P(61, 66.5)], fill=WHITE)

    # 렌즈 (파란 원 + 작은 흰 하이라이트)
    lc = P(38.5, 56.5)
    lr = 9.2 * u
    d.ellipse((lc[0] - lr, lc[1] - lr, lc[0] + lr, lc[1] + lr), fill=BLUE)
    hl = P(35.6, 53.4)
    hr = 2.6 * u
    d.ellipse((hl[0] - hr, hl[1] - hr, hl[0] + hr, hl[1] + hr), fill=(255, 255, 255, 230))

    # LIVE 빨간 점 (흰 테두리)
    dc = P(77.5, 23.5)
    dr = 8.6 * u
    ring = 2.6 * u
    d.ellipse((dc[0] - dr - ring, dc[1] - dr - ring, dc[0] + dr + ring, dc[1] + dr + ring), fill=WHITE)
    d.ellipse((dc[0] - dr, dc[1] - dr, dc[0] + dr, dc[1] + dr), fill=RED)

    return img.resize((int(round(size)), int(round(size))), Image.LANCZOS)


def make_legacy(size):
    """둥근 사각형 그라데이션 배경 + 글리프 (레거시 런처 아이콘)."""
    S = size * SS
    bg = diag_gradient(S, BG_TOP, BG_MID, BG_BOT)
    mask = squircle_mask(S, 0.235)
    bg.putalpha(mask)
    glyph = draw_glyph(size, scale=0.70, shadow=True)
    g = glyph.resize((S, S), Image.LANCZOS) if glyph.size[0] != S else glyph
    out = Image.alpha_composite(bg, g)
    return out.resize((size, size), Image.LANCZOS)


def make_foreground(size):
    """어댑티브 전경(108dp 캔버스) — 가운데 안전 영역(약 60%) 안에 글리프."""
    return draw_glyph(size, scale=0.60, shadow=True)


def make_adaptive_preview(size):
    """어댑티브 아이콘 미리보기: 그라데이션 배경 + 전경 + 원형 마스크."""
    S = size * SS
    bg = diag_gradient(S, BG_TOP, BG_MID, BG_BOT)
    fg = draw_glyph(size, scale=0.60, shadow=True).resize((S, S), Image.LANCZOS)
    comp = Image.alpha_composite(bg.convert('RGBA'), fg)
    mask = Image.new('L', (S, S), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, S - 1, S - 1), fill=255)
    comp.putalpha(mask)
    return comp.resize((size, size), Image.LANCZOS)


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    for name, k in DENSITIES.items():
        d = os.path.join(ROOT, 'mipmap-' + name)
        os.makedirs(d, exist_ok=True)
        lg = int(round(48 * k))
        fg = int(round(108 * k))
        legacy = make_legacy(lg)
        legacy.save(os.path.join(d, 'ic_launcher.png'), optimize=True)
        fore = make_foreground(fg)
        fore.save(os.path.join(d, 'ic_launcher_foreground.png'), optimize=True)
        print('wrote', name, lg, fg)

    # 512 미리보기
    prev = make_legacy(512)
    prev.save(os.path.join(OUT_DIR, 'icon-preview-512.png'), optimize=True)
    ad = make_adaptive_preview(512)
    ad.save(os.path.join(OUT_DIR, 'icon-adaptive-preview-512.png'), optimize=True)
    # docs/icon-512.png (README용) — res → main → src → app → 프로젝트 루트
    docs = os.path.join(os.path.abspath(os.path.join(ROOT, '..', '..', '..', '..')), 'docs')
    os.makedirs(docs, exist_ok=True)
    prev.save(os.path.join(docs, 'icon-512.png'), optimize=True)

    # 크기 견본 (mdpi~xxxhdpi 레거시 아이콘을 흰 배경 위에)
    sizes = [int(round(48 * DENSITIES[n])) for n in ['mdpi', 'hdpi', 'xhdpi', 'xxhdpi', 'xxxhdpi']]
    W = sum(sizes) + 20 * (len(sizes) + 1)
    H = max(sizes) + 40
    sheet = Image.new('RGBA', (W, H), (244, 247, 251, 255))
    x = 20
    for s in sizes:
        ic = make_legacy(s)
        sheet.alpha_composite(ic, (x, (H - s) // 2))
        x += s + 20
    sheet.convert('RGB').save(os.path.join(OUT_DIR, 'icon-sizes.png'), optimize=True)
    print('previews written to', OUT_DIR)


if __name__ == '__main__':
    main()
