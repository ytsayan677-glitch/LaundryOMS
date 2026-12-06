import laundry.model.*;
import laundry.ui.AppContext;
import laundry.ui.bill.InvoiceRenderer;
import laundry.ui.widgets.Theme;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

/** Dev helper: renders the bill of one order to a PNG and tests price editing. */
public class BillShot {
    public static void main(String[] a) throws Exception {
        Theme.install();
        AppContext ctx = AppContext.create(Path.of(a[1]));
        // price edit: change Shirt wash & fold to 25, check an old order keeps its price
        Order old = ctx.orders.get("LD-0001");
        double before = old.getTotal();
        Map<ServiceType, Double> m = new EnumMap<>(ServiceType.class);
        for (ServiceType s : ServiceType.values()) m.put(s, PriceBook.rate(GarmentType.SHIRT, s));
        m.put(ServiceType.WASH_FOLD, 25.0);
        ctx.prices.update(GarmentType.SHIRT, m);
        System.out.println("new shirt wash&fold price: " + PriceBook.rate(GarmentType.SHIRT, ServiceType.WASH_FOLD));
        System.out.println("new item price: " + new OrderItem(GarmentType.SHIRT, ServiceType.WASH_FOLD, 1).getUnitPrice());
        AppContext again = AppContext.create(Path.of(a[1]));
        System.out.println("after reload price: " + PriceBook.rate(GarmentType.SHIRT, ServiceType.WASH_FOLD));
        System.out.println("old order total unchanged: " + (again.orders.get("LD-0001").getTotal() == before));
        try {
            Map<ServiceType, Double> bad = new EnumMap<>(m);
            bad.put(ServiceType.DRY_CLEAN, 0.0);
            ctx.prices.update(GarmentType.SHIRT, bad);
            System.out.println("FAIL zero price accepted");
        } catch (Exception e) {
            System.out.println("zero price rejected: " + e.getMessage());
        }
        ctx.prices.reset(GarmentType.SHIRT);
        System.out.println("after reset: " + PriceBook.rate(GarmentType.SHIRT, ServiceType.WASH_FOLD));

        Order o = ctx.orders.get(a[2]);
        Customer c = ctx.customers.get(o.getCustomerId());
        int h = InvoiceRenderer.heightFor(o, c);
        BufferedImage img = new BufferedImage(InvoiceRenderer.W, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        InvoiceRenderer.paint(g, o, c, h);
        g.dispose();
        ImageIO.write(img, "png", new File(a[0]));
        System.out.println("height " + h + " words: " + InvoiceRenderer.amountInWords(o.getTotal()));
    }
}
