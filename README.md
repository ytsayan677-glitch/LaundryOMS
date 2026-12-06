# FreshFold – Laundry Service Order Management System (LSOMS)

Individual mini-project for **OOP & Java Lab (PCC-CS593)**, session 2026-27
**Student:** Sayan Karmakar  |  **Roll No.:** 12130824012

A desktop application (Java Swing, no external libraries) that a laundry shop can use to register
customers, take orders, calculate bills, track every order from drop-off to delivery, record payments
and print invoices.

## Features

| Module | What it does |
|---|---|
| Login | SHA-256 hashed passwords, two roles (Administrator / Counter Staff) |
| Dashboard | KPI cards, 7-day revenue chart, orders-by-status donut, revenue by service, recent orders |
| New Order | Pick customer, add garments/services/quantities, express service, discount (% or flat), advance payment, live bill with GST |
| Orders | Search by ID/customer, filter by status, open invoice, delete, export to CSV |
| Order details | Status tracker (Received → In Process → Ready → Delivered), advance status, cancel, record payment |
| Bill | Professional tax invoice with shop logo/name/GSTIN, CGST + SGST split, amount in words, PAID / DUE stamp; print (or "Microsoft Print to PDF") or save as PNG. Shop details are in `util/ShopInfo.java` |
| Price edit | Administrators can change the price of any garment/service (stored in `data/prices.txt`); old bills keep the price they were sold at |
| Customers | Add / edit / delete / search, loyalty points earned on delivery |
| Price List | Rates of every garment for every service |

## Requirements

* JDK 17 or newer (developed and tested on JDK 21). No Maven / Gradle / extra jars needed.

## Run

Easiest – double click **`run.bat`** (uses the pre-built `LaundryOMS.jar`).

Or from a terminal in this folder:

```
java -jar LaundryOMS.jar
```

Build from source:

```
build.bat
```
(equivalent to `javac -encoding UTF-8 -d out <all .java files>` followed by `jar cfe LaundryOMS.jar laundry.Main -C out .`)

**Demo logins:** `admin / admin123` (Sayan Karmakar, administrator) and `staff / staff123` (Keya Karmakar, counter staff – cannot edit prices).
On the very first start a few sample customers and orders are created so the dashboard is not empty.
Delete the `data` folder to start from scratch.

## Data storage (file based)

All data lives in the `data` folder as plain text, one record per line, fields separated by `|`
(a `|` or new line inside a value is escaped).

| File | Columns |
|---|---|
| `customers.txt` | id, name, phone, email, address, loyaltyPoints |
| `staff.txt` | id, name, phone, email, username, passwordHash, role |
| `orders.txt` | id, customerId, orderDate, dueDate, status, express, discount, amountPaid, notes, items (`GARMENT:SERVICE:QTY:UNITPRICE;...`) |
| `prices.txt` | garment, service, price (only prices changed from the standard rate) |

Invoices are saved to `invoices/`, CSV exports to `exports/`.

## Project structure

```
src/laundry
 ├─ Main.java                  entry point
 ├─ exception/                 LaundryException (base), ValidationException, NotFoundException,
 │                             InvalidStatusException, StorageException
 ├─ model/                     Person (abstract) → Customer, Staff · Order, OrderItem · Discount (abstract)
 │                             → NoDiscount, PercentDiscount, FlatDiscount · enums · Billable, Exportable
 ├─ storage/                   Repository<T> (interface) → FileRepository<T> (abstract) → 3 concrete repos
 ├─ service/                   AuthService, CustomerService, OrderService, SampleData
 ├─ util/                      Validator, Money
 └─ ui/                        LoginFrame, MainFrame, AppContext, Navigator, Page
     ├─ panels/                Dashboard, NewOrder, Orders, OrderDialog, Customers, CustomerDialog, PriceList
     └─ widgets/               custom-painted Swing components (Card, Btn, Field, Combo, ModernTable, charts ...)
tools/                         dev helpers: Check.java (runs the business rules), Real.java / Shots.java (screenshots)
docs/screenshots/              screenshots of the running application
```

## OOP concepts – where to find them (for the viva)

| Concept | Example in the code |
|---|---|
| Classes & objects, constructors | `Order`, `OrderItem`, `Customer` |
| Encapsulation | private fields + getters/setters in all model classes; `Order` exposes `getItems()` as an unmodifiable list |
| Inheritance | `Customer`, `Staff` extend `Person`; `PercentDiscount` etc. extend `Discount`; repositories extend `FileRepository` |
| Abstraction / abstract classes | `Person.getRole()`, `Discount.amountOff()`, `FileRepository.toRow()/fromRow()` |
| Interfaces | `Billable`, `Exportable`, `Repository<T>`, `Navigator` |
| Polymorphism / overriding | `getRole()` per subclass, `amountOff()` per discount, constant-specific `rate()` in `ServiceType` enum |
| Overloading | `Order.addItem(OrderItem)` vs `addItem(GarmentType, ServiceType, int)`, `OrderItem` constructors, `OrderService.create(...)` |
| Generics | `Repository<T>`, `FileRepository<T>`, `Combo<E>` |
| Collections | `ArrayList`, `LinkedHashMap`, `EnumMap`, `List.of`, streams/records (`OrderService.Summary`) |
| Exception handling | custom checked exception hierarchy, caught in the UI and shown as friendly messages |
| Packages & access modifiers | `exception`, `model`, `storage`, `service`, `util`, `ui` – package-private helpers such as `FileRepository` internals |
| File handling | `java.nio.file` in `FileRepository` (UTF-8 text files), invoice and CSV export |
| GUI | Swing with custom Java2D painting (cards, shadows, animated charts, status tracker) |
| Input validation | `Validator` (name, phone, e-mail, amounts) + business rules in the services |

## Business rules

* Price per piece = garment base price × service rule (wash & fold 1.0×, wash & iron 1.4×, steam iron 0.6×, dry clean 3× + ₹20).
* Express adds 25% to the subtotal and halves the turnaround time.
* Discount (percent or flat) is applied before GST; GST is 5%.
* Orders move strictly Received → In Process → Ready → Delivered; they can be cancelled until delivered.
* Payments cannot exceed the balance and are not accepted on cancelled orders.
* A customer with existing orders cannot be deleted; phone numbers are unique.
* Loyalty points = total ÷ 10 (rounded down), credited when an order is delivered.

## Testing

`tools/Check.java` executes 20 test scenarios (valid + invalid input) against the real services and prints
PASS/FAIL. Run it with:

```
javac -encoding UTF-8 -cp out -d tools/out tools/Check.java
java -cp out;tools/out Check
```

## GitHub

Do not upload the `data/` folder if you add real customer information (it is listed in `.gitignore`).
