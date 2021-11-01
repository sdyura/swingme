package javax.microedition.midlet;

import net.yura.ios.WebViewControllear;
import java.util.Properties;
import javax.microedition.io.ConnectionNotFoundException;
import javax.microedition.lcdui.Display;
import apple.c.Globals;
import apple.foundation.NSOperationQueue;
import apple.foundation.NSThread;
import apple.foundation.NSURL;
import apple.foundation.NSURLComponents;
import apple.uikit.UIApplication;
import apple.uikit.UINavigationController;
import apple.uikit.UIPasteboard;

public abstract class MIDlet {

    public static final String PROTOCOL_HTTP = "http://";
    public static final String PROTOCOL_HTTPS = "https://";
    public static final String PROTOCOL_SMS = "sms:";
    public static final String PROTOCOL_PHONE = "tel:";
    public static final String PROTOCOL_EMAIL = "email:";
    public static final String PROTOCOL_NOTIFY = "notify:";
    public static final String PROTOCOL_NATIVE = "native:";
    public static final String PROTOCOL_NATIVE_NO_RESULT = "nativeNoResult:";

    public static MIDlet DEFAULT_MIDLET;
    public static Properties DEFAULT_APPLICATION_PROPERTIES;

    private static String platformLastUrl;
    private static long platformLastTime;


    private Properties applicationProperties = DEFAULT_APPLICATION_PROPERTIES;

    protected MIDlet() {
        DEFAULT_MIDLET = this;
    }

    protected abstract void destroyApp(boolean unconditional) throws MIDletStateChangeException;

    protected abstract void pauseApp() throws MIDletStateChangeException;

    protected abstract void startApp() throws MIDletStateChangeException;

    public final void notifyDestroyed() {
        Globals.exit(0);

        new Thread() {
            public void run() {
                try {
                    // Allow time for threads to gracefully die...
                    sleep(2000);
                    System.exit(0);
                } catch (Throwable e) {
                    //Logger.warn(null, e);
                    e.printStackTrace(); // TODO
                }
            }
        }.start();
    }

    public final void doDestroyApp(boolean unconditional) throws MIDletStateChangeException {
        this.destroyApp(unconditional);
    }

    public final void doStartApp() throws MIDletStateChangeException {
        this.startApp();
    }

    public final void doPauseApp() throws MIDletStateChangeException {
        this.pauseApp();
    }

    public boolean platformRequest(String url) throws ConnectionNotFoundException {

        try {
            NSURL nsUrl = NSURL.URLWithString(url);
            //NSURLComponents nsurlComponents = NSURLComponents.componentsWithString(url);

            boolean isProtoNative = url.startsWith(PROTOCOL_NATIVE);
            boolean isProtoNativeNoRes = url.startsWith(PROTOCOL_NATIVE_NO_RESULT);

            if (isProtoNative || isProtoNativeNoRes) {

                // TODO launch native stuff
                throw new UnsupportedOperationException();
            }
            else if (url.startsWith(PROTOCOL_NOTIFY)) {
                // there is a bug on android older versions so we use our Url to decode.
//                Map<String, String> options = Url.toHashtable(content.getQuery());
//                String title = options.remove("title");
//                String num = options.remove("num");
//                String message = options.remove("message");
//                String icon = options.remove("icon");
//                String onlyBackground = options.remove("onlyBackground");
                // TODO showNotification(title, num, message, icon, onlyBackground, options);
                throw new UnsupportedOperationException();
            }
            else if (url.startsWith("toast://show")) {
                // there is a bug on android older versions so we use our Url to decode. 
                //Url myurl = new Url( url );
                // TODO showToast(myurl.getQueryParameter("message"),"SHORT".equals(myurl.getQueryParameter("duration"))?Toast.LENGTH_SHORT:Toast.LENGTH_LONG);
                throw new UnsupportedOperationException();
            }
            else if (url.equals("clipboard://get")) {
                UIPasteboard clipboard = UIPasteboard.generalPasteboard();
                String text = clipboard.string();

            	if (text == null) {
            		System.clearProperty("clipboard.text");
            	}
            	else {
            		System.setProperty("clipboard.text", text); // so far we only support Strings
            	}
            }
            else if (url.startsWith("clipboard://put/")) {
                UIPasteboard clipboard = UIPasteboard.generalPasteboard();
            	String text = url.substring("clipboard://put/".length());

            	if (!"".equals(text)) {
                    clipboard.setString(text);
            	}
            }
            else if (url.equals("wakelock://true")) {
                callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        UIApplication.sharedApplication().setIdleTimerDisabled(true);
                    }
                });
            }
            else if (url.equals("wakelock://false")) {
                callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        UIApplication.sharedApplication().setIdleTimerDisabled(false);
                    }
                });
            }
            else if (url.startsWith("geo:")) {
                throw new UnsupportedOperationException();
            	// eg (with the brackets and everything else past the = URL encoded): geo://lat,long?q=lat,long(description)
            	// TODO open map
            }
            else if (url.startsWith(WebViewControllear.PROTOCOL_ASSET)) {

                WebViewControllear webViewControllear = WebViewControllear.alloc().init();
                webViewControllear.setURL(url);

                UINavigationController rootViewController = (UINavigationController) UIApplication.sharedApplication().keyWindow().rootViewController();
                //presentViewControllerAnimatedCompletion
                rootViewController.pushViewControllerAnimated(webViewControllear, true);
            }
            //else if (url.startsWith("mailto:") && containsQueryParameter(url, "attachment")) {
            //    throw new UnsupportedOperationException();
            //    // TODO send email with attachment
            //}
            else {
                UIApplication.sharedApplication().openURL(nsUrl);
            }
        }
        catch (Throwable e) {
            //#debug debug
            //Logger.warn("error handling " + url, e);
            e.printStackTrace(); // TODO

            ConnectionNotFoundException connEx = new ConnectionNotFoundException(url);
            connEx.initCause(e);

            throw connEx;
        }

        return false;
    }

    private void callOnMainThread(Runnable thing) {
        if (NSThread.isMainThread_static()) {
            thing.run();
        }
        else {
            Display.getDisplay(this).callSerially(thing);
        }
    }

    public String getAppProperty(String key) {
        return this.applicationProperties.getProperty(key);
    }

    public int checkPermission(String string) {
        return 0;
    }

    // To be overload by children
    public void onResult(int requestCode, int resultCode, Object result) {

    }
}
