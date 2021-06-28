package javax.microedition.m3g;

import java.util.Hashtable;

import javax.microedition.lcdui.Graphics;
import apple.coregraphics.opaque.CGContextRef;
import apple.coregraphics.struct.CGPoint;
import apple.coregraphics.struct.CGRect;
import apple.coregraphics.struct.CGSize;
import apple.uikit.UIImage;
import apple.uikit.c.UIKit;

public final class Graphics3D {

    public static final int TRUE_COLOR = 8;

    private static Graphics3D instance;

    private Graphics targetGraphics;
    private int vpX = 0;
    private int vpY = 0;
    private int vpW = 0;
    private int vpH = 0;

    private Graphics3D() {
    }

    public static Graphics3D getInstance() {
        if (instance == null) {
            instance = new Graphics3D();
        }
        return instance;
    }

    public void bindTarget(Object target, boolean depthBuffer, int hints) {
        targetGraphics = (Graphics) target;
    }

    public void releaseTarget() {

    }

    public void clear(Background background) {
        if (background == null) {
            // clear to black
            targetGraphics.setColor(0xff000000);
            targetGraphics.fillRect(vpX, vpY, vpW, vpH);
        }
        else if (background.getImage() == null) {
            // clear to target color
            targetGraphics.setColor(background.getColor());
            targetGraphics.fillRect(vpX, vpY, vpW, vpH);
        }
        else {
            UIImage image = background.getImage().getImage().getUIImage();
            CGContextRef context = targetGraphics.getContext();
            int tx = targetGraphics.getTranslateX();
            int ty = targetGraphics.getTranslateY();

            CGRect imageRect = new CGRect(new CGPoint(tx+vpX, ty+vpY), new CGSize(vpW, vpH));

            CGContextRef current = UIKit.UIGraphicsGetCurrentContext();
            boolean same = current.getPeer().equals(context.getPeer());

            if (!same) UIKit.UIGraphicsPushContext(context);
            image.drawInRect(imageRect);
            if (!same) UIKit.UIGraphicsPopContext();
        }
    }

    public void setViewport(int x, int y, int width, int height) {
        this.vpX = x;
        this.vpY = y;
        this.vpW = width;
        this.vpH = height;
    }

    public static Hashtable getProperties() {
        return null;
    }
}
