package laundry.ui.panels;

import laundry.exception.LaundryException;
import laundry.model.GarmentType;
import laundry.model.PriceBook;
import laundry.model.ServiceType;
import laundry.ui.AppContext;
import laundry.ui.widgets.*;
import laundry.util.Money;
import laundry.util.Validator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

/** Edit the four service prices of one garment. */
public class PriceDialog extends JDialog {
    private final AppContext ctx;
    private final GarmentType garment;
    private final Map<ServiceType, Field> fields = new EnumMap<>(ServiceType.class);
    private final JLabel error = Theme.label(" ", Font.PLAIN, 12.5f, Theme.DANGER);
    private boolean changed;

    public PriceDialog(Window owner, AppContext ctx, GarmentType garment) {
        super(owner, "Edit prices", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.garment = garment;

        JPanel root = new JPanel();
        root.setBackground(Color.WHITE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(26, 30, 22, 30));

        JPanel head = new JPanel(new BorderLayout(14, 0));
        head.setOpaque(false);
        head.add(new Icons.Bubble("tag", Theme.PRIMARY, 48), BorderLayout.WEST);
        JPanel t = new JPanel();
        t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(Theme.label("Edit prices – " + garment.getLabel(), Font.BOLD, 20, Theme.TEXT));
        t.add(Theme.label("Changes apply to new orders only; old bills keep their price.", Font.PLAIN, 12.5f, Theme.MUTED));
        head.add(t, BorderLayout.CENTER);
        head.setAlignmentX(Component.LEFT_ALIGNMENT);
        head.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        root.add(head);
        root.add(Box.createVerticalStrut(20));

        for (ServiceType s : ServiceType.values()) {
            Field f = new Field("");
            f.setText(String.format("%.2f", PriceBook.rate(garment, s)));
            fields.put(s, f);
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            JPanel label = new JPanel();
            label.setOpaque(false);
            label.setLayout(new BoxLayout(label, BoxLayout.Y_AXIS));
            label.add(Theme.label(s.getLabel(), Font.BOLD, 13.5f, Theme.TEXT));
            label.add(Theme.label("Standard rate " + Money.fmt(PriceBook.standardRate(garment, s)), Font.PLAIN, 12, Theme.MUTED));
            label.setPreferredSize(new Dimension(170, 42));
            row.add(label, BorderLayout.WEST);
            row.add(f, BorderLayout.CENTER);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            root.add(row);
            root.add(Box.createVerticalStrut(10));
        }
        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(error);
        root.add(Box.createVerticalStrut(10));

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        Btn reset = new Btn("Reset to standard", Btn.Kind.GHOST);
        reset.addActionListener(e -> {
            ctx.prices.reset(garment);
            changed = true;
            dispose();
        });
        buttons.add(reset, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        Btn cancel = new Btn("Cancel", Btn.Kind.SECONDARY);
        cancel.addActionListener(e -> dispose());
        Btn save = new Btn("Save prices");
        save.addActionListener(e -> save());
        right.add(cancel);
        right.add(save);
        buttons.add(right, BorderLayout.EAST);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(buttons);

        setContentPane(root);
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setPreferredSize(new Dimension(520, 520));
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void save() {
        try {
            Map<ServiceType, Double> prices = new EnumMap<>(ServiceType.class);
            for (Map.Entry<ServiceType, Field> e : fields.entrySet()) {
                prices.put(e.getKey(), Validator.amount(e.getValue().getText(), e.getKey().getLabel() + " price"));
            }
            ctx.prices.update(garment, prices);
            changed = true;
            dispose();
        } catch (LaundryException ex) {
            error.setText(ex.getMessage());
        }
    }

    public boolean isChanged() {
        return changed;
    }
}
