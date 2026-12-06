package laundry.ui.panels;

import laundry.exception.LaundryException;
import laundry.model.Customer;
import laundry.ui.AppContext;
import laundry.ui.widgets.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Add / edit customer form. After {@link #setVisible(boolean)} returns, {@link #getSaved()} is non-null on success. */
public class CustomerDialog extends JDialog {
    private final AppContext ctx;
    private final Customer existing;
    private final Field name = new Field("e.g. Ananya Sen");
    private final Field phone = new Field("10 digit mobile number");
    private final Field email = new Field("optional");
    private final Field address = new Field("House no., street, area");
    private final JLabel error = Theme.label(" ", Font.PLAIN, 12.5f, Theme.DANGER);
    private Customer saved;

    public CustomerDialog(Window owner, AppContext ctx, Customer existing) {
        super(owner, existing == null ? "New customer" : "Edit customer", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.existing = existing;
        if (existing != null) {
            name.setText(existing.getName());
            phone.setText(existing.getPhone());
            email.setText(existing.getEmail());
            address.setText(existing.getAddress());
        }

        JPanel root = new JPanel();
        root.setBackground(Color.WHITE);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new EmptyBorder(26, 30, 22, 30));

        JPanel head = new JPanel(new BorderLayout(14, 0));
        head.setOpaque(false);
        head.add(new Icons.Bubble("users", Theme.PRIMARY, 48), BorderLayout.WEST);
        JPanel t = new JPanel();
        t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(Theme.label(existing == null ? "New customer" : "Edit customer", Font.BOLD, 20, Theme.TEXT));
        t.add(Theme.label(existing == null ? "Register someone who drops clothes at the counter."
                : "Customer ID " + existing.getId(), Font.PLAIN, 13, Theme.MUTED));
        head.add(t, BorderLayout.CENTER);
        add(root, head);
        add(root, Box.createVerticalStrut(22));
        add(root, labeled("Full name", name));
        add(root, Box.createVerticalStrut(12));
        add(root, labeled("Phone", phone));
        add(root, Box.createVerticalStrut(12));
        add(root, labeled("E-mail", email));
        add(root, Box.createVerticalStrut(12));
        add(root, labeled("Address", address));
        add(root, Box.createVerticalStrut(8));
        add(root, error);
        add(root, Box.createVerticalStrut(10));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        Btn cancel = new Btn("Cancel", Btn.Kind.SECONDARY);
        cancel.addActionListener(e -> dispose());
        Btn save = new Btn(existing == null ? "Add customer" : "Save changes");
        save.addActionListener(e -> save());
        buttons.add(cancel);
        buttons.add(save);
        add(root, buttons);

        setContentPane(root);
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setPreferredSize(new Dimension(460, 520));
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static void add(JPanel p, Component c) {
        if (c instanceof JComponent) {
            JComponent j = (JComponent) c;
            j.setAlignmentX(Component.LEFT_ALIGNMENT);
            if (!(c instanceof Box.Filler)) j.setMaximumSize(new Dimension(Integer.MAX_VALUE, j.getPreferredSize().height));
        }
        p.add(c);
    }

    private static JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.add(Theme.label(label, Font.BOLD, 12.5f, Theme.TEXT), BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void save() {
        try {
            if (existing == null) {
                saved = ctx.customers.add(name.getText(), phone.getText(), email.getText(), address.getText());
            } else {
                saved = ctx.customers.update(existing.getId(), name.getText(), phone.getText(), email.getText(), address.getText());
            }
            dispose();
        } catch (LaundryException ex) {
            error.setText(ex.getMessage());
        }
    }

    public Customer getSaved() {
        return saved;
    }
}
