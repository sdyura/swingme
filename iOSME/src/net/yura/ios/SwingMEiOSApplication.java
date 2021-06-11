package net.yura.ios;

import org.moe.natj.general.Pointer;
import org.moe.natj.general.ann.RegisterOnStartup;
import org.moe.natj.objc.ann.Selector;
import javax.microedition.midlet.MIDlet;
import apple.NSObject;
import apple.coregraphics.struct.CGRect;
import apple.foundation.NSDictionary;
import apple.uikit.UIApplication;
import apple.uikit.UINavigationController;
import apple.uikit.UIScreen;
import apple.uikit.UIViewController;
import apple.uikit.UIWindow;
import apple.uikit.c.UIKit;
import apple.uikit.protocol.UIApplicationDelegate;

@RegisterOnStartup
public class SwingMEiOSApplication extends NSObject implements UIApplicationDelegate {

    public static void main(String[] args) {
        UIKit.UIApplicationMain(0, null, null, SwingMEiOSApplication.class.getName());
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

        UIScreen screen = UIScreen.mainScreen();

        CGRect bounds = screen.bounds();
        window = UIWindow.alloc().initWithFrame(bounds);

        window.setRootViewController(navigationController);

        window.makeKeyAndVisible();

        startSwingMEApp("net.yura.domination.mobile.flashgui.DominationMain");

        return true;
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
}
