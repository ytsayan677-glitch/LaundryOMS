package laundry.ui;

/** Lets a screen ask the main window to switch pages. */
public interface Navigator {
    void go(String pageKey);

    void openOrder(String orderId);
}
