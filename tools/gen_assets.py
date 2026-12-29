#!/usr/bin/env python3
"""초간단만보기 런처 아이콘·스토어 아이콘 생성 (PIL).

아이콘 원본: downloads/pedometer-icons/03-coral-progress-walk.png
(코랄 그라디언트 배경 + 흰 걷는 사람 + 진행 원형 링 — 사용자가 고른 3번 시안)
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
OUT_STORE = "/workspace/downloads/pedometer-store-v1.0.0"
SRC = "/workspace/downloads/pedometer-icons/03-coral-progress-walk.png"
PREVIEW_DIR = "/workspace/tmp/pedometer-icon-preview"

# 적응형 아이콘(108dp 캔버스)에서 원본 아트워크를 86dp 로 배치.
ADAPTIVE_ART_DP = 86.0
ADAPTIVE_CANVAS_DP = 108.0


def load_src():
    return Image.open(SRC).convert("RGB")


def sample_bg(src):
    """모서리 네 곳 평균 배경색."""
    w, h = src.size
    pts = [(4, 4), (w - 5, 4), (4, h - 5), (w - 5, h - 5)]
    vals = [src.getpixel(p) for p in pts]
    return tuple(int(sum(c[i] for c in vals) / len(vals)) for i in range(3))


def rounded_mask(size, radius_frac=0.223, kind="rounded"):
    s4 = size * 4
    m = Image.new("L", (s4, s4), 0)
    d = ImageDraw.Draw(m)
    if kind == "circle":
        d.ellipse([0, 0, s4 - 1, s4 - 1], fill=255)
    else:
        d.rounded_rectangle([0, 0, s4 - 1, s4 - 1], radius=int(s4 * radius_frac), fill=255)
    return m.resize((size, size), Image.LANCZOS)


def make_full_icon(src, size, kind="rounded"):
    tile = src.resize((size, size), Image.LANCZOS).convert("RGBA")
    tile.putalpha(rounded_mask(size, kind=kind))
    return tile


def make_foreground(src, canvas_px):
    """108dp 캔버스 전체를 원본 그라디언트 아트워크로 채운다(이음매 없는 풀블리드).
    링 지름이 약 72dp 라 원형·스쿼클 마스크의 가시 영역 안에 들어온다."""
    return src.resize((canvas_px, canvas_px), Image.LANCZOS).convert("RGBA")


def make_monochrome(src, canvas_px):
    """테마 아이콘용 모노크롬 글리프 — 흰 걷는 사람·링만 남긴다."""
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    im = src.resize((art_px, art_px), Image.LANCZOS).convert("RGB")
    a = np.asarray(im).astype(np.float32)
    # 흰색에 가까운 픽셀(최소 채널이 밝음)을 글리프로 사용
    min_ch = a.min(axis=2)
    alpha = np.clip((min_ch - 170.0) / 50.0, 0.0, 1.0)
    rmask = np.asarray(rounded_mask(art_px, radius_frac=0.223)).astype(np.float32) / 255.0
    alpha *= rmask
    al = Image.fromarray((alpha * 255.0 + 0.5).astype(np.uint8), "L")
    al = al.filter(ImageFilter.GaussianBlur(max(0.3, art_px / 900.0)))
    glyph = Image.new("RGBA", (art_px, art_px), (255, 255, 255, 255))
    glyph.putalpha(al)
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(glyph, (off, off))
    return out


def bg_plate(size, bg_rgb):
    return Image.new("RGBA", (size, size), bg_rgb + (255,))


def write_adaptive_xml():
    xml = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
"""
    d = os.path.join(RES, "mipmap-anydpi-v26")
    os.makedirs(d, exist_ok=True)
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        with open(os.path.join(d, name), "w", encoding="utf-8") as f:
            f.write(xml)


def write_bg_vector(bg_hex):
    bg = f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- 아이콘 원본 배경색 실측 {bg_hex} -->
    <path android:pathData="M0,0h108v108h-108z" android:fillColor="{bg_hex}" />
</vector>
"""
    dd = os.path.join(RES, "drawable")
    os.makedirs(dd, exist_ok=True)
    with open(os.path.join(dd, "ic_launcher_background.xml"), "w", encoding="utf-8") as f:
        f.write(bg)


def main():
    src = load_src()
    bg_rgb = sample_bg(src)
    bg_hex = "#%02X%02X%02X" % bg_rgb
    print("sampled bg", bg_hex)

    densities = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
    for name, scale in densities.items():
        folder = os.path.join(RES, f"mipmap-{name}")
        os.makedirs(folder, exist_ok=True)
        legacy_size = int(round(48 * scale))
        fg_size = int(round(ADAPTIVE_CANVAS_DP * scale))
        make_full_icon(src, legacy_size, "rounded").save(os.path.join(folder, "ic_launcher.png"), optimize=True)
        make_full_icon(src, legacy_size, "circle").save(os.path.join(folder, "ic_launcher_round.png"), optimize=True)
        make_foreground(src, fg_size).save(os.path.join(folder, "ic_launcher_foreground.png"), optimize=True)
        make_monochrome(src, fg_size).save(os.path.join(folder, "ic_launcher_monochrome.png"), optimize=True)

    write_adaptive_xml()
    write_bg_vector(bg_hex)

    # Play 스토어 512 아이콘 — 512×512 RGB(투명 없음), 원본 전체를 그대로 축소
    os.makedirs(OUT_STORE, exist_ok=True)
    icon512 = src.resize((512, 512), Image.LANCZOS).convert("RGB")
    icon512.save(os.path.join(OUT_STORE, "icon-512.png"), optimize=True)
    docs_icon = os.path.join(ROOT, "docs", "icon-512.png")
    if os.path.isdir(os.path.dirname(docs_icon)):
        icon512.save(docs_icon, optimize=True)

    # 미리보기(원형·라운드·모노크롬)
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    fg432 = make_foreground(src, 432)
    mono432 = make_monochrome(src, 432)
    comp = Image.alpha_composite(bg_plate(432, bg_rgb), fg432)
    for kind in ("circle", "rounded"):
        m = rounded_mask(432, kind=kind)
        out = Image.new("RGBA", (432, 432), (242, 244, 246, 255))
        out.paste(comp, (0, 0), m)
        out.save(os.path.join(PREVIEW_DIR, f"preview_{kind}.png"))
    out = Image.new("RGBA", (432, 432), (24, 24, 28, 255))
    tint = Image.new("RGBA", (432, 432), (255, 220, 205, 255))
    tint.putalpha(mono432.split()[3])
    Image.alpha_composite(out, tint).save(os.path.join(PREVIEW_DIR, "preview_monochrome.png"))
    print("icons done")


if __name__ == "__main__":
    main()
