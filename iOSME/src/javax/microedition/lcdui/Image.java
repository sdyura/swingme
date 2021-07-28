package javax.microedition.lcdui;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.microedition.lcdui.game.Sprite;
import android.graphics.ColorMatrix;
import org.moe.natj.general.ptr.BytePtr;
import org.moe.natj.general.ptr.IntPtr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import org.moe.natj.objc.ObjCRuntime;
import apple.corefoundation.c.CoreFoundation;
import apple.coregraphics.enums.CGInterpolationQuality;
import apple.coregraphics.opaque.CGContextRef;
import apple.coregraphics.opaque.CGImageRef;
import apple.coregraphics.struct.CGPoint;
import apple.coregraphics.struct.CGRect;
import apple.coregraphics.struct.CGSize;
import apple.foundation.NSData;
import apple.uikit.UIImage;
import apple.uikit.c.UIKit;
import apple.coregraphics.c.CoreGraphics;
import libcore.io.Streams;

/**
 * for saving of image please use
 * @see net.yura.mobile.util.ImageUtil#saveImage(Image, OutputStream)
 */
public class Image {

    private final boolean mutable;

    private UIImage uiImage;
    private CGContextRef context;

    public Image(UIImage img) {
        mutable = false;

        if (img == null) {
            throw new NullPointerException();
        }
        this.uiImage = img;
    }
    private Image(CGContextRef context) {
        mutable = true;

        if (context == null) {
            throw new NullPointerException();
        }
        this.context = context;
        CoreGraphics.CGContextRetain(context);
    }

    public static Image createImage(String resource) throws IOException {

        // try load any image that may be in a group
        UIImage img = UIImage.imageNamed(resource.startsWith("/") ? resource.substring(1) : resource);
        if (img != null) {
            return new Image(img);
        }

        // for images that are copied during build step, they are in a folder not a group, so we need to have a folder name
        // https://stackoverflow.com/questions/11499925/uiimage-imagenamed-does-not-find-image-within-blue-referenced-xcode-folder
        img = UIImage.imageNamed("Graphics" + resource);

        if (img != null) {

            if (img.size().width() % 1 != 0 || img.size().height() % 1 != 0) {
                System.out.println("WARN strange image size " + resource + " " + UIKit.NSStringFromCGSize(img.size()));
            }

            if (resource.endsWith(".9.png") && img.scale() != 1.0) {
                img = grow9patch(img);
                if (img.scale() == 3.0) {
                    img = grow9patch(img);
                }
            }

            return new Image(img);
        }

/* can do this with newer versions of java
        URL url = Image.class.getResource(resource);
        if (url != null) {
            try {
                Path path = Paths.get(url.toURI());
                byte[] bytes = Files.readAllBytes(path);

                // https://discuss.multi-os-engine.org/t/stream-to-nsdata-and-moe-pointer-magic/306
                BytePtr ptr = PtrFactory.newByteArray(bytes);
                NSData data = NSData.dataWithBytesLength( ptr, bytes.length );
                UIImage image = UIImage.imageWithData( data );
                return new Image(image);
            }
            catch (Exception ex) {
                throw new IOException(ex);
            }
        }
*/

        InputStream in = Image.class.getResourceAsStream(resource);
        if (in == null) {
            throw new IOException("can not find: " + resource);
        }
        Image image = createImage(in);
        in.close();
        return image;
    }

    private static UIImage grow9patch(UIImage img) {
        double scale = img.scale();
        double extraPointsNeeded = 1.0 / scale;
        UIKit.UIGraphicsBeginImageContextWithOptions(new CGSize(img.size().width() + extraPointsNeeded * 2.0, img.size().height() + extraPointsNeeded * 2.0), false, scale);

        // draw center image
        img.drawAtPoint(new CGPoint(extraPointsNeeded, extraPointsNeeded));
        // draw top
        drawRegion(img, 0, 0, img.size().width(), extraPointsNeeded,                                                    extraPointsNeeded, 0);
        // draw bottom
        drawRegion(img, 0, img.size().height() - extraPointsNeeded, img.size().width(), extraPointsNeeded,              extraPointsNeeded, extraPointsNeeded + img.size().height());
        // draw left
        drawRegion(img, 0, 0, extraPointsNeeded, img.size().height(),                                                   0, extraPointsNeeded);
        // draw right
        drawRegion(img, img.size().width() - extraPointsNeeded, 0, extraPointsNeeded, img.size().height(),              extraPointsNeeded + img.size().width(), extraPointsNeeded);

        img = UIKit.UIGraphicsGetImageFromCurrentImageContext();
        UIKit.UIGraphicsEndImageContext();
        return img;
    }

    private static void drawRegion(UIImage img, double xSrc, double ySrc, double width, double height, double xDst, double yDst) {
            CGContextRef context = UIKit.UIGraphicsGetCurrentContext();

            CGRect oldClip = CoreGraphics.CGContextGetClipBoundingBox(context);
            CGRect clip = new CGRect(new CGPoint(xDst, yDst), new CGSize(width, height));
            CoreGraphics.CGContextClipToRect(context, clip);

            img.drawAtPoint(new CGPoint(xDst - xSrc, yDst - ySrc));

            CoreGraphics.CGContextResetClip(context);
            CoreGraphics.CGContextClipToRect(context, oldClip);
    }

    public static Image createImage(InputStream stream) throws IOException {
        int available = stream.available();
        int size = Math.max(available, 8 * 1024);
        BufferedInputStream buffInput = new BufferedInputStream(stream, size);

        //byte[] bytes = stream.readAllBytes?(); // added in java 9
        byte[] bytes = Streams.readFullyNoClose(buffInput);

        return createImage(bytes, 0, bytes.length);
    }

    public static Image createImage(byte[] imgData, int offset, int length) {

        // https://discuss.multi-os-engine.org/t/stream-to-nsdata-and-moe-pointer-magic/306
        BytePtr ptr;
        if (offset == 0 && length == imgData.length) {
            ptr = PtrFactory.newByteArray(imgData);
        }
        else {
            ptr = PtrFactory.newByteArray(length);
            ptr.copyFrom(imgData, offset, 0, length);
        }
        NSData data = NSData.dataWithBytesLength(ptr, length);
        UIImage image = UIImage.imageWithData(data);
        if (image == null) {
            throw new IllegalArgumentException("failed to make image from " + imgData + " " + offset + " " + length);
        }
        return new Image(image);
    }

    public static Image createImage(Image image, int x, int y, int width, int height, int transform) {
        if (x + width > image.getWidth() || y + height > image.getHeight() || width <= 0 || height <= 0 || x < 0 || y < 0) {
            throw new IllegalArgumentException("Area out of Image: "+image.getWidth()+"x"+image.getHeight()+" area: "+x+","+y+" "+width+"x"+height);
        }

        // TODO only do this if image is immutable
        UIImage newImg = image.getUIImage(x, y, width, height, transform);
        return new Image(newImg);
    }

    public static Image createImage(int width, int height) {

        UIKit.UIGraphicsBeginImageContext(new CGSize(width, height));
        CGContextRef context = UIKit.UIGraphicsGetCurrentContext();

        // MIDP: All pixels should be white
        Graphics g = new Graphics(context);
        g.setColor(0xFFFFFFFF);
        g.fillRect(0, 0, width, height);

        return new Image(context);
    }

    public static final Image createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        // TODO not optimum as we first create white image
        Image img = createImage(width, height);
        img.setRGB(rgb, 0, width, width, height, processAlpha);
        return img;
    }

    public void setRGB(int[] rgbData, int offset, int srcScanLength, int width, int height, boolean processAlpha) {
        Graphics g = getGraphics();
        int distScanLength = getIntsPerRow();

        IntPtr intPtr = CoreGraphics.CGBitmapContextGetData(g.getContext()).getIntPtr();
        for (int y = 0; y < height; y++) {
            if (processAlpha) {
                intPtr.copyFrom(rgbData, offset+ y * srcScanLength, y * distScanLength, width);
            }
            else {
                // TODO this could be better
                for (int x = 0; x < width; x++) {
                    intPtr.setValue(y * distScanLength + x, rgbData[offset + y * srcScanLength + x] | 0xFF000000);
                }
            }
        }
    }

    @Override
    public String toString() {
        return "Image{mutable=" + mutable + " " + uiImage + " " + context + "}";
    }

    public boolean isMutable() {
        //return uiImage == null || uiImage.scale() == 1.0;
        return mutable;
    }

    public int getWidth() {
        if (uiImage == null) {
            return (int) CoreGraphics.CGBitmapContextGetWidth(context);
        }
        return (int) uiImage.size().width();
    }

    public int getHeight() {
        if (uiImage == null) {
            return (int) CoreGraphics.CGBitmapContextGetHeight(context);
        }
        return (int) uiImage.size().height();
    }

    private int getIntsPerRow() {
        long bytesPerRow = CoreGraphics.CGBitmapContextGetBytesPerRow(context);
        if (bytesPerRow % 4 != 0) {
            throw new IllegalStateException("odd number of bytes per row " + bytesPerRow);
        }
        return (int) bytesPerRow / 4;
    }

    public synchronized Graphics getGraphics() {
        if (!isMutable()) {
            throw new IllegalStateException("Image is immutable");
        }

        // we must have used a image to draw, we need to clear it before we draw again to this context
        if (uiImage != null) {
            //System.out.println("release image " + CoreFoundation.CFGetRetainCount(uiImage.CGImage()));
            CoreGraphics.CGImageRelease(uiImage.CGImage());
            releaseUIImage();
        }

        Graphics displayGraphics = new Graphics(context);
        displayGraphics.setColor(0xFF000000);
        return displayGraphics;
    }

    /**
     * all methods that move the bitmap between states of UIImage and CGContextRef must be syncronised or
     * somehow prevented from being called at the same time as that would lead to possible images being created
     * from the context as the same time as the context is being created for background threads to access img data
     */
    private synchronized void loadImageIntoGraphicsContext() {
        // the image has already been loaded into the context, do nothing
        if (context != null) {
            return;
        }

        // load the current image into the context
        UIKit.UIGraphicsBeginImageContext(new CGSize(getWidth(), getHeight()));
        context = UIKit.UIGraphicsGetCurrentContext();
        CoreGraphics.CGContextRetain(context);

        // this is needed for 9-patches to load correctly
        CoreGraphics.CGContextSetInterpolationQuality(context, CGInterpolationQuality.None);

        uiImage.drawAtPoint(CoreGraphics.CGPointZero());
    }

    public synchronized UIImage getUIImage() {

        // if image is imutable, we must have used the context just to get data, its safe to get rid of the context then.
        if (!mutable && context != null) {
            releaseCGContext();
        }

        if (uiImage != null) {
            return uiImage;
        }

        /*
         * Note that in some cases the copy will actually follow "copy-on-write"
         * semantics, so that the actual physical copy of the bits will only occur
         * if the underlying data in the bitmap context is modified. As a
         * consequence, you may wish to use the resulting image and release it
         * before performing more drawing into the bitmap context; in this way, the
         * actual physical copy of the data may be avoided.
         */
        CGImageRef cgImageRef = CoreGraphics.CGBitmapContextCreateImage(context);

        uiImage = UIImage.imageWithCGImage(cgImageRef);
        return uiImage;

/*
        // if we have a context open we need to close it
        if (context != null) {

            CGContextRef current = UIKit.UIGraphicsGetCurrentContext();
            boolean same = current != null && current.getPeer().equals(context.getPeer());
            if (!same) UIKit.UIGraphicsPushContext(context);

            // we may have created a context just to get data from the image
            // but if not, we need to get the image back from the context
            if (uiImage == null) {
                uiImage = UIKit.UIGraphicsGetImageFromCurrentImageContext();
                if (uiImage == null) {
                    System.out.println("WARN UIKit not returning image, context matches: " + same);

                    CGImageRef cgImageRef = CoreGraphics.CGBitmapContextCreateImage(context);

                    if (cgImageRef == null) {
                        throw new IllegalStateException("failed to get image from context " + context);
                    }

                    uiImage = UIImage.imageWithCGImage(cgImageRef);
                }
            }

            UIKit.UIGraphicsEndImageContext();
            CoreGraphics.CGContextRelease(context);
            context = null;
        }

        return uiImage;
*/
    }

    private void releaseCGContext() {
        context.free();
        context = null;
    }

    private void releaseUIImage() {
        uiImage = null;
    }

    @Override
    protected void finalize() throws Throwable {
        if (context != null) {
            releaseCGContext();
        }
        if (uiImage != null) {
            releaseUIImage();
        }
        super.finalize();
    }

    public UIImage getUIImage(int xSrc, int ySrc, int width, int height, int transform) {
        UIImage start = getUIImage();
        double scale = start.scale();
        CGRect srcRect = new CGRect(new CGPoint(scale * xSrc, scale * ySrc), new CGSize(scale * width, scale * height));
        CGImageRef cropped = CoreGraphics.CGImageCreateWithImageInRect(start.CGImage(), srcRect);
        UIImage transformed;
        if (transform == Sprite.TRANS_NONE && scale == 1.0) {
            transformed = UIImage.imageWithCGImage(cropped);
        }
        else {
            transformed = UIImage.imageWithCGImageScaleOrientation(cropped, scale, Graphics.getUIImageOrientation(transform));
        }
        CoreGraphics.CGImageRelease(cropped); // TODO not sure if needed as we neveer called Retain

        if (transformed.scale() != scale || (transformed.size().width() != width && transformed.size().width() != height)) {
            throw new IllegalStateException("scale is not correct " + transformed.scale() +"="+ start.scale() +" "+ transformed.size().width() +"="+ width +" "+ transformed.size().height() +"="+ height);
        }

        return transformed;
    }

    public void getRGB(int[] rgb, int offset, int distScanLength, int x, int y, int width, int height) {

        /*
        // this does not seem to work, gives random crap back
        UIImage part = getUIImage(x,y,width,height,Sprite.TRANS_NONE);
        CGDataProviderRef cgDataProviderRef = CoreGraphics.CGImageGetDataProvider(part.CGImage());
        CFDataRef pixelData = CoreGraphics.CGDataProviderCopyData(cgDataProviderRef);
        //long length = CoreFoundation.CFDataGetLength(pixelData);
        //System.out.println("length " + length + " " + (getWidth() * getHeight()));
        ConstIntPtr ints = pixelData.getIntPtr();
        for (int pos = 0; pos < height; pos++) {
            ints.copyTo(pos * width, rgb, offset + (pos * scanlength), width);
        }
        */

        loadImageIntoGraphicsContext();

        //CoreGraphics.CGBitmapContextGetBitsPerComponent(context); // 8
        //CoreGraphics.CGBitmapContextGetBitsPerPixel(context); // 32
        int srcScanLenght = getIntsPerRow();

        IntPtr intPtr = CoreGraphics.CGBitmapContextGetData(context).getIntPtr();
        for (int c = 0; c < height; c++) {
            intPtr.copyTo((y+c) * srcScanLenght + x, rgb, offset + c * distScanLength, width);
        }
    }

    public void setRGB(int x, int y, int color) {
        Graphics g = getGraphics();
        int srcScanLenght = getIntsPerRow();
        IntPtr intPtr = CoreGraphics.CGBitmapContextGetData(g.getContext()).getIntPtr();
        intPtr.setValue(y * srcScanLenght + x, color);
    }

    public static void filter(Image source, Image bm, ColorMatrix cm) {
        bm.getGraphics().drawInRect(source.getUIImage(), 0, 0, source.getWidth(), source.getHeight(), cm.toCIFilter());
    }
}
