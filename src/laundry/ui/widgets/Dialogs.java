package laundry.ui.widgets;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Styled replacements for JOptionPane. */
public final class Dialogs {
    private Dialogs() {
    }

    public static boolean confirm(Component parent, String title, String message, String okText, boolean danger) {
        return show(parent, title, message, danger ? Theme.DANGER : Theme.PRIMARY, danger ? "alert" : "check",
                okText, true, null) != null;
    }

    public static void error(Component parent, String message) {
        show(parent, "Please check", message, Theme.DANGER, "alert", "OK", false, null);
    }

    public static void info(Component parent, String title, String message) {
        show(parent, title, message, Theme.PRIMARY, "check", "OK", false, null);
    }

    /** Asks for one line of text. Returns null if cancelled. */
    public static String prompt(Component parent, String title, String message, String initial) {
        Field f = new Field("");
        f.setText(initial);
        return show(parent, title, message, Theme.SUCCESS, "rupee", "Confirm", true, f);
    }

    private static String show(Component parent, String title, String message, Color color, String icon,
                               String okText, boolean cancel, Field input) {
        Window owner = parent == null ? null : (parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent));
        JDialog d = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        String[] result = {null};

        JPanel root = new JPanel(new BorderLayout(18, 0));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color, 2),
                new EmptyBorder(26, 26, 20, 26)));
        JPanel iconWrap = new JPanel(new BorderLayout());
        iconWrap.setOpaque(false);
        iconWrap.add(new Icons.Bubble(icon, color, 48), BorderLayout.NORTH);
        root.add(iconWrap, BorderLayout.WEST);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel t = Theme.label(title, Font.BOLD, 17, Theme.TEXT);
        JLabel m = new JLabel("<html><body style='width:300px'>" + message.replace("\n", "<br>") + "</body></html>");
        m.setFont(Theme.font(Font.PLAIN, 13.5f));
        m.setForeground(Theme.MUTED);
        text.add(t);
        text.add(Box.createVerticalStrut(6));
        text.add(m);
        if (input != null) {
            text.add(Box.createVerticalStrut(14));
            input.setAlignmentX(Component.LEFT_ALIGNMENT);
            text.add(input);
        }
        root.add(text, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(22, 0, 0, 0));
        if (cancel) {
            Btn c = new Btn("Cancel", Btn.Kind.SECONDARY);
            c.addActionListener(e -> d.dispose());
            buttons.add(c);
        }
        Btn ok = new Btn(okText, color == Theme.DANGER ? Btn.Kind.DANGER : Btn.Kind.PRIMARY);
        ok.addActionListener(e -> {
            result[0] = input == null ? "ok" : input.getText();
            d.dispose();
        });
        buttons.add(ok);
        root.add(buttons, BorderLayout.SOUTH);

        d.setContentPane(root);
        d.getRootPane().setDefaultButton(ok);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(), KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        d.pack();
        d.setLocationRelativeTo(owner);
        if (input != null) SwingUtilities.invokeLater(input::requestFocusInWindow);
        d.setVisible(true);
        return result[0];
    }
}
