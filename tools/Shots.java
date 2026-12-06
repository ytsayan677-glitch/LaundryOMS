import laundry.ui.*;
import laundry.ui.widgets.Theme;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;

/** Dev helper: renders each screen of the app into a PNG (used for screenshots in the report). */
public class Shots {
    static void shot(Window w, String file) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                JRootPane root = ((RootPaneContainer) w).getRootPane();
                BufferedImage img = new BufferedImage(root.getWidth(), root.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g = img.createGraphics();
                root.paint(g);
                g.dispose();
                ImageIO.write(img, "png", new File(file));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public static void main(String[] args) throws Exception {
        String out = args[0];
        new File(out).mkdirs();
        Theme.install();
        AppContext ctx = AppContext.create(Path.of(args[1]));
        LoginFrame[] login = new LoginFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            login[0] = new LoginFrame(ctx);
            login[0].pack();
            login[0].setSize(1020, 660);
            login[0].validate();
        });
        Thread.sleep(700);
        shot(login[0], out + "/01_login.png");
        ctx.currentUser = ctx.auth.login("admin", "admin123");
        MainFrame[] mf = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            mf[0] = new MainFrame(ctx);
            mf[0].pack();
            mf[0].setSize(1360, 820);
            mf[0].validate();
        });
        String[] pages = {"dashboard", "new", "orders", "customers", "prices"};
        for (int i = 0; i < pages.length; i++) {
            final String p = pages[i];
            SwingUtilities.invokeAndWait(() -> {
                mf[0].go(p);
                mf[0].validate();
            });
            Thread.sleep(1100);
            shot(mf[0], out + "/0" + (i + 2) + "_" + p + ".png");
        }
        System.exit(0);
    }
}
