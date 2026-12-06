from uml_lib import *
import os, sys

OUT = sys.argv[1]
ENUM = dict(fill="#FEF3C7", edge="#B45309")
IFACE = dict(fill="#DCFCE7", edge="#15803D")


def model():
    fig, ax = canvas(30, 19, "Class Diagram 1 – Domain Model (package laundry.model)")
    person = cls(ax, 3.0, 17.2, 5.2, "Person", ["- id: String", "- name: String", "- phone: String", "- email: String"],
                 ["+ getRole(): String {abstract}", "+ getInitials(): String", "+ toString(): String"], abstract=True)
    staff = cls(ax, 0.5, 12.4, 4.8, "Staff", ["- username: String", "- passwordHash: String", "- role: Role"],
                ["+ getRole(): String", "+ getRoleType(): Role", "+ setPasswordHash(h: String)"])
    cust = cls(ax, 6.0, 12.4, 4.8, "Customer", ["- address: String", "- loyaltyPoints: int"],
               ["+ getRole(): String", "+ addPoints(points: int)"])
    role = cls(ax, 1.2, 8.2, 3.4, "Role", ["ADMIN", "STAFF"], ["+ getLabel(): String"], stereo="enumeration", **ENUM)
    status = cls(ax, 6.0, 9.6, 4.8, "OrderStatus", ["RECEIVED", "PROCESSING", "READY", "DELIVERED", "CANCELLED"],
                 ["+ next(): OrderStatus", "+ isFinal(): boolean", "+ getActionLabel(): String"], stereo="enumeration", **ENUM)

    order = cls(ax, 13.0, 17.2, 6.0, "Order",
                ["- id: String", "- customerId: String", "- orderDate: LocalDate", "- dueDate: LocalDate", "- status: OrderStatus",
                 "- express: boolean", "- amountPaid: double", "- notes: String", "- items: List<OrderItem>", "- discount: Discount",
                 "+ GST_RATE: double = 0.05 {static}", "+ EXPRESS_RATE: double = 0.25 {static}"],
                ["+ addItem(item: OrderItem)", "+ addItem(g, s, qty)   «overload»", "+ getSubtotal(): double", "+ getDiscountAmount(): double",
                 "+ getTax(): double", "+ getTotal(): double", "+ getBalance(): double", "+ advance()", "+ cancel()",
                 "+ recordPayment(amount: double)", "+ toInvoiceText(c: Customer): String"])
    item = cls(ax, 13.3, 7.9, 5.4, "OrderItem", ["- garment: GarmentType", "- service: ServiceType", "- quantity: int", "- unitPrice: double"],
               ["+ getAmount(): double", "+ increase(by: int)", "+ sameKind(o: OrderItem): boolean"])
    billable = cls(ax, 22.5, 17.2, 5.2, "Billable", [], ["+ getAmount(): double"], stereo="interface", **IFACE)
    export = cls(ax, 22.0, 14.6, 6.4, "Exportable", [], ["+ toInvoiceText(c: Customer): String"], stereo="interface", **IFACE)

    disc = cls(ax, 22.0, 11.6, 6.4, "Discount", [], ["+ amountOff(amount: double): double {abstract}", "+ encode(): String {abstract}",
                                                      "+ describe(): String {abstract}", "+ parse(text: String): Discount {static}"], abstract=True)
    nod = cls(ax, 20.2, 7.4, 3.2, "NoDiscount", [], ["+ amountOff()", "+ encode()", "+ describe()"])
    pct = cls(ax, 23.8, 7.4, 3.0, "PercentDiscount", ["- percent: double"], ["+ amountOff()", "+ encode()", "+ describe()"])
    flat = cls(ax, 27.2, 7.4, 2.6, "FlatDiscount", ["- value: double"], ["+ amountOff()", "+ encode()", "+ describe()"])

    garment = cls(ax, 6.2, 3.9, 5.2, "GarmentType", ["SHIRT, TSHIRT, TROUSER, JEANS", "KURTA, SAREE, SUIT, JACKET", "BEDSHEET, BLANKET, CURTAIN, TOWEL",
                                                    "- label: String", "- basePrice: double"], ["+ getLabel(): String", "+ getBasePrice(): double"],
                  stereo="enumeration", **ENUM)
    service = cls(ax, 12.3, 3.9, 5.6, "ServiceType", ["WASH_FOLD", "WASH_IRON", "STEAM_IRON", "DRY_CLEAN", "- turnaroundDays: int"],
                  ["+ rate(g: GarmentType): double {abstract}", "+ getTurnaroundDays(): int"], stereo="enumeration", **ENUM)
    book = cls(ax, 18.9, 3.9, 5.4, "PriceBook", ["- OVERRIDES: Map<String, Double> {static}"],
               ["+ rate(g, s): double {static}", "+ standardRate(g, s): double", "+ set(g, s, price: double)", "+ reset(g, s)", "+ isCustom(g, s): boolean"])

    # inheritance
    rel(ax, elbow_v(anchor(staff, "t", 0.5), anchor(person, "b", 0.3)), "inherit")
    rel(ax, elbow_v(anchor(cust, "t", 0.5), anchor(person, "b", 0.7)), "inherit")
    rel(ax, elbow_v(anchor(nod, "t", 0.5), anchor(disc, "b", 0.2)), "inherit")
    rel(ax, elbow_v(anchor(pct, "t", 0.5), anchor(disc, "b", 0.5)), "inherit")
    rel(ax, elbow_v(anchor(flat, "t", 0.5), anchor(disc, "b", 0.8)), "inherit")
    # realisation of interfaces
    ib = anchor(item, "r", 0.75)
    rel(ax, [ib, (19.7, ib[1]), (19.7, 16.4), (22.5, 16.4)], "realize")
    eo = anchor(order, "r", 0.97)
    rel(ax, [eo, (20.4, eo[1]), (20.4, 13.9), (22.0, 13.9)], "realize")
    # composition Order <>-- OrderItem
    rel(ax, [anchor(order, "b", 0.5), anchor(item, "t", 0.5)], "comp")
    label(ax, 16.4, 8.45, "1..*", 10)
    label(ax, 17.1, 8.85, "items", 10, style="italic")
    # Order -> Discount
    d0 = anchor(order, "r", 0.30)
    rel(ax, [d0, (21.2, d0[1]), (21.2, 10.0), (22.0, 10.0)], "assoc")
    label(ax, 20.0, d0[1] - 0.35, "discount", 10, style="italic")
    # Customer -> Order
    cy = anchor(cust, "r", 0.5)[1]
    rel(ax, [(10.8, cy), (13.0, cy)], "assoc")
    label(ax, 11.05, cy + 0.3, "1", 10)
    label(ax, 11.7, cy - 0.35, "places", 10, style="italic")
    label(ax, 12.7, cy + 0.3, "*", 10)
    # Order -> OrderStatus
    s0 = anchor(order, "l", 0.45)
    s1 = anchor(status, "r", 0.5)
    rel(ax, [s0, (12.2, s0[1]), (12.2, s1[1]), s1], "assoc")
    label(ax, 11.5, s1[1] + 0.3, "status", 10, style="italic")
    # Staff -> Role
    rel(ax, [anchor(staff, "b", 0.5), anchor(role, "t", 0.5)], "assoc")
    label(ax, 3.4, 8.6, "role", 10, style="italic")
    # order item uses enums and price book
    rel(ax, elbow_v(anchor(item, "b", 0.15), anchor(garment, "t", 0.5)), "assoc")
    rel(ax, elbow_v(anchor(item, "b", 0.55), anchor(service, "t", 0.5)), "assoc")
    rel(ax, elbow_v(anchor(item, "b", 0.9), anchor(book, "t", 0.5)), "dep")
    label(ax, 20.2, 4.75, "«uses»", 9.5)
    rel(ax, [anchor(book, "l", 0.8), (17.9, anchor(book, "l", 0.8)[1])], "dep")

    # legend (bottom left)
    ax.text(0.5, 3.6, "Legend", fontsize=11.5, fontweight="bold", color=INK)
    items = [("inherit", "inheritance"), ("realize", "implements interface"), ("comp", "composition"), ("assoc", "association"), ("dep", "dependency")]
    for i, (k, t) in enumerate(items):
        yy = 2.9 - i * 0.55
        rel(ax, [(0.5, yy), (1.9, yy)], k)
        ax.text(2.2, yy, t, va="center", fontsize=10.5)
    save(fig, os.path.join(OUT, "Class_Diagram_1_Domain_Model.png"))


def layers():
    H = 22
    fig, ax = canvas(30, H, "Class Diagram 2 – Layered Architecture (ui → service → storage)")
    bands = [("PRESENTATION LAYER  (package laundry.ui)", 13.0, 21.2, "#F5F3FF"),
             ("SERVICE LAYER  (package laundry.service)", 6.9, 12.6, "#ECFEFF"),
             ("STORAGE LAYER  (package laundry.storage)  →  text files in /data", 0.4, 6.5, "#F0FDF4")]
    for t, y0, y1, c in bands:
        ax.add_patch(FancyBboxPatch((0.4, y0), 29.2, y1 - y0, boxstyle="round,pad=0,rounding_size=0.3", fc=c, ec="#CBD5E1", lw=1.2, zorder=0))
        ax.text(0.8, y1 - 0.35, t, fontsize=11.5, fontweight="bold", color=GREY, va="center")

    login = cls(ax, 1.0, 20.2, 4.0, "LoginFrame", [], ["+ attempt()"])
    main = cls(ax, 5.8, 20.2, 4.6, "MainFrame", ["- pages: Map<String, Page>"], ["+ go(key: String)", "+ openOrder(id: String)"])
    nav = cls(ax, 5.8, 16.9, 4.6, "Navigator", [], ["+ go(key)", "+ openOrder(id)"], stereo="interface", **IFACE)
    page = cls(ax, 11.8, 20.2, 5.2, "Page", ["# ctx: AppContext", "# nav: Navigator"],
               ["+ title(): String {abstract}", "+ subtitle(): String {abstract}", "+ onShow() {abstract}"], abstract=True)
    names = ["DashboardPanel", "NewOrderPanel", "OrdersPanel", "CustomersPanel", "PriceListPanel"]
    xs = [11.0, 14.6, 18.2, 21.8, 25.4]
    panels = [cls(ax, x, 16.4, 3.4, n, [], ["+ onShow()"]) for n, x in zip(names, xs)]
    cls(ax, 19.0, 20.2, 3.2, "OrderDialog", [], ["+ advance()", "+ pay()"])
    cls(ax, 22.7, 20.2, 3.2, "BillDialog", [], ["+ print()", "+ saveImage()"])
    cls(ax, 26.4, 20.2, 3.0, "PriceDialog", [], ["+ save()"])
    ctx = cls(ax, 1.0, 17.0, 4.4, "AppContext", ["+ auth: AuthService", "+ customers: CustomerService", "+ orders: OrderService", "+ prices: PriceService"],
              [], fill="#FFF7ED", edge="#C2410C")

    auth = cls(ax, 1.0, 11.6, 5.4, "AuthService", ["- staff: StaffRepository"], ["+ login(user, pass): Staff", "+ hash(text): String {static}"])
    csvc = cls(ax, 7.4, 11.6, 6.0, "CustomerService", ["- customers: CustomerRepository", "- orders: OrderRepository"],
               ["+ add(...): Customer", "+ update(...): Customer", "+ delete(id)", "+ search(query): List<Customer>"])
    osvc = cls(ax, 14.4, 11.6, 7.2, "OrderService", ["- orders: OrderRepository", "- customers: CustomerRepository"],
               ["+ create(...): Order   «overload»", "+ advance(id): Order", "+ cancel(id): Order", "+ pay(id, amount): Order",
                "+ summary(): Summary", "+ revenueByDay(days): Map"])
    psvc = cls(ax, 22.6, 11.6, 6.4, "PriceService", ["- repo: PriceRepository"], ["+ update(g, prices)", "+ reset(g)", "+ resetAll()"])

    repo = cls(ax, 1.0, 5.9, 5.0, "Repository<T>", [], ["+ findAll(): List<T>", "+ findById(id): Optional<T>", "+ save(entity: T)", "+ delete(id): boolean"],
               stereo="interface", **IFACE)
    frepo = cls(ax, 7.4, 5.9, 7.0, "FileRepository<T>", ["- file: Path", "- data: Map<String, T>"],
                ["# idOf(e: T): String {abstract}", "# toRow(e: T): String[] {abstract}", "# fromRow(r: String[]): T {abstract}", "# load()   - persist()"], abstract=True)
    crepo = cls(ax, 18.7, 5.9, 3.9, "CustomerRepository", [], ["→ customers.txt"])
    orepo = cls(ax, 23.0, 5.9, 3.5, "OrderRepository", [], ["→ orders.txt"])
    srepo = cls(ax, 15.4, 5.9, 2.9, "StaffRepository", [], ["→ staff.txt"])
    prepo = cls(ax, 26.9, 5.9, 2.5, "PriceRepository", [], ["→ prices.txt"])
    model = cls(ax, 1.0, 2.2, 14.0, "Domain model (package laundry.model)",
                ["Person ▷ Customer, Staff  ·  Order ◆– OrderItem  ·  Discount ▷ NoDiscount, PercentDiscount, FlatDiscount  ·  enums  ·  PriceBook"],
                [], fill="#F1F5F9", edge="#64748B")

    for p in panels:
        rel(ax, elbow_v(anchor(p, "t", 0.5), anchor(page, "b", 0.5)), "inherit")
    rel(ax, [anchor(main, "b", 0.5), anchor(nav, "t", 0.5)], "realize")
    rel(ax, [anchor(login, "b", 0.5), anchor(ctx, "t", 0.5)], "dep")
    label(ax, 3.0, 18.9, "«uses»", 9.5)
    rel(ax, elbow_v(anchor(ctx, "b", 0.2), anchor(auth, "t", 0.5)), "assoc")
    rel(ax, elbow_v(anchor(ctx, "b", 0.5), anchor(csvc, "t", 0.5)), "assoc")
    rel(ax, elbow_v(anchor(ctx, "b", 0.8), anchor(osvc, "t", 0.5)), "assoc")
    rel(ax, elbow_v(anchor(ctx, "b", 0.95), anchor(psvc, "t", 0.5)), "assoc")

    rel(ax, elbow_v(anchor(auth, "b", 0.5), anchor(srepo, "t", 0.5)), "assoc")
    rel(ax, elbow_v(anchor(csvc, "b", 0.4), anchor(crepo, "t", 0.3)), "assoc")
    rel(ax, elbow_v(anchor(osvc, "b", 0.5), anchor(orepo, "t", 0.5)), "assoc")
    rel(ax, elbow_v(anchor(psvc, "b", 0.5), anchor(prepo, "t", 0.5)), "assoc")
    for r in (crepo, orepo, srepo, prepo):
        bx = anchor(r, "b", 0.5)
        rel(ax, [bx, (bx[0], 3.6), (frepo["x"] + frepo["w"], 3.6)], "inherit")
    rel(ax, [anchor(frepo, "l", 0.5), anchor(repo, "r", 0.5)], "realize")
    rel(ax, [anchor(repo, "b", 0.5), anchor(model, "t", 0.3)], "dep")
    save(fig, os.path.join(OUT, "Class_Diagram_2_Layered_Architecture.png"))


model()
layers()
