import csv, sys
from openpyxl import Workbook
from openpyxl.styles import Font, PatternFill, Alignment, Border, Side
from openpyxl.utils import get_column_letter

expected = {
 "TC01": "User is logged in and the dashboard opens (Sayan Karmakar)",
 "TC02": "User is logged in as Keya Karmakar (counter staff)",
 "TC03": "Error: Invalid username or password",
 "TC04": "Error: Please enter both username and password",
 "TC05": "Customer saved and a new ID (CU-xxx) is generated",
 "TC06": "Error: phone number already registered",
 "TC07": "Error: name must contain letters only",
 "TC08": "Error: phone must be a valid 10 digit number starting with 6-9",
 "TC09": "Error: e-mail address is not valid",
 "TC10": "Order saved; bill total = 614.25 (520 + 25% express - 10% discount + 5% GST)",
 "TC11": "Error: add at least one item",
 "TC12": "Error: due date cannot be before the order date",
 "TC13": "Error: payment exceeds the balance due",
 "TC14": "Payment accepted; balance due = 414.25",
 "TC15": "Status moves Received > In Process > Ready > Delivered",
 "TC16": "Error: order is already delivered",
 "TC17": "Error: a delivered order cannot be cancelled",
 "TC18": "61 loyalty points credited (total / 10)",
 "TC19": "Error: customer has existing orders and cannot be deleted",
 "TC20": "New orders use the new price 25.00",
 "TC21": "Existing order total stays 614.25",
 "TC22": "Error: price must be greater than zero",
 "TC23": "Price returns to the standard 20.00",
 "TC24": "All orders are present after the data files are reloaded",
 "TC25": "Invoice text lists the shop name and the TOTAL line",
}
invalid = {"TC03","TC04","TC06","TC07","TC08","TC09","TC11","TC12","TC13","TC16","TC17","TC19","TC22"}

wb = Workbook(); ws = wb.active; ws.title = "Test Plan"
ws["A1"] = "Software Test Plan - Laundry Service Order Management System (FreshFold)"
ws["A1"].font = Font(name="Calibri", size=14, bold=True)
ws["A2"] = "Student: Sayan Karmakar   |   Roll No.: 12130824012   |   Course: PCC-CS593 OOP & Java Lab"
ws["A3"] = "Actual results were produced by running the application's business logic (tools/Check.java)."
hdr = ["Test Case ID","Module Name","Test Case Description","Input Data","Expected Output","Actual Output","Test Status","Remarks"]
thin = Side(style="thin", color="BBBBBB")
for c, h in enumerate(hdr, 1):
    cell = ws.cell(row=5, column=c, value=h)
    cell.font = Font(bold=True, color="FFFFFF"); cell.fill = PatternFill("solid", fgColor="4F46E5")
    cell.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
    cell.border = Border(top=thin, bottom=thin, left=thin, right=thin)
r = 6
with open("tools/results.tsv", encoding="utf-8") as f:
    for row in csv.reader(f, delimiter="\t"):
        tid, mod, desc, inp, _, actual, status = row
        actual = actual.replace("?614.25", "Rs 614.25")
        vals = [tid, mod, desc, inp, expected[tid], actual, status, "Invalid input" if tid in invalid else "Valid input"]
        for c, v in enumerate(vals, 1):
            cell = ws.cell(row=r, column=c, value=v)
            cell.alignment = Alignment(wrap_text=True, vertical="top")
            cell.border = Border(top=thin, bottom=thin, left=thin, right=thin)
        ws.cell(row=r, column=7).font = Font(bold=True, color="059669" if status == "Pass" else "DC2626")
        ws.cell(row=r, column=7).alignment = Alignment(horizontal="center", vertical="top")
        r += 1
for i, w in enumerate([11, 14, 40, 34, 44, 44, 12, 14], 1):
    ws.column_dimensions[get_column_letter(i)].width = w
ws.freeze_panes = "A6"
ws.cell(row=r+1, column=1, value="Summary").font = Font(bold=True)
ws.cell(row=r+2, column=1, value="Total"); ws.cell(row=r+2, column=2, value=f"=COUNTA(A6:A{r-1})")
ws.cell(row=r+3, column=1, value="Passed"); ws.cell(row=r+3, column=2, value=f'=COUNTIF(G6:G{r-1},"Pass")')
ws.cell(row=r+4, column=1, value="Failed"); ws.cell(row=r+4, column=2, value=f'=COUNTIF(G6:G{r-1},"Fail")')
wb.save("docs/Test_Plan_LSOMS.xlsx")
print("rows", r-6)
