from uml_lib import *
import os, sys
fig, ax = canvas(24, 13, "File Structure / ER Diagram \u2013 LSOMS data files")
E = dict(fill="#E0F2FE", edge="#0369A1")
G = dict(fill="#FEF3C7", edge="#B45309")
cust = cls(ax, 1.0, 11.2, 5.8, "customers.txt  (Customer)", ["PK  id : text", "name : text", "phone : text  (unique)", "email : text", "address : text", "loyaltyPoints : int"], [], **E)
order = cls(ax, 9.0, 11.2, 6.2, "orders.txt  (Order)", ["PK  id : text", "FK  customerId : text", "orderDate : date", "dueDate : date", "status : enum", "express : boolean", "discount : text", "amountPaid : decimal", "notes : text", "items : list (encoded)"], [], **E)
item = cls(ax, 17.6, 11.2, 5.6, "Order item  (inside items field)", ["garment : enum", "service : enum", "quantity : int", "unitPrice : decimal  (frozen)"], [], fill="#F3E8FF", edge="#7E22CE")
staff = cls(ax, 1.0, 4.6, 5.8, "staff.txt  (Staff)", ["PK  id : text", "name : text", "phone : text", "email : text", "username : text  (unique)", "passwordHash : SHA-256", "role : ADMIN | STAFF"], [], **E)
price = cls(ax, 9.0, 4.2, 6.2, "prices.txt  (PriceEntry)", ["PK  garment : enum", "PK  service : enum", "price : decimal  (override)"], [], **E)
gar = cls(ax, 17.6, 5.4, 5.6, "GarmentType  (enum in code)", ["SHIRT, TSHIRT, TROUSER, JEANS", "KURTA, SAREE, SUIT, JACKET", "BEDSHEET, BLANKET, CURTAIN, TOWEL"], [], stereo="enumeration", **G)
srv = cls(ax, 17.6, 2.6, 5.6, "ServiceType  (enum in code)", ["WASH_FOLD, WASH_IRON", "STEAM_IRON, DRY_CLEAN"], [], stereo="enumeration", **G)
rel(ax, [anchor(cust, "r", 0.5), (9.0, anchor(cust, "r", 0.5)[1])], "assoc")
y = anchor(cust, "r", 0.5)[1]
label(ax, 7.4, y + 0.3, "1", 11); label(ax, 8.6, y + 0.3, "*", 11); label(ax, 8.0, y - 0.35, "places", 10, style="italic")
rel(ax, [anchor(order, "r", 0.7), (17.6, anchor(order, "r", 0.7)[1])], "comp")
y2 = anchor(order, "r", 0.7)[1]
label(ax, 16.4, y2 + 0.3, "1..*", 10.5); label(ax, 16.4, y2 - 0.35, "contains", 10, style="italic")
rel(ax, [anchor(item, "b", 0.5), anchor(gar, "t", 0.5)], "assoc")
rel(ax, [anchor(price, "r", 0.5), (17.6, anchor(price, "r", 0.5)[1])], "dep")
label(ax, 16.4, anchor(price, "r", 0.5)[1] + 0.3, "overrides rate of", 9.5)
ax.text(1.0, 11.75, "Relations are kept by ids and codes in the files; there are no foreign-key constraints, the services check them.", fontsize=10.5, color=GREY, style="italic")
ax.text(9.0, 0.7, "Dashed arrow: the price in prices.txt replaces the standard rate (garment base price x service factor) for new order items.", fontsize=10, color=GREY, style="italic")
save(fig, os.path.join(sys.argv[1], "File_Structure_ER_Diagram.png"))
