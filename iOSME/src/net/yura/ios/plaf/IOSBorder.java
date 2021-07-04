package net.yura.ios.plaf;

import net.yura.mobile.gui.Graphics2D;
import net.yura.mobile.gui.border.EmptyBorder;
import net.yura.mobile.gui.components.Component;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.Sprite;
import apple.coregraphics.c.CoreGraphics;
import apple.coregraphics.opaque.CGContextRef;
import apple.coregraphics.struct.CGAffineTransform;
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
        int tx = g.getGraphics().getTranslateX();
        int ty = g.getGraphics().getTranslateY();

        int transform = g.getTransform();
        boolean same = g.getGraphics().isCurrentContext();
        CGContextRef context = g.getGraphics().getContext();

        if (!same) UIKit.UIGraphicsPushContext(context);

        if (transform == Sprite.TRANS_NONE) {
            CGRect rect = new CGRect(new CGPoint(tx - left, ty - top), new CGSize(width + left + right, height + top + bottom));
            resizableImage.drawInRect(rect);
        }
        else {
            CGRect rect = new CGRect(new CGPoint( - left, - top), new CGSize(width + left + right, height + top + bottom));
            CGAffineTransform affineTransform = Graphics.getAffineTransform(transform);

            CoreGraphics.CGContextTranslateCTM(context, tx, ty);
            CoreGraphics.CGContextConcatCTM(context, affineTransform);

            resizableImage.drawInRect(rect);

            CoreGraphics.CGContextConcatCTM(context, CoreGraphics.CGAffineTransformInvert(affineTransform));
            CoreGraphics.CGContextTranslateCTM(context, -tx, -ty);
        }

        if (!same) UIKit.UIGraphicsPopContext();
    }
}
