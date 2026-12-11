from PIL import Image, ImageDraw

SIZE = 256
img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
draw = ImageDraw.Draw(img)

# Rounded Midnight Navy background (#0F172A) with subtle border
draw.rounded_rectangle(
    [(8, 8), (SIZE - 8, SIZE - 8)],
    radius=56,
    fill=(15, 23, 42, 255),
    outline=(139, 92, 246, 180),
    width=4,
)

# Soft Violet ambient halo
draw.ellipse([(34, 34), (222, 222)], fill=(139, 92, 246, 40))

# Crescent Moon (#8B5CF6) created by subtracting an offset circle
moon_layer = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
md = ImageDraw.Draw(moon_layer)
md.ellipse([(48, 48), (204, 204)], fill=(139, 92, 246, 255))
md.ellipse([(88, 36), (226, 174)], fill=(0, 0, 0, 0))
img = Image.alpha_composite(img, moon_layer)
draw = ImageDraw.Draw(img)

# Crisp White Music Note (#F8FAFC)
# Note head
draw.ellipse([(106, 146), (154, 186)], fill=(248, 250, 252, 255))
# Stem
draw.rounded_rectangle([(144, 78), (158, 168)], radius=6, fill=(248, 250, 252, 255))
# Flag / beam
draw.polygon([(146, 78), (196, 66), (196, 94), (146, 106)], fill=(248, 250, 252, 255))

# Warm Amber Star Sparkles (#F59E0B)
def draw_star(cx: int, cy: int, r: int, color: tuple):
    pts = [
        (cx, cy - r),
        (cx + r // 3, cy - r // 3),
        (cx + r, cy),
        (cx + r // 3, cy + r // 3),
        (cx, cy + r),
        (cx - r // 3, cy + r // 3),
        (cx - r, cy),
        (cx - r // 3, cy - r // 3),
    ]
    draw.polygon(pts, fill=color)

draw_star(194, 52, 16, (245, 158, 11, 255))
draw_star(66, 74, 11, (251, 191, 36, 255))

img.save(
    "moontune.ico",
    format="ICO",
    bitmap_format="bmp",
    sizes=[(256, 256), (128, 128), (64, 64), (48, 48), (32, 32), (16, 16)],
)
print("Generated moontune.ico successfully!")
