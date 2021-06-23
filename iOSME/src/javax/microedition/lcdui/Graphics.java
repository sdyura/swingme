package javax.microedition.lcdui;

import apple.corefoundation.c.CoreFoundation;
import apple.corefoundation.opaque.CFAttributedStringRef;
import apple.coregraphics.c.CoreGraphics;
import apple.coregraphics.opaque.CGColorRef;
import apple.coregraphics.opaque.CGContextRef;
import apple.coregraphics.opaque.CGFontRef;
import apple.coregraphics.struct.CGPoint;
import apple.coregraphics.struct.CGRect;
import apple.coregraphics.struct.CGSize;
import apple.coretext.c.CoreText;
import apple.coretext.opaque.CTLineRef;
import apple.foundation.NSAttributedString;
import apple.foundation.NSMutableDictionary;
import apple.uikit.UIBezierPath;
import apple.uikit.UIColor;
import apple.uikit.c.UIKit;
import apple.uikit.enums.UIRectCorner;
import javax.microedition.lcdui.game.Sprite;
import android.graphics.ColorMatrix;
import org.moe.natj.general.ptr.NFloatPtr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import org.moe.natj.objc.ObjCRuntime;

public class Graphics {
    public static final int BASELINE = 64;
    public static final int BOTTOM   = 32;
    public static final int DOTTED   = 1;
    public static final int HCENTER  = 1;
    public static final int LEFT     = 4;
    public static final int RIGHT    = 8;
    public static final int SOLID    = 0;
    public static final int TOP      = 16;
    public static final int VCENTER  = 2;

    private CGContextRef context;
    private Font font = Font.getDefaultFont();
    private UIColor color;

    private int tx, ty;
    private int stroke;

    // Get clipBounds is slow, we keep a cache.
    private CGRect clipBounds = new CGRect();
    private boolean dirtyClip = true;

    public Graphics() {

    }

    public Graphics(CGContextRef ctx) {
        context = ctx;
    }

    public CGContextRef getContext() {
        return context;
    }

    public void setContext(CGContextRef context) {
        this.context = context;
        reset();
    }

    public void reset() {
        tx = 0;
        ty = 0;
        dirtyClip = true;
    }

    public void translate(int x, int y) {
        tx += x;
        ty += y;
        dirtyClip = true;
    }

    public int getTranslateX() {
        return tx;
    }

    public int getTranslateY() {
        return ty;
    }

    public int getClipX() {
        return (int)getClipBounds().origin().x();
    }

    public int getClipY() {
        return (int)getClipBounds().origin().y();
    }

    public int getClipWidth() {
        return (int)getClipBounds().size().width();
    }

    public int getClipHeight() {
        return (int)getClipBounds().size().height();
    }

    public void clipRect(int x, int y, int w, int h) {
        CoreGraphics.CGContextClipToRect(context, new CGRect(new CGPoint(tx+x, ty+y), new CGSize(w, h)));
        dirtyClip = true;
    }

    public void setClip(int x, int y, int w, int h) {
        CoreGraphics.CGContextRestoreGState(context);
        CoreGraphics.CGContextSaveGState(context);
        clipRect(x, y, w, h);
    }

    public int getColor() {
        NFloatPtr alpha = PtrFactory.newNFloatReference();
        NFloatPtr red = PtrFactory.newNFloatReference();
        NFloatPtr green = PtrFactory.newNFloatReference();
        NFloatPtr blue = PtrFactory.newNFloatReference();
        if (color.getRedGreenBlueAlpha(red, green, blue, alpha)) {
            int r = (int)Math.round(255 * red.getValue());
            int g = (int)Math.round(255 * green.getValue());
            int b = (int)Math.round(255 * blue.getValue());
            int a = (int)Math.round(255 * alpha.getValue());
            return ((a << 24) & 0xFF000000) | ((r << 16) & 0x00FF0000) | ((g << 8) & 0x0000FF00) | (b & 0x000000FF);
        }
        throw new IllegalStateException("color not in RGB format");
    }

    public static UIColor getColor(int argb) {
        float alpha = ((float)((argb >> 24) & 0xFF))/255f;
        float red = ((float)((argb >> 16) & 0xFF))/255f;
        float green = ((float)((argb >> 8) & 0xFF))/255f;
        float blue = ((float)((argb >> 0) & 0xFF))/255f;
        return UIColor.colorWithRedGreenBlueAlpha(red, green, blue, alpha);
    }

    public void setColor(int color) {
        this.color = getColor(color);
        CGColorRef cgColorRef = this.color.CGColor();
        CoreGraphics.CGContextSetStrokeColorWithColor(context, cgColorRef);
        CoreGraphics.CGContextSetFillColorWithColor(context, cgColorRef);
    }

    public void drawImage(javax.microedition.lcdui.Image image, int x, int y, int anchor) {

        if (anchor == 0) {
            anchor = TOP | LEFT;
        }

        int ax;
        if ((anchor & LEFT) != 0) {
            ax = x;
        } else if ((anchor & HCENTER) != 0) {
            ax = x - image.getWidth() / 2;
        } else {
            ax = x - image.getWidth();
        }

        int ay;
        if ((anchor & TOP) != 0) {
            ay = y;
        } else if ((anchor & VCENTER) != 0) {
            ay = y - image.getHeight() / 2;
        } else {
            ay = y - image.getHeight();
        }

        CGRect imageRect = new CGRect(new CGPoint(tx+ax, ty+ay), new CGSize(image.getWidth(), image.getHeight()));

        UIKit.UIGraphicsBeginImageContext(imageRect.size());
        UIKit.UIGraphicsPushContext(context);

        image.getUIImage().drawInRect(imageRect);

        UIKit.UIGraphicsPopContext();
        UIKit.UIGraphicsEndImageContext();
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        if (x1 > x2) {
            x1++;
        } else {
            x2++;
        }
        if (y1 > y2) {
            y1++;
        } else {
            y2++;
        }

        CoreGraphics.CGContextMoveToPoint(context, tx+x1, ty+y1); //start at this point
        CoreGraphics.CGContextAddLineToPoint(context, tx+x2, ty+y2); //draw to this point
        CoreGraphics.CGContextStrokePath(context); // and now draw the Path!
    }

    private CGRect getRect(int x, int y, int width, int height) {
        return new CGRect(new CGPoint(tx + x, ty + y), new CGSize(width, height));
    }

    public void drawRect(int x, int y, int width, int height) {
        CGRect rectangle = getRect(x, y, width, height);
        CoreGraphics.CGContextAddRect(context, rectangle);
        CoreGraphics.CGContextStrokePath(context);
    }

    public void drawRoundRect(int x, int y, int width, int height, int rx, int ry) {
        CGRect rectangle = getRect(x, y, width, height);
        UIBezierPath bezierPath = UIBezierPath.bezierPathWithRoundedRectByRoundingCornersCornerRadii(rectangle, UIRectCorner.AllCorners, new CGSize(rx, ry));
        CoreGraphics.CGContextAddPath(context, bezierPath.CGPath());
        CoreGraphics.CGContextStrokePath(context);
    }

    public void fillRect(int x, int y, int width, int height) {
        CGRect rectangle = getRect(x, y, width, height);
        CoreGraphics.CGContextAddRect(context, rectangle);
        CoreGraphics.CGContextFillPath(context);
    }

    public void fillRoundRect(int x, int y, int width, int height, int rx, int ry) {
        CGRect rectangle = getRect(x, y, width, height);
        UIBezierPath bezierPath = UIBezierPath.bezierPathWithRoundedRectByRoundingCornersCornerRadii(rectangle, UIRectCorner.AllCorners, new CGSize(rx, ry));
        CoreGraphics.CGContextAddPath(context, bezierPath.CGPath());
        CoreGraphics.CGContextFillPath(context);
    }

    public Font getFont() {
        return font;
    }

    public void setFont(Font font) {
        // Use ObjCRuntime.cast or CRuntime.cast to cast between c types and oc types
        // https://www.noisyfox.io/moe-native-types.html
        if (font == null) {
            font = Font.getDefaultFont();
        }
        CoreGraphics.CGContextSetFont(context, ObjCRuntime.cast(font.font, CGFontRef.class));
        this.font = font;
    }

    public void drawString(String str, int x, int y, int anchor) {
        int newx = x;
        int newy = y;

        if (anchor == 0) {
            anchor = javax.microedition.lcdui.Graphics.TOP | javax.microedition.lcdui.Graphics.LEFT;
        }

        // https://www.cocoanetics.com/2010/02/understanding-uifont/
        if ((anchor & javax.microedition.lcdui.Graphics.TOP) != 0) {
            newy += font.font.ascender(); // is positive
        }
        else if ((anchor & javax.microedition.lcdui.Graphics.BOTTOM) != 0) {
            newy += font.font.descender(); // is negative
        }

        if ((anchor & javax.microedition.lcdui.Graphics.HCENTER) != 0) {
            newx -= font.stringWidth(str) / 2;
        }
        else if ((anchor & javax.microedition.lcdui.Graphics.RIGHT) != 0) {
            newx -= font.stringWidth(str);
        }

        //if (str.indexOf('\n')<0) {

            // not sure if its possible to do it this way
            //CFStringRef stringRef = CoreFoundation.CFStringCreateWithCString(CoreFoundation.kCFAllocatorDefault(), str, CFStringBuiltInEncodings.UTF8);
            //CFAttributedStringRef attributedStringRef = CoreFoundation.CFAttributedStringCreate(CoreFoundation.kCFAllocatorDefault(), stringRef, dict with font);
            //CTLineRef line = CoreText.CTLineCreateWithAttributedString(attributedStringRef);
            // then draw string
            //CoreFoundation.CFRelease(attributedStringRef);
            //CoreFoundation.CFRelease(stringRef);

            // this does not require pissing about with TextMatrix, maybe i should use this
            //UIKit.UIGraphicsPushContext(context);
            //NSString string = NSString.stringWithString(str);
            //string.drawAtPointWithAttributes(new CGPoint(tx + newx, ty + newy), font.getAsNSDictionary());
            //UIKit.UIGraphicsPopContext();


            NSMutableDictionary attributes = NSMutableDictionary.dictionaryWithCapacity(2);
            attributes.put(UIKit.NSFontAttributeName(), font.font);
            attributes.put(UIKit.NSForegroundColorAttributeName(), color);

            // https://developer.apple.com/library/archive/documentation/StringsTextFonts/Conceptual/CoreText_Programming/Overview/Overview.html
            NSAttributedString attributedString = NSAttributedString.alloc().initWithStringAttributes(str, attributes);
            CTLineRef line = CoreText.CTLineCreateWithAttributedString(ObjCRuntime.cast(attributedString, CFAttributedStringRef.class));

            // https://blog.spacemanlabs.com/2011/08/quick-tip-drawing-core-text-right-side-up/
            CoreGraphics.CGContextSetTextMatrix(context, CoreGraphics.CGAffineTransformMakeScale(1.0f, -1.0f));
            CoreGraphics.CGContextSetTextPosition(context, tx + newx, ty + newy);
            CoreText.CTLineDraw(line, context);

            CoreGraphics.CGContextSetTextMatrix(context, CoreGraphics.CGAffineTransformIdentity());
            CoreFoundation.CFRelease(line);
        //}
        //else {
        //    String[] lines = str.split("\n");
        //    int yp = ty+newy;
        //    for (int c=0;c<lines.length;c++) {
        //        canvas.drawText(lines[c], tx+newx, yp, paintFont);
        //        yp = yp + font.getHeight();
        //    }
        //}
    }

    public void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        CGPoint center = new CGPoint(tx + x + width / 2, ty + y + height / 2);

        CoreGraphics.CGContextSaveGState(context);

        UIBezierPath clip = UIBezierPath.bezierPathWithArcCenterRadiusStartAngleEndAngleClockwise(center, Math.max(width / 2, height/ 2), startAngle, arcAngle, true);
        clip.addLineToPoint(center);
        clip.closePath();
        clip.addClip();

        UIBezierPath bezierPath = UIBezierPath.bezierPathWithOvalInRect(getRect(x, y, width, height));
        CoreGraphics.CGContextAddPath(context, bezierPath.CGPath());
        CoreGraphics.CGContextStrokePath(context);

        CoreGraphics.CGContextRestoreGState(context);
    }

    public void fillArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        CGPoint center = new CGPoint(tx + x + width / 2, ty + y + height / 2);

        CoreGraphics.CGContextSaveGState(context);

        UIBezierPath clip = UIBezierPath.bezierPathWithArcCenterRadiusStartAngleEndAngleClockwise(center, Math.max(width / 2, height/ 2), startAngle, arcAngle, true);
        clip.addLineToPoint(center);
        clip.closePath();
        clip.addClip();

        UIBezierPath bezierPath = UIBezierPath.bezierPathWithOvalInRect(getRect(x, y, width, height));
        CoreGraphics.CGContextAddPath(context, bezierPath.CGPath());
        CoreGraphics.CGContextFillPath(context);

        CoreGraphics.CGContextRestoreGState(context);
    }

    public void drawChar(char character, int x, int y, int anchor) {
        char[] carr = new char[1];
        carr[0] = character;
        drawString(new String(carr), x, y, anchor); // as we send to a public method we do not need to add tx and ty
    }

    public void drawRegion(Image src, int xSrc, int ySrc, int width,
            int height, int transform, int x_dst, int y_dst, int anchor) {

        // Speed up: Handle full image painting first
        if (src != null && transform == Sprite.TRANS_NONE && xSrc == 0 && ySrc == 0 && width == src.getWidth() && height == src.getHeight()) {
            drawImage(src, x_dst, y_dst, anchor);
            return;
        }

        //drawRegion(src, xSrc, ySrc, width, height, getMatrix(transform), x_dst, y_dst, anchor);
        throw new UnsupportedOperationException();
    }
/*
    // Cache Matrix. Avoid object creation.
    private static Matrix matrix = new Matrix();

    public static Matrix getMatrix(int transform) {

        int rotate;
        boolean mirror;

        switch (transform) {
            case Sprite.TRANS_NONE: {
                rotate = 0;
                mirror = false;
                break;
            }
            case Sprite.TRANS_ROT90: {
                rotate = 90;
                mirror = false;
                break;
            }
            case Sprite.TRANS_ROT180: {
                rotate = 180;
                mirror = false;
                break;
            }
            case Sprite.TRANS_ROT270: {
                rotate = 270;
                mirror = false;
                break;
            }
            case Sprite.TRANS_MIRROR: {
                rotate = 0;
                mirror = true;
                break;
            }
            case Sprite.TRANS_MIRROR_ROT90: {
                rotate = 90;
                mirror = true;
                break;
            }
            case Sprite.TRANS_MIRROR_ROT180: {
                rotate = 180;
                mirror = true;
                break;
            }
            case Sprite.TRANS_MIRROR_ROT270: {
                rotate = 270;
                mirror = true;
                break;
            }
            default: {
                throw new IllegalArgumentException("Bad transform");
            }
        }

        // Create a matrix and apply the rotation and mirroring (scale == -1)
        matrix.reset();
        matrix.preRotate(rotate);
        matrix.preScale(mirror ? -1.0f : 1.0f, 1.0f);
        return matrix;

    }

    public void drawRegion(Image src, int xSrc, int ySrc, int width,
            int height, Matrix matrix, int xDst, int yDst, int anchor) {

        // may throw NullPointerException, this is ok
        if (xSrc + width > src.getWidth() || ySrc + height > src.getHeight() ||
            width < 0 || height < 0 || xSrc < 0 || ySrc < 0) {
            throw new IllegalArgumentException("Area out of Image: "+src.getWidth()+"x"+src.getHeight()+" area: "+xSrc+","+ySrc+" "+width+"x"+height);
        }

        if (anchor == 0) {
            anchor = TOP | LEFT;
        }



        // Get the destination rectangle after rotation and mirroring...
        RectF r = new RectF(0, 0,  width,  height);
        matrix.mapRect(r);


        float anchorX = (r.right - r.left);
        int nRefs = 0;

        // Process horizontal anchor (LEFT, RIGHT and HCENTER)
        if ((anchor & LEFT) > 0) {
            nRefs++;
            anchorX = 0.0f;
        }
        if ((anchor & HCENTER) > 0) {
            nRefs++;
            anchorX = anchorX / 2.0f;
        }
        if ((anchor & RIGHT) > 0) {
            nRefs++;
        }

        // Can only have one horizontal anchor
        if (nRefs > 1) {
            throw new IllegalArgumentException("Bad Anchor");
        }

        float anchorY = (r.bottom - r.top);
        nRefs = 0;

        // Process vertical anchor (BASELINE, BOTTOM, TOP and VCENTER)
        if ((anchor & BASELINE) > 0) {
            nRefs++;
        }
        if ((anchor & BOTTOM) > 0) {
            nRefs++;
        }
        if ((anchor & TOP) > 0) {
            nRefs++;
            anchorY = 0.0f;
        }
        if ((anchor & VCENTER) > 0) {
            nRefs++;
            anchorY = anchorY / 2.0f;
        }

        // Can only have one horizontal anchor
        if (nRefs > 1) {
            throw new IllegalArgumentException("Bad Anchor");
        }

        canvas.save();

        // Translate for new destination, destination rectangle and anchor
        canvas.translate(tx+(xDst - r.left - anchorX), ty+(yDst - r.top - anchorY));

        // Apply the transformation matrix
        canvas.concat(matrix);

        // Draw the image
        Rect srcRect = new Rect(xSrc, ySrc, xSrc + width, ySrc + height);
        Rect dstRect = new Rect(0, 0,  width,  height);


        int a = paint.getAlpha();
        paint.setAlpha(0xFF); // we do not support alpha when drawing images
        canvas.drawBitmap(src.getUIImage(), srcRect, dstRect, paint);
        paint.setAlpha(a);

        canvas.restore();
    }
*/
    public void setColorMatrix(ColorMatrix cm) {
        throw new UnsupportedOperationException();
        //paint.setColorFilter( cm==null?null:new ColorMatrixColorFilter(cm) );
    }

    public void setStrokeStyle(int stroke) {
        this.stroke = stroke;
    }

    public int getStrokeStyle() {
        return stroke;
    }

    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        CoreGraphics.CGContextSetLineWidth(context, 1.0);
        CoreGraphics.CGContextMoveToPoint(context, tx+x1, ty+y1);
        CoreGraphics.CGContextAddLineToPoint(context, tx+x2, ty+y2);
        CoreGraphics.CGContextAddLineToPoint(context, tx+x3, ty+y3);
        CoreGraphics.CGContextAddLineToPoint(context, tx+x1, ty+y1);
        CoreGraphics.CGContextClosePath(context);
        CoreGraphics.CGContextFillPath(context);
    }

    public void drawRGB(int[] rgbData, int offset, int scanlength, int x,
            int y, int width, int height, boolean processAlpha) {
        if (rgbData == null)
            throw new NullPointerException();

        if (width == 0 || height == 0) {
            return;
        }

        int l = rgbData.length;
        if (width < 0
                || height < 0
                || offset < 0
                || offset >= l
                || (scanlength < 0 && scanlength * (height - 1) < 0)
                || (scanlength >= 0 && scanlength * (height - 1) + width - 1 >= l)) {
            throw new ArrayIndexOutOfBoundsException();
        }

        // FIXME MIDP allows almost any value of scanlength, drawBitmap is more
        // strict with the stride
        if (scanlength == 0) {
            scanlength = width;
        }

        //int a = paint.getAlpha();
        //paint.setAlpha(0xFF); // do not use alpha when drawing images
        //canvas.drawBitmap(rgbData, offset, scanlength, tx+x, ty+y, width, height, processAlpha, paint);
        //paint.setAlpha(a);
        throw new UnsupportedOperationException();
    }

    public void scale(double sx, double sy) {
        CoreGraphics.CGContextTranslateCTM(context, tx, ty);
        CoreGraphics.CGContextScaleCTM(context, sx, sy);
        CoreGraphics.CGContextTranslateCTM(context, - tx * sx, - ty * sy);

        dirtyClip = true;
    }

    private CGRect getClipBounds() {
        if (dirtyClip) {
            clipBounds = CoreGraphics.CGContextGetClipBoundingBox(context);
            clipBounds.origin().setX(clipBounds.origin().x() - tx);
            clipBounds.origin().setY(clipBounds.origin().y() - ty);
            dirtyClip = false;
        }
        return clipBounds;
    }

    public int getStrokeWidth() {
        // TODO keep local var for this
        throw new UnsupportedOperationException();
        //return (int) paint.getStrokeWidth();
    }

    public void setStrokeWidth(int i) {
        CoreGraphics.CGContextSetLineWidth(context, i);
    }
}
