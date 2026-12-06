package laundry.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Base class of every screen shown in the main content area. */
public abstract class Page extends JPanel {
    protected final AppContext ctx;
    protected final Navigator nav;

    protected Page(AppContext ctx, Navigator nav) {
        super(new BorderLayout(0, 14));
        this.ctx = ctx;
        this.nav = nav;
        setOpaque(false);
        setBorder(new EmptyBorder(0, 22, 14, 22));
    }

    public abstract String title();

    public abstract String subtitle();

    /** Called each time the page becomes visible: reload data from the services here. */
    public abstract void onShow();

    protected Window window() {
        return SwingUtilities.getWindowAncestor(this);
    }
}
