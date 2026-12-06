package laundry.ui.widgets;

import java.awt.Color;

/** Value object rendered as a coloured pill inside tables. */
public record Badge(String text, Color color) {
    @Override
    public String toString() {
        return text;
    }
}
