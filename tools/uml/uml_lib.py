"""Tiny UML drawing helpers on top of matplotlib (no external UML tool needed)."""
import math
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle, Ellipse, Polygon, Circle, FancyBboxPatch

INK = "#0F172A"
PRIMARY = "#4338CA"
SOFT = "#EEF2FF"
GREY = "#64748B"
LH = 0.29


def canvas(w, h, title=None):
    fig = plt.figure(figsize=(w, h), dpi=100)
    ax = fig.add_axes([0, 0, 1, 1])
    ax.set_xlim(0, w)
    ax.set_ylim(0, h)
    ax.set_aspect("equal")
    ax.axis("off")
    if title:
        ax.text(w / 2, h - 0.5, title, ha="center", va="center", fontsize=20, fontweight="bold", color=INK)
    return fig, ax


def save(fig, path):
    fig.savefig(path, dpi=100, facecolor="white")
    plt.close(fig)


# ---------------------------------------------------------------- class boxes
def cls(ax, x, top, w, name, attrs=(), meths=(), stereo=None, abstract=False, fill=SOFT, edge=PRIMARY):
    hh = 0.62 + (0.3 if stereo else 0)
    ha = 0.2 + LH * len(attrs) if attrs else 0.28
    hm = 0.2 + LH * len(meths) if meths else 0.28
    h = hh + ha + hm
    y = top - h
    ax.add_patch(Rectangle((x, y), w, h, fc="white", ec=edge, lw=1.7, zorder=3))
    ax.add_patch(Rectangle((x, top - hh), w, hh, fc=fill, ec=edge, lw=1.7, zorder=3))
    ax.plot([x, x + w], [top - hh - ha] * 2, color=edge, lw=1.3, zorder=4)
    if stereo:
        ax.text(x + w / 2, top - 0.2, "«%s»" % stereo, ha="center", va="center", fontsize=9.5, color=GREY, zorder=5)
        ax.text(x + w / 2, top - hh + 0.28, name, ha="center", va="center", fontsize=12.5, fontweight="bold",
                style="italic" if abstract else "normal", color=INK, zorder=5)
    else:
        ax.text(x + w / 2, top - hh / 2, name, ha="center", va="center", fontsize=12.5, fontweight="bold",
                style="italic" if abstract else "normal", color=INK, zorder=5)
    for i, a in enumerate(attrs):
        ax.text(x + 0.14, top - hh - 0.1 - LH * (i + 0.5), a, ha="left", va="center", fontsize=9.6, color=INK, zorder=5, family="DejaVu Sans")
    for i, m in enumerate(meths):
        ax.text(x + 0.14, top - hh - ha - 0.1 - LH * (i + 0.5), m, ha="left", va="center", fontsize=9.6, color=INK, zorder=5,
                style="italic" if "{abstract}" in m else "normal")
    return dict(x=x, y=y, w=w, h=h, top=top, cx=x + w / 2, cy=y + h / 2)


def anchor(b, side, f=0.5):
    if side == "t":
        return (b["x"] + b["w"] * f, b["y"] + b["h"])
    if side == "b":
        return (b["x"] + b["w"] * f, b["y"])
    if side == "l":
        return (b["x"], b["y"] + b["h"] * f)
    return (b["x"] + b["w"], b["y"] + b["h"] * f)


# ---------------------------------------------------------------- lines and heads
def _unit(p, q):
    dx, dy = q[0] - p[0], q[1] - p[1]
    d = math.hypot(dx, dy) or 1
    return dx / d, dy / d


def _head_tri(ax, tip, d, size=0.34, fill="white"):
    n = (-d[1], d[0])
    base = (tip[0] - d[0] * size, tip[1] - d[1] * size)
    pts = [tip, (base[0] + n[0] * size * 0.55, base[1] + n[1] * size * 0.55), (base[0] - n[0] * size * 0.55, base[1] - n[1] * size * 0.55)]
    ax.add_patch(Polygon(pts, closed=True, fc=fill, ec=INK, lw=1.4, zorder=6))
    return base


def _head_diamond(ax, tip, d, size=0.42, fill="white"):
    n = (-d[1], d[0])
    mid = (tip[0] - d[0] * size / 2, tip[1] - d[1] * size / 2)
    end = (tip[0] - d[0] * size, tip[1] - d[1] * size)
    pts = [tip, (mid[0] + n[0] * size * 0.3, mid[1] + n[1] * size * 0.3), end, (mid[0] - n[0] * size * 0.3, mid[1] - n[1] * size * 0.3)]
    ax.add_patch(Polygon(pts, closed=True, fc=fill, ec=INK, lw=1.4, zorder=6))
    return end


def _head_open(ax, tip, d, size=0.3):
    n = (-d[1], d[0])
    base = (tip[0] - d[0] * size, tip[1] - d[1] * size)
    for s in (1, -1):
        ax.plot([tip[0], base[0] + s * n[0] * size * 0.5], [tip[1], base[1] + s * n[1] * size * 0.5], color=INK, lw=1.4, zorder=6)


def rel(ax, pts, kind, dashed=None, color=INK):
    """kind: inherit, realize, assoc, agg, comp, dep, plain"""
    pts = list(pts)
    if dashed is None:
        dashed = kind in ("realize", "dep")
    ls = (0, (5, 3)) if dashed else "-"
    end_d = _unit(pts[-2], pts[-1])
    if kind in ("inherit", "realize"):
        pts[-1] = _head_tri(ax, pts[-1], end_d)
    if kind in ("agg", "comp"):
        sd = _unit(pts[1], pts[0])
        pts[0] = _head_diamond(ax, pts[0], sd, fill="white" if kind == "agg" else INK)
    xs, ys = [p[0] for p in pts], [p[1] for p in pts]
    ax.plot(xs, ys, color=color, lw=1.4, ls=ls, zorder=2, solid_capstyle="round")
    if kind in ("assoc", "dep"):
        _head_open(ax, (xs[-1], ys[-1]), end_d)


def elbow_v(a, b):
    """vertical-first elbow from point a to point b"""
    ym = (a[1] + b[1]) / 2
    return [a, (a[0], ym), (b[0], ym), b]


def elbow_h(a, b):
    xm = (a[0] + b[0]) / 2
    return [a, (xm, a[1]), (xm, b[1]), b]


def label(ax, x, y, text, size=10, color=INK, ha="center", style="normal", weight="normal", bg=True):
    ax.text(x, y, text, ha=ha, va="center", fontsize=size, color=color, style=style, fontweight=weight, zorder=8,
            bbox=dict(fc="white", ec="none", pad=1.2) if bg else None)


def stick(ax, x, y, name, s=1.0, color=INK):
    ax.add_patch(Circle((x, y + 1.35 * s), 0.27 * s, fc="white", ec=color, lw=2, zorder=5))
    ax.plot([x, x], [y + 1.08 * s, y + 0.4 * s], color=color, lw=2, zorder=5)
    ax.plot([x - 0.5 * s, x + 0.5 * s], [y + 0.88 * s, y + 0.88 * s], color=color, lw=2, zorder=5)
    ax.plot([x, x - 0.4 * s], [y + 0.4 * s, y - 0.1 * s], color=color, lw=2, zorder=5)
    ax.plot([x, x + 0.4 * s], [y + 0.4 * s, y - 0.1 * s], color=color, lw=2, zorder=5)
    ax.text(x, y - 0.45 * s, name, ha="center", va="center", fontsize=12.5, fontweight="bold", color=INK, zorder=5)


def rounded(ax, cx, cy, w, h, text, fill="#EEF2FF", edge=PRIMARY, size=11, bold=False, r=0.25):
    ax.add_patch(FancyBboxPatch((cx - w / 2 + r, cy - h / 2 + r), w - 2 * r, h - 2 * r, boxstyle="round,pad=%f,rounding_size=%f" % (r, r),
                                fc=fill, ec=edge, lw=1.6, zorder=3))
    ax.text(cx, cy, text, ha="center", va="center", fontsize=size, color=INK, fontweight="bold" if bold else "normal", zorder=5)


def arrow(ax, p, q, text=None, dashed=False, size=10, off=(0, 0.18)):
    d = _unit(p, q)
    ax.plot([p[0], q[0] - d[0] * 0.05], [p[1], q[1] - d[1] * 0.05], color=INK, lw=1.5, ls=(0, (5, 3)) if dashed else "-", zorder=2)
    _head_open(ax, q, d, 0.28)
    if text:
        label(ax, (p[0] + q[0]) / 2 + off[0], (p[1] + q[1]) / 2 + off[1], text, size=size)
