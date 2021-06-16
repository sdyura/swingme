package javax.microedition.lcdui;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import javax.microedition.lcdui.game.Sprite;
import android.graphics.ColorMatrix;
import apple.coregraphics.opaque.CGContextRef;
import apple.coregraphics.struct.CGSize;
import apple.uikit.UIImage;
import apple.uikit.c.UIKit;
import apple.coregraphics.c.CoreGraphics;

/**
 * for saving of image please use
 * @see net.yura.mobile.util.ImageUtil#saveImage(Image, OutputStream)
 */
public class Image {

    private UIImage bitmap;

    public static Image createImage(Image image, int x, int y, int width, int height, int transform) {
        if (image == null) {
            throw new NullPointerException();
        }

        if (x + width > image.getWidth() || y + height > image.getHeight() ||
            width <= 0 || height <= 0 || x < 0 || y < 0) {
            throw new IllegalArgumentException("Area out of Image: "+image.getWidth()+"x"+image.getHeight()+" area: "+x+","+y+" "+width+"x"+height);
        }

        // MIDP: the result image width/height depends on the transform
        Image res;
        switch (transform) {
            case Sprite.TRANS_NONE:
                UIImage bmp;

                UIKit.UIGraphicsBeginImageContextWithOptions(CoreGraphics.CGSizeMake(width, height), false, 1.0);
                bmp = UIKit.UIGraphicsGetImageFromCurrentImageContext();
                //bmp = Bitmap.createBitmap(image.bitmap, x, y, width, height);

                res = new Image(bmp);

                break;
            case Sprite.TRANS_ROT90:
            case Sprite.TRANS_ROT270:
            case Sprite.TRANS_MIRROR_ROT90:
            case Sprite.TRANS_MIRROR_ROT270: {
                //res = Image.createImage(height, width, image.bitmap.getConfig());
                throw new UnsupportedOperationException();
                //break;
            }
            default: {
                throw new UnsupportedOperationException();
                //res = Image.createImage(width, height, image.bitmap.getConfig());
            }
        }

        if (transform!=Sprite.TRANS_NONE) {
            Graphics g = res.getGraphics();
            g.drawRegion(image, x, y, width, height, transform, 0, 0, 0);
        }

        return res;
    }

    public static Image createImage(InputStream stream) throws IOException {
        UIImage bitmap = null;

        int available = stream.available();
        int size = Math.max(available, 8 * 1024);
        BufferedInputStream buffInput = new BufferedInputStream(stream, size);
/*
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        options.inDither = false;
        options.inPurgeable = true; // http://www.droidnova.com/2d-sprite-animation-in-android-addendum,505.html

        OutOfMemoryError error = null;
        try {
            bitmap = BitmapFactory.decodeStream(buffInput,null,options);
        } catch (OutOfMemoryError e) {
            cleanMem();
            error = e;
            buffInput.reset();
            buffInput.mark(1024);
            bitmap = BitmapFactory.decodeStream(buffInput,null,options);
        }

        if (bitmap == null) {
            throw new IOException("BitmapFactory.decodeStream returned null " + stream + " available=" + available + " " + options.outMimeType + " " + options.outWidth + "x" + options.outHeight + " " + error);
        }
*/
        return new Image(bitmap);
    }
/*
    private static Image createImage(int width, int height, Config config) {
        Bitmap bitmap;
        OutOfMemoryError error=null;
        try {
            bitmap = Bitmap.createBitmap(width, height, config);
            // for some reason this sometimes just returns null instead of throwing a error
            if (bitmap==null) {
                throw new OutOfMemoryError("Bitmap.createBitmap returned null");
            }
        }
        catch (OutOfMemoryError e) {
            cleanMem();
            error = e;
            bitmap = Bitmap.createBitmap(width, height, config);
        }
        if (bitmap==null) {
            throw new OutOfMemoryError("Bitmap.createBitmap returned null for w="+width+" h="+height+" config="+config+" error="+error );
        }
        return new Image(bitmap);
    }
*/
    public static Image createImage(int width, int height) {
        //Image res = createImage(width, height, Config.ARGB_8888);
/*
        // MIDP: All pixels should be white
        Graphics g = res.getGraphics();
        g.setColor(0xFFFFFFFF);
        g.fillRect(0, 0, width, height);

        return res;*/
        throw new UnsupportedOperationException();
    }

    public static Image createImage(String resource) throws IOException {

        InputStream in = Image.class.getResourceAsStream(resource);
        if (in == null) {
            throw new IOException("can not find: "+resource);
        }
        return createImage(in);
    }

    public static Image createImage(byte[] imgData, int offset, int length) {
/*
        BitmapFactory.Options opts = new BitmapFactory.Options();
        try {
            BitmapFactory.Options.class.getField("inPurgeable").set(opts, true);
        } catch (Exception e) {
            // inPurgeable not supported
            // http://www.droidnova.com/2d-sprite-animation-in-android-addendum,505.html
        }

        Bitmap bitmap;
        try {
            bitmap = BitmapFactory.decodeByteArray(imgData, offset, length, opts);
        } catch (OutOfMemoryError e) {
            cleanMem();
            bitmap = BitmapFactory.decodeByteArray(imgData, offset, length, opts);
        }
        if (bitmap==null) {
            return null;
        }
        return new Image(bitmap);
*/
        throw new UnsupportedOperationException();
    }

    public static final Image createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        /*
        Bitmap.Config config = (processAlpha) ? Bitmap.Config.ARGB_4444 : Bitmap.Config.RGB_565;
        Bitmap bitmap;
        try {
            bitmap = Bitmap.createBitmap(rgb, width, height, config);
        } catch (OutOfMemoryError e) {
            cleanMem();
            bitmap = Bitmap.createBitmap(rgb, width, height, config);
        }

        return new Image(bitmap);
        */
        throw new UnsupportedOperationException();
    }

    private Image(UIImage bitmap) {
        if (bitmap == null) {
            throw new NullPointerException();
        }
        this.bitmap = bitmap;
    }

    public UIImage getUIImage() {
        return bitmap;
    }

    public int getWidth() {
        return (int)bitmap.size().width();
    }

    public int getHeight() {
        return (int)bitmap.size().height();
    }

    public Graphics getGraphics() {

        //if (!bitmap.isMutable()) {
        //    throw new IllegalStateException("Image is immutable");
        //}

        UIKit.UIGraphicsBeginImageContext(new CGSize(getWidth(), getHeight()));
        CGContextRef context = UIKit.UIGraphicsGetCurrentContext();

        UIKit.UIGraphicsEndImageContext();

        Graphics displayGraphics = new Graphics(context);
        displayGraphics.setColor(0xFF000000);

        return displayGraphics;
    }

    public void getRGB(int[] rgb, int offset, int scanlength, int x, int y, int width, int height) {
        //bitmap.getPixels(rgb, offset, scanlength, x, y, width, height);
        throw new UnsupportedOperationException();
    }

    public boolean isMutable() {
        //return bitmap.isMutable();
        throw new UnsupportedOperationException();
    }

    public void setRGB(int x, int y, int color) {
        //bitmap.setPixel(x, y, color);
        throw new UnsupportedOperationException();
    }

    @Override
    public String toString() {
        return "Image{"+bitmap.toString()+"}";
    }

    public static void filter(Image source, Image bm, ColorMatrix cm) {
        /*
        android.graphics.Paint paint = new android.graphics.Paint();
        paint.setColorFilter(new android.graphics.ColorMatrixColorFilter(cm));
        new Canvas(bm.bitmap).drawBitmap(source.bitmap, 0, 0, paint);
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
