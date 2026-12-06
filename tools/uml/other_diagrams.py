from uml_lib import *
from matplotlib.patches import Arc
import os, sys

OUT = sys.argv[1]
GREEN = "#DCFCE7"; GEDGE = "#15803D"
AMBER = "#FEF3C7"; AEDGE = "#B45309"
RED = "#FEE2E2"; REDGE = "#B91C1C"


def ell(ax, cx, cy, w, h, text, fill=SOFT, edge=PRIMARY, size=11):
    ax.add_patch(Ellipse((cx, cy), w, h, fc=fill, ec=edge, lw=1.6, zorder=3))
    ax.text(cx, cy, text, ha="center", va="center", fontsize=size, zorder=5, color=INK)


def diamond(ax, cx, cy, w, h, text="", size=10):
    ax.add_patch(Polygon([(cx, cy + h / 2), (cx + w / 2, cy), (cx, cy - h / 2), (cx - w / 2, cy)], closed=True, fc="#FFF7ED", ec="#C2410C", lw=1.6, zorder=3))
    ax.text(cx, cy, text, ha="center", va="center", fontsize=size, zorder=5)


def dot(ax, x, y, r=0.25):
    ax.add_patch(Circle((x, y), r, fc=INK, ec=INK, zorder=4))


def enddot(ax, x, y, r=0.33):
    ax.add_patch(Circle((x, y), r, fc="white", ec=INK, lw=1.8, zorder=4))
    ax.add_patch(Circle((x, y), r * 0.6, fc=INK, ec=INK, zorder=5))


def line(ax, pts, head=True, dashed=False):
    xs, ys = [p[0] for p in pts], [p[1] for p in pts]
    ax.plot(xs, ys, color=INK, lw=1.5, ls=(0, (5, 3)) if dashed else "-", zorder=2)
    if head:
        from uml_lib import _unit, _head_open
        _head_open(ax, pts[-1], _unit(pts[-2], pts[-1]), 0.3)


# ------------------------------------------------------------------ use case
def usecase():
    fig, ax = canvas(26, 19, "Use Case Diagram – Laundry Service Order Management System")
    ax.add_patch(Rectangle((7.0, 0.7), 18.0, 16.6, fc="#FAFAFF", ec=PRIMARY, lw=2, zorder=0))
    ax.text(16, 16.9, "FreshFold LSOMS", ha="center", fontsize=13, fontweight="bold", color=PRIMARY)
    names = ["Login", "View Dashboard", "Manage Customers", "Create Order", "Search / Filter Orders", "Update Order Status",
             "Record Payment", "Cancel Order", "View / Print Bill", "Export Orders (CSV)", "View Price List", "Edit Prices"]
    ys = [15.6 - i * 1.25 for i in range(len(names))]
    X = 13.0
    pos = {}
    for n, y in zip(names, ys):
        admin_only = n == "Edit Prices"
        ell(ax, X, y, 6.2, 0.95, n, fill=RED if admin_only else SOFT, edge=REDGE if admin_only else PRIMARY)
        pos[n] = (X, y)
    ell(ax, 21.3, pos["Create Order"][1], 4.0, 0.95, "Calculate Bill", fill=GREEN, edge=GEDGE)
    ell(ax, 21.3, pos["Manage Customers"][1], 4.0, 0.95, "Validate Input", fill=GREEN, edge=GEDGE)
    stick(ax, 2.5, 9.0, "Counter Staff")
    stick(ax, 2.5, 2.0, "Administrator\n(Sayan Karmakar)")
    ax.text(2.5, 11.3, "(Keya Karmakar)", ha="center", fontsize=10.5, color=GREY)
    sp = (3.4, 10.0)
    for n in names:
        if n == "Edit Prices":
            continue
        x, y = pos[n]
        ax.plot([sp[0], x - 3.1], [sp[1], y], color="#475569", lw=1.0, zorder=1)
    ap = (3.4, 3.2)
    x, y = pos["Edit Prices"]
    ax.plot([ap[0], x - 3.1], [ap[1], y], color="#475569", lw=1.4, zorder=1)
    # generalisation Administrator -> Staff
    rel(ax, [(2.5, 3.9 + 0.0), (2.5, 7.9)], "inherit")
    ax.text(0.5, 6.0, "generalisation:\nAdmin can do\neverything Staff can", fontsize=9.5, color=GREY, style="italic")
    # include arrows
    a = pos["Create Order"]
    arrow(ax, (a[0] + 3.1, a[1]), (19.3, a[1]), "«include»", dashed=True, size=9.5)
    b = pos["Manage Customers"]
    arrow(ax, (b[0] + 3.1, b[1]), (19.3, b[1]), "«include»", dashed=True, size=9.5)
    arrow(ax, (a[0] + 2.4, a[1] + 0.4), (20.2, b[1] - 0.48), None, dashed=True)
    label(ax, 18.6, 12.75, "«include»", 9.5)
    # extend payment from update status
    u = pos["Update Order Status"]; r = pos["Record Payment"]
    ax.text(22.5, 6.2, "Login is required\nfor every use case", fontsize=10, color=GREY, style="italic", ha="center")
    save(fig, os.path.join(OUT, "Use_Case_Diagram.png"))


# ------------------------------------------------------------------ sequence
def sequence():
    fig, ax = canvas(26, 19, "Sequence Diagram – Place a New Order")
    parts = ["Counter Staff", "NewOrderPanel", "OrderService", "CustomerRepository", "Order", "OrderRepository", "orders.txt"]
    xs = [2.0, 5.8, 9.6, 13.4, 17.2, 20.9, 24.2]
    top, bot = 17.3, 0.8
    X = dict(zip(parts, xs))
    for p, x in X.items():
        if p == "Counter Staff":
            ax.text(x, top + 0.25, p, ha="center", fontsize=12, fontweight="bold")
            ax.plot([x, x], [top, bot], color=GREY, lw=1.2, ls=(0, (6, 4)), zorder=1)
            continue
        rounded(ax, x, top + 0.4, 3.2, 0.9, p, size=11.5, bold=True, fill=GREEN if p == "orders.txt" else SOFT, edge=GEDGE if p == "orders.txt" else PRIMARY)
        ax.plot([x, x], [top - 0.05, bot], color=GREY, lw=1.2, ls=(0, (6, 4)), zorder=1)

    def msg(a, b, y, text, dashed=False):
        xa, xb = X[a], X[b]
        d = 1 if xb > xa else -1
        arrow(ax, (xa + 0.05 * d, y), (xb - 0.05 * d, y), None, dashed)
        label(ax, (xa + xb) / 2, y + 0.25, text, size=10)

    def selfmsg(a, y, text):
        x = X[a]
        ax.plot([x, x + 1.0, x + 1.0], [y, y, y - 0.5], color=INK, lw=1.5, zorder=2)
        arrow(ax, (x + 1.0, y - 0.5), (x + 0.05, y - 0.5))
        ax.text(x + 1.2, y - 0.2, text, fontsize=10, va="center")

    y = 16.0
    msg("Counter Staff", "NewOrderPanel", y, "1: select customer, add garments, express / discount"); y -= 0.9
    msg("Counter Staff", "NewOrderPanel", y, "2: click “Create order”"); y -= 0.9
    msg("NewOrderPanel", "OrderService", y, "3: create(customerId, items, dueDate, express, discount, notes)"); y -= 0.9
    msg("OrderService", "CustomerRepository", y, "4: findById(customerId)"); y -= 0.8
    msg("CustomerRepository", "OrderService", y, "5: Customer", True); y -= 0.9
    selfmsg("OrderService", y, "6: validate items, due date"); y -= 0.95
    msg("OrderService", "Order", y, "7: new Order(id, customerId, ...) + addItem()"); y -= 0.8
    msg("Order", "OrderService", y, "8: order", True); y -= 0.7
    y -= 0.45
    ax.add_patch(Rectangle((8.0, y - 1.35), 11.0, 1.9, fc="none", ec=INK, lw=1.3, zorder=2))
    ax.add_patch(Rectangle((8.0, y + 0.55 - 0.45), 1.5, 0.45, fc="#E2E8F0", ec=INK, lw=1.3, zorder=3))
    ax.text(8.75, y + 0.33, "alt", ha="center", va="center", fontsize=10, fontweight="bold")
    ax.text(9.7, y + 0.32, "[advance payment > 0]", fontsize=10, va="center")
    msg("OrderService", "Order", y - 0.55, "9: recordPayment(amount)")
    msg("Order", "OrderService", y - 1.05, "10: updated order", True)
    y -= 2.1
    msg("OrderService", "OrderRepository", y, "11: save(order)"); y -= 0.9
    msg("OrderRepository", "orders.txt", y, "12: persist() – write line"); y -= 0.8
    msg("orders.txt", "OrderRepository", y, "13: done", True); y -= 0.8
    msg("OrderRepository", "OrderService", y, "14: saved", True); y -= 0.9
    msg("OrderService", "NewOrderPanel", y, "15: return Order", True); y -= 0.9
    msg("NewOrderPanel", "Counter Staff", y, "16: success toast + bill preview", True); y -= 1.0
    ax.add_patch(Rectangle((1.0, y - 0.55), 10.2, 1.1, fc="#FEF2F2", ec=REDGE, lw=1.3, zorder=1))
    ax.text(1.2, y, "alt  [validation fails → ValidationException]  panel shows the message, nothing is saved", fontsize=10, va="center", color=REDGE)
    save(fig, os.path.join(OUT, "Sequence_Diagram_Place_Order.png"))


# ------------------------------------------------------------------ activity
def activity():
    fig, ax = canvas(20, 30, "Activity Diagram – Order Life Cycle")
    cx = 7.0
    BH = 0.95

    def box(y, text, w=5.4):
        rounded(ax, cx, y, w, BH, text, size=11)

    def down(y1, y2, text=None):
        line(ax, [(cx, y1), (cx, y2)])
        if text:
            label(ax, cx + 0.7, (y1 + y2) / 2, text, 9.5)

    dot(ax, cx, 28.4)
    down(28.15, 27.2 + BH / 2)
    box(27.2, "Enter user name and password")
    down(27.2 - BH / 2, 25.6 + 0.7)
    diamond(ax, cx, 25.6, 3.2, 1.4, "valid?")
    ax.plot([cx + 1.6, 12.4, 12.4], [25.6, 25.6, 27.2], color=INK, lw=1.5)
    line(ax, [(12.4, 27.2), (cx + 2.7, 27.2)])
    label(ax, 10.6, 25.9, "[no] show error", 9.5)
    down(24.9, 23.5 + BH / 2, "[yes]")
    box(23.5, "Open dashboard")
    down(23.5 - BH / 2, 22.0 + BH / 2)
    box(22.0, "Select or add customer")
    down(22.0 - BH / 2, 20.5 + BH / 2)
    box(20.5, "Add garments, services, quantities")
    down(20.5 - BH / 2, 19.0 + BH / 2)
    box(19.0, "Choose express / discount / advance")
    down(19.0 - BH / 2, 17.0 + 0.7)
    diamond(ax, cx, 17.0, 3.6, 1.4, "input valid?")
    ax.plot([cx - 1.8, 2.0, 2.0], [17.0, 17.0, 20.5], color=INK, lw=1.5)
    line(ax, [(2.0, 20.5), (cx - 2.7, 20.5)])
    label(ax, 3.0, 17.3, "[no]", 9.5)
    down(16.3, 14.8 + BH / 2, "[yes]")
    box(14.8, "Calculate bill (discount, GST) and save")
    down(14.8 - BH / 2, 13.3 + BH / 2)
    box(13.3, "Order status = RECEIVED")
    down(13.3 - BH / 2, 11.4 + 0.7)
    diamond(ax, cx, 11.4, 3.8, 1.4, "cancel?")
    line(ax, [(cx + 1.9, 11.4), (12.2, 11.4)])
    label(ax, 10.0, 11.7, "[yes]", 9.5)
    rounded(ax, 14.6, 11.4, 4.2, BH, "Status = CANCELLED", fill=RED, edge=REDGE, size=11)
    down(10.7, 9.2 + BH / 2, "[no]")
    box(9.2, "Advance: IN PROCESS → READY")
    down(9.2 - BH / 2, 7.3 + 0.7)
    diamond(ax, cx, 7.3, 4.0, 1.4, "balance due?")
    line(ax, [(cx + 2.0, 7.3), (10.1, 7.3)])
    label(ax, 9.0, 7.6, "[yes]", 9.5)
    rounded(ax, 11.6, 7.3, 3.0, BH, "Record payment", size=11)
    ax.plot([11.6, 11.6, cx], [6.825, 5.9, 5.9], color=INK, lw=1.5)
    down(6.6, 5.2 + BH / 2, "[no]")
    box(5.2, "Deliver: status = DELIVERED")
    down(5.2 - BH / 2, 3.7 + BH / 2)
    box(3.7, "Credit loyalty points, print bill")
    ax.plot([cx, cx], [3.7 - BH / 2, 1.33], color=INK, lw=1.5)
    enddot(ax, cx, 1.0)
    ax.plot([14.6, 14.6, cx + 0.33], [11.4 - BH / 2, 1.0, 1.0], color=INK, lw=1.5)
    save(fig, os.path.join(OUT, "Activity_Diagram_Order_Lifecycle.png"))


# ------------------------------------------------------------------ state chart
def state():
    fig, ax = canvas(30, 10.5, "State Chart Diagram – Order Status")
    cy = 6.0
    st = {"RECEIVED": 5.5, "IN PROCESS": 11.0, "READY": 16.5, "DELIVERED": 22.0}
    dot(ax, 1.2, cy)
    arrow(ax, (1.45, cy), (5.5 - 1.7, cy), "create order", size=10)
    for n, x in st.items():
        rounded(ax, x, cy, 3.4, 1.4, n.title(), fill=AMBER if n != "DELIVERED" else GREEN, edge=AEDGE if n != "DELIVERED" else GEDGE, size=12.5, bold=True, r=0.5)
    xs = list(st.values())
    for a, b in zip(xs, xs[1:]):
        arrow(ax, (a + 1.7, cy), (b - 1.7, cy), "advance()", size=10.5)
    rounded(ax, 16.5 - 5.5, 1.9, 3.8, 1.3, "Cancelled", fill=RED, edge=REDGE, size=12.5, bold=True, r=0.5)
    rounded(ax, 16.5 - 5.5, 1.9, 3.8, 1.3, "Cancelled", fill=RED, edge=REDGE, size=12.5, bold=True, r=0.5)
    cc = 11.0
    for x in (5.5, 11.0, 16.5):
        ax.plot([x, x], [cy - 0.7, 3.4 if x != 11.0 else 2.55], color=INK, lw=1.5, zorder=2)
    ax.plot([5.5, 5.5, 9.1], [cy - 0.7, 1.9, 1.9], color=INK, lw=1.5)
    ax.plot([16.5, 16.5, 12.9], [3.4, 1.9, 1.9], color=INK, lw=1.5)
    for x in (5.5, 16.5):
        pass
    arrow(ax, (11.0, cy - 0.7), (11.0, 2.55), None)
    label(ax, 11.0, 4.2, "cancel()", 10.5)
    label(ax, 5.5, 3.8, "cancel()", 10.5)
    label(ax, 16.5, 3.8, "cancel()", 10.5)
    arrow(ax, (9.0, 1.9), (9.1, 1.9))
    arrow(ax, (13.0, 1.9), (12.9, 1.9))
    # self transitions: payment
    for x in (5.5, 11.0, 16.5):
        ax.add_patch(Arc((x, cy + 0.7), 1.6, 1.4, theta1=0, theta2=180, color=INK, lw=1.5, zorder=2))
        label(ax, x, cy + 2.15, "recordPayment()\n[amount ≤ balance]", 9.5)
    enddot(ax, 26.8, cy)
    arrow(ax, (22.0 + 1.7, cy), (26.8 - 0.33, cy), "closed", size=10)
    arrow(ax, (11.0 + 1.9, 1.9), (14.2, 1.9)) if False else None
    ax.text(22.0, 3.7, "Delivered: loyalty points\ncredited, no further changes", ha="center", fontsize=10, color=GREY, style="italic")
    ax.text(14.2, 1.9, "", fontsize=1)
    save(fig, os.path.join(OUT, "State_Chart_Order_Status.png"))


usecase()
sequence()
activity()
state()
