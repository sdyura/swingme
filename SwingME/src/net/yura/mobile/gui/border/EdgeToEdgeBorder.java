package net.yura.mobile.gui.border;

import net.yura.mobile.gui.DesktopPane;
import net.yura.mobile.gui.Graphics2D;
import net.yura.mobile.gui.components.Component;

public class EdgeToEdgeBorder implements Border {

    private final Border border;

    public EdgeToEdgeBorder(Border border) {
        this.border = border;
    }

    public EdgeToEdgeBorder(int color) {
        MatteBorder tint = new MatteBorder(0, 0, 0, 0, color);
        tint.paintCenter = true;
        border = tint;
    }

    public void paintBorder(Component cmpnt, Graphics2D g, int w, int h) {

        DesktopPane dp = cmpnt.getDesktopPane();
        int xOnScreen = cmpnt.getXOnScreen() - getLeft();
        int yOnScreen = cmpnt.getYOnScreen() - getTop();
        int rOnScreen = xOnScreen + w + getLeft() + getRight();
        int bOnScreen = yOnScreen + h + getTop() + getBottom();

        int startX = 0;
        if (xOnScreen == 0) { // fillLeft
            int safeAreaLeft = DesktopPane.getIntProperty("safeArea.left", 0);
            if (safeAreaLeft > 0) {
                startX = - safeAreaLeft;
            }
        }
        int startY = 0;
        if (yOnScreen == 0) { // fillTop
            int safeAreaTop = DesktopPane.getIntProperty("safeArea.top", 0);
            if (safeAreaTop > 0) {
                startY = - safeAreaTop;
            }
        }
        int width = w;
        if (rOnScreen == dp.getWidth()) { // fillRight
            int safeAreaRight = DesktopPane.getIntProperty("safeArea.right", 0);
            if (safeAreaRight > 0) {
                width = w + safeAreaRight;
            }
        }

        int height = h;
        if (bOnScreen == dp.getHeight()) { // fillBottom
            int safeAreaBottom = DesktopPane.getIntProperty("safeArea.bottom", 0);
            if (safeAreaBottom > 0) {
                height = h + safeAreaBottom;
            }
        }

        g.translate(startX, startY);
        border.paintBorder(cmpnt, g, width - startX, height - startY);
        g.translate(-startX, -startY);

        // for debugging:
        //g.setColor(0xFFFF0000);
        //g.drawRect(startX, startY, width-1, height-1);
    }

    public int getTop() {
        return border.getTop();
    }

    public int getBottom() {
        return border.getBottom();
    }

    public int getRight() {
        return border.getRight();
    }

    public int getLeft() {
        return border.getLeft();
    }

    public boolean isBorderOpaque() {
        return border.isBorderOpaque();
    }
}
