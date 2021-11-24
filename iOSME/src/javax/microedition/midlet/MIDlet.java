package javax.microedition.midlet;

import net.yura.ios.iOSNotifications;
import net.yura.ios.WebViewControllear;
import net.yura.mobile.util.Url;
import java.util.Map;
import javax.microedition.io.ConnectionNotFoundException;
import javax.microedition.lcdui.Display;
import apple.c.Globals;
import apple.foundation.NSBundle;
import apple.foundation.NSThread;
import apple.foundation.NSURL;
import apple.uikit.UIApplication;
import apple.uikit.UINavigationController;
import apple.uikit.UIPasteboard;
import apple.uikit.enums.UIApplicationState;

public abstract class MIDlet {

    // standard protocols
    public static final String PROTOCOL_HTTP = "http://";
    public static final String PROTOCOL_HTTPS = "https://";
    public static final String PROTOCOL_SMS = "sms:";
    public static final String PROTOCOL_PHONE = "tel:";
    public static final String PROTOCOL_EMAIL = "email:";

    // swingme features
    public static final String PROTOCOL_NOTIFY = "notify:";
    public static final String PROTOCOL_CLIPBOARD = "clipboard:";
    public static final String PROTOCOL_WAKELOCK = "wakelock:";

    // native ios
    public static final String PROTOCOL_NATIVE = "native:";
    public static final String PROTOCOL_NATIVE_FOR_RESULT = "nativeForResult:";

    public static MIDlet DEFAULT_MIDLET;

    private static String platformLastUrl;
    private static long platformLastTime;

    protected MIDlet() {
        DEFAULT_MIDLET = this;
    }

    protected abstract void startApp() throws MIDletStateChangeException;

    protected abstract void pauseApp();

    protected abstract void destroyApp(boolean unconditional) throws MIDletStateChangeException;

    // To be overload by children
    public void onResult(int requestCode, int resultCode, Object result) {

    }

    /**
     * kind of almost the same as pauseApp but is NOT called when the user quits the app themselves
     * TODO maybe could be removed one day and functionality merged with pauseApp
     * @see #pauseApp()
     */
    public void saveState() {

    }

    // not part of J2ME, there is no J2ME way of doing this
    public void pushNotificationsToken(String token) { }
    public void openNotification(Map params) { }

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

    public final void doStartApp() throws MIDletStateChangeException {
        this.startApp();
    }

    public final void doPauseApp() {
        this.pauseApp();
    }

    public final void doDestroyApp(boolean unconditional) throws MIDletStateChangeException {
        this.destroyApp(unconditional);
    }

    /**
     * @return true if the MIDlet suite MUST first exit before the content can be fetched. (always FALSE)
     */
    public boolean platformRequest(String url) throws ConnectionNotFoundException {

        try {
            NSURL nsUrl = NSURL.URLWithString(url);
            //NSURLComponents nsurlComponents = NSURLComponents.componentsWithString(url);

            boolean isProtoNative = url.startsWith(PROTOCOL_NATIVE);
            boolean isProtoNativeForRes = url.startsWith(PROTOCOL_NATIVE_FOR_RESULT);

            if (isProtoNative || isProtoNativeForRes) {

                // TODO launch native stuff
                throw new UnsupportedOperationException();
            }
            else if (url.startsWith(PROTOCOL_NOTIFY + "//requestAuthorization")) {
                iOSNotifications.requestNotificationAuthorization();
            }
            else if (url.startsWith(PROTOCOL_NOTIFY + "//getToken")) {
                callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        iOSNotifications.getToken();
                    }
                });
            }
            else if (url.startsWith(PROTOCOL_NOTIFY)) {
                Map<String, String> options = Url.toHashtable(nsUrl.query());
                String title = options.remove("title");
                String num = options.remove("num");
                String message = options.remove("message");
                String icon = options.remove("icon"); // iOS does not allow other icons, so we ignore this param
                String onlyBackgroundString = options.remove("onlyBackground");

                boolean onlyBackground = onlyBackgroundString == null ? false : Boolean.parseBoolean(onlyBackgroundString);
                int number = num == null ? 0 : Integer.parseInt(num);

                if (!onlyBackground || UIApplication.sharedApplication().applicationState() != UIApplicationState.Active) {
                    iOSNotifications.showNotification(title, message, number, options);
                }
            }
            else if (url.equals(PROTOCOL_CLIPBOARD + "//get")) {
                UIPasteboard clipboard = UIPasteboard.generalPasteboard();
                String text = clipboard.string();

            	if (text == null) {
            		System.clearProperty("clipboard.text");
            	}
            	else {
            		System.setProperty("clipboard.text", text); // so far we only support Strings
            	}
            }
            else if (url.startsWith(PROTOCOL_CLIPBOARD + "//put/")) {
                UIPasteboard clipboard = UIPasteboard.generalPasteboard();
            	String text = url.substring("clipboard://put/".length());

            	if (!"".equals(text)) {
                    clipboard.setString(text);
            	}
            }
            else if (url.equals(PROTOCOL_WAKELOCK + "//true")) {
                callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        UIApplication.sharedApplication().setIdleTimerDisabled(true);
                    }
                });
            }
            else if (url.equals(PROTOCOL_WAKELOCK + "//false")) {
                callOnMainThread(new Runnable() {
                    @Override
                    public void run() {
                        UIApplication.sharedApplication().setIdleTimerDisabled(false);
                    }
                });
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
        NSBundle mainBundle = NSBundle.mainBundle();
        return (String)mainBundle.objectForInfoDictionaryKey(key);
    }

    /**
     * @return 0 if the permission is denied; 1 if the permission is allowed; -1 if the status is unknown
     */
    public int checkPermission(String string) {
        return 0;
    }
}
