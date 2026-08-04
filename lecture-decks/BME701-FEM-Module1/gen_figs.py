"""Generate all figures for BME701 Module 1 deck as PNGs (200+ dpi, serif labels)."""
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyArrowPatch, FancyBboxPatch, Circle, Rectangle, Polygon, Arc
from matplotlib.lines import Line2D
import numpy as np
import os

OUT = os.path.dirname(os.path.abspath(__file__)) + "/figs"
os.makedirs(OUT, exist_ok=True)

# Serif font family so figures match slide text
plt.rcParams.update({
    "font.family": "serif",
    "font.serif": ["Liberation Serif", "DejaVu Serif", "Times New Roman"],
    "font.size": 11,
    "mathtext.fontset": "cm",
    "axes.linewidth": 1.2,
})

NAVY = "#1F4E79"
MAROON = "#961414"
BLACK = "#000000"
GREY = "#555555"
LIGHT = "#E9F1F9"
GOLD = "#B8860B"
GREEN = "#0B6E4F"


def save(fig, name):
    fig.savefig(f"{OUT}/{name}.png", dpi=220, bbox_inches="tight", facecolor="white")
    plt.close(fig)


# ------------------------------------------------------------------
# Fig 1 — FEM process flowchart
# ------------------------------------------------------------------
def fig_flowchart():
    fig, ax = plt.subplots(figsize=(10, 5.2))
    ax.set_xlim(0, 10); ax.set_ylim(0, 5.6); ax.axis('off')

    def box(x, y, w, h, text, fc=LIGHT, ec=NAVY, fs=11, bold=True):
        ax.add_patch(FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.05,rounding_size=0.08",
                                    linewidth=1.4, facecolor=fc, edgecolor=ec))
        ax.text(x + w/2, y + h/2, text, ha='center', va='center', fontsize=fs,
                fontweight='bold' if bold else 'normal', color=NAVY if bold else BLACK)

    def arrow(x1, y1, x2, y2):
        ax.annotate('', xy=(x2, y2), xytext=(x1, y1),
                    arrowprops=dict(arrowstyle='-|>', color=NAVY, lw=1.6))

    # Three phase headers
    ax.text(1.7, 5.25, "PRE-PROCESSING", ha='center', color=MAROON, fontweight='bold', fontsize=12)
    ax.text(5.0, 5.25, "SOLUTION", ha='center', color=MAROON, fontweight='bold', fontsize=12)
    ax.text(8.3, 5.25, "POST-PROCESSING", ha='center', color=MAROON, fontweight='bold', fontsize=12)

    # Pre-processing sub steps
    box(0.35, 3.9, 2.7, 0.7, "Define geometry & material")
    box(0.35, 3.0, 2.7, 0.7, "Discretize into elements")
    box(0.35, 2.1, 2.7, 0.7, "Apply loads & BCs")
    arrow(1.7, 3.9, 1.7, 3.7)
    arrow(1.7, 3.0, 1.7, 2.8)

    # Solution
    box(3.65, 3.9, 2.7, 0.7, "Element stiffness [k]")
    box(3.65, 3.0, 2.7, 0.7, "Assemble global [K]")
    box(3.65, 2.1, 2.7, 0.7, "Solve KQ = F")
    arrow(5.0, 3.9, 5.0, 3.7); arrow(5.0, 3.0, 5.0, 2.8)

    # Post
    box(6.95, 3.9, 2.7, 0.7, "Nodal displacements Q")
    box(6.95, 3.0, 2.7, 0.7, "Element stress & strain")
    box(6.95, 2.1, 2.7, 0.7, "Plot / interpret results")
    arrow(8.3, 3.9, 8.3, 3.7); arrow(8.3, 3.0, 8.3, 2.8)

    # inter-phase arrows
    arrow(3.05, 2.45, 3.65, 2.45)
    arrow(6.35, 2.45, 6.95, 2.45)

    # bottom summary bar
    box(1.5, 0.6, 7.0, 0.9, "Physical Problem  →  Mathematical Model  →  FEM Approximation  →  Engineering Answer",
        fc="#FFF7DC", ec=MAROON, fs=11)
    ax.set_title("Fig. 1.1 — General steps of the Finite Element Method",
                 color=NAVY, fontweight='bold', fontsize=13, pad=4)
    save(fig, "fig01_flowchart")


# ------------------------------------------------------------------
# Fig 2 — Continuum vs discretized bracket
# ------------------------------------------------------------------
def fig_bracket():
    fig, axes = plt.subplots(1, 2, figsize=(10, 4.2))

    for ax in axes:
        ax.set_xlim(-0.2, 4.2); ax.set_ylim(-0.2, 4.2); ax.set_aspect('equal'); ax.axis('off')

    # L-shaped bracket coordinates
    bracket = np.array([[0, 0], [4, 0], [4, 1.2], [1.2, 1.2], [1.2, 4], [0, 4], [0, 0]])

    # left: continuous body
    ax = axes[0]
    ax.add_patch(Polygon(bracket, closed=True, fc=LIGHT, ec=NAVY, lw=2))
    # fixed support hatching on left edge
    for y in np.linspace(0.1, 3.9, 12):
        ax.plot([-0.2, 0], [y, y - 0.15], color=BLACK, lw=1)
    ax.plot([0, 0], [0, 4], color=BLACK, lw=2)
    # load arrow at right
    ax.annotate('', xy=(4.0, 0.6), xytext=(4.7, 0.6),
                arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=2))
    ax.text(4.75, 0.6, "P", color=MAROON, fontsize=14, fontweight='bold', va='center')
    ax.set_title("(a) Continuum body", color=NAVY, fontweight='bold', fontsize=12)

    # right: discretized with triangular mesh
    ax = axes[1]
    ax.add_patch(Polygon(bracket, closed=True, fc='white', ec=NAVY, lw=2))
    for y in np.linspace(0.1, 3.9, 12):
        ax.plot([-0.2, 0], [y, y - 0.15], color=BLACK, lw=1)
    ax.plot([0, 0], [0, 4], color=BLACK, lw=2)
    # simple triangular mesh
    nodes_x = [0, 0.6, 1.2, 1.8, 2.4, 3.0, 3.6, 4.0]
    for x in [0.6, 1.2]:
        for y in np.arange(0, 4.01, 0.6):
            if x <= 1.2 and y <= 4:
                ax.plot([0, x], [y, y], color=NAVY, lw=0.7)
    # grid-based mesh in flange + web
    def mesh_region(x0, x1, y0, y1, step):
        xs = np.arange(x0, x1 + 0.001, step)
        ys = np.arange(y0, y1 + 0.001, step)
        for x in xs: ax.plot([x, x], [y0, y1], color=NAVY, lw=0.7)
        for y in ys: ax.plot([x0, x1], [y, y], color=NAVY, lw=0.7)
        for i in range(len(xs) - 1):
            for j in range(len(ys) - 1):
                ax.plot([xs[i], xs[i+1]], [ys[j], ys[j+1]], color=NAVY, lw=0.6)
    mesh_region(0, 4, 0, 1.2, 0.4)
    mesh_region(0, 1.2, 1.2, 4, 0.4)
    ax.annotate('', xy=(4.0, 0.6), xytext=(4.7, 0.6),
                arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=2))
    ax.text(4.75, 0.6, "P", color=MAROON, fontsize=14, fontweight='bold', va='center')
    ax.set_title("(b) Discretized body (triangular mesh)", color=NAVY, fontweight='bold', fontsize=12)

    fig.suptitle("Fig. 1.2 — Continuum body vs. finite element discretization",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig02_bracket")


# ------------------------------------------------------------------
# Fig 3 — Applications icon panel
# ------------------------------------------------------------------
def fig_applications():
    fig, ax = plt.subplots(figsize=(10, 5))
    ax.set_xlim(0, 10); ax.set_ylim(0, 5); ax.axis('off')

    def panel(cx, cy, title, drawfn):
        ax.add_patch(FancyBboxPatch((cx - 1.4, cy - 1.5), 2.8, 3.0,
                                    boxstyle="round,pad=0.04,rounding_size=0.08",
                                    fc="white", ec=NAVY, lw=1.4))
        drawfn(cx, cy + 0.25)
        ax.text(cx, cy - 1.25, title, ha='center', color=NAVY, fontweight='bold', fontsize=11)

    def d_struct(x, y):
        # cantilever with deformed shape
        ax.plot([x - 1.1, x - 1.1], [y - 0.6, y + 0.6], color=BLACK, lw=2)
        for yy in np.linspace(y - 0.55, y + 0.55, 5):
            ax.plot([x - 1.25, x - 1.1], [yy, yy - 0.1], color=BLACK, lw=1)
        ax.plot([x - 1.1, x + 1.0], [y + 0.15, y + 0.15], color=NAVY, lw=2)
        xs = np.linspace(x - 1.1, x + 1.0, 40)
        ys = y + 0.15 - 0.6 * ((xs - (x - 1.1)) / 2.1)**2
        ax.plot(xs, ys, color=MAROON, lw=1.5, ls='--')
        ax.annotate('', xy=(x + 1.0, y - 0.45), xytext=(x + 1.0, y + 0.15),
                    arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=1.6))

    def d_therm(x, y):
        for i, c in enumerate([MAROON, "#E86A33", GOLD, "#7CB1D1", NAVY]):
            ax.add_patch(Rectangle((x - 1.1 + i * 0.44, y - 0.5), 0.44, 1.0, fc=c, ec='none'))
        ax.add_patch(Rectangle((x - 1.1, y - 0.5), 2.2, 1.0, fill=False, ec=BLACK, lw=1.2))
        ax.text(x - 1.05, y - 0.75, "hot", fontsize=9, color=MAROON)
        ax.text(x + 0.85, y - 0.75, "cold", fontsize=9, color=NAVY)

    def d_fluid(x, y):
        for yy, off in zip(np.linspace(y - 0.5, y + 0.5, 4), [0, 0.15, 0, 0.15]):
            xs = np.linspace(x - 1.1, x + 1.0, 60)
            ys = yy + 0.05 * np.sin((xs - x) * 6 + off)
            ax.plot(xs, ys, color=NAVY, lw=1.2)
            ax.annotate('', xy=(x + 1.05, yy), xytext=(x + 0.85, yy),
                        arrowprops=dict(arrowstyle='-|>', color=NAVY, lw=1.2))

    def d_crash(x, y):
        ax.add_patch(FancyBboxPatch((x - 1.1, y - 0.3), 1.5, 0.6,
                                    boxstyle="round,pad=0.02,rounding_size=0.06",
                                    fc=LIGHT, ec=NAVY, lw=1.2))
        ax.add_patch(Circle((x - 0.75, y - 0.35), 0.13, fc=BLACK))
        ax.add_patch(Circle((x - 0.05, y - 0.35), 0.13, fc=BLACK))
        # wall
        ax.plot([x + 0.85, x + 0.85], [y - 0.6, y + 0.6], color=BLACK, lw=3)
        for i in range(4):
            ax.plot([x + 0.85, x + 1.0], [y - 0.4 + i * 0.3, y - 0.5 + i * 0.3], color=BLACK, lw=1)
        # impact lines
        for a in [-0.25, 0, 0.25]:
            ax.plot([x + 0.5, x + 0.75], [y + a, y + a], color=MAROON, lw=1.5)

    def d_vibr(x, y):
        xs = np.linspace(x - 1.0, x + 1.0, 200)
        ys = y + 0.4 * np.sin((xs - x) * 6) * np.exp(-0.7 * np.abs(xs - x))
        ax.plot(xs, ys, color=MAROON, lw=1.8)
        ax.plot([x - 1.0, x + 1.0], [y, y], color=GREY, lw=0.6, ls=':')
        ax.annotate('', xy=(x + 1.1, y), xytext=(x - 1.1, y),
                    arrowprops=dict(arrowstyle='->', color=BLACK, lw=1))

    panel(1.6, 3.5, "Structural / Stress", d_struct)
    panel(5.0, 3.5, "Heat Transfer", d_therm)
    panel(8.4, 3.5, "Fluid Flow (CFD)", d_fluid)
    panel(3.3, 1.4, "Crash / Impact", d_crash)
    panel(6.7, 1.4, "Vibration / Dynamics", d_vibr)

    ax.set_title("Fig. 1.3 — Engineering applications of FEA",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig03_applications")


# ------------------------------------------------------------------
# Fig 4 — Element shapes
# ------------------------------------------------------------------
def fig_elements():
    fig, ax = plt.subplots(figsize=(10, 4.8))
    ax.set_xlim(0, 10); ax.set_ylim(0, 4.5); ax.set_aspect('equal'); ax.axis('off')

    def label(x, y, txt):
        ax.text(x, y, txt, ha='center', fontsize=10, color=NAVY, fontweight='bold')

    # 1D line
    ax.plot([0.6, 2.2], [3.6, 3.6], color=NAVY, lw=2.4)
    ax.add_patch(Circle((0.6, 3.6), 0.06, fc=MAROON, ec=MAROON))
    ax.add_patch(Circle((2.2, 3.6), 0.06, fc=MAROON, ec=MAROON))
    ax.text(0.6, 3.85, "1", ha='center', fontsize=9, color=MAROON)
    ax.text(2.2, 3.85, "2", ha='center', fontsize=9, color=MAROON)
    label(1.4, 3.2, "1D Line — 2 nodes")

    # 2D triangle
    tri = np.array([[3.4, 2.9], [5.0, 2.9], [4.2, 4.15], [3.4, 2.9]])
    ax.add_patch(Polygon(tri[:-1], closed=True, fill=False, ec=NAVY, lw=2))
    for i, (x, y) in enumerate(tri[:-1]):
        ax.add_patch(Circle((x, y), 0.07, fc=MAROON))
        ax.text(x + 0.1, y + 0.1, str(i + 1), color=MAROON, fontsize=9)
    label(4.2, 2.55, "Triangle — 3 nodes")

    # 2D quad
    quad = np.array([[6.0, 3.0], [7.6, 3.0], [7.6, 4.1], [6.0, 4.1]])
    ax.add_patch(Polygon(quad, closed=True, fill=False, ec=NAVY, lw=2))
    for i, (x, y) in enumerate(quad):
        ax.add_patch(Circle((x, y), 0.07, fc=MAROON))
    ax.text(6.0, 4.25, "1", color=MAROON, fontsize=9)
    ax.text(7.6, 4.25, "2", color=MAROON, fontsize=9)
    ax.text(7.6, 2.75, "3", color=MAROON, fontsize=9)
    ax.text(6.0, 2.75, "4", color=MAROON, fontsize=9)
    label(6.8, 2.55, "Quadrilateral — 4 nodes")

    # 3D tetrahedron
    tet = np.array([[1.3, 0.4], [2.9, 0.4], [2.1, 1.2], [2.0, 2.0]])
    edges = [(0,1),(1,2),(2,0),(0,3),(1,3),(2,3)]
    for i,j in edges:
        ax.plot([tet[i,0], tet[j,0]], [tet[i,1], tet[j,1]], color=NAVY, lw=1.6)
    for i,(x,y) in enumerate(tet):
        ax.add_patch(Circle((x,y),0.07,fc=MAROON))
    label(2.1, 0.05, "Tetrahedron — 4 nodes")

    # 3D hexahedron
    hx = np.array([[5.5,0.4],[7.1,0.4],[7.7,1.0],[6.1,1.0],
                   [5.5,1.5],[7.1,1.5],[7.7,2.1],[6.1,2.1]])
    hxE = [(0,1),(1,2),(2,3),(3,0),(4,5),(5,6),(6,7),(7,4),(0,4),(1,5),(2,6),(3,7)]
    for i,j in hxE:
        ax.plot([hx[i,0], hx[j,0]], [hx[i,1], hx[j,1]], color=NAVY, lw=1.4)
    for x,y in hx:
        ax.add_patch(Circle((x,y),0.06,fc=MAROON))
    label(6.6, 0.05, "Hexahedron — 8 nodes")

    ax.text(0.6, 4.3, "1-D", color=MAROON, fontsize=12, fontweight='bold')
    ax.text(3.4, 4.3, "2-D", color=MAROON, fontsize=12, fontweight='bold')
    ax.text(5.5, 2.35, "3-D", color=MAROON, fontsize=12, fontweight='bold')

    ax.set_title("Fig. 1.4 — Common finite element shapes",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig04_elements")


# ------------------------------------------------------------------
# Fig 5 — Stepped bar discretized
# ------------------------------------------------------------------
def fig_stepped_bar():
    fig, ax = plt.subplots(figsize=(10, 3.6))
    ax.set_xlim(0, 10); ax.set_ylim(0, 3.4); ax.set_aspect('equal'); ax.axis('off')

    # three stepped segments of decreasing area
    heights = [1.6, 1.15, 0.75]  # areas represented visually
    lengths = [2.4, 2.2, 2.0]
    x = 1.0
    xs = [x]
    for L, h in zip(lengths, heights):
        y0 = 1.7 - h/2
        ax.add_patch(Rectangle((x, y0), L, h, fill=False, ec=NAVY, lw=1.8))
        x += L
        xs.append(x)

    # fixed wall
    ax.plot([1.0, 1.0], [0.4, 3.0], color=BLACK, lw=2)
    for y in np.linspace(0.4, 2.9, 12):
        ax.plot([0.75, 1.0], [y, y - 0.2], color=BLACK, lw=1)

    # load at right
    ax.annotate('', xy=(xs[-1] + 0.9, 1.7), xytext=(xs[-1], 1.7),
                arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=2.2))
    ax.text(xs[-1] + 1.0, 1.7, "P", color=MAROON, fontsize=14, fontweight='bold', va='center')

    # node markers with global numbers
    node_ys = [1.7, 1.7, 1.7, 1.7]
    for i, xn in enumerate(xs):
        ax.add_patch(Circle((xn, node_ys[i]), 0.09, fc=MAROON, ec=MAROON, zorder=5))
        ax.text(xn, node_ys[i] + 0.35, f"{i+1}", ha='center', color=MAROON,
                fontsize=12, fontweight='bold')

    # element labels
    for i, (x0, x1) in enumerate(zip(xs[:-1], xs[1:])):
        ax.text((x0 + x1)/2, 0.55, f"Element ({i+1})", ha='center', color=NAVY,
                fontsize=12, fontweight='bold')
        ax.text((x0 + x1)/2, 0.15, r"$A_%d, E_%d, L_%d$" % (i+1, i+1, i+1), ha='center', fontsize=10)

    ax.text(0.75, 3.15, "Fixed", fontsize=10, color=BLACK, fontweight='bold')

    ax.set_title("Fig. 1.5 — Stepped bar discretized into three 1-D elements",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig05_stepped_bar")


# ------------------------------------------------------------------
# Fig 6 — Local vs global node numbering
# ------------------------------------------------------------------
def fig_local_global():
    fig, ax = plt.subplots(figsize=(9.5, 3.4))
    ax.set_xlim(0, 9.5); ax.set_ylim(0, 3.4); ax.set_aspect('equal'); ax.axis('off')

    # Global mesh: three bar elements
    y0 = 2.4
    xs = [0.7, 2.5, 4.3, 6.1]
    for x0, x1 in zip(xs[:-1], xs[1:]):
        ax.plot([x0, x1], [y0, y0], color=NAVY, lw=2.4)
    for i, x in enumerate(xs):
        ax.add_patch(Circle((x, y0), 0.09, fc=MAROON))
        ax.text(x, y0 + 0.25, f"{i+1}", ha='center', color=MAROON, fontweight='bold', fontsize=11)
    ax.text(3.4, 3.0, "Global node numbering", color=NAVY, fontweight='bold', fontsize=12, ha='center')
    # highlight element 2
    ax.add_patch(Rectangle((2.35, y0 - 0.35), 2.10, 0.7, fill=False, ec=MAROON, lw=1.3, ls='--'))
    ax.text(3.4, y0 - 0.55, "Element 2", color=MAROON, fontsize=10, ha='center')

    # zoom of element 2 with local numbering
    ax.annotate('', xy=(7.5, 1.2), xytext=(3.4, 1.9),
                arrowprops=dict(arrowstyle='-|>', color=GREY, lw=1))
    yL = 1.0
    ax.plot([7.0, 8.9], [yL, yL], color=NAVY, lw=2.4)
    ax.add_patch(Circle((7.0, yL), 0.11, fc=MAROON))
    ax.add_patch(Circle((8.9, yL), 0.11, fc=MAROON))
    ax.text(7.0, yL + 0.3, "1", ha='center', color=MAROON, fontweight='bold', fontsize=12)
    ax.text(8.9, yL + 0.3, "2", ha='center', color=MAROON, fontweight='bold', fontsize=12)
    ax.text(7.0, yL - 0.42, "(global 2)", ha='center', fontsize=10, color=NAVY)
    ax.text(8.9, yL - 0.42, "(global 3)", ha='center', fontsize=10, color=NAVY)
    ax.text(7.95, 1.55, "Local node numbering", ha='center', color=NAVY, fontweight='bold', fontsize=11)

    ax.set_title("Fig. 1.6 — Local vs global node numbering for a bar element",
                 color=NAVY, fontweight='bold', fontsize=12)
    save(fig, "fig06_local_global")


# ------------------------------------------------------------------
# Fig 7 — Node resequencing & bandwidth
# ------------------------------------------------------------------
def fig_bandwidth():
    fig, axes = plt.subplots(1, 4, figsize=(11, 3.2))
    for ax in axes: ax.set_aspect('equal'); ax.axis('off')

    # Simple 3x3 grid mesh, 12 nodes numbered two ways
    def draw_mesh(ax, numbering, title):
        pts = {}
        idx = 1
        # Fixed geometry: 4 columns x 3 rows
        coords = []
        for r in range(3):
            for c in range(4):
                coords.append((c, 2 - r))
        # numbering scheme
        if numbering == "bad":
            order = [1, 5, 9, 2, 6, 10, 3, 7, 11, 4, 8, 12]
        else:
            order = list(range(1, 13))
        for i, (x, y) in enumerate(coords):
            pts[i] = (x, y, order[i])
        # draw edges
        for r in range(3):
            for c in range(4):
                i = r * 4 + c
                if c < 3: ax.plot([pts[i][0], pts[i+1][0]], [pts[i][1], pts[i+1][1]], color=NAVY, lw=1.2)
                if r < 2: ax.plot([pts[i][0], pts[i+4][0]], [pts[i][1], pts[i+4][1]], color=NAVY, lw=1.2)
        for x, y, n in pts.values():
            ax.add_patch(Circle((x, y), 0.14, fc="white", ec=MAROON, lw=1.4, zorder=5))
            ax.text(x, y, str(n), ha='center', va='center', fontsize=8, color=MAROON, zorder=6)
        ax.set_xlim(-0.6, 3.6); ax.set_ylim(-0.6, 2.6)
        ax.set_title(title, color=NAVY, fontweight='bold', fontsize=10)
        return pts

    def draw_sparsity(ax, pts, title, hb):
        n = 12
        # bandwidth = max |i-j| for connected nodes +1
        M = np.zeros((n, n))
        # connectivity from mesh
        for r in range(3):
            for c in range(4):
                i = r*4 + c
                for di, dj in [(0,1),(0,-1),(1,0),(-1,0)]:
                    rr, cc = r+di, c+dj
                    if 0 <= rr < 3 and 0 <= cc < 4:
                        j = rr*4 + cc
                        M[pts[i][2]-1, pts[j][2]-1] = 1
                M[pts[i][2]-1, pts[i][2]-1] = 1
        ax.imshow(M, cmap='Blues', vmin=0, vmax=1)
        # bandwidth annotation
        ax.set_title(f"{title}\nhalf-bandwidth = {hb}", color=NAVY, fontweight='bold', fontsize=10)
        ax.set_xticks([]); ax.set_yticks([])
        ax.axis('on'); ax.set_frame_on(True)
        # draw diagonals
        for k in [-hb, hb]:
            xs = np.arange(0, n)
            ys = xs + k
            m = (ys >= 0) & (ys < n)
            ax.plot(xs[m] + 0.5, ys[m] + 0.5, color=MAROON, lw=1.2, ls='--')

    pts_bad = draw_mesh(axes[0], "bad", "(a) Poor numbering")
    draw_sparsity(axes[1], pts_bad, "Global K pattern", hb=8)

    pts_good = draw_mesh(axes[2], "good", "(c) Good numbering")
    draw_sparsity(axes[3], pts_good, "Global K pattern", hb=4)

    fig.suptitle("Fig. 1.7 — Node resequencing reduces half-bandwidth of [K]",
                 color=NAVY, fontweight='bold', fontsize=13, y=1.02)
    save(fig, "fig07_bandwidth")


# ------------------------------------------------------------------
# Fig 8 — Spring analogy
# ------------------------------------------------------------------
def fig_spring():
    fig, axes = plt.subplots(1, 2, figsize=(10, 3.6))
    ax = axes[0]
    ax.set_xlim(0, 8); ax.set_ylim(0, 3); ax.axis('off'); ax.set_aspect('equal')
    # wall
    ax.plot([0.5, 0.5], [0.5, 2.5], color=BLACK, lw=2)
    for y in np.linspace(0.6, 2.4, 9):
        ax.plot([0.25, 0.5], [y, y - 0.15], color=BLACK, lw=1)
    # spring
    xs = np.linspace(0.5, 5.0, 200)
    ys = 1.5 + 0.2 * np.sin((xs - 0.5) * 12)
    ax.plot(xs, ys, color=NAVY, lw=1.6)
    ax.plot([5.0, 6.0], [1.5, 1.5], color=NAVY, lw=1.6)
    # mass
    ax.add_patch(Rectangle((6.0, 1.0), 1.0, 1.0, fc=LIGHT, ec=NAVY, lw=1.8))
    # force arrow
    ax.annotate('', xy=(7.8, 1.5), xytext=(7.0, 1.5),
                arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=2.2))
    ax.text(7.85, 1.5, "F", color=MAROON, fontsize=14, fontweight='bold', va='center')
    # displacement arrow
    ax.annotate('', xy=(6.7, 0.6), xytext=(6.0, 0.6),
                arrowprops=dict(arrowstyle='->', color=GREEN, lw=1.4))
    ax.text(6.35, 0.35, "x", color=GREEN, fontsize=12, va='center', ha='center')
    ax.text(2.8, 2.4, "stiffness k", color=NAVY, fontsize=12, fontweight='bold', ha='center')
    ax.set_title("(a) Spring: F = k · x", color=NAVY, fontweight='bold', fontsize=12)

    # right: force-deflection line
    ax = axes[1]
    xs = np.linspace(0, 5, 50)
    ax.plot(xs, 1.4 * xs, color=NAVY, lw=2.2)
    ax.set_xlabel("Displacement  x", fontsize=11)
    ax.set_ylabel("Force  F", fontsize=11)
    ax.set_title("(b) Linear force–deflection", color=NAVY, fontweight='bold', fontsize=12)
    ax.set_xlim(0, 5); ax.set_ylim(0, 8)
    ax.text(3.2, 3.5, "slope = k", color=MAROON, fontsize=12, fontweight='bold', rotation=35)
    ax.grid(True, alpha=0.3)

    fig.suptitle("Fig. 1.8 — Spring analogy for stiffness",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig08_spring")


# ------------------------------------------------------------------
# Fig 9 — 1D bar element
# ------------------------------------------------------------------
def fig_bar_element():
    fig, ax = plt.subplots(figsize=(10, 3.6))
    ax.set_xlim(0, 10); ax.set_ylim(0, 3.4); ax.set_aspect('equal'); ax.axis('off')

    y0 = 1.7
    x1, x2 = 1.6, 8.4
    ax.add_patch(Rectangle((x1, y0 - 0.35), x2 - x1, 0.7, fc=LIGHT, ec=NAVY, lw=1.8))

    # nodes
    for xn, i in [(x1, 1), (x2, 2)]:
        ax.add_patch(Circle((xn, y0), 0.1, fc=MAROON, ec=MAROON, zorder=6))
        ax.text(xn, y0 + 0.55, f"{i}", ha='center', color=MAROON, fontsize=14, fontweight='bold')

    # displacement arrows (right)
    for xn, i in [(x1, 1), (x2, 2)]:
        ax.annotate('', xy=(xn + 0.9, y0 - 0.9), xytext=(xn, y0 - 0.9),
                    arrowprops=dict(arrowstyle='-|>', color=GREEN, lw=1.6))
        ax.text(xn + 0.45, y0 - 1.15, f"$q_{i}$", color=GREEN, ha='center', fontsize=13)

    # force arrows
    for xn, i in [(x1, 1), (x2, 2)]:
        ax.annotate('', xy=(xn + 0.9, y0 + 1.15), xytext=(xn, y0 + 1.15),
                    arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=1.8))
        ax.text(xn + 0.45, y0 + 1.35, f"$f_{i}$", color=MAROON, ha='center', fontsize=13)

    # length dimension
    ax.annotate('', xy=(x2, y0 - 0.5), xytext=(x1, y0 - 0.5),
                arrowprops=dict(arrowstyle='<->', color=BLACK, lw=1.2))
    ax.text((x1 + x2)/2, y0 - 0.35, "L", ha='center', fontsize=13, fontweight='bold')
    # A, E
    ax.text((x1 + x2)/2, y0, "A, E", ha='center', fontsize=13, fontweight='bold', color=NAVY)

    ax.set_title("Fig. 1.9 — 1-D bar element:  A, E, L,  nodal DOFs $q_1, q_2$  and forces $f_1, f_2$",
                 color=NAVY, fontweight='bold', fontsize=12)
    save(fig, "fig09_bar_element")


# ------------------------------------------------------------------
# Fig 10 — 3D stress cube
# ------------------------------------------------------------------
def fig_stress_cube():
    from mpl_toolkits.mplot3d import Axes3D  # noqa
    fig = plt.figure(figsize=(7, 5.5))
    ax = fig.add_subplot(111, projection='3d')

    # cube vertices
    r = [-1, 1]
    verts = np.array([[x, y, z] for x in r for y in r for z in r])
    edges = [(0,1),(0,2),(0,4),(1,3),(1,5),(2,3),(2,6),(3,7),(4,5),(4,6),(5,7),(6,7)]
    for i,j in edges:
        ax.plot(*zip(verts[i], verts[j]), color=NAVY, lw=1.4)

    def arrow(a, b, color, lw=1.6):
        ax.quiver(a[0], a[1], a[2], b[0]-a[0], b[1]-a[1], b[2]-a[2],
                  color=color, lw=lw, arrow_length_ratio=0.18)

    # normal stresses
    arrow((1, 0, 0), (2, 0, 0), MAROON, 2)
    ax.text(2.15, 0, 0, r"$\sigma_x$", color=MAROON, fontsize=14)
    arrow((0, 1, 0), (0, 2, 0), MAROON, 2)
    ax.text(0, 2.15, 0, r"$\sigma_y$", color=MAROON, fontsize=14)
    arrow((0, 0, 1), (0, 0, 2), MAROON, 2)
    ax.text(0, 0, 2.15, r"$\sigma_z$", color=MAROON, fontsize=14)

    # shear stresses on +x face (in y and z)
    arrow((1, 0, 0), (1, 1, 0), GREEN, 1.4)
    ax.text(1.05, 1.1, 0.05, r"$\tau_{xy}$", color=GREEN, fontsize=12)
    arrow((1, 0, 0), (1, 0, 1), GREEN, 1.4)
    ax.text(1.05, 0.05, 1.1, r"$\tau_{xz}$", color=GREEN, fontsize=12)
    arrow((0, 1, 0), (0, 1, 1), GREEN, 1.4)
    ax.text(0.05, 1.05, 1.1, r"$\tau_{yz}$", color=GREEN, fontsize=12)

    ax.set_xlim(-1.5, 2.5); ax.set_ylim(-1.5, 2.5); ax.set_zlim(-1.5, 2.5)
    ax.set_box_aspect([1, 1, 1])
    ax.grid(False)
    ax.set_xticks([]); ax.set_yticks([]); ax.set_zticks([])
    ax.set_axis_off()
    ax.view_init(elev=20, azim=30)
    ax.set_title("Fig. 1.11 — 3-D stress state on a differential element",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig10_stress_cube")


# ------------------------------------------------------------------
# Fig 11 — 2D deformation element
# ------------------------------------------------------------------
def fig_deformation():
    fig, ax = plt.subplots(figsize=(9, 4.4))
    ax.set_xlim(-0.5, 8); ax.set_ylim(-0.5, 4); ax.set_aspect('equal'); ax.axis('off')

    # original rectangle
    orig = np.array([[0.3, 0.3], [2.8, 0.3], [2.8, 2.8], [0.3, 2.8], [0.3, 0.3]])
    ax.plot(orig[:, 0], orig[:, 1], color=NAVY, lw=1.8, ls='--')

    # deformed (sheared+stretched) shape
    ux, uy = 0.7, 0.3
    def def_pt(x, y):
        u = ux + 0.15 * x
        v = uy + 0.15 * y + 0.35 * x
        return (x + u, y + v)
    dp = np.array([def_pt(x, y) for x, y in orig])
    ax.plot(dp[:, 0], dp[:, 1], color=MAROON, lw=2.2)

    # labels
    ax.text(1.6, 1.5, "original", color=NAVY, fontsize=11, style='italic')
    ax.text(4.6, 3.0, "deformed", color=MAROON, fontsize=11, style='italic')

    # u, v arrows
    p = orig[3]
    dp3 = def_pt(*p)
    ax.annotate('', xy=(dp3[0], p[1]), xytext=p, arrowprops=dict(arrowstyle='-|>', color=GREEN, lw=1.4))
    ax.text((p[0] + dp3[0])/2, p[1] - 0.25, "u", color=GREEN, fontsize=13, ha='center', fontweight='bold')
    ax.annotate('', xy=(dp3[0], dp3[1]), xytext=(dp3[0], p[1]),
                arrowprops=dict(arrowstyle='-|>', color=GREEN, lw=1.4))
    ax.text(dp3[0] + 0.15, (p[1] + dp3[1])/2, "v", color=GREEN, fontsize=13, va='center', fontweight='bold')

    # shear angle indication at bottom-right of deformed
    theta_arc = Arc((dp[0,0], dp[0,1]), 0.9, 0.9, angle=0, theta1=15, theta2=60, color=GOLD, lw=1.4)
    ax.add_patch(theta_arc)
    ax.text(dp[0,0] + 0.6, dp[0,1] + 0.15, r"$\gamma_{xy}$", color=GOLD, fontsize=13)

    # strain expressions
    ax.text(5.0, 1.2,
            r"$\varepsilon_x = \dfrac{\partial u}{\partial x}$" + "\n\n" +
            r"$\varepsilon_y = \dfrac{\partial v}{\partial y}$" + "\n\n" +
            r"$\gamma_{xy} = \dfrac{\partial u}{\partial y} + \dfrac{\partial v}{\partial x}$",
            fontsize=13, color=BLACK, va='center')

    ax.set_title("Fig. 1.12 — Deformation of a 2-D element: normal and shear strains",
                 color=NAVY, fontweight='bold', fontsize=12)
    save(fig, "fig11_deformation")


# ------------------------------------------------------------------
# Fig 12 — Plane stress vs plane strain
# ------------------------------------------------------------------
def fig_plane():
    fig, axes = plt.subplots(1, 2, figsize=(10, 4.4))

    ax = axes[0]
    ax.set_xlim(0, 6); ax.set_ylim(0, 4); ax.axis('off'); ax.set_aspect('equal')
    # thin plate with in-plane load
    ax.add_patch(Rectangle((0.7, 0.7), 4.0, 2.4, fc=LIGHT, ec=NAVY, lw=1.8))
    # thickness indicator
    ax.add_patch(Polygon([(4.7, 0.7), (5.2, 0.9), (5.2, 3.3), (4.7, 3.1)],
                         closed=True, fc="#CFDEEB", ec=NAVY, lw=1.4))
    ax.text(5.0, 1.9, "t (thin)", color=NAVY, fontsize=10, rotation=-70)
    # load arrows
    for y in np.linspace(1.0, 2.8, 4):
        ax.annotate('', xy=(0.4, y), xytext=(0, y), arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=1.6))
        ax.annotate('', xy=(5.0, y), xytext=(4.7, y), arrowprops=dict(arrowstyle='<-', color=MAROON, lw=1.6))
    ax.text(2.7, 3.55, "In-plane load, no load through thickness",
            ha='center', fontsize=10, color=BLACK)
    ax.text(2.7, 0.35, r"$\sigma_z = \tau_{xz} = \tau_{yz} = 0$",
            ha='center', fontsize=12, color=MAROON, fontweight='bold')
    ax.set_title("(a) Plane stress — thin plate", color=NAVY, fontweight='bold', fontsize=12)

    ax = axes[1]
    ax.set_xlim(0, 6); ax.set_ylim(0, 4); ax.axis('off'); ax.set_aspect('equal')
    # long dam cross-section
    dam = np.array([[1.0, 0.7], [4.5, 0.7], [3.5, 3.3], [1.8, 3.3]])
    ax.add_patch(Polygon(dam, closed=True, fc=LIGHT, ec=NAVY, lw=1.8))
    for y in np.linspace(1.0, 3.0, 5):
        ax.annotate('', xy=(1.0, y), xytext=(0.4, y), arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=1.4))
    ax.text(2.7, 3.55, "Very long body, cross-section identical",
            ha='center', fontsize=10, color=BLACK)
    ax.text(2.7, 0.35, r"$\varepsilon_z = \gamma_{xz} = \gamma_{yz} = 0$",
            ha='center', fontsize=12, color=MAROON, fontweight='bold')
    ax.set_title("(b) Plane strain — long body (dam / pipe)", color=NAVY, fontweight='bold', fontsize=12)

    fig.suptitle("Fig. 1.13 — Plane stress vs plane strain assumptions",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig12_plane")


# ------------------------------------------------------------------
# Fig 13 — Stress–strain curve
# ------------------------------------------------------------------
def fig_stressstrain():
    fig, ax = plt.subplots(figsize=(8, 4.5))
    eps = np.linspace(0, 0.09, 200)
    # elastic then yield then hardening
    sig = np.where(eps <= 0.02, 200 * (eps / 0.02),
                   200 + 60 * (1 - np.exp(-(eps - 0.02) * 40)))
    ax.plot(eps, sig, color=NAVY, lw=2.4)
    # elastic slope reference
    ax.plot([0, 0.028], [0, 200/0.02 * 0.028], color=MAROON, lw=1.4, ls='--')
    ax.text(0.010, 155, "slope = E", color=MAROON, fontsize=12, fontweight='bold', rotation=68)
    ax.axvline(0.02, color=GREY, ls=':', lw=1)
    ax.plot(0.02, 200, 'o', color=MAROON, ms=8)
    ax.text(0.022, 205, "Yield point", color=MAROON, fontsize=11, fontweight='bold')
    ax.text(0.005, 40, "Elastic\nregion", color=NAVY, fontsize=11)
    ax.text(0.05, 220, "Plastic region", color=BLACK, fontsize=11)
    ax.set_xlabel("Strain  ε", fontsize=12)
    ax.set_ylabel("Stress  σ", fontsize=12)
    ax.set_xlim(0, 0.09); ax.set_ylim(0, 280)
    ax.grid(True, alpha=0.3)
    ax.set_title("Fig. 1.14 — Uniaxial stress–strain curve (Hooke's-law region)",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig13_stressstrain")


# ------------------------------------------------------------------
# Fig 14 — Assembly diagram (two elements → 3x3 global)
# ------------------------------------------------------------------
def _matrix_render(ax, cx, cy, rows, fs=14, color=BLACK, highlight_rc=None, highlight_color=MAROON,
                   col_w=0.62, row_h=0.42):
    """Draw a matrix at (cx, cy) with brackets. rows is a list of list of strings."""
    nrows = len(rows); ncols = len(rows[0])
    total_w = col_w * ncols
    total_h = row_h * nrows
    x0 = cx - total_w / 2
    y0 = cy - total_h / 2
    # bracket lines
    br_x = 0.16
    ax.plot([x0 - 0.05, x0 - 0.05], [y0, y0 + total_h], color=color, lw=1.6)
    ax.plot([x0 - 0.05, x0 - 0.05 + br_x], [y0, y0], color=color, lw=1.6)
    ax.plot([x0 - 0.05, x0 - 0.05 + br_x], [y0 + total_h, y0 + total_h], color=color, lw=1.6)
    xR = x0 + total_w + 0.05
    ax.plot([xR, xR], [y0, y0 + total_h], color=color, lw=1.6)
    ax.plot([xR, xR - br_x], [y0, y0], color=color, lw=1.6)
    ax.plot([xR, xR - br_x], [y0 + total_h, y0 + total_h], color=color, lw=1.6)
    for r, row in enumerate(rows):
        for c, val in enumerate(row):
            xt = x0 + col_w * (c + 0.5)
            yt = y0 + total_h - row_h * (r + 0.5)
            col = highlight_color if (highlight_rc and (r, c) in highlight_rc) else color
            weight = 'bold' if (highlight_rc and (r, c) in highlight_rc) else 'normal'
            ax.text(xt, yt, val, ha='center', va='center', fontsize=fs, color=col, fontweight=weight)
            if highlight_rc and (r, c) in highlight_rc:
                ax.add_patch(Rectangle((xt - col_w/2 + 0.04, yt - row_h/2 + 0.04),
                                       col_w - 0.08, row_h - 0.08,
                                       fill=False, ec=highlight_color, lw=1.4))


def fig_assembly():
    fig, ax = plt.subplots(figsize=(11, 5.0))
    ax.set_xlim(0, 11); ax.set_ylim(0, 5.0); ax.axis('off')

    ax.text(1.7, 4.6, r"$k^{(1)} = \dfrac{A_1 E_1}{L_1}$", fontsize=13, color=NAVY,
            fontweight='bold', ha='center')
    _matrix_render(ax, 1.7, 2.8, [[r"$k_1$", r"$-k_1$"], [r"$-k_1$", r"$k_1$"]], fs=14)
    ax.text(1.7, 1.55, "Element 1 : nodes 1–2", ha='center', fontsize=10, color=NAVY)

    ax.text(4.4, 4.6, r"$k^{(2)} = \dfrac{A_2 E_2}{L_2}$", fontsize=13, color=NAVY,
            fontweight='bold', ha='center')
    _matrix_render(ax, 4.4, 2.8, [[r"$k_2$", r"$-k_2$"], [r"$-k_2$", r"$k_2$"]], fs=14)
    ax.text(4.4, 1.55, "Element 2 : nodes 2–3", ha='center', fontsize=10, color=NAVY)

    ax.annotate('', xy=(6.6, 2.8), xytext=(5.7, 2.8),
                arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=2))
    ax.text(6.15, 3.15, "assemble", color=MAROON, fontsize=10, ha='center')

    ax.text(8.7, 4.6, "Global stiffness matrix  K  (3 × 3)",
            fontsize=13, color=NAVY, fontweight='bold', ha='center')
    _matrix_render(ax, 8.9, 2.8,
                   [[r"$k_1$",       r"$-k_1$",       "0"],
                    [r"$-k_1$",      r"$k_1+k_2$",    r"$-k_2$"],
                    ["0",            r"$-k_2$",       r"$k_2$"]],
                   fs=13, highlight_rc={(1, 1)}, col_w=1.0, row_h=0.5)
    ax.text(8.7, 1.35, "Shared DOF 2 → boxed overlap term",
            ha='center', fontsize=11, color=MAROON, fontweight='bold')

    fig.suptitle("Fig. 1.15 — Assembly of two element matrices into the global [K]",
                 color=NAVY, fontweight='bold', fontsize=13, y=0.99)
    save(fig, "fig14_assembly")


# ------------------------------------------------------------------
# Fig 15 — Elimination method
# ------------------------------------------------------------------
def fig_elimination():
    fig, ax = plt.subplots(figsize=(11, 4.8))
    ax.set_xlim(0, 11); ax.set_ylim(0, 4.8); ax.axis('off')

    ax.text(2.4, 4.5, "Full system  K Q = F", color=NAVY, fontweight='bold', fontsize=13, ha='center')
    # 3x3 K
    _matrix_render(ax, 1.6, 2.6,
                   [[r"$K_{11}$", r"$K_{12}$", r"$K_{13}$"],
                    [r"$K_{21}$", r"$K_{22}$", r"$K_{23}$"],
                    [r"$K_{31}$", r"$K_{32}$", r"$K_{33}$"]],
                   fs=13)
    _matrix_render(ax, 3.15, 2.6,
                   [[r"$Q_1$"], [r"$Q_2$"], [r"$Q_3$"]], fs=13)
    ax.text(3.75, 2.6, "=", fontsize=15, ha='center', va='center')
    _matrix_render(ax, 4.35, 2.6,
                   [[r"$F_1$"], [r"$F_2$"], [r"$F_3$"]], fs=13)
    # strike row and column for Q1
    ax.plot([0.65, 2.55], [3.28, 3.28], color=MAROON, lw=2.4)
    ax.plot([0.95, 0.95], [1.9, 3.5], color=MAROON, lw=2.4)
    ax.text(0.5, 3.55, r"$Q_1 = 0$", color=MAROON, fontweight='bold', fontsize=12)

    ax.annotate('', xy=(6.9, 2.6), xytext=(5.3, 2.6),
                arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=2))
    ax.text(6.1, 2.95, "delete constrained\nrow & column", ha='center', color=MAROON, fontsize=10)

    ax.text(9.0, 4.5, "Reduced system  (2 × 2)", color=NAVY, fontweight='bold', fontsize=13, ha='center')
    _matrix_render(ax, 8.2, 2.6,
                   [[r"$K_{22}$", r"$K_{23}$"], [r"$K_{32}$", r"$K_{33}$"]], fs=13)
    _matrix_render(ax, 9.3, 2.6, [[r"$Q_2$"], [r"$Q_3$"]], fs=13)
    ax.text(9.85, 2.6, "=", fontsize=15, ha='center', va='center')
    _matrix_render(ax, 10.4, 2.6, [[r"$F_2$"], [r"$F_3$"]], fs=13)
    ax.text(9.0, 1.2, "Solve for  $Q_2, Q_3$  →  back-substitute for reactions",
            ha='center', fontsize=11, color=NAVY)

    fig.suptitle("Fig. 1.16 — Elimination method for essential boundary conditions",
                 color=NAVY, fontweight='bold', fontsize=13, y=1.0)
    save(fig, "fig15_elimination")


# ------------------------------------------------------------------
# Fig 16 — Penalty method
# ------------------------------------------------------------------
def fig_penalty():
    fig, ax = plt.subplots(figsize=(11, 4.4))
    ax.set_xlim(0, 11); ax.set_ylim(0, 4.4); ax.axis('off'); ax.set_aspect('equal')

    # bar
    y0 = 2.2
    ax.add_patch(Rectangle((3.0, y0 - 0.25), 5.5, 0.5, fc=LIGHT, ec=NAVY, lw=1.8))
    # bar nodes
    for xn, i in [(3.0, 1), (5.75, 2), (8.5, 3)]:
        ax.add_patch(Circle((xn, y0), 0.11, fc=MAROON, zorder=6))
        ax.text(xn, y0 + 0.5, str(i), ha='center', color=MAROON, fontweight='bold', fontsize=13)

    # very stiff spring on left, big C label
    xs = np.linspace(0.6, 3.0, 200)
    ys = y0 + 0.16 * np.sin((xs - 0.6) * 24)
    ax.plot(xs, ys, color=GREEN, lw=1.6)
    # wall
    ax.plot([0.4, 0.4], [0.6, 3.8], color=BLACK, lw=2)
    for y in np.linspace(0.6, 3.7, 12):
        ax.plot([0.15, 0.4], [y, y - 0.2], color=BLACK, lw=1)
    ax.text(1.7, y0 + 0.55, "very stiff spring  C", color=GREEN, fontsize=12, fontweight='bold', ha='center')
    ax.text(1.7, y0 - 0.65, "(C  much greater than  K)", color=GREEN, fontsize=11, ha='center')

    # load at right
    ax.annotate('', xy=(9.6, y0), xytext=(8.7, y0), arrowprops=dict(arrowstyle='-|>', color=MAROON, lw=2.2))
    ax.text(9.7, y0, "P", color=MAROON, fontsize=14, fontweight='bold', va='center')

    # modified K
    ax.text(5.5, 0.8, r"Modified $K_{11}\ \leftarrow\ K_{11} + C$"
                     r"      Modified $F_1\ \leftarrow\ F_1 + C\,a$",
            ha='center', fontsize=12, color=MAROON, fontweight='bold')
    ax.text(5.5, 0.35, "(a = prescribed displacement at node 1)",
            ha='center', fontsize=11, color=NAVY)

    fig.suptitle("Fig. 1.17 — Penalty method: very stiff spring C added at the fixed DOF",
                 color=NAVY, fontweight='bold', fontsize=13, y=1.0)
    save(fig, "fig16_penalty")


# ------------------------------------------------------------------
# Fig 17 — Module 1 mind map
# ------------------------------------------------------------------
def fig_mindmap():
    fig, ax = plt.subplots(figsize=(11, 6))
    ax.set_xlim(0, 11); ax.set_ylim(0, 6); ax.axis('off')

    # center
    ax.add_patch(FancyBboxPatch((4.35, 2.6), 2.3, 0.9, boxstyle="round,pad=0.05,rounding_size=0.12",
                                fc=NAVY, ec=NAVY))
    ax.text(5.5, 3.05, "BME701 – Module 1", ha='center', va='center', color='white',
            fontsize=13, fontweight='bold')

    branches = [
        (1.4, 5.0, "1. Introduction & FEM steps"),
        (5.5, 5.4, "2. Engineering applications"),
        (9.6, 5.0, "3. Discretization,\nnodes & elements"),
        (10.2, 3.05, "4. Stiffness & BCs"),
        (9.6, 1.1, "5. Elasticity: stress,\nstrain, D matrix"),
        (5.5, 0.55, "6. Element stiffness [k]"),
        (1.4, 1.1, "7. Assembly &\nglobal K, F"),
        (0.8, 3.05, "8. BC: elimination\nand penalty"),
    ]
    for x, y, txt in branches:
        ax.add_patch(FancyBboxPatch((x - 1.0, y - 0.35), 2.0, 0.75,
                                    boxstyle="round,pad=0.04,rounding_size=0.09",
                                    fc=LIGHT, ec=NAVY, lw=1.2))
        ax.text(x, y, txt, ha='center', va='center', fontsize=10, color=NAVY, fontweight='bold')
        ax.annotate('', xy=(5.5, 3.05), xytext=(x, y),
                    arrowprops=dict(arrowstyle='-', color=MAROON, lw=1.2))

    ax.set_title("Fig. 1.18 — Module 1 mind map",
                 color=NAVY, fontweight='bold', fontsize=13)
    save(fig, "fig17_mindmap")


# ------------------------------------------------------------------
# Fig 18 — Shape functions N1, N2 plot
# ------------------------------------------------------------------
def fig_shapefn():
    fig, ax = plt.subplots(figsize=(8, 4))
    xi = np.linspace(-1, 1, 100)
    N1 = 0.5 * (1 - xi)
    N2 = 0.5 * (1 + xi)
    ax.plot(xi, N1, color=NAVY, lw=2.4, label=r"$N_1 = \dfrac{1-\xi}{2}$")
    ax.plot(xi, N2, color=MAROON, lw=2.4, label=r"$N_2 = \dfrac{1+\xi}{2}$")
    ax.axhline(1, color=GREY, ls=':', lw=1)
    ax.axhline(0, color=GREY, ls=':', lw=1)
    ax.axvline(-1, color=GREY, ls=':', lw=1)
    ax.axvline(1, color=GREY, ls=':', lw=1)
    ax.set_xlabel(r"Natural coordinate  $\xi$", fontsize=12)
    ax.set_ylabel("Shape function value", fontsize=12)
    ax.set_xlim(-1.2, 1.2); ax.set_ylim(-0.1, 1.2)
    ax.legend(fontsize=13, loc='upper center', frameon=True)
    ax.text(-1.03, 1.05, "N₁=1 at node 1", color=NAVY, fontsize=10)
    ax.text(0.5, 1.05, "N₂=1 at node 2", color=MAROON, fontsize=10)
    ax.grid(True, alpha=0.25)
    ax.set_title("Fig. 1.10 — Linear shape functions of the 1-D bar element",
                 color=NAVY, fontweight='bold', fontsize=12)
    save(fig, "fig18_shapefn")


if __name__ == "__main__":
    for fn in [
        fig_flowchart, fig_bracket, fig_applications, fig_elements,
        fig_stepped_bar, fig_local_global, fig_bandwidth, fig_spring,
        fig_bar_element, fig_stress_cube, fig_deformation, fig_plane,
        fig_stressstrain, fig_assembly, fig_elimination, fig_penalty,
        fig_mindmap, fig_shapefn,
    ]:
        fn()
        print("wrote", fn.__name__)
    print("all figures generated in", OUT)
