package laundry.ui.widgets;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.function.IntFunction;

/** Compact "-  value  +" control, used for quantities and for picking a due date. */
public class Stepper extends JPanel {
    private final JLabel value = new JLabel("", SwingConstants.CENTER);
    private int current;
    private final int min, max;
    private final IntFunction<String> formatter;
    private Runnable onChange = () -> { };

    public Stepper(int initial, int min, int max, IntFunction<String> formatter, int width) {
        super(new BorderLayout(4, 0));
        this.current = initial;
        this.min = min;
        this.max = max;
        this.formatter = formatter;
        setOpaque(false);
        value.setFont(Theme.font(Font.BOLD, 13.5f));
        value.setForeground(Theme.TEXT);
        value.setPreferredSize(new Dimension(width, 36));
        add(round("−", -1), BorderLayout.WEST);
        add(value, BorderLayout.CENTER);
        add(round("+", 1), BorderLayout.EAST);
        refresh();
    }

    public static Stepper quantity() {
        return new Stepper(1, 1, 99, String::valueOf, 48);
    }

    /** Value = number of days after {@code base}. */
    public static Stepper dates(LocalDate base) {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd MMM yyyy");
        return new Stepper(0, 0, 60, d -> base.plusDays(d).format(f), 120);
    }

    private JButton round(String t, int delta) {
        Btn b = new Btn(t, Btn.Kind.SECONDARY);
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        b.setPreferredSize(new Dimension(38, 38));
        b.addActionListener(e -> setValue(current + delta));
        return b;
    }

    public int getValue() { return current; }

    public void setValue(int v) {
        current = Math.max(min, Math.min(max, v));
        refresh();
        onChange.run();
    }

    public void onChange(Runnable r) { this.onChange = r; }

    private void refresh() {
        value.setText(formatter.apply(current));
    }
}
