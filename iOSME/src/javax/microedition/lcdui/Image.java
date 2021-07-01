package javax.microedition.lcdui;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.microedition.lcdui.game.Sprite;
import android.graphics.ColorMatrix;
import org.moe.natj.general.ptr.BytePtr;
import org.moe.natj.general.ptr.ConstIntPtr;
import org.moe.natj.general.ptr.IntPtr;
import org.moe.natj.general.ptr.VoidPtr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import apple.corefoundation.opaque.CFDataRef;
import apple.coregraphics.opaque.CGContextRef;
import apple.coregraphics.opaque.CGDataProviderRef;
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

    private UIImage uiImage;
    private CGContextRef context;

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

/*
        Image res;
        switch (transform) {
            case Sprite.TRANS_NONE:
                UIImage bmp;

                UIKit.UIGraphicsBeginImageContextWithOptions(CoreGraphics.CGSizeMake(width, height), false, 1.0);
                bmp = UIKit.UIGraphicsGetImageFromCurrentImageContext();

                res = new Image(bmp);

                break;
            case Sprite.TRANS_ROT90:
            case Sprite.TRANS_ROT270:
            case Sprite.TRANS_MIRROR_ROT90:
            case Sprite.TRANS_MIRROR_ROT270: {
                //res = Image.createImage(height, width, image.uiImage.getConfig());
                throw new UnsupportedOperationException();
                //break;
            }
            default: {
                throw new UnsupportedOperationException();
                //res = Image.createImage(width, height, image.uiImage.getConfig());
            }
        }

        if (transform!=Sprite.TRANS_NONE) {
            Graphics g = res.getGraphics();
            g.drawRegion(image, x, y, width, height, transform, 0, 0, 0);
        }

        return res;
*/
    }
/*
    private static Image createImage(int width, int height, Config config) {
        Bitmap uiImage;
        OutOfMemoryError error=null;
        try {
            uiImage = Bitmap.createBitmap(width, height, config);
            // for some reason this sometimes just returns null instead of throwing a error
            if (uiImage==null) {
                throw new OutOfMemoryError("Bitmap.createBitmap returned null");
            }
        }
        catch (OutOfMemoryError e) {
            cleanMem();
            error = e;
            uiImage = Bitmap.createBitmap(width, height, config);
        }
        if (uiImage==null) {
            throw new OutOfMemoryError("Bitmap.createBitmap returned null for w="+width+" h="+height+" config="+config+" error="+error );
        }
        return new Image(uiImage);
    }
*/
    public static Image createImage(int width, int height) {



        //CoreGraphics.CGBitmapContextCreate(data, width, height, 8, );


        UIKit.UIGraphicsBeginImageContext(new CGSize(width, height));
        CGContextRef context = UIKit.UIGraphicsGetCurrentContext();

        // MIDP: All pixels should be white
        Graphics g = new Graphics(context);
        g.setColor(0xFFFFFFFF);
        g.fillRect(0, 0, width, height);

        return new Image(context);
    }

    public static final Image createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        /*
        Bitmap.Config config = (processAlpha) ? Bitmap.Config.ARGB_4444 : Bitmap.Config.RGB_565;
        Bitmap uiImage;
        try {
            uiImage = Bitmap.createBitmap(rgb, width, height, config);
        } catch (OutOfMemoryError e) {
            cleanMem();
            uiImage = Bitmap.createBitmap(rgb, width, height, config);
        }

        return new Image(uiImage);
        */
        throw new UnsupportedOperationException();
    }

    private Image(UIImage img) {
        if (img == null) {
            throw new NullPointerException();
        }
        this.uiImage = img;
    }
    private Image(CGContextRef context) {
        if (context == null) {
            throw new NullPointerException();
        }
        this.context = context;
    }

    public UIImage getUIImage() {
        if (uiImage == null) {

            CGContextRef current = UIKit.UIGraphicsGetCurrentContext();
            boolean same = current.getPeer().equals(context.getPeer());
            if (!same) UIKit.UIGraphicsPushContext(context);

            uiImage = UIKit.UIGraphicsGetImageFromCurrentImageContext();
            if (uiImage == null) {
                CGImageRef cgImageRef = CoreGraphics.CGBitmapContextCreateImage(context);

                if (cgImageRef == null) {
                    throw new IllegalStateException("failed to get image from context " + context);
                }

                uiImage = UIImage.imageWithCGImage(cgImageRef);
            }
            UIKit.UIGraphicsEndImageContext();
            context = null;
        }

        return uiImage;
    }

    public UIImage getUIImage(int xSrc, int ySrc, int width, int height, int transform) {
        CGRect srcRect = new CGRect(new CGPoint(xSrc, ySrc), new CGSize(width, height));
        CGImageRef cropped = CoreGraphics.CGImageCreateWithImageInRect(getUIImage().CGImage(), srcRect);
        UIImage transformed;
        if (transform == Sprite.TRANS_NONE) {
            transformed = UIImage.imageWithCGImage(cropped);
        }
        else {
            transformed = UIImage.imageWithCGImageScaleOrientation(cropped, getUIImage().scale(), Graphics.getUIImageOrientation(transform));
        }
        CoreGraphics.CGImageRelease(cropped);
        return transformed;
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

    public Graphics getGraphics() {
        //if (!uiImage.isMutable()) {
        //    throw new IllegalStateException("Image is immutable");
        //}

        if (context != null) {
            return new Graphics(context);
        }

        UIKit.UIGraphicsBeginImageContext(new CGSize(getWidth(), getHeight()));
        context = UIKit.UIGraphicsGetCurrentContext();

        Graphics displayGraphics = new Graphics(context);
        displayGraphics.drawImage(this, 0,0, 0);
        displayGraphics.setColor(0xFF000000);

        uiImage = null;
        return displayGraphics;
    }

    public void getRGB(int[] rgb, int offset, int scanlength, int x, int y, int width, int height) {
        // TODO this does not seem to work, gives random crap back

        /*
        UIImage part = getUIImage(x,y,width,height,Sprite.TRANS_NONE);
        CGDataProviderRef cgDataProviderRef = CoreGraphics.CGImageGetDataProvider(part.CGImage());
        CFDataRef pixelData = CoreGraphics.CGDataProviderCopyData(cgDataProviderRef);
        //long length = CoreFoundation.CFDataGetLength(pixelData);
        //System.out.println("length " + length + " " + (getWidth() * getHeight()));
        ConstIntPtr ints = pixelData.getIntPtr();
        for (int pos = 0; pos < height; pos++) {
            ints.copyTo(pos * width, rgb, offset + (pos * scanlength), width);
        }
        // TODO release stuff
        */

        //int imgWidth = getWidth();
        Graphics g = getGraphics();

        CoreGraphics.CGBitmapContextGetBitsPerComponent(context); // 8
        CoreGraphics.CGBitmapContextGetBitsPerPixel(context); // 32
        int srcScanLenght = (int)CoreGraphics.CGBitmapContextGetBytesPerRow(context) / 4; // 832

        VoidPtr ptr = CoreGraphics.CGBitmapContextGetData(g.getContext());
        IntPtr intPtr = ptr.getIntPtr();
        for (int c = 0; c < height; c++) {
            intPtr.copyTo((y+c) * srcScanLenght + x, rgb, offset + c * scanlength, width);
        }

    }

    public boolean isMutable() {
        //return uiImage.isMutable();
        throw new UnsupportedOperationException();
    }

    public void setRGB(int x, int y, int color) {
        // TODO not sure this works
        int width = getWidth();
        Graphics g = getGraphics();
        VoidPtr ptr = CoreGraphics.CGBitmapContextGetData(g.getContext());
        IntPtr intPtr = ptr.getIntPtr();
        intPtr.setValue(y * width + x, color);
    }

    @Override
    public String toString() {
        return "Image{" + uiImage + " " + context + "}";
    }

    public static void filter(Image source, Image bm, ColorMatrix cm) {
/*
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(cm));
        new Canvas(bm.uiImage).drawBitmap(source.uiImage, 0, 0, paint);
*/
        throw new UnsupportedOperationException();
    }

    private static void cleanMem() {
        System.gc();
        try {
            Thread.sleep(200);
        }
        catch (InterruptedException e) {
        }
    }
}
