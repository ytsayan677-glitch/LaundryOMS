package laundry.ui.bill;

import laundry.model.Customer;
import laundry.model.Order;
import laundry.ui.widgets.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Shows the formatted bill and lets the user print it or save it as an image. */
public class BillDialog extends JDialog {
    private final Order order;
    private final Customer customer;
    private final int pageH;

    public BillDialog(Window owner, Order order, Customer customer) {
        super(owner, "Bill – " + order.getId(), ModalityType.APPLICATION_MODAL);
        this.order = order;
        this.customer = customer;
        this.pageH = InvoiceRenderer.heightFor(order, customer);

        JComponent paper = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(InvoiceRenderer.W, pageH);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                InvoiceRenderer.paint(g2, order, customer, pageH);
                g2.dispose();
            }
        };
        JPanel holder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 22));
        holder.setBackground(new Color(0xCBD5E1));
        holder.add(paper);
        JScrollPane sp = new JScrollPane(holder);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(24);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(new EmptyBorder(14, 22, 14, 22));
        bar.add(Theme.label("Tip: choose “Microsoft Print to PDF” in the print window to get a PDF.", Font.PLAIN, 12.5f, Theme.MUTED), BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        Btn close = new Btn("Close", Btn.Kind.GHOST);
        close.addActionListener(e -> dispose());
        Btn save = new Btn("Save as image", Btn.Kind.SECONDARY);
        save.addActionListener(e -> saveImage());
        Btn print = new Btn("Print bill");
        print.addActionListener(e -> print());
        buttons.add(close);
        buttons.add(save);
        buttons.add(print);
        bar.add(buttons, BorderLayout.EAST);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sp, BorderLayout.CENTER);
        root.add(bar, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setSize(InvoiceRenderer.W + 60, 860);
        setLocationRelativeTo(owner);
    }

    private void print() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Bill " + order.getId());
        job.setPrintable((Graphics gr, PageFormat pf, int page) -> {
            if (page > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g = (Graphics2D) gr;
            g.translate(pf.getImageableX(), pf.getImageableY());
            double s = Math.min(pf.getImageableWidth() / InvoiceRenderer.W, pf.getImageableHeight() / pageH);
            g.scale(s, s);
            InvoiceRenderer.paint(g, order, customer, pageH);
            return Printable.PAGE_EXISTS;
        });
        try {
            if (job.printDialog()) job.print();
        } catch (PrinterException ex) {
            Dialogs.error(this, "Printing failed: " + ex.getMessage());
        }
    }

    private void saveImage() {
        try {
            Path dir = Path.of("invoices");
            Files.createDirectories(dir);
            File file = dir.resolve(order.getId() + ".png").toFile();
            int scale = 2;
            BufferedImage img = new BufferedImage(InvoiceRenderer.W * scale, pageH * scale, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.scale(scale, scale);
            InvoiceRenderer.paint(g, order, customer, pageH);
            g.dispose();
            ImageIO.write(img, "png", file);
            Toast.success(this, "Saved to invoices/" + file.getName());
        } catch (IOException ex) {
            Dialogs.error(this, "Could not save the bill: " + ex.getMessage());
        }
    }
}
