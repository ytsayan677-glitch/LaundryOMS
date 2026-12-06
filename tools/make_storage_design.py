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

OUT, UML, DATA = sys.argv[1], sys.argv[2], sys.argv[3]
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



def rows(name, n=3):
    with open(os.path.join(DATA, name), encoding="utf8") as f:
        return [l.rstrip("\n") for l in f if l.strip()][:n]

def code(lines):
    st = ParagraphStyle("code", fontName="Courier", fontSize=8, leading=10.5, backColor=colors.HexColor("#F3F4F6"), borderPadding=4, spaceAfter=8, leftIndent=2)
    for l in lines:
        S.append(Paragraph(l.replace("&", "&amp;").replace("<", "&lt;"), st))

S.append(Spacer(1, 1.6 * inch))
S.append(Paragraph("DATABASE / FILE STORAGE DESIGN", title))
S.append(Paragraph("Laundry Service Order Management System (LSOMS)", ParagraphStyle("t2", parent=title, fontSize=18, leading=26)))
S.append(Spacer(1, 0.6 * inch))
table([["Course", "Object Oriented Programming &amp; Java Lab (PCC-CS593)"], ["Session", "2026-27"], ["Student", "Sayan Karmakar"],
       ["Roll number", "12130824012"], ["Date", "5 December 2026"]], [1.8 * inch, 4.4 * inch], head=False)
S.append(PageBreak())

H1("1. Introduction")
P("LSOMS keeps its data in plain text files instead of a database server. This choice follows the project brief (file handling) and keeps the program easy to run: "
  "copying the application folder is enough to move the whole shop to another computer. This document describes how the data is organised, how every file is laid out, "
  "how records are read and written, and which rules keep the data correct.")
H2("1.1 Why flat files")
B(["No installation or configuration; works anywhere Java runs.",
   "Files can be opened in a text editor for checking and can be backed up by copying the folder.",
   "The amount of data for one small shop (hundreds to a few thousand records) is small enough to be kept in memory.",
   "The storage layer is hidden behind the <i>Repository&lt;T&gt;</i> interface, so the files could later be replaced by a real database (for example SQLite) without changing the screens or the business rules."])

H1("2. Storage architecture")
P("Each file has one repository class. All of them extend the generic abstract class <i>FileRepository&lt;T&gt;</i>, which contains the common logic. "
  "A subclass only says how to get the id of an object (<i>idOf</i>), how to turn it into text fields (<i>toRow</i>) and how to build it back (<i>fromRow</i>).")
table([["File", "Repository class", "Entity", "Location"],
       ["customers.txt", "CustomerRepository", "Customer", "data/"],
       ["staff.txt", "StaffRepository", "Staff", "data/"],
       ["orders.txt", "OrderRepository", "Order (with its items)", "data/"],
       ["prices.txt", "PriceRepository", "PriceEntry", "data/"]], [1.3 * inch, 1.8 * inch, 1.7 * inch, 1.4 * inch])
P("Two more folders hold output files that are not read again by the program: <i>invoices/</i> (saved bills as PNG images) and <i>exports/</i> (CSV exports of orders).")
img = Image(os.path.join(UML, "File_Structure_ER_Diagram.png"))
w = 6.3 * inch
img.drawHeight = w * img.imageHeight / img.imageWidth
img.drawWidth = w
S.append(img)
S.append(Paragraph("Figure 1: Files and their relationships", cap))

H1("3. File format")
H2("3.1 General rules")
B(["Text files in UTF-8; one record per line; fields separated by the vertical bar character (|).",
   "The order and number of fields of each file is fixed (see Section 4).",
   "Inside a value a backslash is written as <b>\\\\</b>, the bar character as <b>\\p</b> and a line break as <b>\\n</b>, so an address containing a bar cannot break the record; the characters are restored when the file is read.",
   "Empty values are written as empty fields (two bars next to each other).",
   "Dates use ISO format yyyy-MM-dd; amounts use a decimal point and no currency symbol; booleans are true or false; enumerations are written by their constant name."])
H2("3.2 customers.txt")
table([["#", "Field", "Type", "Rules"],
       ["1", "id", "text", "Primary key, format CU-001, CU-002, ... generated by the system"],
       ["2", "name", "text", "Starts with a letter; letters, spaces, dots, apostrophes and hyphens only; 2 to 60 characters"],
       ["3", "phone", "text", "10 digits starting with 6, 7, 8 or 9; unique"],
       ["4", "email", "text", "Optional; must look like name@domain.tld"],
       ["5", "address", "text", "Optional"],
       ["6", "loyaltyPoints", "int", "0 or more; grows when an order is delivered"]], [0.4 * inch, 1.3 * inch, 0.8 * inch, 3.7 * inch])
code(rows("customers.txt"))
H2("3.3 staff.txt")
table([["#", "Field", "Type", "Rules"],
       ["1", "id", "text", "Primary key, ST-001, ST-002, ..."],
       ["2", "name", "text", "Full name of the employee"],
       ["3", "phone", "text", "10-digit number"],
       ["4", "email", "text", "E-mail address"],
       ["5", "username", "text", "Used to log in; unique, not case sensitive"],
       ["6", "passwordHash", "text", "SHA-256 hash in hexadecimal (64 characters); the password itself is never stored"],
       ["7", "role", "enum", "ADMIN or STAFF"]], [0.4 * inch, 1.3 * inch, 0.8 * inch, 3.7 * inch])
code(rows("staff.txt", 2))
H2("3.4 orders.txt")
table([["#", "Field", "Type", "Rules"],
       ["1", "id", "text", "Primary key, LD-0001, LD-0002, ..."],
       ["2", "customerId", "text", "Foreign key to customers.txt; must exist when the order is created"],
       ["3", "orderDate", "date", "Date the order was taken"],
       ["4", "dueDate", "date", "Not before orderDate"],
       ["5", "status", "enum", "RECEIVED, PROCESSING, READY, DELIVERED or CANCELLED"],
       ["6", "express", "boolean", "true adds 25% express charge"],
       ["7", "discount", "text", "NONE, PERCENT:&lt;value&gt; or FLAT:&lt;value&gt;"],
       ["8", "amountPaid", "decimal", "Total paid so far; never more than the order total"],
       ["9", "notes", "text", "Optional remark"],
       ["10", "items", "text", "One or more items separated by semicolons (Section 3.5)"]], [0.4 * inch, 1.3 * inch, 0.8 * inch, 3.7 * inch])
code(rows("orders.txt"))
P("The subtotal, express charge, discount amount, GST, total and balance are <b>not</b> stored. They are calculated from the items, the express flag, the discount and amountPaid every time they are needed. "
  "This avoids the same value being saved in two places and getting out of step.")
H2("3.5 Encoding of order items")
P("An order contains one or more items. They are written into the last field of the order line, one after the other, separated by a semicolon. Each item has four parts separated by a colon:")
code(["GARMENT:SERVICE:QUANTITY:UNITPRICE", "SHIRT:WASH_IRON:5:28.0;TROUSER:WASH_IRON:3:35.0"])
P("The first item means 5 shirts with wash &amp; iron at Rs 28.00 each. The unit price is saved with the item so that a later price change does not alter an old bill. "
  "Files written by an earlier version that had only three parts (without UNITPRICE) are still read correctly: the standard price is used for them.")
H2("3.6 prices.txt")
P("The standard prices are calculated in the program (garment base price x service factor). The file holds only the prices that the administrator has changed. An empty file means that all standard prices are in use.")
table([["#", "Field", "Type", "Rules"],
       ["1", "garment", "enum", "Part of the key; one of the 12 garment types"],
       ["2", "service", "enum", "Part of the key; WASH_FOLD, WASH_IRON, STEAM_IRON or DRY_CLEAN"],
       ["3", "price", "decimal", "Greater than zero"]], [0.4 * inch, 1.3 * inch, 0.8 * inch, 3.7 * inch])
P("Example (illustrative, shows a shirt wash and fold price changed to Rs 25):")
code(["SHIRT|WASH_FOLD|25.0"])

H1("4. How the files are read and written")
H2("4.1 Loading")
B(["At start-up each repository creates the data folder and file if they do not exist.",
   "Every line is split at the bar character, the fields are unescaped and passed to <i>fromRow</i>.",
   "The resulting objects are kept in a LinkedHashMap with the id as key, so that the original order is kept and a record is found quickly by its id.",
   "A damaged line (for example a wrong number of fields or a bad date) is skipped and reported on the error output; it does not stop the program."])
H2("4.2 Saving")
B(["Every add, update or delete changes the map first and then rewrites the whole file with <i>Files.write</i> in UTF-8.",
   "Because the complete file is rewritten each time, the file always matches the data shown on the screen.",
   "If the file cannot be written (for example the disk is full or the file is locked) a <i>StorageException</i> is thrown and the user sees a message."])
H2("4.3 Id generation")
P("New ids are made from the highest number already used in the file plus one (for example the next order after LD-0014 is LD-0015), so ids are never reused.")

H1("5. Data integrity")
table([["Rule", "Where it is checked"],
       ["Phone number unique", "CustomerService.add / update"],
       ["Customer exists for every order", "OrderService.create"],
       ["Customer with orders cannot be deleted", "CustomerService.delete"],
       ["Status changes only forward; cancel not after delivery", "Order.advance / Order.cancel"],
       ["Payment not above balance and not on cancelled orders", "Order.recordPayment"],
       ["Price greater than zero", "PriceService.update"],
       ["Unit price of old orders never changes", "Stored with each item in orders.txt"],
       ["Passwords not readable", "AuthService.hash (SHA-256)"]], [3.4 * inch, 2.8 * inch])

H1("6. Limits and possible improvements")
B(["Only one running copy of the program should use a data folder at a time (no file locking between programs).",
   "The whole file is rewritten at every change; this is fast for thousands of records but would be slow for very large shops.",
   "Backups are done by copying the data folder; an automatic backup could be added.",
   "A later version could replace the repositories by a database implementation of the same <i>Repository&lt;T&gt;</i> interface."])


def footer(c, d):
    c.saveState()
    c.setFont("TNR", 10)
    c.drawCentredString(A4[0] / 2, 0.5 * inch, "LSOMS - File Storage Design  |  Sayan Karmakar (12130824012)  |  Page %d" % d.page)
    c.restoreState()


doc = SimpleDocTemplate(OUT, pagesize=A4, leftMargin=inch, rightMargin=inch, topMargin=inch, bottomMargin=inch,
                        title="File Storage Design - LSOMS", author="Sayan Karmakar")
doc.build(S, onFirstPage=lambda c, d: None, onLaterPages=footer)
print("ok")
