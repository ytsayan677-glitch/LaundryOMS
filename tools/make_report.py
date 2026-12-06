import sys, os
import openpyxl
from reportlab.lib.pagesizes import A4, landscape
from reportlab.lib.units import inch
from reportlab.lib import colors
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.enums import TA_JUSTIFY, TA_CENTER
from reportlab.platypus import (BaseDocTemplate, PageTemplate, Frame, NextPageTemplate, Paragraph, Spacer, Table, TableStyle,
                                PageBreak, Image, KeepTogether, Flowable, Preformatted)
from reportlab.platypus.tableofcontents import TableOfContents
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont

# ------------------------------------------------------------------ settings you may edit
INSTITUTE = "[Name of the Institute]"
DEPARTMENT = "Department of Computer Science and Engineering"
GUIDE = "[Name of the Faculty Guide]"
STUDENT = "Sayan Karmakar"
ROLL = "12130824012"
TITLE = "Laundry Service Order Management System"
# ------------------------------------------------------------------

ROOT = sys.argv[1]          # project root
OUT = sys.argv[2]
F = "C:/Windows/Fonts/"
pdfmetrics.registerFont(TTFont("TNR", F + "times.ttf"))
pdfmetrics.registerFont(TTFont("TNR-B", F + "timesbd.ttf"))
pdfmetrics.registerFont(TTFont("TNR-I", F + "timesi.ttf"))
pdfmetrics.registerFont(TTFont("TNR-BI", F + "timesbi.ttf"))
pdfmetrics.registerFontFamily("TNR", normal="TNR", bold="TNR-B", italic="TNR-I", boldItalic="TNR-BI")

body = ParagraphStyle("b", fontName="TNR", fontSize=12, leading=18, alignment=TA_JUSTIFY, spaceAfter=6)
h1 = ParagraphStyle("h1", fontName="TNR-B", fontSize=14, leading=21, spaceBefore=0, spaceAfter=10)
h2 = ParagraphStyle("h2", fontName="TNR-B", fontSize=12, leading=18, spaceBefore=8, spaceAfter=3, keepWithNext=1)
cell = ParagraphStyle("c", fontName="TNR", fontSize=10, leading=12.5)
cellb = ParagraphStyle("cb", parent=cell, fontName="TNR-B")
center = ParagraphStyle("ce", parent=body, alignment=TA_CENTER)
cap = ParagraphStyle("cap", parent=center, fontName="TNR-B", fontSize=11, leading=15, spaceBefore=3, spaceAfter=12)
bigc = ParagraphStyle("bigc", fontName="TNR-B", fontSize=20, leading=28, alignment=TA_CENTER, spaceAfter=8)
midc = ParagraphStyle("midc", fontName="TNR", fontSize=13, leading=20, alignment=TA_CENTER, spaceAfter=4)
midb = ParagraphStyle("midb", parent=midc, fontName="TNR-B")
code_st = ParagraphStyle("code", fontName="Courier", fontSize=7.6, leading=9.4)

S = []
state = {"fig": 0, "tab": 0}
CHAP = {"start": None}


class Mark(Flowable):
    """Zero size flowable that records where the main body (page 1) starts."""
    def __init__(self, key):
        super().__init__(); self.key = key
    def wrap(self, w, h): return 0, 0
    def draw(self):
        CHAP["start"] = self.canv.getPageNumber()


class Head(Paragraph):
    pass


def P(t): S.append(Paragraph(t, body))
def H1(t, newpage=True):
    if newpage and S: S.append(PageBreak())
    p = Head(t, h1); p._lvl = 0; S.append(p)
def H2(t):
    p = Head(t, h2); p._lvl = 1; S.append(p)
def B(items):
    for i in items:
        S.append(Paragraph("\u2022&nbsp;&nbsp;" + i, ParagraphStyle("li", parent=body, leftIndent=20, firstLineIndent=-12, spaceAfter=2)))
    S.append(Spacer(1, 4))


def table(rows, widths, caption=None, head=True, fs=None):
    if caption:
        state["tab"] += 1
        S.append(Paragraph("Table %d: %s" % (state["tab"], caption), ParagraphStyle("tc", parent=cap, spaceAfter=3, spaceBefore=6, keepWithNext=1)))
    c, cb = cell, cellb
    if fs:
        c = ParagraphStyle("c2", parent=cell, fontSize=fs, leading=fs * 1.25); cb = ParagraphStyle("cb2", parent=c, fontName="TNR-B")
    data = [[Paragraph(str(x), cb if (head and i == 0) else c) for x in r] for i, r in enumerate(rows)]
    t = Table(data, colWidths=widths, repeatRows=1 if head else 0)
    st = [("GRID", (0, 0), (-1, -1), 0.6, colors.black), ("VALIGN", (0, 0), (-1, -1), "TOP"),
          ("TOPPADDING", (0, 0), (-1, -1), 2.5), ("BOTTOMPADDING", (0, 0), (-1, -1), 2.5)]
    if head:
        st.append(("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#E5E7EB")))
    t.setStyle(TableStyle(st))
    S.append(t)
    S.append(Spacer(1, 10))


def figure(path, caption, width=6.3 * inch, maxh=None):
    state["fig"] += 1
    img = Image(path)
    w = width
    h = w * img.imageHeight / img.imageWidth
    if maxh and h > maxh:
        h = maxh; w = h * img.imageWidth / img.imageHeight
    img.drawWidth, img.drawHeight = w, h
    S.append(KeepTogether([img, Paragraph("Figure %d: %s" % (state["fig"], caption), cap)]))


def code(text, size=None):
    S.append(Preformatted(text, code_st if not size else ParagraphStyle("cs", parent=code_st, fontSize=size, leading=size * 1.22),
                          maxLineLength=118))
    S.append(Spacer(1, 6))


def src(rel, a=None, b=None):
    with open(os.path.join(ROOT, "src", "laundry", rel), encoding="utf8") as f:
        lines = f.read().split("\n")
    if a: lines = lines[a - 1:b]
    return "\n".join(lines)


def landscape_figure(path, caption):
    S.append(NextPageTemplate("land"))
    S.append(PageBreak())
    state["fig"] += 1
    img = Image(path)
    maxw, maxh = 9.4 * inch, 5.3 * inch
    s = min(maxw / img.imageWidth, maxh / img.imageHeight)
    img.drawWidth, img.drawHeight = img.imageWidth * s, img.imageHeight * s
    S.append(img)
    S.append(Paragraph("Figure %d: %s" % (state["fig"], caption), cap))
    S.append(NextPageTemplate("port"))
    S.append(PageBreak())


UML = os.path.join(ROOT, "docs", "uml")
SHOT = os.path.join(ROOT, "docs", "screenshots")

# ================================================================== cover
S.append(Spacer(1, 0.2 * inch))
S.append(Paragraph("MINI-PROJECT REPORT", midb))
S.append(Paragraph("on", midc))
S.append(Spacer(1, 0.3 * inch))
S.append(Paragraph(TITLE.upper(), bigc))
S.append(Paragraph("(FreshFold LSOMS)", midc))
S.append(Spacer(1, 0.5 * inch))
S.append(Paragraph("Submitted in partial fulfilment of the requirements of the course", midc))
S.append(Paragraph("OBJECT ORIENTED PROGRAMMING &amp; JAVA LAB (PCC-CS593)", midb))
S.append(Paragraph("Academic Session 2026-27", midc))
S.append(Spacer(1, 0.5 * inch))
S.append(Paragraph("Submitted by", midc))
S.append(Paragraph(STUDENT, midb))
S.append(Paragraph("University Roll No.: %s" % ROLL, midb))
S.append(Spacer(1, 0.5 * inch))
S.append(Paragraph("Under the guidance of", midc))
S.append(Paragraph(GUIDE, midb))
S.append(Spacer(1, 0.5 * inch))
S.append(Paragraph(DEPARTMENT, midb))
S.append(Paragraph(INSTITUTE, midb))
S.append(Paragraph("December 2026", midc))

# ================================================================== certificate
S.append(PageBreak())
S.append(Paragraph("CERTIFICATE", bigc))
S.append(Spacer(1, 0.3 * inch))
P("This is to certify that the mini-project report entitled <b>\"%s\"</b> is a record of the work carried out by <b>%s</b> (University Roll No. %s) "
  "in the course Object Oriented Programming &amp; Java Lab (PCC-CS593) during the academic session 2026-27, under my guidance and supervision." % (TITLE, STUDENT, ROLL))
P("The project is the individual work of the student. To the best of my knowledge, the report has not been submitted to any other institution or "
  "for any other course. The application, the source code and the documents have been found satisfactory.")
S.append(Spacer(1, 1.2 * inch))
t = Table([[Paragraph("<b>%s</b><br/>Faculty Guide<br/>%s" % (GUIDE, DEPARTMENT), cell),
            Paragraph("<b>Head of the Department</b><br/>%s<br/>%s" % (DEPARTMENT, INSTITUTE), cell)]], colWidths=[3.2 * inch, 3.2 * inch])
S.append(t)
S.append(Spacer(1, 0.8 * inch))
S.append(Paragraph("Date: ____ December 2026", cell))

# ================================================================== acknowledgement
S.append(PageBreak())
S.append(Paragraph("ACKNOWLEDGEMENT", bigc))
S.append(Spacer(1, 0.2 * inch))
P("I would like to thank my course teacher and project guide, %s, for giving me this opportunity to build a complete Java application, and for the advice "
  "and feedback that helped me to improve the design and the documents of this project." % GUIDE)
P("I am also thankful to the Head of the Department and to the faculty members of the %s for providing the laboratory and the guidelines that made it possible to finish "
  "the work on time." % DEPARTMENT)
P("I thank my family and friends for their encouragement, and the owners of the small laundry shops whose way of working inspired the choice of this problem. "
  "Finally, I thank the authors of the books and the Java documentation that I used while learning and building this project.")
S.append(Spacer(1, 0.4 * inch))
S.append(Paragraph("<b>%s</b><br/>Roll No. %s" % (STUDENT, ROLL), ParagraphStyle("r", parent=body, alignment=2)))

# ================================================================== abstract
S.append(PageBreak())
S.append(Paragraph("ABSTRACT", bigc))
S.append(Spacer(1, 0.2 * inch))
P("Small laundry shops usually record orders in a paper register. Garments are counted by hand, bills are added up with a calculator, "
  "and finding the status of an order or the balance of a customer means turning pages. Mistakes in counting, pricing and payments are common and cause lost money and unhappy customers.")
P("This project presents the <b>Laundry Service Order Management System</b>, a desktop application written in Java that replaces the register. "
  "A counter employee can register customers, take an order with several garments and services, choose the express option or a discount, and see the bill, including GST, while the order is being entered. "
  "Each order is then followed through the stages Received, In Process, Ready and Delivered, payments can be recorded in parts, and a formatted tax invoice with the shop logo can be printed or saved. "
  "A dashboard shows the number of orders, revenue and the orders in each stage. An administrator can change the price list, and bills that were already made keep their old prices.")
P("The application uses the Java Swing library with custom-drawn components for the interface and plain text files for storage, so that it runs on any computer with Java and needs no database server. "
  "The program is organised in the packages model, storage, service, ui, util and exception. It uses inheritance, abstract classes, interfaces, polymorphism, overloading, generics, "
  "collections and a hierarchy of user defined exceptions. Twenty-five test cases, with valid and invalid inputs, were run on the real code and all of them passed.")
P("<b>Keywords:</b> Java, Swing, object oriented programming, file handling, order management, laundry service.")

# ================================================================== TOC
S.append(PageBreak())
S.append(Paragraph("TABLE OF CONTENTS", bigc))
toc = TableOfContents()
toc.levelStyles = [ParagraphStyle("t0", fontName="TNR-B", fontSize=12, leading=19, leftIndent=0, firstLineIndent=0),
                   ParagraphStyle("t1", fontName="TNR", fontSize=11.5, leading=17, leftIndent=22, firstLineIndent=0)]
S.append(toc)
S.append(PageBreak())
S.append(Mark("body"))

# ================================================================== 1 INTRO
H1("1. Introduction", newpage=False)
H2("1.1 Background")
P("A laundry shop receives clothes from many customers every day. For each customer the shop must remember what was given, which treatment is needed, "
  "when the clothes are to be returned, how much has to be paid and how much has already been paid. In most small shops this information is written in a register and a "
  "separate slip is given to the customer. When the number of customers grows, this method becomes slow and error prone: a slip can be lost, a price can be remembered wrongly, "
  "and the owner cannot easily say how much was earned in a week or which orders are late.")
P("Software can remove most of these problems. A program can calculate the price of every garment in the same way every time, keep the complete history of a customer, show the "
  "state of every order at a glance and print a clear bill. The aim of this mini-project is to build such a program for a small laundry shop, using the concepts of object oriented programming "
  "that are taught in the course.")
H2("1.2 Motivation")
P("Laundry is a service that everybody understands, which makes it a good subject for a first complete application. It has a natural set of objects (customers, orders, garments, services, bills), "
  "clear rules (price lists, express charge, tax, discounts) and a life cycle (an order moves through states). These features map well to classes, inheritance, interfaces and enumerations, "
  "so the problem allows the object oriented concepts to be used where they really belong and not only for demonstration.")
H2("1.3 Overview of the system")
P("The system, named FreshFold LSOMS in the application, is a stand-alone Java Swing program. After logging in, the user works in one window with a side menu that leads to five screens: "
  "<i>Dashboard</i>, <i>New Order</i>, <i>Orders</i>, <i>Customers</i> and <i>Price List</i>. Orders and bills open in dialog windows. All data is saved in text files in a folder next to the program.")
H2("1.4 Organisation of the report")
P("Chapter 2 reviews the existing ways of managing laundry orders and the technologies used. Chapter 3 states the problem and the objectives. Chapter 4 lists the system requirements. "
  "Chapter 5 presents the design with the UML diagrams and Chapter 6 explains the file based data design. Chapter 7 describes the implementation and shows where each object oriented concept is used. "
  "Chapter 8 contains the testing, Chapter 9 the screenshots and Chapter 10 the results and discussion. Chapter 11 concludes the report and suggests future work. "
  "The references and selected source code are given at the end.")

# ================================================================== 2 LIT
H1("2. Literature Review")
H2("2.1 Manual record keeping")
P("The most common way to run a small laundry is a paper register with carbon-copy slips. It needs no equipment and no training, which is why it is still widely used. "
  "Its weaknesses are well known: totals are calculated by hand, handwriting can be misread, a lost slip means a lost order, and the owner cannot search or summarise the records without reading them all.")
H2("2.2 Spreadsheets")
P("Some shops move to a spreadsheet. A spreadsheet can add up amounts and filter rows, but it is not designed for the work flow of an order. There is no control over who may change a price, "
  "an order status can be typed wrongly, one order with many garments does not fit naturally in one row, and a bill has to be formatted separately every time. "
  "Spreadsheets also provide no validation of the data that is typed in, so wrong phone numbers or negative quantities enter the records easily.")
H2("2.3 Commercial point-of-sale and laundry software")
P("Commercial point-of-sale (POS) and laundry management packages exist. They normally offer many features such as multiple branches, route planning and online payments. "
  "For a single small shop these systems can be costly and complicated, they may need an internet connection or a monthly subscription, and the shop owner depends on the vendor. "
  "A small stand-alone program that does the daily work well and keeps its data in the shop's own computer fits the needs of a single counter better.")
H2("2.4 Technologies considered")
table([["Choice", "Options considered", "Decision and reason"],
       ["Language", "Java, Python, C#", "Java is required by the course and gives strong support for object oriented design, packages and exception handling."],
       ["User interface", "Swing, JavaFX, web framework", "Swing is part of the standard Java library, so no extra installation is needed. Custom painting with Java2D gives a modern look."],
       ["Storage", "Text files, JDBC database", "Text files need no server and make the data easy to inspect. The storage is hidden behind an interface so a database can be added later."],
       ["Modelling", "UML diagrams", "UML is the common language for describing classes, flows and states and is part of the course deliverables."]],
      [1.1 * inch, 1.8 * inch, 3.5 * inch], "Technology choices")
H2("2.5 Object oriented design principles applied")
P("The design follows the ideas described in standard software engineering and Java texts (see the references). Responsibilities are divided between layers so that the user interface does not contain "
  "business rules; general behaviour is placed in abstract classes and interfaces and specific behaviour in subclasses; and errors are reported with specific exception types instead of return codes. "
  "The design also follows the widely taught rule of programming to an interface: the services depend on the <i>Repository</i> interface and not on a particular file class.")
H2("2.6 Gap and contribution")
P("From the review it can be seen that small shops need a tool that is simpler than commercial software yet more reliable than a register or a spreadsheet. "
  "This project aims to fill that gap with a program that is easy to install, validates every input, calculates bills in one consistent way, and records the life cycle of each order.")

# ================================================================== 3 PROBLEM
H1("3. Problem Definition and Objectives")
H2("3.1 Problem statement")
P("A small laundry shop needs a reliable and easy way to register its customers, accept orders for different garments and services, calculate the bill correctly, follow every order until it is delivered, "
  "record the money received, and produce a proper bill, so that errors, delays and loss of records are avoided.")
H2("3.2 Objectives")
B(["To build an individual, complete Java application with a graphical user interface and a working back end.",
   "To calculate bills automatically with service-wise prices, express charge, discount and GST.",
   "To manage customers with validated data and loyalty points.",
   "To track every order through the stages Received, In Process, Ready and Delivered, or Cancelled.",
   "To allow part payments and show the balance of each order.",
   "To print or save a professional bill that carries the shop name, logo and tax details.",
   "To allow only the administrator to change prices, without changing old bills.",
   "To store all data in files so that it remains after the program is closed.",
   "To apply the object oriented concepts of the course in a natural way, and to handle errors with exceptions.",
   "To test the application with valid and invalid inputs and document the results."])
H2("3.3 Scope")
P("The program works on a single computer at the shop counter. It covers customer registration, order entry, billing, status tracking, payments, price management, search, CSV export and a dashboard. "
  "Online booking, delivery tracking, multi-branch operation, SMS or e-mail notification and online payment are not part of this version.")

# ================================================================== 4 REQUIREMENTS
H1("4. System Requirements")
P("The complete list of requirements is given in the separate Software Requirements Specification (SRS). This chapter summarises it.")
H2("4.1 Functional requirements")
table([["Module", "Main functions"],
       ["Login and roles", "Secure login with hashed passwords; Administrator and Counter staff roles."],
       ["Customers", "Add, edit, search and delete customers; unique phone number; loyalty points."],
       ["New order", "Several garment / service / quantity lines; express option; percentage or flat discount; advance payment; live bill."],
       ["Order tracking", "Advance status step by step; cancel before delivery; record payments; overdue indication."],
       ["Bill", "Tax invoice with logo, GSTIN, CGST/SGST split, amount in words and PAID / DUE stamp; print or save as image."],
       ["Orders list", "Search by id or customer; filter by status; delete; export to CSV."],
       ["Price list", "View all prices; the administrator can edit and reset prices."],
       ["Dashboard", "Totals, revenue chart for seven days, orders by status, revenue by service, recent orders."]],
      [1.5 * inch, 4.9 * inch], "Summary of functional requirements")
H2("4.2 Non-functional requirements")
B(["<b>Usability:</b> one window with a side menu; clear messages for every wrong input.",
   "<b>Reliability:</b> exceptions are caught and shown to the user; a damaged record in a file is skipped and does not stop the program.",
   "<b>Security:</b> passwords are stored as SHA-256 hashes; price editing is limited to the administrator.",
   "<b>Portability:</b> runs on any system with Java 17 or newer, without installation.",
   "<b>Maintainability:</b> separate packages for model, storage, service and user interface.",
   "<b>Performance:</b> screens open at once and the bill is recalculated immediately while the order is edited."])
H2("4.3 Hardware requirements")
table([["Item", "Minimum", "Recommended"],
       ["Processor", "Dual-core, 1.5 GHz", "Quad-core, 2.0 GHz or better"],
       ["Memory", "2 GB", "4 GB or more"],
       ["Disk space", "50 MB free", "200 MB free (for saved bills and exports)"],
       ["Display", "1280 x 720", "1920 x 1080"],
       ["Printer", "Not required", "Any printer, or a PDF printer"]], [1.5 * inch, 2.2 * inch, 2.7 * inch], "Hardware requirements")
H2("4.4 Software requirements")
table([["Item", "Requirement"],
       ["Operating system", "Windows 10 / 11, Linux or macOS"],
       ["Java", "JDK or JRE 17 or newer (developed and tested with JDK 21)"],
       ["Libraries", "None; only the standard Java library (Swing, java.nio, java.time, java.security)"],
       ["Tools used in development", "Java compiler (javac) and the jar tool; Python with matplotlib for the diagrams; openpyxl for the test plan"]],
      [1.8 * inch, 4.6 * inch], "Software requirements")
H2("4.5 System limitations")
B(["Only one copy of the program should use a data folder at the same time.",
   "Data is kept in text files and the whole file is rewritten at each change; this is suitable for a small shop, not for very large volumes.",
   "There is no network or multi-counter operation, and no automatic backup.",
   "The shop details (name, address, GSTIN) are set in the source file ShopInfo.java and need a rebuild to change.",
   "The user interface is in English only."])

# ================================================================== 5 DESIGN
H1("5. System Design and UML Diagrams")
H2("5.1 Architecture")
P("The program is built in three layers (see the layered class diagram later in this chapter). The <b>user interface layer</b> (package <i>ui</i>) contains the login window, the main window, the screens and dialogs and the custom-drawn components. "
  "It never reads files and does not contain business rules. The <b>service layer</b> (package <i>service</i>) holds the rules: validation, price and bill calculation, status changes, payments and statistics. "
  "The <b>storage layer</b> (package <i>storage</i>) reads and writes the text files. The <b>model</b> package holds the objects that all layers share, and <i>exception</i> and <i>util</i> contain the user defined exceptions and helper classes.")
P("A single object, <i>AppContext</i>, creates the repositories and services once and is passed to the screens, so every screen works with the same data.")
H2("5.2 Design decisions")
B(["<b>Money is calculated, not stored.</b> Subtotal, discount, GST, total and balance are derived from the items each time, so they can never disagree with each other.",
   "<b>Item prices are frozen.</b> Each order item keeps the price at which it was sold. When the administrator changes a price, only new orders are affected.",
   "<b>Strict status flow.</b> The enumeration <i>OrderStatus</i> knows its next state, so no screen can skip a stage.",
   "<b>Discount as a class hierarchy.</b> A new type of discount is added by writing one more subclass of <i>Discount</i>; the order code does not change.",
   "<b>Storage behind an interface.</b> Services use <i>Repository&lt;T&gt;</i>, so the file storage can be replaced."])
H2("5.3 UML diagrams")
P("The following figures were prepared for the project. The class diagrams show the classes with their attributes, methods and the relations between them; "
  "the use case, sequence, activity and state chart diagrams show how the system is used and how it behaves. The images are also supplied as separate PNG files in full resolution.")
P("<b>Use case diagram.</b> There are two actors. The counter staff member uses all functions except price editing. The administrator is a specialisation of the counter staff and can in addition edit prices. "
  "Creating an order includes the calculation of the bill and the validation of the input, and customer management also includes validation.")
landscape_figure(os.path.join(UML, "Use_Case_Diagram.png"), "Use case diagram")
P("<b>Class diagram 1 - domain model.</b> <i>Person</i> is an abstract class with the subclasses <i>Customer</i> and <i>Staff</i>. A <i>Customer</i> places many <i>Order</i> objects and each <i>Order</i> is composed of one or more <i>OrderItem</i> objects. "
  "<i>Discount</i> is an abstract class with the subclasses <i>NoDiscount</i>, <i>PercentDiscount</i> and <i>FlatDiscount</i>. <i>Billable</i> and <i>Exportable</i> are interfaces implemented by <i>OrderItem</i> and <i>Order</i>. "
  "<i>OrderStatus</i>, <i>Role</i>, <i>GarmentType</i> and <i>ServiceType</i> are enumerations, and <i>PriceBook</i> keeps the prices changed by the administrator.")
landscape_figure(os.path.join(UML, "Class_Diagram_1_Domain_Model.png"), "Class diagram of the domain model (package model)")
P("<b>Class diagram 2 - layers.</b> The panels extend the abstract class <i>Page</i>; the main window implements <i>Navigator</i>. All screens reach the services through <i>AppContext</i>. "
  "Each service uses repositories, which extend the generic abstract class <i>FileRepository&lt;T&gt;</i> that implements the interface <i>Repository&lt;T&gt;</i>.")
landscape_figure(os.path.join(UML, "Class_Diagram_2_Layered_Architecture.png"), "Class diagram of the layered architecture")
P("<b>Sequence diagram.</b> The staff member fills the New Order screen and presses Create order. The panel calls <i>OrderService.create</i>, which loads the customer from the repository, validates the data, builds the <i>Order</i>, "
  "optionally records the advance payment, and asks the order repository to save it; the repository writes the line to <i>orders.txt</i>. If the validation fails, an exception is sent back and the panel shows the message.")
landscape_figure(os.path.join(UML, "Sequence_Diagram_Place_Order.png"), "Sequence diagram for placing an order")
S.append(Spacer(1, 4))
figure(os.path.join(UML, "Activity_Diagram_Order_Lifecycle.png"), "Activity diagram of the order life cycle", width=3.6 * inch, maxh=8.0 * inch)
P("<b>Activity diagram.</b> After a successful login the user selects a customer, adds the garments and services, and chooses the options. When the input is valid the bill is calculated and the order is saved as Received. "
  "From there the order can be cancelled, or it moves on to In Process and Ready; if a balance is due a payment is recorded, and finally the order is delivered, the loyalty points are credited and the bill is printed.")
S.append(Spacer(1, 8))
figure(os.path.join(UML, "State_Chart_Order_Status.png"), "State chart of an order", width=6.4 * inch)
P("<b>State chart.</b> An order starts as Received and can only move forward to In Process, Ready and Delivered. Cancellation is possible from the three active states. "
  "In an active state a payment does not change the state; it only reduces the balance. Delivered and Cancelled are final states.")
H2("5.4 User interface design")
P("The interface was designed to look modern and to be easy for a counter employee. A consistent colour palette, rounded cards, clear fonts, a side menu with icons, "
  "badges that show the status of an order by colour, animated charts on the dashboard and small notifications instead of pop-up boxes are used. "
  "All these components (cards, buttons, text fields, tables, charts) are drawn by the program itself with Java2D, so no extra library is needed.")

# ================================================================== 6 DATABASE
H1("6. Database Design")
P("This is a file based application, therefore the file structure and the storage mechanism are documented instead of a relational schema. The full description is given in the separate document "
  "<i>File Storage Design</i>; the main points are summarised here.")
H2("6.1 Storage mechanism")
P("There is one text file for each kind of record. A record is one line; the fields are separated by the character |. Special characters in a value are escaped, so that every line can be read back "
  "exactly. At start-up the repository classes read the files into a <i>LinkedHashMap</i> in memory. After each add, update or delete the complete file is written again.")
figure(os.path.join(UML, "File_Structure_ER_Diagram.png"), "Files and their relationships (ER diagram)", width=6.4 * inch)
H2("6.2 Files and data dictionary")
table([["File", "Fields (in order)"],
       ["customers.txt", "id (PK), name, phone (unique), email, address, loyaltyPoints"],
       ["staff.txt", "id (PK), name, phone, email, username (unique), passwordHash (SHA-256), role"],
       ["orders.txt", "id (PK), customerId (FK), orderDate, dueDate, status, express, discount, amountPaid, notes, items"],
       ["prices.txt", "garment, service (together the key), price - only changed prices"]], [1.3 * inch, 5.1 * inch], "Data files")
table([["Field", "Type", "Description / rule"],
       ["id", "text", "CU-001 for customers, ST-001 for staff, LD-0001 for orders; generated as highest number plus one"],
       ["phone", "text", "10 digits, starts with 6 to 9, unique among customers"],
       ["status", "enum", "RECEIVED, PROCESSING, READY, DELIVERED, CANCELLED"],
       ["discount", "text", "NONE, PERCENT:10.0 or FLAT:50.0"],
       ["amountPaid", "decimal", "Sum of the payments received; never above the total"],
       ["items", "text", "GARMENT:SERVICE:QUANTITY:UNITPRICE separated by semicolons"],
       ["passwordHash", "text", "64 hexadecimal characters; the password is never stored"]], [1.3 * inch, 0.9 * inch, 4.2 * inch], "Important fields")
H2("6.3 Example")
ol = open(os.path.join(ROOT, "data", "orders.txt"), encoding="utf8").read().splitlines()
code(ol[0] + chr(10) + ol[1], 7.4)
P("The first line is an order LD-0001 of customer CU-001, dated 29 November 2026 and due on 1 December, already delivered, without express and without discount, with 257.25 paid, "
  "no notes, and two items: five shirts with wash and iron at Rs 28 each, and three trousers with wash and iron at Rs 35 each.")

# ================================================================== 7 IMPLEMENTATION
H1("7. Implementation and OOP Concepts Used")
H2("7.1 Project structure")
table([["Package", "Contents", "Number of classes"],
       ["laundry", "Main - starts the program", "1"],
       ["laundry.model", "Person, Customer, Staff, Role, Order, OrderItem, Discount and its 3 subclasses, GarmentType, ServiceType, OrderStatus, PriceBook, PriceEntry, Billable, Exportable", "17"],
       ["laundry.exception", "LaundryException, ValidationException, NotFoundException, InvalidStatusException, StorageException", "5"],
       ["laundry.storage", "Repository, FileRepository and four concrete repositories", "6"],
       ["laundry.service", "AuthService, CustomerService, OrderService, PriceService, SampleData", "5"],
       ["laundry.util", "Validator, Money, ShopInfo", "3"],
       ["laundry.ui", "AppContext, Navigator, Page, LoginFrame, MainFrame", "5"],
       ["laundry.ui.panels", "Dashboard, NewOrder, Orders, Customers, PriceList panels and the order, customer and price dialogs", "8"],
       ["laundry.ui.bill", "InvoiceRenderer, BillDialog", "2"],
       ["laundry.ui.widgets", "Custom components: Card, Btn, Field, Combo, Stepper, Badge, ModernTable, charts, Toast and others", "17"]],
      [1.4 * inch, 4.2 * inch, 0.8 * inch], "Packages of the project")
P("In total the project has 69 Java source files and about 5,300 lines of code.")
H2("7.2 Object oriented concepts and where they are used")
table([["Concept", "Where it is used"],
       ["Classes and objects, constructors", "Order, OrderItem, Customer and all other model classes; several constructors in OrderItem."],
       ["Encapsulation and data hiding", "All fields are private. Order returns its item list as an unmodifiable list so that other classes must call addItem or removeItem."],
       ["Inheritance", "Customer and Staff extend Person; NoDiscount, PercentDiscount and FlatDiscount extend Discount; the four repositories extend FileRepository; the panels extend Page; exceptions extend LaundryException."],
       ["Abstraction, abstract classes", "Person.getRole(), Discount.amountOff(), encode(), describe(); FileRepository.idOf(), toRow(), fromRow(); Page."],
       ["Interfaces", "Billable, Exportable, Repository&lt;T&gt;, Navigator."],
       ["Polymorphism and overriding", "Each discount class gives its own amountOff(); each ServiceType constant overrides rate(); getRole() differs in Customer and Staff; the list of discounts is used through the Discount type."],
       ["Overloading", "Order.addItem(OrderItem) and addItem(GarmentType, ServiceType, int); three OrderItem constructors; OrderService.create(...) with and without a discount."],
       ["Generics", "Repository&lt;T&gt;, FileRepository&lt;T&gt; and the custom drop-down component Combo&lt;E&gt;."],
       ["Enumerations with behaviour", "ServiceType (pricing rule per constant), OrderStatus (next(), isFinal()), GarmentType, Role."],
       ["Collections framework", "ArrayList, LinkedHashMap, EnumMap, List.of, Optional; streams for statistics; records Summary, PriceEntry and Badge."],
       ["Exception handling", "Checked exceptions ValidationException, NotFoundException, InvalidStatusException; unchecked StorageException; the user interface catches them and shows messages."],
       ["Packages and access modifiers", "Six main packages; private, protected and public used on purpose (for example protected hooks in FileRepository)."],
       ["File handling", "java.nio.file Files.readAllLines and Files.write in FileRepository; invoice images and CSV export."],
       ["GUI with Swing", "JFrame, JDialog, JPanel with custom painting, layout managers, event listeners and timers for animation."],
       ["Input validation", "Validator class for names, phone, e-mail and amounts; business rules checked again in the services."],
       ["Front end and back end integration", "The panels call the services through AppContext; the services use repositories; no business logic is in the panels."]],
      [1.8 * inch, 4.6 * inch], "OOP concepts and their use in the project")
H2("7.3 Important algorithms")
H2("7.3.1 Price and bill calculation")
P("The price of one piece is the base price of the garment multiplied by a service factor (wash and fold 1.0, wash and iron 1.4, steam iron 0.6, dry clean 3.0 plus Rs 20), rounded to a whole rupee. "
  "An administrator's change replaces this value. For an order the program calculates:")
code("subtotal       = sum(quantity x unitPrice)\nexpressCharge  = express ? 25% of subtotal : 0\ndiscountAmount = discount.amountOff(subtotal + expressCharge)\ntaxable        = subtotal + expressCharge - discountAmount\nGST (5%)       = taxable x 0.05      (shown as CGST 2.5% + SGST 2.5%)\ntotal          = taxable + GST\nbalance        = total - amountPaid", 8)
P("As an example, test case TC10 has 5 shirts with wash and iron (Rs 28 each) and one suit with dry clean (Rs 380), which gives a subtotal of Rs 520; with the express charge of Rs 130 "
  "and a 10% discount the taxable amount is Rs 585 and the total with GST is Rs 614.25, which is exactly the value that the program produced.")
H2("7.3.2 Status flow")
P("The enumeration OrderStatus contains the order of the stages. The method <i>advance()</i> of Order asks the current status for its next status and throws an <i>InvalidStatusException</i> if the order is already final. "
  "When the new status is Delivered, the service credits the loyalty points (total divided by 10, rounded down) to the customer.")
H2("7.3.3 Persistence")
P("Each repository converts an object to an array of strings (<i>toRow</i>), the base class escapes and joins them and writes all lines. When reading, the base class splits and unescapes the line and calls <i>fromRow</i>. "
  "A line that cannot be converted is skipped and a message is written to the error stream. This template-method style keeps the four repositories very short.")
H2("7.4 Bill generation")
P("The bill is drawn by the class <i>InvoiceRenderer</i> on an A4 sized canvas (794 x 1123 pixels at 96 dpi) with Java2D. The same drawing code is used for the preview on the screen, for printing and for saving a PNG file, "
  "so all three are identical. The drawing includes the shop logo drawn from shapes, shop details, customer details, the item table with unit price and amount, the tax split, the amount in words, "
  "the PAID or DUE stamp and the terms at the bottom.")
H2("7.5 User interface implementation")
P("The classes in <i>ui.widgets</i> replace the standard Swing look. For example <i>Btn</i> paints rounded buttons with hover and pressed effects, <i>ModernTable</i> gives zebra rows and a clean header, "
  "<i>BarChart</i> and <i>DonutChart</i> animate when the dashboard is shown, and <i>Toast</i> displays short success messages. The theme colours are collected in the class <i>Theme</i>, so the look of the whole program can be changed in one place.")

# ================================================================== 8 TESTING
H1("8. Testing and Evaluation")
H2("8.1 Test strategy")
P("The business rules were tested by running the real service and model classes with a program written for this purpose (<i>tools/Check.java</i>). It creates a fresh data folder, executes each test with valid and invalid input, "
  "compares the result with the expected text and records the actual output. In this way the actual results in the test plan come from real execution and not from assumption. "
  "The screens were checked by using the application manually and by taking the screenshots shown in Chapter 9.")
H2("8.2 Test cases and results")
wb = openpyxl.load_workbook(os.path.join(ROOT, "docs", "Test_Plan_LSOMS.xlsx"))
ws = wb.worksheets[0]
rows = [r for r in ws.iter_rows(values_only=True)]
hdr = next(i for i, r in enumerate(rows) if r[0] == "Test Case ID")
tc = [["ID", "Module", "Description", "Input", "Expected", "Actual", "Status"]]
for r in rows[hdr + 1:]:
    if r[0]:
        tc.append([r[0], r[1], r[2], r[3], r[4], r[5], r[6]])
table(tc, [0.55 * inch, 0.65 * inch, 1.3 * inch, 1.0 * inch, 1.25 * inch, 1.15 * inch, 0.5 * inch], "Test cases and results", fs=8)
passed = sum(1 for r in tc[1:] if r[6] == "Pass")
P("Of the %d test cases, %d passed and %d failed. The full plan with the remarks column is supplied as the Excel file <i>Test_Plan_LSOMS.xlsx</i>." % (len(tc) - 1, passed, len(tc) - 1 - passed))
H2("8.3 Evaluation")
table([["Aspect", "Observation"],
       ["Valid inputs", "Orders, payments, status changes and price edits behave as expected and the totals agree with manual calculation."],
       ["Invalid inputs", "Wrong login, empty fields, names with digits, wrong phone numbers, bad e-mail, empty orders, wrong dates, overpayment, skipping a status, cancelling a delivered order, deleting a customer with orders and a zero price are all rejected with a clear message."],
       ["Persistence", "After the application context is created again from the same folder, all orders and totals are the same (TC24)."],
       ["Price history", "A price change does not affect an old order (TC21)."],
       ["Requirement coverage", "All 24 functional requirements of the SRS are implemented; the demonstration of more than 50% of them, excluding login, is therefore possible."]],
      [1.5 * inch, 4.9 * inch], "Evaluation summary")

# ================================================================== 9 SCREENSHOTS
H1("9. Application Screenshots")
P("The following screenshots were taken from the running application.")
for f, c in [("dashboard.png", "Dashboard with key figures and charts"), ("new.png", "New Order screen with live bill"),
             ("orders.png", "Orders list with search and status filter"), ("order_details.png", "Order details with the status tracker"),
             ("customers.png", "Customer management"), ("prices.png", "Price list with the administrator's edit options")]:
    figure(os.path.join(SHOT, f), c, width=6.2 * inch)
figure(os.path.join(ROOT, "docs", "bill_sample.png"), "Sample tax invoice (printable bill)", width=3.9 * inch, maxh=8.2 * inch)

# ================================================================== 10 RESULTS
H1("10. Results and Discussion")
P("The finished application fulfils the objectives set in Chapter 3. A complete order, from the registration of a customer to the delivery and the printed bill, can be handled in a few minutes. "
  "The main results are listed below.")
B(["The bill is calculated automatically and is always the same for the same input; the screen, the printed bill and the file show the same amounts.",
   "The status of every order and the balance of every customer can be found without searching a register; the dashboard shows the situation of the shop at one glance.",
   "Invalid data is stopped at the point of entry; data files contain only valid records, and a damaged line does not stop the program.",
   "The administrator can change prices and the old bills remain correct.",
   "All 25 test cases passed, including 13 that check invalid input or rules."])
H2("10.1 Discussion")
P("Keeping the calculated amounts out of the files proved useful: an error in a stored total can never occur, and a change in the tax rule would need to be made in only one place. "
  "Freezing the unit price in each item solved the problem of price changes affecting old bills; the price is a part of the order, not a reference to a table. "
  "Using an abstract <i>Discount</i> class made it easy to add the flat discount after the percentage discount was finished, without touching the order class.")
P("The choice of text files makes the program easy to install and to inspect, but it also limits the volume of data and does not allow two programs to write at the same time. "
  "For a shop with one counter this is acceptable; the repository interface leaves room to change it. Drawing the user interface components by hand needed more effort than using standard components, "
  "but it gave a consistent and modern appearance without external libraries.")
H2("10.2 Comparison with the existing methods")
table([["Feature", "Paper register", "Spreadsheet", "LSOMS"],
       ["Automatic bill with tax", "No", "Partly", "Yes"],
       ["Validation of input", "No", "No", "Yes"],
       ["Order status tracking", "Manual", "Manual", "Controlled flow"],
       ["Price control by role", "No", "No", "Yes"],
       ["Printed formatted bill", "Handwritten slip", "Separate work", "Yes"],
       ["Search and statistics", "Very slow", "Possible", "Built in"],
       ["Cost and installation", "None", "Low", "None, runs from a jar file"]], [1.9 * inch, 1.4 * inch, 1.4 * inch, 1.7 * inch], "Comparison with existing methods")

# ================================================================== 11 CONCLUSION
H1("11. Conclusion and Future Scope")
H2("11.1 Conclusion")
P("The Laundry Service Order Management System shows how the concepts of object oriented programming can be used to build a complete and useful application. "
  "The program offers customer management, order entry with automatic billing, status tracking, part payment, a professional bill, a price list that only the administrator can change, and a dashboard, "
  "and it stores its data in files. It was tested with valid and invalid input and all test cases passed. Working on the project gave me practical experience in analysing a problem, "
  "drawing UML models, dividing a program into layers, handling errors with exceptions and testing the result.")
H2("11.2 Future scope")
B(["Replace the text files by a database (for example SQLite through JDBC) by writing new classes for the Repository interface.",
   "Send SMS or e-mail messages to the customer when the order is ready.",
   "Add barcode or QR labels for garments and a bill number search with a scanner.",
   "Support several counters or branches with a shared database and a network version.",
   "Add reports for a selected period, daily cash closing and tax summaries, and export of reports to PDF.",
   "Add pick-up and home delivery scheduling, and online payment links.",
   "Add a password change function, more user accounts and an activity log.",
   "Add unit tests with a framework such as JUnit and an automatic build."])

# ================================================================== REFERENCES
H1("References")
refs = [
    "Oracle, <i>The Java Tutorials</i> - Creating a GUI with Swing, File I/O (NIO.2) and Exceptions. Oracle Corporation. docs.oracle.com/javase/tutorial",
    "Oracle, <i>Java Platform, Standard Edition 21 API Specification</i>. Oracle Corporation. docs.oracle.com/en/java/javase/21/docs/api",
    "H. Schildt, <i>Java: The Complete Reference</i>, McGraw-Hill Education.",
    "J. Bloch, <i>Effective Java</i>, Addison-Wesley.",
    "I. Sommerville, <i>Software Engineering</i>, Pearson Education.",
    "R. S. Pressman and B. R. Maxim, <i>Software Engineering: A Practitioner's Approach</i>, McGraw-Hill Education.",
    "G. Booch, J. Rumbaugh and I. Jacobson, <i>The Unified Modeling Language User Guide</i>, Addison-Wesley.",
    "IEEE Std 830-1998, <i>IEEE Recommended Practice for Software Requirements Specifications</i>, IEEE.",
    "Object Management Group, <i>Unified Modeling Language Specification</i>. omg.org/spec/UML",
    "National Institute of Standards and Technology, <i>Secure Hash Standard (FIPS PUB 180-4)</i>, for the SHA-256 algorithm.",
    "Mini-Project Instructions, Object Oriented Programming &amp; Java Lab (PCC-CS593), session 2026-27.",
]
for i, r in enumerate(refs, 1):
    S.append(Paragraph("[%d]&nbsp;&nbsp;%s" % (i, r), ParagraphStyle("ref", parent=body, leftIndent=28, firstLineIndent=-28)))

# ================================================================== APPENDIX
H1("Appendix A: Selected Source Code")
P("Only the most important parts are given here. The complete code is in the project folder and in the GitHub repository.")
H2("A.1 Discount.java (abstract class)")
code(src("model/Discount.java"))
H2("A.2 PercentDiscount.java (subclass overriding the abstract methods)")
code(src("model/PercentDiscount.java"))
H2("A.3 ServiceType.java (enum with constant-specific methods)")
code(src("model/ServiceType.java"))
H2("A.4 Order.java - bill calculation, status change and payment")
code(src("model/Order.java", 44, 127))
H2("A.5 FileRepository.java (generic abstract class for file storage)")
code(src("storage/FileRepository.java"), )
H2("A.6 Validator.java (input validation)")
code(src("util/Validator.java"))
H2("A.7 Custom exception hierarchy")
code(src("exception/LaundryException.java") + "\n" + src("exception/ValidationException.java") + "\n" + src("exception/InvalidStatusException.java"))
H1("Appendix B: How to Run the Application")
P("1. Install JDK 17 or newer. 2. Open the project folder and double-click <i>run.bat</i>, or run <i>java -jar LaundryOMS.jar</i> in a terminal. "
  "3. To build from source run <i>build.bat</i>. 4. Log in with <b>admin / admin123</b> (administrator) or <b>staff / staff123</b> (counter staff). "
  "On the first start some sample customers and orders are created; delete the <i>data</i> folder to start with empty data.")


# ================================================================== build
class Doc(BaseDocTemplate):
    def afterFlowable(self, fl):
        if isinstance(fl, Head):
            txt = fl.getPlainText()
            self.notify("TOCEntry", (fl._lvl, txt, self.page - (CHAP["start"] or 0) + 1 if CHAP["start"] else self.page))


def roman(n):
    vals = [(10, "x"), (9, "ix"), (5, "v"), (4, "iv"), (1, "i")]
    s = ""
    for v, r in vals:
        while n >= v:
            s += r; n -= v
    return s


def footer(c, d):
    c.saveState()
    c.setFont("TNR", 11)
    p = c.getPageNumber()
    w, h = c._pagesize
    st = CHAP["start"]
    if p == 1:
        pass
    elif st is None or p < st:
        c.drawCentredString(w / 2, 0.55 * inch, roman(p))
    else:
        c.drawCentredString(w / 2, 0.55 * inch, str(p - st + 1))
    c.restoreState()


doc = Doc(OUT, pagesize=A4, leftMargin=inch, rightMargin=inch, topMargin=inch, bottomMargin=inch,
          title="Mini-Project Report - %s" % TITLE, author=STUDENT)
fp = Frame(inch, inch, A4[0] - 2 * inch, A4[1] - 2 * inch, id="p")
la = landscape(A4)
fl = Frame(inch, inch, la[0] - 2 * inch, la[1] - 2 * inch, id="l")
doc.addPageTemplates([PageTemplate(id="port", frames=[fp], onPage=footer, pagesize=A4),
                      PageTemplate(id="land", frames=[fl], onPage=footer, pagesize=la)])
doc.multiBuild(S)
print("ok", state)
