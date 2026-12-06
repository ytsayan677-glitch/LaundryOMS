package laundry;

import laundry.ui.AppContext;
import laundry.ui.LoginFrame;
import laundry.ui.widgets.Theme;

import javax.swing.*;
import java.nio.file.Path;

/** Application entry point. Data files are kept in the "data" folder next to where the app is started. */
public class Main {
    public static void main(String[] args) {
        Theme.install();
        AppContext ctx = AppContext.create(Path.of("data"));
        SwingUtilities.invokeLater(() -> new LoginFrame(ctx).setVisible(true));
    }
}
