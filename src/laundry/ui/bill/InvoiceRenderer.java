package laundry.ui.bill;

import laundry.model.Customer;
import laundry.model.Order;
import laundry.model.OrderItem;
import laundry.model.OrderStatus;
import laundry.ui.widgets.Icons;
import laundry.ui.widgets.Theme;
import laundry.util.Money;
import laundry.util.ShopInfo;
import laundry.util.Validator;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.time.format.DateTimeFormatter;

/**
 * Draws the customer bill (logo, shop details, items, GST split, totals, amount in words).
 * The same drawing code is used for the on-screen preview, for printing and for saving as an image.
 */
public final class InvoiceRenderer {
    public static final int W = 794;
    private static final int ROW = 34;
    private static final int MARGIN = 40;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final Color INK = new Color(0x0F172A);
    private static final Color MUTE = new Color(0x64748B);
    private static final Color SOFT = new Color(0xF8FAFC);
    private static final Color LINE = new Color(0xE2E8F0);

    private InvoiceRenderer() {
    }

    /** Height of the bill for this order (it grows with the number of item lines). */
    public static int heightFor(Order o, Customer c) {
        BufferedImage probe = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = probe.createGraphics();
        int h = paint(g, o, c, 0);
        g.dispose();
        return Math.max(h, 1123);
    }

    /** Paints the bill. With pageHeight 0 nothing is cleared; returns the y where the bill ends. */
    public static int paint(Graphics2D g, Order o, Customer c, int pageHeight) {
        Theme.hints(g);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        if (pageHeight > 0) {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, W, pageHeight);
        }
        int right = W - MARGIN;

        // ---- header band with logo -------------------------------------------------------
        g.setPaint(new GradientPaint(0, 0, new Color(0x4338CA), W, 150, new Color(0x06B6D4)));
        g.fillRect(0, 0, W, 150);
        g.setColor(new Color(255, 255, 255, 22));
        g.fillOval(W - 210, -90, 300, 300);
        g.fillOval(-60, 90, 160, 160);
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(MARGIN, 36, 74, 74, 22, 22));
        Icons.draw(g, "wash", MARGIN + 15, 51, 44, new Color(0x4F46E5));
        g.setFont(Theme.font(Font.BOLD, 32f));
        g.drawString(ShopInfo.NAME, MARGIN + 94, 70);
        g.setFont(Theme.font(Font.BOLD, 12.5f));
        g.setColor(new Color(255, 255, 255, 235));
        g.drawString("LAUNDRY  SERVICES", MARGIN + 96, 91);
        g.setFont(Theme.font(Font.PLAIN, 12.5f));
        g.setColor(new Color(255, 255, 255, 200));
        g.drawString(ShopInfo.TAGLINE, MARGIN + 96, 110);

        g.setColor(Color.WHITE);
        g.setFont(Theme.font(Font.BOLD, 26f));
        drawRight(g, "TAX INVOICE", right, 62);
        g.setFont(Theme.font(Font.PLAIN, 13.5f));
        drawRight(g, "Invoice No:  " + o.getId(), right, 92);
        drawRight(g, "Date:  " + o.getOrderDate().format(DATE), right, 114);

        // ---- contact strip ----------------------------------------------------------------
        g.setColor(SOFT);
        g.fillRect(0, 150, W, 40);
        g.setColor(MUTE);
        g.setFont(Theme.font(Font.PLAIN, 11.5f));
        String contact = ShopInfo.ADDRESS + "   |   " + ShopInfo.PHONE + "   |   " + ShopInfo.EMAIL + "   |   GSTIN " + ShopInfo.GSTIN;
        drawCentered(g, contact, W / 2, 175);

        // ---- billed to / order details ----------------------------------------------------
        int y = 214;
        int boxW = (W - 2 * MARGIN - 20) / 2;
        box(g, MARGIN, y, boxW, 118);
        box(g, MARGIN + boxW + 20, y, boxW, 118);
        label(g, "BILLED TO", MARGIN + 18, y + 26);
        g.setColor(INK);
        g.setFont(Theme.font(Font.BOLD, 16f));
        g.drawString(fit(g, c == null ? "Customer" : c.getName(), boxW - 36), MARGIN + 18, y + 52);
        g.setFont(Theme.font(Font.PLAIN, 12.5f));
        g.setColor(MUTE);
        if (c != null) {
            g.drawString("Phone: " + c.getPhone(), MARGIN + 18, y + 74);
            g.drawString(fit(g, c.getEmail().isEmpty() ? "E-mail: —" : "E-mail: " + c.getEmail(), boxW - 36), MARGIN + 18, y + 92);
            g.drawString(fit(g, c.getAddress().isEmpty() ? "Address: —" : "Address: " + c.getAddress(), boxW - 36), MARGIN + 18, y + 110);
        }
        int x2 = MARGIN + boxW + 38;
        label(g, "ORDER DETAILS", x2, y + 26);
        detail(g, "Order date", o.getOrderDate().format(DATE), x2, y + 52, boxW - 36);
        detail(g, "Due date", o.getDueDate().format(DATE), x2, y + 72, boxW - 36);
        detail(g, "Service type", o.isExpress() ? "Express" : "Standard", x2, y + 92, boxW - 36);
        detail(g, "Status", o.getStatus().getLabel(), x2, y + 112, boxW - 36);

        // ---- items table ------------------------------------------------------------------
        y = 356;
        int tx = MARGIN, tw = W - 2 * MARGIN;
        g.setColor(new Color(0x4F46E5));
        g.fill(new RoundRectangle2D.Double(tx, y, tw, 38, 10, 10));
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(Font.BOLD, 12f));
        g.drawString("#", tx + 16, y + 24);
        g.drawString("DESCRIPTION", tx + 48, y + 24);
        g.drawString("SERVICE", tx + 270, y + 24);
        drawRight(g, "QTY", tx + 450, y + 24);
        drawRight(g, "RATE", tx + 560, y + 24);
        drawRight(g, "AMOUNT", tx + tw - 16, y + 24);
        y += 38;
        int n = 1;
        for (OrderItem i : o.getItems()) {
            if (n % 2 == 0) {
                g.setColor(SOFT);
                g.fillRect(tx, y, tw, ROW);
            }
            g.setColor(INK);
            g.setFont(Theme.font(Font.PLAIN, 13f));
            g.drawString(String.valueOf(n), tx + 16, y + 22);
            g.drawString(fit(g, i.getGarment().getLabel(), 210), tx + 48, y + 22);
            g.setColor(MUTE);
            g.drawString(i.getService().getLabel(), tx + 270, y + 22);
            g.setColor(INK);
            drawRight(g, String.valueOf(i.getQuantity()), tx + 450, y + 22);
            drawRight(g, Money.fmt(i.getUnitPrice()), tx + 560, y + 22);
            g.setFont(Theme.font(Font.BOLD, 13f));
            drawRight(g, Money.fmt(i.getAmount()), tx + tw - 16, y + 22);
            y += ROW;
            n++;
        }
        g.setColor(LINE);
        g.fillRect(tx, y, tw, 1);
        g.setColor(MUTE);
        g.setFont(Theme.font(Font.PLAIN, 12f));
        g.drawString("Total pieces: " + o.getPieces(), tx + 16, y + 24);
        y += 40;

        // ---- totals (right) and words / status (left) ----------------------------------------
        int totalsX = W - MARGIN - 300;
        int ty = y;
        double cgst = Validator.round2(o.getTax() / 2);
        double sgst = Validator.round2(o.getTax() - cgst);
        ty = totalLine(g, "Subtotal", Money.fmt(o.getSubtotal()), totalsX, right, ty, INK);
        if (o.isExpress()) ty = totalLine(g, "Express charge (25%)", Money.fmt(o.getExpressCharge()), totalsX, right, ty, INK);
        if (o.getDiscountAmount() > 0) {
            ty = totalLine(g, "Discount (" + o.getDiscount().describe() + ")", "-" + Money.fmt(o.getDiscountAmount()), totalsX, right, ty, new Color(0x059669));
        }
        ty = totalLine(g, "CGST (2.5%)", Money.fmt(cgst), totalsX, right, ty, INK);
        ty = totalLine(g, "SGST (2.5%)", Money.fmt(sgst), totalsX, right, ty, INK);
        ty += 6;
        g.setPaint(new GradientPaint(totalsX, ty, new Color(0x4338CA), right, ty, new Color(0x4F46E5)));
        g.fill(new RoundRectangle2D.Double(totalsX, ty, 300, 48, 12, 12));
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(Font.BOLD, 13f));
        g.drawString("GRAND TOTAL", totalsX + 16, ty + 30);
        g.setFont(Theme.font(Font.BOLD, 22f));
        drawRight(g, Money.fmt(o.getTotal()), right - 16, ty + 32);
        ty += 48 + 14;
        ty = totalLine(g, "Amount paid", Money.fmt(o.getAmountPaid()), totalsX, right, ty, new Color(0x059669));
        boolean cancelled = o.getStatus() == OrderStatus.CANCELLED;
        ty = totalLine(g, "Balance due", cancelled ? "—" : Money.fmt(o.getBalance()), totalsX, right, ty,
                o.isFullyPaid() ? new Color(0x059669) : new Color(0xDC2626));

        // left side: amount in words, notes, stamp
        int ly = y + 6;
        label(g, "AMOUNT IN WORDS", MARGIN, ly + 12);
        g.setColor(INK);
        g.setFont(Theme.font(Font.BOLD, 12.5f));
        for (String line : wrap(g, amountInWords(o.getTotal()), 330)) {
            ly += 20;
            g.drawString(line, MARGIN, ly + 14);
        }
        ly += 34;
        if (!o.getNotes().isBlank()) {
            label(g, "NOTES", MARGIN, ly + 12);
            g.setColor(INK);
            g.setFont(Theme.font(Font.PLAIN, 12.5f));
            for (String line : wrap(g, o.getNotes(), 330)) {
                ly += 18;
                g.drawString(line, MARGIN, ly + 14);
            }
            ly += 30;
        }
        String stamp = cancelled ? "CANCELLED" : o.isFullyPaid() ? "PAID" : "PAYMENT DUE";
        Color stampColor = cancelled ? new Color(0xDC2626) : o.isFullyPaid() ? new Color(0x059669) : new Color(0xD97706);
        stamp(g, stamp, stampColor, MARGIN + 130, Math.max(ly + 50, ty - 50));

        y = Math.max(ty, ly + 110) + 20;

        // ---- terms and signature --------------------------------------------------------------
        g.setColor(LINE);
        g.fillRect(MARGIN, y, W - 2 * MARGIN, 1);
        y += 24;
        label(g, "TERMS & CONDITIONS", MARGIN, y);
        g.setColor(MUTE);
        g.setFont(Theme.font(Font.PLAIN, 11.5f));
        String[] terms = {"1. Please check the items at the time of delivery; complaints are not accepted later.",
                "2. We are not responsible for colour bleeding, shrinkage or pre-existing damage.",
                "3. Clothes not collected within 30 days of the due date are not our responsibility.",
                "4. Prices include services as listed; GST charged as applicable."};
        int termY = y + 20;
        for (String t : terms) {
            g.drawString(t, MARGIN, termY);
            termY += 18;
        }
        g.setColor(INK);
        g.fillRect(right - 190, y + 54, 190, 1);
        g.setFont(Theme.font(Font.BOLD, 12f));
        drawRight(g, "Authorised Signatory", right, y + 72);
        g.setFont(Theme.font(Font.PLAIN, 11f));
        g.setColor(MUTE);
        drawRight(g, "For " + ShopInfo.FULL_NAME, right, y + 88);
        y = Math.max(termY, y + 96) + 24;

        // ---- footer band ----------------------------------------------------------------------
        int footerH = 46;
        if (pageHeight > 0) y = Math.max(y, pageHeight - footerH);
        g.setPaint(new GradientPaint(0, y, new Color(0x4338CA), W, y, new Color(0x06B6D4)));
        g.fillRect(0, y, W, footerH);
        g.setColor(Color.WHITE);
        g.setFont(Theme.font(Font.BOLD, 14f));
        drawCentered(g, "Thank you for choosing " + ShopInfo.NAME + "!  We look forward to serving you again.", W / 2, y + 29);
        return y + footerH;
    }

    // ---- helpers ------------------------------------------------------------------------------

    private static void box(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(SOFT);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 14, 14));
        g.setColor(LINE);
        g.draw(new RoundRectangle2D.Double(x + .5, y + .5, w - 1, h - 1, 14, 14));
    }

    private static void label(Graphics2D g, String text, int x, int y) {
        g.setColor(new Color(0x4F46E5));
        g.setFont(Theme.font(Font.BOLD, 11f));
        g.drawString(text, x, y);
    }

    private static void detail(Graphics2D g, String k, String v, int x, int y, int w) {
        g.setFont(Theme.font(Font.PLAIN, 12.5f));
        g.setColor(MUTE);
        g.drawString(k, x, y);
        g.setColor(INK);
        g.setFont(Theme.font(Font.BOLD, 12.5f));
        drawRight(g, v, x + w, y);
    }

    private static int totalLine(Graphics2D g, String k, String v, int x, int right, int y, Color valueColor) {
        g.setFont(Theme.font(Font.PLAIN, 13f));
        g.setColor(MUTE);
        g.drawString(k, x + 4, y + 18);
        g.setColor(valueColor);
        g.setFont(Theme.font(Font.BOLD, 13f));
        drawRight(g, v, right - 4, y + 18);
        g.setColor(new Color(0xF1F5F9));
        g.fillRect(x, y + 27, 300, 1);
        return y + 30;
    }

    private static void stamp(Graphics2D g, String text, Color color, int cx, int cy) {
        AffineTransform old = g.getTransform();
        g.rotate(Math.toRadians(-14), cx, cy);
        g.setFont(Theme.font(Font.BOLD, 26f));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 40, h = 50;
        Composite oc = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
        g.setColor(color);
        g.setStroke(new BasicStroke(3f));
        g.draw(new RoundRectangle2D.Double(cx - w / 2.0, cy - h / 2.0, w, h, 12, 12));
        g.drawString(text, cx - fm.stringWidth(text) / 2, cy + (fm.getAscent() - fm.getDescent()) / 2);
        g.setComposite(oc);
        g.setStroke(new BasicStroke(1f));
        g.setTransform(old);
    }

    private static void drawRight(Graphics2D g, String s, int xRight, int y) {
        g.drawString(s, xRight - g.getFontMetrics().stringWidth(s), y);
    }

    private static void drawCentered(Graphics2D g, String s, int cx, int y) {
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    private static String fit(Graphics2D g, String s, int maxW) {
        FontMetrics fm = g.getFontMetrics();
        if (fm.stringWidth(s) <= maxW) return s;
        while (s.length() > 1 && fm.stringWidth(s + "…") > maxW) s = s.substring(0, s.length() - 1);
        return s + "…";
    }

    private static java.util.List<String> wrap(Graphics2D g, String text, int maxW) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String w : text.split(" ")) {
            String test = cur.length() == 0 ? w : cur + " " + w;
            if (g.getFontMetrics().stringWidth(test) > maxW && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(w);
            } else {
                cur = new StringBuilder(test);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        return lines;
    }

    // ---- amount in words (Indian numbering) -------------------------------------------------------

    private static final String[] ONES = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
    private static final String[] TENS = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

    public static String amountInWords(double amount) {
        long paise = Math.round(amount * 100);
        long rupees = paise / 100, ps = paise % 100;
        String s = "Rupees " + (rupees == 0 ? "Zero" : words(rupees));
        if (ps > 0) s += " and " + words(ps) + " Paise";
        return s + " Only";
    }

    private static String words(long n) {
        if (n < 20) return ONES[(int) n];
        if (n < 100) return TENS[(int) (n / 10)] + (n % 10 > 0 ? " " + ONES[(int) (n % 10)] : "");
        if (n < 1000) return ONES[(int) (n / 100)] + " Hundred" + (n % 100 > 0 ? " " + words(n % 100) : "");
        if (n < 100000) return words(n / 1000) + " Thousand" + (n % 1000 > 0 ? " " + words(n % 1000) : "");
        if (n < 10000000) return words(n / 100000) + " Lakh" + (n % 100000 > 0 ? " " + words(n % 100000) : "");
        return words(n / 10000000) + " Crore" + (n % 10000000 > 0 ? " " + words(n % 10000000) : "");
    }
}
