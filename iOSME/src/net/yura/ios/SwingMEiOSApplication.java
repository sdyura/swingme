package net.yura.ios;

import net.yura.mobile.logging.Logger;
import org.jetbrains.annotations.NotNull;
import org.moe.GCUtil;
import org.moe.natj.general.Pointer;
import org.moe.natj.general.ann.RegisterOnStartup;
import org.moe.natj.objc.ann.Selector;
import java.util.Locale;
import javax.microedition.midlet.MIDlet;
import apple.NSObject;
import apple.foundation.NSArray;
import apple.foundation.NSCoder;
import apple.foundation.NSData;
import apple.foundation.NSDictionary;
import apple.foundation.NSError;
import apple.foundation.NSException;
import apple.foundation.NSLocale;
import apple.foundation.NSProcessInfo;
import apple.foundation.c.Foundation;
import apple.foundation.enums.NSSearchPathDirectory;
import apple.foundation.enums.NSSearchPathDomainMask;
import apple.foundation.struct.NSOperatingSystemVersion;
import apple.uikit.UIApplication;
import apple.uikit.UIDevice;
import apple.uikit.UINavigationController;
import apple.uikit.UIScreen;
import apple.uikit.UIViewController;
import apple.uikit.UIWebView;
import apple.uikit.UIWindow;
import apple.uikit.c.UIKit;
import apple.uikit.protocol.UIApplicationDelegate;
import libcore.io.Libcore;

@RegisterOnStartup
public class SwingMEiOSApplication extends NSObject implements UIApplicationDelegate {

    public static void main(String[] args) {

        /*
         * When simulating other languages, Xcode will add arguments to the app which we would
         * like to pass to UIApplicationMain.
         */
        UIKit.UIApplicationMain(args.length, iOSUtil.toPtr(args), null, SwingMEiOSApplication.class.getName());
    }

    @Selector("alloc")
    public static native SwingMEiOSApplication alloc();

    protected SwingMEiOSApplication(Pointer peer) {
        super(peer);
    }

    private UIWindow window;

    @Override
    public boolean applicationDidFinishLaunchingWithOptions(UIApplication application, NSDictionary launchOptions) {
        UIViewController vc = AppController.alloc().init();

        UINavigationController navigationController = UINavigationController.alloc().init();
        navigationController.initWithRootViewController(vc);

        // need to give names so the encodeRestorableStateWithCoder gets called
        vc.setRestorationIdentifier("SwingMEAppController");
        navigationController.setRestorationIdentifier("SwingMENavigationController");

        UIScreen screen = UIScreen.mainScreen();
        window = UIWindow.alloc().initWithFrame(screen.bounds());
        window.setRootViewController(navigationController);

        final Foundation.Function_NSGetUncaughtExceptionHandler_ret iOSExceptionHandler = Foundation.NSGetUncaughtExceptionHandler();
        Foundation.NSSetUncaughtExceptionHandler(new Foundation.Function_NSSetUncaughtExceptionHandler() {
            @Override
            public void call_NSSetUncaughtExceptionHandler(@NotNull NSException exception) {
                Logger.error("iOS native UncaughtException in: " + Thread.currentThread() + " " + exception);
                if (iOSExceptionHandler != null) {
                    iOSExceptionHandler.call_NSGetUncaughtExceptionHandler_ret(exception);
                }
            }
        });

        /**
         * on iOS the main thread has a different UncaughtExceptionHandler to the rest
         * we want to also intercept that and log at 'error' level to trigger immediate crash reporting
         * @see org.moe.IOSLauncher#main(String[])
         * @see org.moe.natj.objc.ObjCRuntime#crashAppWhenExceptionUncaught()
         */
        final Thread.UncaughtExceptionHandler mainThreadUncaughtExceptionHandler = Thread.currentThread().getUncaughtExceptionHandler();
        if (mainThreadUncaughtExceptionHandler != null && !(mainThreadUncaughtExceptionHandler instanceof ThreadGroup)) {
            Thread.currentThread().setUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread thread, Throwable ex) {
                    Logger.error("Exception in main thread \""+thread+"\"", ex);
                    mainThreadUncaughtExceptionHandler.uncaughtException(thread, ex);
                }
            });
        }

        // will force gc each time the app is put into background
        GCUtil.register();

        // setup and launch swingme app
        setupSystemProperties();

        iOSNotifications.init();
        NativeTextEntry.init();
        ScrollToTopGestureRecognizer.init(vc);

        String mainClass = (String)iOSUtil.MAIN_BUNDLE.objectForInfoDictionaryKey("SwingME.Main.Class");
        if (mainClass == null) {
            throw new IllegalStateException("'SwingME.Main.Class' not set in app 'info.plist'");
        }
        startSwingMEApp(mainClass); // swingme canvas (DesktopPane) is created and set when the main class is instantiated

        window.makeKeyAndVisible(); // this may call AppController.viewDidLoad

        return true;
    }

    private static void setupSystemProperties() {

        NSArray appData = Foundation.NSSearchPathForDirectoriesInDomains(NSSearchPathDirectory.DocumentDirectory, NSSearchPathDomainMask.UserDomainMask, true);
        String documentsDirectory = (String)appData.objectAtIndex(0);
        System.setProperty("user.home", documentsDirectory);

        // issue: https://github.com/multi-os-engine/multi-os-engine/issues/183
        // maybe this should be apple.foundation.c.Foundation.NSTemporaryDirectory();
        NSArray tmpData = Foundation.NSSearchPathForDirectoriesInDomains(NSSearchPathDirectory.CachesDirectory, NSSearchPathDomainMask.UserDomainMask, true);
        String cachesDirectory = (String)tmpData.objectAtIndex(0);
        System.setProperty("java.io.tmpdir", cachesDirectory);

        String versionName = (String)iOSUtil.MAIN_BUNDLE.objectForInfoDictionaryKey("CFBundleShortVersionString");
        String versionCode = (String)iOSUtil.MAIN_BUNDLE.objectForInfoDictionaryKey("CFBundleVersion");
        System.setProperty("versionName", versionName);
        System.setProperty("versionCode", versionCode);

        UIWebView webView = UIWebView.alloc().init();
        String userAgent = webView.stringByEvaluatingJavaScriptFromString("navigator.userAgent");
        System.setProperty("http.agent", userAgent);

        UIDevice device = UIDevice.currentDevice();
        // this will change if the app is deleted and reinstalled, it can also change for other reasons
        System.setProperty("identifierForVendor", device.identifierForVendor().UUIDString());

        // this is the name the user gives to the device
        //String name = device.name(); // e.g "Yura's iPhone"
        //String model = device.model(); // this will just return "iPhone"

        NSProcessInfo processInfo = NSProcessInfo.processInfo();

        String model = Libcore.os.uname().machine; // on real device "iPhone13,1", on macOS "iPad8,6" on simulator "x86_64" or "arm64"

        //String currentDeviceModel = UIDevice.currentDevice().model(); // simulator returns just "iPhone"
        String simulatorModelIdentifier = processInfo.environment().get("SIMULATOR_MODEL_IDENTIFIER");
        if (simulatorModelIdentifier != null) {
            model = simulatorModelIdentifier;
        }

        System.setProperty("isiOSAppOnMac", String.valueOf(isiOSAppOnMac()));
        System.setProperty("isMacCatalystApp", String.valueOf(isMacCatalystApp()));

        if (processInfo.isOperatingSystemAtLeastVersion(new NSOperatingSystemVersion(13, 0, 0))) {
            // calling a static method that does not exist will crash MOE
            System.setProperty("shouldDifferentiateWithoutColor", String.valueOf(UIKit.UIAccessibilityShouldDifferentiateWithoutColor()));
        }

        System.setProperty("appStoreReceiptURL", String.valueOf(iOSUtil.MAIN_BUNDLE.appStoreReceiptURL()));

        String osVersion = processInfo.operatingSystemVersionString();
        System.setProperty("microedition.platform", "iOSME(" + model + " " + osVersion + ")");

        NSDictionary<String, String> environment = processInfo.environment();
        String environmentDebug = environment.get("DEBUG");

        NSArray<String> arguments = processInfo.arguments();
        if (arguments.contains("-Ddebug=true") || "true".equals(environmentDebug)) { // || org.moe.MOE.DEBUG
            System.setProperty("debug", "true");
        }

        System.setProperty("display.scale", String.valueOf(UIScreen.mainScreen().scale()));

        System.out.println("Running app from " + iOSUtil.MAIN_BUNDLE.resourcePath());
        System.out.println("App data folder " + System.getProperty("user.home"));
        System.out.println("App temp folder " + System.getProperty("java.io.tmpdir"));

        // String locale = NSUserDefaults.standardUserDefaults().stringForKey("AppleLocale"); // xx_XX
        // NSArray<String> preferredLanguages = NSUserDefaults.standardUserDefaults().objectForKey("AppleLanguages"); // xx-XX
        // NSArray<String> preferredLanguages = NSLocale.preferredLanguages();// xx-XX
        // NSArray<String> allLanguages = NSUserDefaults.standardUserDefaults().objectForKey("NSLanguages"); // xx-XX

        // to change the locale of system alerts from the default:
        //NSUserDefaults.standardUserDefaults().setObjectForKey(NSArray.arrayWithObject("en"),"AppleLanguages");
        //NSUserDefaults.standardUserDefaults().synchronize()
        // sometimes a restart of the app is needed!


        // this is NOT needed as we can expose the actual app docs folder with: <key>LSSupportsOpeningDocumentsInPlace</key><true/> and <key>UIFileSharingEnabled</key><true/> in the Info.plist
        // https://blog.eidinger.info/make-your-apps-files-user-visible-on-the-iphone
        //NSURL externalAppFiles = NSFileManager.defaultManager().URLForDirectoryInDomainAppropriateForURLCreateError(NSSearchPathDirectory.DocumentDirectory, NSSearchPathDomainMask.UserDomainMask, null, false, null);
        //System.setProperty("ExternalStorageDirectory", externalAppFiles.path());


        // workaround for bug: https://github.com/multi-os-engine/multi-os-engine/issues/82
        // this can be removed when we switch to MOE 1.9
        Locale.setDefault(iOSUtil.toLocale(NSLocale.currentLocale()));

        // we HAVE to call any static method first to make sure the static initializer in Application sets the default
        net.yura.mobile.gui.Application.getPlatform();
        Logger.setLevel("true".equals(System.getProperty("debug")) ? Logger.DEBUG : Logger.INFO);
    }

    private static boolean isiOSAppOnMac() {
        try {
            return NSProcessInfo.processInfo().isiOSAppOnMac();
        }
        catch (Throwable th) {
            return false;
        }
    }

    /**
     * currently it looks like MOE does not support building a Mac Catalyst App
     * https://github.com/multi-os-engine/moe-plugin-gradle/blob/master/src/main/java/org/moe/gradle/MoePlatform.java
     */
    private static boolean isMacCatalystApp() {
        try {
            return NSProcessInfo.processInfo().isMacCatalystApp();
        }
        catch (Throwable th) {
            return false;
        }
    }

    private void startSwingMEApp(String className) {
        try {
            Class myClass = Class.forName(className);

            MIDlet midlet = (MIDlet)myClass.newInstance();

            midlet.doStartApp();
        }
        catch (Exception ex) {
            throw new IllegalArgumentException("can not start " + className, ex);
        }
    }

    @Override
    public void setWindow(UIWindow value) {
        window = value;
    }

    @Override
    public UIWindow window() {
        return window;
    }

    @Override
    public void applicationWillResignActive(UIApplication application) {
        System.out.println("[SwingMEiOS] pauseApp");

        MIDlet midlet = MIDlet.DEFAULT_MIDLET;
        if (midlet != null) {
            midlet.doPauseApp();
        }
    }

    @Override
    public void applicationWillTerminate(UIApplication application) {
        System.out.println("[SwingMEiOS] applicationWillTerminate");

        MIDlet midlet = MIDlet.DEFAULT_MIDLET;
        if (midlet != null) {
            midlet.doDestroyApp();
        }
    }

    @Override
    public boolean applicationShouldSaveSecureApplicationState(UIApplication application, NSCoder coder) {
        return true;
    }

    @Override
    public boolean applicationShouldRestoreSecureApplicationState(UIApplication application, NSCoder coder) {
        return true;
    }

    @Override
    public void applicationDidRegisterForRemoteNotificationsWithDeviceToken(UIApplication application, NSData deviceToken) {
        try {
            String apsEnvironment = iOSProvisioning.getApsEnvironment();
            if (apsEnvironment != null) {
                System.setProperty("aps-environment", apsEnvironment);
            }

            byte[] bytes = iOSUtil.toBytes(deviceToken);
            // https://help.pushwoosh.com/hc/en-us/articles/360000364923-What-is-a-Device-token-
            // says that the token should be lower case
            String tokenString = IntegralToString.bytesToHexString(bytes, false);

            MIDlet.DEFAULT_MIDLET.pushNotificationsToken(tokenString);
        }
        catch (Throwable ex) {
            Logger.warn("error in pushNotificationsToken", ex);
        }
    }

    @Override
    public void applicationDidFailToRegisterForRemoteNotificationsWithError(UIApplication application, NSError error) {
        if (error != null && "remote notifications are not supported in the simulator".equals(error.localizedDescription())) {
            // ignore error
            return;
        }

        System.err.println("applicationDidFailToRegisterForRemoteNotificationsWithError " + error);
    }
}
