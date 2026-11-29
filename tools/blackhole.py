"""BLACKHOLE (legendary, SHADE, floats). A lightless core wrapped in nested shells, three accretion rings of glowing slabs that orbit it,
bright polar jets, and a glowing event-horizon rim facing forward. Same DSL as dragons2.py. Authoring px: x sideways, y UP, z FORWARD."""
import math


def build(P, L, species):
    D = []; d = D.append
    cy = 30                                                   # centre height: it hovers about two blocks up
    d(P("body", 0, cy - 9, 0, 18, 18, 18, "void", feat=("veins",)))
    d(P("shellA", 0, cy - 12, 0, 22, 24, 22, "shell", parent="body", role="sway", phase=0.0, feat=("bands",)))
    d(P("shellB", 0, cy - 14, 0, 14, 28, 14, "shell2", parent="body", role="sway", phase=1.6, feat=("veins",)))
    d(P("horizon", 0, cy - 7, 11.2, 14, 14, 1, "rim", parent="body", feat=("glowface",)))       # the lit rim of the hole, facing forward
    d(P("horizonCore", 0, cy - 5, 11.8, 10, 10, 1, "void", parent="body"))
    # polar jets
    for i, (y, h, w) in enumerate(((cy + 13, 10, 3), (cy + 22, 8, 2), (cy + 29, 6, 1))):
        d(P(f"jetU{i}", 0, y, 0, w, h, w, "jet", parent="body", role="sway", phase=i * 0.5, feat=("glow",)))
    for i, (y, h, w) in enumerate(((cy - 24, 10, 3), (cy - 33, 8, 2), (cy - 40, 6, 1))):
        d(P(f"jetD{i}", 0, y, 0, w, h, w, "jet", parent="body", role="sway", phase=i * 0.5 + 0.8, feat=("glow",)))
    # three accretion rings: each is a pivot part (orbit role) carrying 12 slabs on a circle
    for ring, (rad, y, size, n, col) in enumerate(((20, cy, 4, 12, "disk"), (28, cy - 1, 5, 14, "disk2"), (36, cy + 1, 4, 16, "disk3"))):
        piv = f"ring{ring}"
        d(P(piv, 0, y, 0, 1, 1, 1, "disk", role="orbit", phase=ring * 0.9))
        for k in range(n):
            a = math.radians(k * 360.0 / n)
            d(P(f"{piv}s{k}", rad * math.cos(a), y + (0.6 if k % 2 else 0), rad * math.sin(a), size, 1, size, col if k % 3 else "rim",
                parent=piv, off=(-size / 2, 0, -size / 2), rot=(0, -k * 360.0 / n, 0), feat=("glow",) if k % 3 == 0 else ()))
    species("blackhole", 256, 220,
            dict(void="#07040f", shell="#1a0f33", shell2="#2c1857", rim="#ffb347", jet="#8fd0ff", disk="#ff7a2e", disk2="#c23bff", disk3="#4ad8ff",
                 glow="#ffe9b0", skin="#07040f", accent="#ffb347", eye="#ffe9b0", bone="#d8c8ff", spot="#ffb347"), D,
            shiny_override=dict(rim="#7affc8", jet="#ff8fd0", disk="#2eff9a", disk2="#ffd23b", disk3="#ff4a8a", glow="#e0ffe8", accent="#7affc8", eye="#e0ffe8", spot="#7affc8"))
