package javax.microedition.amms;

import net.yura.ios.iOSJpegEncoder;

public class GlobalManager {
    public static MediaProcessor createMediaProcessor(String string) {
        if ("image/raw".equals(string)) {
            return new iOSJpegEncoder();
        }
        throw new RuntimeException();
    }
}
