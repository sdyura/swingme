package net.yura.ios.plaf;

import net.yura.mobile.gui.Graphics2D;
import net.yura.mobile.gui.border.EmptyBorder;
import net.yura.mobile.gui.components.Component;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.Sprite;
import apple.coregraphics.struct.CGPoint;
import apple.coregraphics.struct.CGRect;
import apple.coregraphics.struct.CGSize;
import apple.uikit.UIImage;
import apple.uikit.c.UIKit;

public class IOSBorder extends EmptyBorder {

    private UIImage resizableImage;

    public IOSBorder(UIImage resizableImage, int top, int left, int bottom, int right) {
        super(top, left, bottom, right);
        this.resizableImage = resizableImage;
    }

    @Override
    public void paintBorder(Component c, Graphics2D g, int width, int height) {
        int tx = g.getTranslateX();
        int ty = g.getTranslateY();
        CGRect rect = new CGRect(new CGPoint(tx - left, ty - top), new CGSize(width + left + right, height + top + bottom));

        int transform = g.getTransform();
        boolean same = g.getGraphics().isCurrentContext();

        if (!same) UIKit.UIGraphicsPushContext(g.getGraphics().getContext());

        if (transform == Sprite.TRANS_NONE) {
            resizableImage.drawInRect(rect);
        }
        else {
            long imageOrientation = Graphics.getUIImageOrientation(transform);




        }

        if (!same) UIKit.UIGraphicsPopContext();
    }
}
