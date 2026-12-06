import laundry.ui.*;
import laundry.ui.panels.*;
import laundry.ui.bill.BillDialog;
import laundry.ui.widgets.Theme;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;

public class Real {
    static Robot r;
    static MainFrame mf;
    static void snap(String dir, String name) throws Exception {
        Thread.sleep(1500);
        SwingUtilities.invokeAndWait(() -> { mf.toFront(); });
        Thread.sleep(300);
        ImageIO.write(r.createScreenCapture(mf.getBounds()), "png", new File(dir + "/" + name + ".png"));
    }
    public static void main(String[] a) throws Exception {
        Theme.install();
        AppContext ctx = AppContext.create(Path.of(a[1]));
        ctx.currentUser = ctx.auth.login("admin", "admin123");
        SwingUtilities.invokeAndWait(() -> { mf = new MainFrame(ctx); mf.setLocation(0, 0); mf.setAlwaysOnTop(true); mf.setVisible(true); mf.toFront(); });
        r = new Robot();
        for (String p : new String[]{"dashboard", "new", "orders", "customers", "prices"}) {
            SwingUtilities.invokeAndWait(() -> mf.go(p));
            snap(a[0], p);
        }
        SwingUtilities.invokeLater(() -> mf.openOrder("LD-0009"));
        snap(a[0], "order_details");
        System.exit(0);
    }
}
