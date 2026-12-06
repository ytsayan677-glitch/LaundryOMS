package laundry.ui.panels;

import laundry.model.GarmentType;
import laundry.model.Order;
import laundry.model.PriceBook;
import laundry.model.Role;
import laundry.model.ServiceType;
import laundry.ui.AppContext;
import laundry.ui.Navigator;
import laundry.ui.Page;
import laundry.ui.widgets.*;
import laundry.util.Money;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class PriceListPanel extends Page {
    private final ModernTable table;

    public PriceListPanel(AppContext ctx, Navigator nav) {
        super(ctx, nav);
        JPanel info = new JPanel(new GridLayout(1, 3, 0, 0));
        info.setOpaque(false);
        info.add(infoCard("clock", Theme.WARN, "Turnaround", "Wash 2 days  ·  Iron 1 day  ·  Dry clean 4 days"));
        info.add(infoCard("rupee", Theme.PRIMARY, "Express service", "+" + (int) (Order.EXPRESS_RATE * 100) + "% and the turnaround time is halved"));
        info.add(infoCard("tag", Theme.SUCCESS, "GST", (int) (Order.GST_RATE * 100) + "% added on the discounted amount"));

        Btn edit = new Btn("Edit prices");
        edit.addActionListener(e -> editSelected());
        Btn resetAll = new Btn("Reset all", Btn.Kind.SECONDARY);
        resetAll.addActionListener(e -> resetAll());
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(Theme.label("•  marks a price changed from the standard rate.  Select a garment and click Edit (or double-click it).",
                Font.PLAIN, 12.5f, Theme.MUTED), BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(resetAll);
        right.add(edit);
        bar.add(right, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(info, BorderLayout.NORTH);
        top.add(bar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        String[] cols = new String[ServiceType.values().length + 1];
        cols[0] = "Garment";
        for (ServiceType s : ServiceType.values()) cols[s.ordinal() + 1] = s.getLabel();
        table = new ModernTable(cols);
        table.rightAlign(1, 2, 3, 4);
        table.setRowHeight(44);
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) editSelected(); }
        });
        Card card = new Card(8);
        card.add(table.scroll(), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
    }

    private boolean isAdmin() {
        return ctx.currentUser != null && ctx.currentUser.getRoleType() == Role.ADMIN;
    }

    private void editSelected() {
        if (!isAdmin()) {
            Toast.error(window(), "Only an administrator can change prices");
            return;
        }
        int r = table.getSelectedRow();
        if (r < 0) {
            Toast.error(window(), "Select a garment first");
            return;
        }
        PriceDialog d = new PriceDialog(window(), ctx, GarmentType.values()[r]);
        d.setVisible(true);
        if (d.isChanged()) {
            reload();
            table.setRowSelectionInterval(r, r);
            Toast.success(window(), "Prices updated");
        }
    }

    private void resetAll() {
        if (!isAdmin()) {
            Toast.error(window(), "Only an administrator can change prices");
            return;
        }
        if (Dialogs.confirm(window(), "Reset all prices?", "Every garment goes back to its standard rate. Existing bills are not affected.", "Reset all", true)) {
            ctx.prices.resetAll();
            reload();
            Toast.success(window(), "Standard prices restored");
        }
    }

    private void reload() {
        List<Object[]> rows = new ArrayList<>();
        for (GarmentType g : GarmentType.values()) {
            Object[] r = new Object[ServiceType.values().length + 1];
            r[0] = g.getLabel();
            for (ServiceType s : ServiceType.values()) {
                r[s.ordinal() + 1] = Money.fmt(PriceBook.rate(g, s)) + (PriceBook.isCustom(g, s) ? "  •" : "");
            }
            rows.add(r);
        }
        table.setRows(rows);
    }

    private Card infoCard(String icon, Color color, String title, String text) {
        Card c = new Card(new BorderLayout(14, 0), 10);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(new Icons.Bubble(icon, color, 44), BorderLayout.NORTH);
        c.add(wrap, BorderLayout.WEST);
        JPanel t = new JPanel();
        t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(Theme.label(title, Font.BOLD, 14.5f, Theme.TEXT));
        t.add(Theme.label("<html><body style='width:210px'>" + text + "</body></html>", Font.PLAIN, 12.5f, Theme.MUTED));
        t.setBorder(new EmptyBorder(0, 0, 0, 0));
        c.add(t, BorderLayout.CENTER);
        return c;
    }

    @Override public String title() { return "Price List"; }

    @Override public String subtitle() { return "Rates per piece for every garment and service – administrators can edit them."; }

    @Override public void onShow() { reload(); }
}
