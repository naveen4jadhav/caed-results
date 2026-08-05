"""Render equation/matrix PNGs used to replace the ASCII math on
slides 28, 29, 32, 42, 43, 44, 50 and the formula-sheet slide 54.

All images use matplotlib mathtext with the CM font set (Times-compatible),
so subscripts / superscripts / fractions / integrals render as real math.
Matrix brackets are drawn manually because mathtext does not implement
\\begin{bmatrix}."""
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle, FancyBboxPatch
import os

OUT = os.path.dirname(os.path.abspath(__file__)) + "/figs"
os.makedirs(OUT, exist_ok=True)

plt.rcParams.update({
    "font.family": "serif",
    "font.serif": ["Liberation Serif", "DejaVu Serif", "Times New Roman"],
    "mathtext.fontset": "cm",
})

BLACK  = "black"
NAVY   = "#1F4E79"
MAROON = "#961414"
CREAM  = "#FFF7DC"
LIGHT  = "#E9F1F9"


def _save(fig, name, pad=0.15):
    fig.savefig(f"{OUT}/{name}.png", dpi=250, bbox_inches='tight',
                facecolor='white', pad_inches=pad)
    plt.close(fig)


def render_math(text, name, fontsize=28, figsize=(7, 1.8), color=BLACK, pad=0.15):
    fig, ax = plt.subplots(figsize=figsize)
    ax.axis('off')
    ax.text(0.5, 0.5, text, ha='center', va='center', fontsize=fontsize,
            color=color, transform=ax.transAxes)
    _save(fig, name, pad=pad)


def draw_matrix(ax, cx, cy, rows, fs=20, col_w=0.9, row_h=0.6, color=BLACK,
                highlight_rc=None, highlight_color=MAROON):
    """Draw a bracketed matrix centered at (cx, cy).
    Returns x-coord of the right bracket so the caller can chain."""
    nrows = len(rows); ncols = len(rows[0])
    total_w = col_w * ncols; total_h = row_h * nrows
    x0 = cx - total_w / 2; y0 = cy - total_h / 2
    xL = x0 - 0.10; xR = x0 + total_w + 0.10
    br = 0.18
    ax.plot([xL, xL], [y0, y0 + total_h], color=color, lw=2)
    ax.plot([xL, xL + br], [y0, y0], color=color, lw=2)
    ax.plot([xL, xL + br], [y0 + total_h, y0 + total_h], color=color, lw=2)
    ax.plot([xR, xR], [y0, y0 + total_h], color=color, lw=2)
    ax.plot([xR, xR - br], [y0, y0], color=color, lw=2)
    ax.plot([xR, xR - br], [y0 + total_h, y0 + total_h], color=color, lw=2)
    for r, row in enumerate(rows):
        for c, val in enumerate(row):
            xt = x0 + col_w * (c + 0.5)
            yt = y0 + total_h - row_h * (r + 0.5)
            col = highlight_color if (highlight_rc and (r, c) in highlight_rc) else color
            ax.text(xt, yt, val, ha='center', va='center', fontsize=fs, color=col)
    return xR


# ---------------------------------------------------------------- slide 28
def eq_28_strain2d():
    render_math(
        r"$\varepsilon_x = \dfrac{\partial u}{\partial x}"
        r"\qquad\qquad"
        r"\varepsilon_y = \dfrac{\partial v}{\partial y}"
        r"\qquad\qquad"
        r"\gamma_{xy} = \dfrac{\partial u}{\partial y} + \dfrac{\partial v}{\partial x}$",
        "eq_28_strain2d", fontsize=30, figsize=(12, 2.2))


# ---------------------------------------------------------------- slide 29
def eq_29_strain3d():
    fig, ax = plt.subplots(figsize=(12, 4.2))
    ax.set_xlim(0, 12); ax.set_ylim(0, 4.2); ax.axis('off')
    ax.text(3.0, 3.75, "Normal strains", ha='center',
            color='white', fontweight='bold', fontsize=18,
            bbox=dict(facecolor=NAVY, edgecolor=NAVY, pad=8, boxstyle='round,pad=0.3'))
    ax.text(9.0, 3.75, "Shear strains", ha='center',
            color='white', fontweight='bold', fontsize=18,
            bbox=dict(facecolor=NAVY, edgecolor=NAVY, pad=8, boxstyle='round,pad=0.3'))
    normal = [
        r"$\varepsilon_x = \dfrac{\partial u}{\partial x}$",
        r"$\varepsilon_y = \dfrac{\partial v}{\partial y}$",
        r"$\varepsilon_z = \dfrac{\partial w}{\partial z}$",
    ]
    shear = [
        r"$\gamma_{xy} = \dfrac{\partial u}{\partial y} + \dfrac{\partial v}{\partial x}$",
        r"$\gamma_{yz} = \dfrac{\partial v}{\partial z} + \dfrac{\partial w}{\partial y}$",
        r"$\gamma_{zx} = \dfrac{\partial w}{\partial x} + \dfrac{\partial u}{\partial z}$",
    ]
    for i, (n, s) in enumerate(zip(normal, shear)):
        y = 2.75 - i * 0.95
        ax.text(3.0, y, n, ha='center', va='center', fontsize=24)
        ax.text(9.0, y, s, ha='center', va='center', fontsize=24)
    ax.plot([6.0, 6.0], [0.4, 3.4], color='gray', lw=0.9, ls='--')
    _save(fig, "eq_29_strain3d")


# ---------------------------------------------------------------- slide 32
def eq_32_dmatrix():
    fig, ax = plt.subplots(figsize=(12, 4.2))
    ax.set_xlim(0, 12); ax.set_ylim(0, 4.2); ax.axis('off')
    ax.text(2.4, 2.1,
            r"$D  =  \dfrac{E}{(1+\nu)(1-2\nu)} \; \times$",
            ha='center', va='center', fontsize=22)
    rows = [
        [r"$1{-}\nu$", r"$\nu$", r"$\nu$", "0", "0", "0"],
        [r"$\nu$", r"$1{-}\nu$", r"$\nu$", "0", "0", "0"],
        [r"$\nu$", r"$\nu$", r"$1{-}\nu$", "0", "0", "0"],
        ["0", "0", "0", r"$\frac{1{-}2\nu}{2}$", "0", "0"],
        ["0", "0", "0", "0", r"$\frac{1{-}2\nu}{2}$", "0"],
        ["0", "0", "0", "0", "0", r"$\frac{1{-}2\nu}{2}$"],
    ]
    draw_matrix(ax, 7.9, 2.1, rows, fs=15, col_w=0.75, row_h=0.55)
    _save(fig, "eq_32_dmatrix")


# ---------------------------------------------------------------- slide 42
def eq_42_k1():
    fig, ax = plt.subplots(figsize=(6.5, 2.4))
    ax.set_xlim(0, 6.5); ax.set_ylim(0, 2.4); ax.axis('off')
    ax.text(1.2, 1.2, r"$k^{(1)} = 200 \; \times$", ha='center', va='center', fontsize=26)
    draw_matrix(ax, 3.9, 1.2, [["1", r"$-1$"], [r"$-1$", "1"]], fs=24, col_w=0.75, row_h=0.7)
    ax.text(5.6, 1.2, "N/mm", ha='center', va='center', fontsize=18, color=NAVY)
    _save(fig, "eq_42_k1")


def eq_42_k2():
    fig, ax = plt.subplots(figsize=(6.5, 2.4))
    ax.set_xlim(0, 6.5); ax.set_ylim(0, 2.4); ax.axis('off')
    ax.text(1.2, 1.2, r"$k^{(2)} = 300 \; \times$", ha='center', va='center', fontsize=26)
    draw_matrix(ax, 3.9, 1.2, [["1", r"$-1$"], [r"$-1$", "1"]], fs=24, col_w=0.75, row_h=0.7)
    ax.text(5.6, 1.2, "N/mm", ha='center', va='center', fontsize=18, color=NAVY)
    _save(fig, "eq_42_k2")


# ---------------------------------------------------------------- slide 43
def eq_43_globalK():
    fig, ax = plt.subplots(figsize=(10, 3.5))
    ax.set_xlim(0, 10); ax.set_ylim(0, 3.5); ax.axis('off')
    ax.text(1.4, 1.75, r"$K = $", ha='center', va='center', fontsize=32)
    draw_matrix(ax, 5.4, 1.75, [
        ["200", r"$-200$", "0"],
        [r"$-200$", "500", r"$-300$"],
        ["0", r"$-300$", "300"],
    ], fs=22, col_w=1.35, row_h=0.75, highlight_rc={(1, 1)})
    ax.text(8.9, 1.75, "N/mm", ha='center', va='center', fontsize=20, color=NAVY)
    ax.text(5.4, 0.35, "shared-node (2,2) term = 200 + 300",
            ha='center', va='center', fontsize=14, color=MAROON, style='italic')
    _save(fig, "eq_43_globalK")


# ---------------------------------------------------------------- slide 44
def eq_44_F():
    render_math(r"$F \;=\; \sum_{e} f^{(e)}$", "eq_44_F",
                fontsize=44, figsize=(6.5, 2.2))


# ---------------------------------------------------------------- slide 50
def eq_50_system():
    fig, ax = plt.subplots(figsize=(12.5, 3.2))
    ax.set_xlim(0, 12.5); ax.set_ylim(0, 3.2); ax.axis('off')
    K = [
        [r"$200{+}10^{8}$", r"$-200$", "0"],
        [r"$-200$", "500", r"$-300$"],
        ["0", r"$-300$", "300"],
    ]
    xR1 = draw_matrix(ax, 2.9, 1.6, K, fs=15, col_w=1.5, row_h=0.72)
    Q = [[r"$Q_1$"], [r"$Q_2$"], [r"$Q_3$"]]
    xR2 = draw_matrix(ax, xR1 + 1.05, 1.6, Q, fs=20, col_w=1.0, row_h=0.72)
    ax.text(xR2 + 0.42, 1.6, "=", fontsize=30, ha='center', va='center')
    F = [[r"$0$"], [r"$0$"], [r"$600$"]]
    draw_matrix(ax, xR2 + 1.62, 1.6, F, fs=20, col_w=1.0, row_h=0.72)
    _save(fig, "eq_50_system")


def eq_50_solve():
    fig, ax = plt.subplots(figsize=(6, 3))
    ax.set_xlim(0, 6); ax.set_ylim(0, 3); ax.axis('off')
    ax.text(3, 2.5, r"$Q_1 \approx 6 \times 10^{-6}$ mm $\approx 0$",
            ha='center', va='center', fontsize=22, color=NAVY)
    ax.text(3, 1.55, r"$Q_2 \approx 3.0$ mm",
            ha='center', va='center', fontsize=22, color=NAVY)
    ax.text(3, 0.6, r"$Q_3 \approx 5.0$ mm",
            ha='center', va='center', fontsize=22, color=NAVY)
    _save(fig, "eq_50_solve")


def eq_50_reaction():
    fig, ax = plt.subplots(figsize=(6, 3))
    ax.set_xlim(0, 6); ax.set_ylim(0, 3); ax.axis('off')
    ax.text(3, 2.4, "Reaction at node 1",
            ha='center', va='center', fontsize=20, color=MAROON, fontweight='bold')
    ax.text(3, 1.5, r"$R_1 \;\approx\; -C\,(Q_1 - 0)$",
            ha='center', va='center', fontsize=22, color=BLACK)
    ax.text(3, 0.55, r"$R_1 \;\approx\; -600$ N",
            ha='center', va='center', fontsize=24, color=MAROON, fontweight='bold')
    _save(fig, "eq_50_reaction")


# ---------------------------------------------------------------- slide 54
# One big formula-sheet image with 11 rows, {concept} on left, {formula} on right.
def formula_sheet():
    rows = [
        ("Bar stiffness",           r"$k \;=\; \dfrac{A E}{L}$"),
        ("Bar strain",              r"$\varepsilon \;=\; \dfrac{du}{dx} \;=\; \dfrac{u_2 - u_1}{L}$"),
        ("Shape functions",         r"$N_1 = \dfrac{1-\xi}{2}, \quad N_2 = \dfrac{1+\xi}{2}$"),
        ("Strain-displacement $B$", r"$B \;=\; \dfrac{1}{L}\;\left[\,-1 \;\;\; +1\,\right]$"),
        ("Element stiffness",       r"$k \;=\; \int B^{T} D B \; dV \;=\; \dfrac{AE}{L}\left[\,^{+1}_{-1}\;^{-1}_{+1}\,\right]$"),
        ("Hooke, 1-D",              r"$\sigma \;=\; E \, \varepsilon$"),
        ("Plane stress $D$",        r"$D \;=\; \dfrac{E}{1-\nu^{2}} \times$   $[\,1,\ \nu,\ 0\,;\ \nu,\ 1,\ 0\,;\ 0,\ 0,\ (1-\nu)/2\,]$"),
        (r"Lamé constants",         r"$\lambda = \dfrac{E\nu}{(1+\nu)(1-2\nu)}, \quad \mu = \dfrac{E}{2(1+\nu)}$"),
        ("Global system",           r"$K \, Q \;=\; F$"),
        ("Penalty modification",    r"$K_{ii} \;\leftarrow\; K_{ii} + C, \quad F_{i} \;\leftarrow\; F_{i} + C \cdot a$"),
        ("Penalty reaction",        r"$R_{i} \;=\; -\,C\,(\,Q_{i} - a\,)$"),
    ]
    n = len(rows)
    row_h = 0.78
    fig_h = n * row_h + 0.3
    fig, ax = plt.subplots(figsize=(13, fig_h))
    ax.set_xlim(0, 13); ax.set_ylim(0, fig_h); ax.axis('off')

    # column header strip
    ax.add_patch(Rectangle((0, fig_h - 0.6), 13, 0.6, facecolor=NAVY, edgecolor='none'))
    ax.text(2.0, fig_h - 0.3, "Concept", ha='center', va='center',
            fontsize=17, color='white', fontweight='bold')
    ax.text(8.5, fig_h - 0.3, "Formula", ha='center', va='center',
            fontsize=17, color='white', fontweight='bold')

    for i, (label, tex) in enumerate(rows):
        y_top = fig_h - 0.6 - i * row_h
        y_ctr = y_top - row_h / 2
        # zebra background
        if i % 2 == 0:
            ax.add_patch(Rectangle((0, y_top - row_h), 13, row_h,
                                    facecolor=LIGHT, edgecolor='none'))
        # divider between concept and formula
        ax.plot([4.0, 4.0], [y_top - row_h, y_top], color='#B0BEC5', lw=0.5)
        ax.text(2.0, y_ctr, label, ha='center', va='center',
                fontsize=15, color=MAROON, fontweight='bold')
        ax.text(8.5, y_ctr, tex, ha='center', va='center',
                fontsize=17, color=BLACK)

    # outer border
    ax.add_patch(Rectangle((0, 0), 13, fig_h, fill=False, edgecolor=NAVY, lw=1.4))
    _save(fig, "eq_54_formula_sheet", pad=0.05)


if __name__ == "__main__":
    for fn in [
        eq_28_strain2d, eq_29_strain3d, eq_32_dmatrix,
        eq_42_k1, eq_42_k2, eq_43_globalK,
        eq_44_F,
        eq_50_system, eq_50_solve, eq_50_reaction,
        formula_sheet,
    ]:
        fn()
        print("wrote", fn.__name__)
    print("all equation images generated in", OUT)
