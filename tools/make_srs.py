import sys, os
from reportlab.lib.pagesizes import A4
from reportlab.lib.units import inch
from reportlab.lib import colors
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.enums import TA_JUSTIFY, TA_CENTER
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, PageBreak, Image
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont

F = "C:/Windows/Fonts/"
pdfmetrics.registerFont(TTFont("TNR", F + "times.ttf"))
pdfmetrics.registerFont(TTFont("TNR-B", F + "timesbd.ttf"))
pdfmetrics.registerFont(TTFont("TNR-I", F + "timesi.ttf"))
pdfmetrics.registerFont(TTFont("TNR-BI", F + "timesbi.ttf"))
pdfmetrics.registerFontFamily("TNR", normal="TNR", bold="TNR-B", italic="TNR-I", boldItalic="TNR-BI")

OUT, UML = sys.argv[1], sys.argv[2]
body = ParagraphStyle("b", fontName="TNR", fontSize=12, leading=18, alignment=TA_JUSTIFY, spaceAfter=6)
h1 = ParagraphStyle("h1", fontName="TNR-B", fontSize=14, leading=20, spaceBefore=14, spaceAfter=8)
h2 = ParagraphStyle("h2", fontName="TNR-B", fontSize=12.5, leading=18, spaceBefore=8, spaceAfter=4)
cell = ParagraphStyle("c", fontName="TNR", fontSize=10.5, leading=13.5)
cellb = ParagraphStyle("cb", parent=cell, fontName="TNR-B")
title = ParagraphStyle("t", fontName="TNR-B", fontSize=22, leading=30, alignment=TA_CENTER, spaceAfter=10)
center = ParagraphStyle("ce", parent=body, alignment=TA_CENTER)
cap = ParagraphStyle("cap", parent=center, fontName="TNR-I", fontSize=11)

S = []
P = lambda t: S.append(Paragraph(t, body))
H1 = lambda t: S.append(Paragraph(t, h1))
H2 = lambda t: S.append(Paragraph(t, h2))
B = lambda items: [S.append(Paragraph("\u2022&nbsp;&nbsp;" + i, ParagraphStyle("li", parent=body, leftIndent=18, firstLineIndent=-10, spaceAfter=2))) for i in items]


def table(rows, widths, head=True):
    data = [[Paragraph(str(c), cellb if (head and i == 0) else cell) for c in r] for i, r in enumerate(rows)]
    t = Table(data, colWidths=widths, repeatRows=1 if head else 0)
    st = [("GRID", (0, 0), (-1, -1), 0.6, colors.black), ("VALIGN", (0, 0), (-1, -1), "TOP"),
          ("TOPPADDING", (0, 0), (-1, -1), 3), ("BOTTOMPADDING", (0, 0), (-1, -1), 3)]
    if head:
        st.append(("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#E5E7EB")))
    t.setStyle(TableStyle(st))
    S.append(t)
    S.append(Spacer(1, 8))


# ---------------------------------------------------------------- cover
S.append(Spacer(1, 1.6 * inch))
S.append(Paragraph("SOFTWARE REQUIREMENTS SPECIFICATION", title))
S.append(Paragraph("for", center))
S.append(Paragraph("Laundry Service Order Management System (LSOMS)", ParagraphStyle("t2", parent=title, fontSize=18, leading=26)))
S.append(Spacer(1, 0.6 * inch))
table([["Course", "Object Oriented Programming &amp; Java Lab (PCC-CS593)"],
       ["Session", "2026-27"],
       ["Student", "Sayan Karmakar"],
       ["Roll number", "12130824012"],
       ["Document version", "1.0"],
       ["Date", "5 December 2026"]], [1.8 * inch, 4.4 * inch], head=False)
S.append(PageBreak())

# ---------------------------------------------------------------- 1
H1("1. Introduction")
H2("1.1 Purpose")
P("This document describes the requirements of the Laundry Service Order Management System (LSOMS), a desktop application for a small laundry shop. "
  "It states what the software must do, the rules it must follow and the limits it works within. The document is meant for the course instructor who evaluates the project and for anyone who later maintains or extends the software.")
H2("1.2 Problem statement and objectives")
P("A small laundry shop records orders on paper, which leads to wrong totals, lost slips and no clear view of pending work and payments. The objective of this project is to provide a simple desktop program that registers customers, accepts orders, calculates bills correctly, tracks every order until delivery, records payments, prints a proper bill and lets only the administrator change prices.")
H2("1.3 Scope")
P("LSOMS lets a counter employee register customers, take laundry orders, calculate the bill, follow an order from drop-off to delivery, record payments and print a bill. "
  "An administrator can additionally change the price list. All data is stored in plain text files, so the system needs no database server and runs on a single computer. "
  "Online booking, pick-up and delivery tracking by GPS, and payment-gateway integration are outside the scope of this version.")
H2("1.4 Definitions and abbreviations")
table([["Term", "Meaning"],
       ["LSOMS", "Laundry Service Order Management System"],
       ["SRS", "Software Requirements Specification"],
       ["GST", "Goods and Services Tax; charged at 5% on laundry services in this system, shown on the bill as CGST 2.5% + SGST 2.5%"],
       ["Express order", "An order that is processed faster; it costs 25% extra and the turnaround time is halved"],
       ["Garment", "A type of clothing or linen (for example shirt, saree, bedsheet)"],
       ["Service", "The treatment given to a garment: wash &amp; fold, wash &amp; iron, steam iron or dry clean"],
       ["Order status", "Received, In Process, Ready, Delivered or Cancelled"],
       ["GUI", "Graphical user interface (built with Java Swing)"]], [1.5 * inch, 4.7 * inch])
H2("1.5 References")
B(["Mini-Project Instructions, OOP &amp; Java Lab (PCC-CS593), session 2026-27.",
   "IEEE Std 830-1998, Recommended Practice for Software Requirements Specifications.",
   "Oracle, The Java Tutorials and Java SE 21 API documentation (Swing, java.nio.file, java.time)."])
H2("1.6 Overview of the document")
P("Section 2 gives the general description of the product. Section 3 lists the specific functional, interface and non-functional requirements. "
  "Section 4 collects the business rules, and Section 5 describes the main use cases and traceability to the design diagrams.")

# ---------------------------------------------------------------- 2
H1("2. Overall description")
H2("2.1 Product perspective")
P("LSOMS is a stand-alone Java application with three layers: a Swing user interface, a service layer that holds the business rules, and a storage layer that reads and writes text files. "
  "The layers are separated so that, for example, the file storage could later be replaced by a database without changing the user interface.")
H2("2.2 Product functions")
B(["Log in with a user name and password (two roles).",
   "Show a dashboard with key figures and charts.",
   "Add, edit, search and delete customers; keep loyalty points.",
   "Create orders with several garment/service lines, express option, discount and advance payment.",
   "Calculate the bill automatically, including discount and GST.",
   "Move an order through Received, In Process, Ready and Delivered, or cancel it.",
   "Record full or partial payments.",
   "Search, filter and export orders to a CSV file.",
   "Show and print a formatted tax invoice, or save it as an image.",
   "View the price list; the administrator can edit and reset prices."])
H2("2.3 User classes")
table([["User", "Description", "Permissions"],
       ["Counter staff (Keya Karmakar)", "Works at the shop counter every day. Basic computer skills.", "Everything except editing prices."],
       ["Administrator (Sayan Karmakar)", "Owner or manager of the shop.", "All staff functions and price editing."]], [1.8 * inch, 2.4 * inch, 2.0 * inch])
H2("2.4 Operating environment")
B(["Windows, Linux or macOS with JDK/JRE 17 or newer (developed on Java 21).",
   "Screen of at least 1280 x 720 pixels; a printer is optional (\"Microsoft Print to PDF\" can be used).",
   "No external libraries, no database server, no internet connection."])
H2("2.5 Design and implementation constraints")
B(["Java is the only programming language; the GUI uses Swing/Java2D.",
   "Object-oriented design: inheritance, abstraction, interfaces, polymorphism, overloading, generics and exception handling must be used.",
   "Data persistence is by file handling (text files in the <i>data</i> folder).",
   "Passwords must not be stored in clear text."])
H2("2.6 Assumptions and dependencies")
B(["One user works with the data files at a time (no concurrent multi-user access).",
   "The shop's name, address, phone number and GSTIN are set in the code (<i>ShopInfo.java</i>) and printed on every bill.",
   "The computer's date is correct, because order and due dates are taken from it."])

H2("2.7 Hardware requirements")
table([["Item", "Minimum", "Recommended"],
       ["Processor", "Dual-core, 1.5 GHz", "Quad-core, 2.0 GHz or better"],
       ["Memory", "2 GB", "4 GB or more"],
       ["Disk space", "50 MB free", "200 MB free (saved bills, exports)"],
       ["Display", "1280 x 720", "1920 x 1080"],
       ["Printer", "Not required", "Any printer or a PDF printer"]], [1.6 * inch, 2.2 * inch, 2.4 * inch])
H2("2.8 Software requirements")
B(["Operating system: Windows 10/11, Linux or macOS.",
   "Java Runtime Environment or JDK 17 or newer (developed and tested with JDK 21).",
   "No additional libraries or database software."])
H2("2.9 System limitations")
B(["Only one running copy of the program should use a data folder at a time; there is no multi-user or network operation.",
   "Data is kept in text files and the whole file is rewritten at each change, which suits a small shop but not very large volumes.",
   "There is no automatic backup, no SMS or e-mail notification and no online payment.",
   "Shop details printed on the bill are set in the source code; the interface is in English only."])

# ---------------------------------------------------------------- 3
H1("3. Specific requirements")
H2("3.1 Functional requirements")
fr = [
 ["ID", "Requirement", "Priority"],
 ["FR-01", "The system shall ask for a user name and password and allow access only when both match a stored staff account. Empty fields or wrong credentials shall show an error message.", "High"],
 ["FR-02", "Passwords shall be stored only as SHA-256 hashes.", "High"],
 ["FR-03", "The system shall support the roles Administrator and Counter staff and shall hide or block functions the role may not use.", "High"],
 ["FR-04", "The system shall register a customer with name, phone, e-mail (optional) and address (optional) and give each customer a unique ID.", "High"],
 ["FR-05", "The system shall validate customer data: name with letters only, phone number of 10 digits starting with 6-9, valid e-mail format, unique phone number.", "High"],
 ["FR-06", "The system shall allow editing, searching (by name, phone or ID) and deleting customers. A customer who has orders shall not be deleted.", "High"],
 ["FR-07", "The system shall create an order for a customer with one or more lines of garment, service and quantity.", "High"],
 ["FR-08", "The system shall reject an order that has no item, a quantity below 1, or a due date before the order date.", "High"],
 ["FR-09", "The system shall suggest a due date from the service turnaround time and halve it for express orders.", "Medium"],
 ["FR-10", "The system shall calculate subtotal, express charge, discount, GST and total and show them live while the order is being entered.", "High"],
 ["FR-11", "The system shall support a percentage discount, a flat discount or no discount, applied before GST.", "Medium"],
 ["FR-12", "The system shall allow an advance payment when the order is created and further payments later. A payment shall not exceed the balance and shall not be accepted for a cancelled order.", "High"],
 ["FR-13", "The system shall move an order only in the sequence Received, In Process, Ready, Delivered, and shall allow cancellation until the order is delivered.", "High"],
 ["FR-14", "When an order is delivered, the system shall add loyalty points (total divided by 10, rounded down) to the customer.", "Low"],
 ["FR-15", "The system shall list all orders, search them by order ID or customer and filter them by status.", "High"],
 ["FR-16", "The system shall export the order list to a CSV file.", "Low"],
 ["FR-17", "The system shall show a bill with shop name and logo, GSTIN, customer details, item lines, CGST/SGST split, total, amount in words and a PAID or DUE stamp.", "High"],
 ["FR-18", "The system shall print the bill or save it as a PNG image.", "Medium"],
 ["FR-19", "The system shall show a dashboard with number of orders, pending orders, revenue, a 7-day revenue chart, orders by status and recent orders.", "Medium"],
 ["FR-20", "The system shall show the price of every garment for every service.", "Medium"],
 ["FR-21", "An administrator shall be able to change the price of a garment/service (price greater than zero) and reset it to the standard price. The change shall be kept after restart.", "High"],
 ["FR-22", "A bill that was already created shall keep the prices that applied when the order was placed, even if prices change later.", "High"],
 ["FR-23", "The system shall save customers, orders, staff and changed prices to files immediately after every change and load them again at start-up.", "High"],
 ["FR-24", "On the first start the system shall create sample customers and orders so that the dashboard is not empty.", "Low"],
]
table(fr, [0.7 * inch, 4.9 * inch, 0.7 * inch])

H2("3.2 External interface requirements")
H2("3.2.1 User interface")
B(["Login window, then a main window with a side menu: Dashboard, New Order, Orders, Customers, Price List.",
   "Order details, customer form, price form and bill are shown as dialogs.",
   "Errors are shown as short, readable messages; successful actions show a small notification.",
   "Colours, fonts and spacing are the same on all screens."])
H2("3.2.2 Hardware and software interfaces")
B(["Printer through the Java printing API (optional).",
   "File system: the application reads and writes the folders <i>data</i>, <i>invoices</i> and <i>exports</i>."])
H2("3.2.3 Data files")
table([["File", "Content"],
       ["customers.txt", "id, name, phone, e-mail, address, loyalty points"],
       ["staff.txt", "id, name, phone, e-mail, user name, password hash, role"],
       ["orders.txt", "id, customer id, order date, due date, status, express flag, discount, amount paid, notes, items"],
       ["prices.txt", "garment, service, price (only prices that differ from the standard rate)"]], [1.5 * inch, 4.7 * inch])

H2("3.3 Non-functional requirements")
table([["ID", "Category", "Requirement"],
       ["NFR-01", "Usability", "A new employee shall be able to create an order within about two minutes without training; every field gives feedback when its value is invalid."],
       ["NFR-02", "Performance", "Screens shall open in under one second and the bill shall be recalculated immediately for up to a few thousand orders."],
       ["NFR-03", "Reliability", "Invalid input or a damaged line in a data file shall not crash the program; custom exceptions are caught and shown to the user."],
       ["NFR-04", "Security", "Hashed passwords, role-based access to price editing, and no sensitive data in the source repository (the data folder is excluded)."],
       ["NFR-05", "Portability", "The program shall run on any system with Java 17 or newer, without installation."],
       ["NFR-06", "Maintainability", "Code is split in packages (model, storage, service, ui, util, exception); each class has a single purpose and the storage can be replaced independently."],
       ["NFR-07", "Data integrity", "Money is rounded to two decimals; totals shown on screen, on the bill and in the file always agree."]], [0.8 * inch, 1.1 * inch, 4.3 * inch])

# ---------------------------------------------------------------- 4
H1("4. Business rules")
table([["ID", "Rule"],
       ["BR-01", "Price of one piece = base price of the garment x service factor: wash &amp; fold 1.0, wash &amp; iron 1.4, steam iron 0.6, dry clean 3.0 plus Rs 20."],
       ["BR-02", "Express service adds 25% of the subtotal."],
       ["BR-03", "Discount is deducted before GST. GST is 5%."],
       ["BR-04", "Order status can only move forward one step at a time; a delivered or cancelled order is final."],
       ["BR-05", "Total payments of an order can never be more than the order total."],
       ["BR-06", "Phone numbers are unique; a customer with orders cannot be deleted."],
       ["BR-07", "Only an administrator may change prices."]], [0.8 * inch, 5.4 * inch])

# ---------------------------------------------------------------- 5
H1("5. Use cases and design models")
P("The actors and their use cases are shown in Figure 1. The detailed flow of the most important use case, <i>Create Order</i>, is below. "
  "The class, sequence, activity and state chart diagrams are given in the design chapter of the project report.")
img = Image(os.path.join(UML, "Use_Case_Diagram.png"))
w = 5.9 * inch
img.drawHeight = w * img.imageHeight / img.imageWidth
img.drawWidth = w
S.append(img)
S.append(Paragraph("Figure 1: Use case diagram of LSOMS", cap))
H2("5.1 Use case: Create Order")
table([["Item", "Description"],
       ["Actor", "Counter staff or administrator"],
       ["Pre-condition", "The user is logged in and the customer is registered."],
       ["Main flow", "1. User opens New Order and selects the customer.<br/>2. User adds garments, services and quantities; the bill updates live.<br/>"
                     "3. User chooses express, discount and an advance payment if wanted.<br/>4. User presses Create order.<br/>"
                     "5. System validates the data, saves the order with status Received and shows the bill."],
       ["Alternative flow", "At step 5 the data is invalid: the system shows a message and nothing is saved; the user corrects the input."],
       ["Post-condition", "The order is stored in orders.txt with status Received and the balance is calculated."]], [1.4 * inch, 4.8 * inch])
H2("5.2 Use case: Edit Prices")
table([["Item", "Description"],
       ["Actor", "Administrator"],
       ["Pre-condition", "The administrator is logged in."],
       ["Main flow", "1. Administrator opens the Price List and chooses Edit prices for a garment.<br/>2. Enters new prices for the services.<br/>3. System checks that every price is greater than zero and saves it."],
       ["Alternative flow", "Counter staff cannot see the edit buttons. A price of zero or a non-number is rejected."],
       ["Post-condition", "New orders use the new price; old orders keep their price."]], [1.4 * inch, 4.8 * inch])

H1("6. Requirement traceability")
table([["Requirement group", "Implemented in (package / class)", "Verified by"],
       ["FR-01 to FR-03", "service.AuthService, ui.LoginFrame", "Test cases TC01-TC04"],
       ["FR-04 to FR-06, FR-14", "service.CustomerService, util.Validator", "TC05-TC09, TC18, TC19"],
       ["FR-07 to FR-13", "service.OrderService, model.Order, model.OrderItem", "TC10-TC17"],
       ["FR-17, FR-18", "ui.bill.InvoiceRenderer, ui.bill.BillDialog", "TC25"],
       ["FR-20 to FR-22", "service.PriceService, model.PriceBook", "TC20-TC23"],
       ["FR-23", "storage.FileRepository and subclasses", "TC24"]], [1.7 * inch, 2.7 * inch, 1.8 * inch])
P("The test cases are listed in <i>Test_Plan_LSOMS.xlsx</i>; all 25 were executed and passed.")


def footer(c, d):
    c.saveState()
    c.setFont("TNR", 10)
    c.drawCentredString(A4[0] / 2, 0.5 * inch, "LSOMS - Software Requirements Specification  |  Sayan Karmakar (12130824012)  |  Page %d" % d.page)
    c.restoreState()


doc = SimpleDocTemplate(OUT, pagesize=A4, leftMargin=inch, rightMargin=inch, topMargin=inch, bottomMargin=inch,
                        title="SRS - Laundry Service Order Management System", author="Sayan Karmakar")
doc.build(S, onFirstPage=lambda c, d: None, onLaterPages=footer)
print("ok")
