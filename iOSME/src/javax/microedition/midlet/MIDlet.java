package javax.microedition.midlet;

import java.util.Map;
import java.util.Properties;
import javax.microedition.io.ConnectionNotFoundException;

import apple.uikit.UIApplication;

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

    protected abstract void destroyApp(boolean unconditional)
            throws MIDletStateChangeException;

    protected abstract void pauseApp() throws MIDletStateChangeException;

    protected abstract void startApp() throws MIDletStateChangeException;

    public final void notifyDestroyed() {
        //AndroidMeActivity.DEFAULT_ACTIVITY.finish();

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

    public final void doDestroyApp(boolean unconditional)
            throws MIDletStateChangeException {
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
            //final Url content = new Url(url);
            boolean isProtoNative = url.startsWith(PROTOCOL_NATIVE);
            boolean isProtoNativeNoRes = url.startsWith(PROTOCOL_NATIVE_NO_RESULT);

            if (isProtoNative || isProtoNativeNoRes) {

                // TODO launch native stuff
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
            }
            else if (url.startsWith("toast://show")) {
                // there is a bug on android older versions so we use our Url to decode. 
                //Url myurl = new Url( url );
                // TODO showToast(myurl.getQueryParameter("message"),"SHORT".equals(myurl.getQueryParameter("duration"))?Toast.LENGTH_SHORT:Toast.LENGTH_LONG);
            }


            else if (url.startsWith("grasshopper")) {
                try {
                    String params = url.substring(url.indexOf('?')+1);
                    String[] s1 = params.split("\\&");
                    String appName="Unknown android app",appVersion="Unknown version",locale="";
                    for (int c=0;c<s1.length;c++) {
                        String[] s2 = s1[c].split("\\=");
                        if ("name".equals(s2[0])) {
                            appName = s2[1];
                        }
                        else if ("version".equals(s2[0])) {
                            appVersion = s2[1];
                        }
                        else if ("locale".equals(s2[0])) {
                            locale = s2[1];
                        }
                        else {
                            System.out.println("unknown grasshopper param: "+s1[c]);
                        }
                    }
                    try {
                        Class<?> simpleBug = Class.forName("net.yura.grasshopper.SimpleBug");
                        java.lang.reflect.Method initLogFile = simpleBug.getMethod("initLogFile", new Class[] {String.class,String.class,String.class});
                        initLogFile.invoke( null, new Object[] {appName, appVersion, locale} );
                        System.out.println("Grasshopper loaded");
                    }
                    catch(Throwable th) {
                        System.out.println("Grasshopper not loaded");
                    }
                }
                catch (Exception ex) {
                    ex.printStackTrace();
                }

            }

            else if (url.equals("clipboard://get")) {
/*
            	Object obj = clipboardManager.getText();
            	if (obj==null) {
            		System.clearProperty("clipboard.text");
            	}
            	else {
            		System.setProperty("clipboard.text", obj.toString()); // so far we only support Strings
            	}
*/
            }
            else if (url.startsWith("clipboard://put/")) {
/*
            	String text = url.substring( "clipboard://put/".length() );
            	if (!"".equals(text)) {
            		clipboardManager.setText( text );
            	}
*/
            }
            else if (url.equals("wakelock://true")) {
            	// TODO wake lock
            }
            else if (url.equals("wakelock://false")) {
                // TODO wake lock
            }
            else if (url.startsWith("geo:")) {
            	// eg (with the brackets and everything else past the = URL encoded): geo://lat,long?q=lat,long(description)
            	// TODO open map
            }
            else if (url.startsWith("file:///android_asset/")) {
                // TODO open html page
            }
            else if (url.startsWith("mailto:") ) {
                // && containsQueryParameter(url, "attachment")
                // TODO send email with attachment
            }
            else {
                // TODO handle opening Urls
                //UIApplication.openURL()
            }
        } catch (Throwable e) {
            //#debug debug
            //Logger.warn("error handling " + url, e);
            e.printStackTrace(); // TODO

            ConnectionNotFoundException connEx = new ConnectionNotFoundException(url);
            connEx.initCause(e);

            throw connEx;
        }

        return false;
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
