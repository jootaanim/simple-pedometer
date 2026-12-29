#!/usr/bin/env python3
"""초간단만보기 Play 스토어 피처 그래픽 (1024×500) 생성.

왼쪽: 앱 아이콘 + 이름 + 한 줄 소개 + 기능 태그
오른쪽: 실제 앱 화면 스크린샷(01_today.png)을 휴대폰 목업 안에 넣어 보여 준다.
"""
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
STORE = "/workspace/downloads/pedometer-store-v1.0.0"
OUT = os.path.join(STORE, "feature-graphic-1024x500.png")
ICON = os.path.join(STORE, "icon-512.png")
SHOT = os.path.join(STORE, "screenshots", "01_today.png")
FONT = "/workspace/tools/fonts/NotoSansCJKkr-Regular.ttf"
W, H = 1024, 500


def font(sz):
    return ImageFont.truetype(FONT, sz)


def text(draw, xy, s, size, fill, bold=0, anchor="la", spacing=8):
    f = font(size)
    if "\n" in s:
        lines = s.split("\n")
        y = xy[1]
        for line in lines:
            draw.text((xy[0], y), line, font=f, fill=fill, anchor=anchor, stroke_width=bold, stroke_fill=fill)
            y += size + spacing
    else:
        draw.text(xy, s, font=f, fill=fill, anchor=anchor, stroke_width=bold, stroke_fill=fill)


def rounded(draw, box, r, fill, outline=None, width=1):
    draw.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)


def main():
    img = Image.new("RGB", (W, H), (255, 238, 228))
    px = img.load()
    # #FFEEE4 → #FFF8F3 부드러운 대각선 그라디언트
    for y in range(H):
        for x in range(W):
            t = (x / W) * 0.65 + (y / H) * 0.35
            r = int(255 + (255 - 255) * t)
            g = int(238 + (248 - 238) * t)
            b = int(228 + (243 - 228) * t)
            px[x, y] = (r, g, b)

    overlay = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    od.ellipse([560, -170, 1120, 390], fill=(255, 107, 53, 26))
    od.ellipse([-140, 330, 280, 760], fill=(18, 184, 134, 20))
    od.ellipse([430, 320, 700, 590], fill=(255, 179, 22, 18))
    img = Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB")
    d = ImageDraw.Draw(img)

    # 앱 아이콘(라운드)
    icon = Image.open(ICON).convert("RGB").resize((104, 104), Image.LANCZOS)
    mask = Image.new("L", (104, 104), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, 103, 103], radius=26, fill=255)
    img.paste(icon, (58, 46), mask)
    d = ImageDraw.Draw(img)

    text(d, (58, 162), "초간단만보기", 60, (25, 31, 40), bold=2)
    text(d, (62, 248), "GPS 없이 배터리 절약 만보기\n오늘 걸음·목표 링·기록 그래프·위젯", 23, (78, 89, 104), bold=1, spacing=10)

    # 기능 태그
    rounded(d, [60, 388, 250, 432], 22, (255, 239, 232), outline=(255, 170, 135), width=2)
    text(d, (155, 410), "전면광고 · 로그인 없음", 15, (201, 67, 27), bold=1, anchor="mm")
    rounded(d, [262, 388, 434, 432], 22, (255, 255, 255), outline=(233, 236, 240), width=2)
    text(d, (348, 410), "일·주·월 기록 그래프", 15, (25, 31, 40), bold=1, anchor="mm")
    rounded(d, [446, 388, 618, 432], 22, (255, 255, 255), outline=(233, 236, 240), width=2)
    text(d, (532, 410), "홈 화면 위젯 · CSV 무료", 15, (25, 31, 40), bold=1, anchor="mm")

    # ── 오른쪽: 휴대폰 목업 안에 실제 앱 화면 ──
    if os.path.isfile(SHOT):
        shot = Image.open(SHOT).convert("RGB")
        ph_w, ph_h = 300, int(300 * shot.height / shot.width)
        top = 14
        px0, py0, px1, py1 = 694, top, 694 + ph_w, top + ph_h
        shadow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        sd = ImageDraw.Draw(shadow)
        sd.rounded_rectangle([px0 - 2, py0 + 12, px1 + 2, py1 + 12], radius=40, fill=(25, 31, 40, 46))
        shadow = shadow.filter(ImageFilter.GaussianBlur(20))
        img = Image.alpha_composite(img.convert("RGBA"), shadow).convert("RGB")
        d = ImageDraw.Draw(img)
        rounded(d, [px0 - 8, py0 - 6, px1 + 8, py1 + 8], 40, (25, 31, 40))
        screen = shot.resize((ph_w - 12, int((ph_w - 12) * shot.height / shot.width)), Image.LANCZOS)
        smask = Image.new("L", screen.size, 0)
        ImageDraw.Draw(smask).rounded_rectangle([0, 0, screen.size[0] - 1, screen.size[1] - 1], radius=32, fill=255)
        img.paste(screen, (px0 + 6, py0 + 2), smask)
        d = ImageDraw.Draw(img)
        rounded(d, [px0 + ph_w // 2 - 28, py0 + 9, px0 + ph_w // 2 + 28, py0 + 17], 4, (25, 31, 40))
    img.save(OUT)
    print("saved", OUT, img.size)


if __name__ == "__main__":
    main()
