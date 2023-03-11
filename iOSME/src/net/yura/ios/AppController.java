package net.yura.ios;

import org.moe.GCUtil;
import org.moe.natj.general.Pointer;
import org.moe.natj.general.ann.RegisterOnStartup;
import org.moe.natj.objc.SEL;
import org.moe.natj.objc.ann.Selector;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.midlet.MIDlet;
import apple.foundation.NSArray;
import apple.foundation.NSCoder;
import apple.foundation.NSDictionary;
import apple.foundation.NSNotification;
import apple.foundation.NSNotificationCenter;
import apple.foundation.NSValue;
import apple.uikit.NSLayoutConstraint;
import apple.uikit.UIApplication;
import apple.uikit.UIView;
import apple.uikit.UIViewController;
import apple.uikit.c.UIKit;
import apple.uikit.enums.UIStatusBarStyle;
import apple.uikit.struct.UIEdgeInsets;

@RegisterOnStartup
public class AppController extends UIViewController {

    private UIView renderer;

    public static native AppController alloc();

    @Override
    public native AppController init();

    protected AppController(Pointer peer) {
        super(peer);
    }

    /**
     * this method can be called at a random time, it should not rely on anything
     * it should just set up the views it needs (midlet may be null)
     */
    @Override
    public void loadView() {
        super.loadView();

        NSNotificationCenter notificationCenter = NSNotificationCenter.defaultCenter();
        notificationCenter.addObserverSelectorNameObject(this, new SEL("keyboardWillShow:"), UIKit.UIKeyboardWillShowNotification(), null);
        notificationCenter.addObserverSelectorNameObject(this, new SEL("keyboardWillHide:"), UIKit.UIKeyboardWillHideNotification(), null);
        notificationCenter.addObserverSelectorNameObject(this, new SEL("keyboardWillChange:"), UIKit.UIKeyboardWillChangeFrameNotification(), null);
/*
        // uncomment to enable force GC swipe from right to left along the top of the app gesture
        UISwipeGestureRecognizer swipeLeft = UISwipeGestureRecognizer.alloc().initWithTargetAction(this, new SEL("respondToSwipeGesture:"));
        swipeLeft.setDirection(UISwipeGestureRecognizerDirection.Left);
        view().addGestureRecognizer(swipeLeft);
        swipeLeft.setDelegate(new UIGestureRecognizerDelegate() {
            @Override
            public boolean gestureRecognizerShouldBegin(UIGestureRecognizer gestureRecognizer) {
                CGPoint locationInView = gestureRecognizer.locationInView(view());
                return locationInView.y() < 44; // DesktopPane.getDesktopPane().minimumTouchTarget
            }
        });
*/
    }

    @Selector("keyboardWillShow:")
    public void keyboardWillShow(NSNotification notification) {
        setAdditionalSafeAreaInsets(new UIEdgeInsets(0, 0, getAdditionalSafeAreaBottom(notification), 0));
    }

    @Selector("keyboardWillHide:")
    public void keyboardWillHide(NSNotification notification) {
        setAdditionalSafeAreaInsets(UIKit.UIEdgeInsetsZero());
    }

    @Selector("keyboardWillChange:")
    public void keyboardWillChange(NSNotification notification) {
        setAdditionalSafeAreaInsets(new UIEdgeInsets(0, 0, getAdditionalSafeAreaBottom(notification), 0));
    }
/*
    @Selector("respondToSwipeGesture:")
    public void respondToSwipeGesture(UIGestureRecognizer recognizer) {
        System.out.println("########### Debug Swipe detected " + recognizer);
        GCUtil.gc();
        Display.getDisplay(MIDlet.DEFAULT_MIDLET).vibrate(1); // AudioToolbox.AudioServicesPlayAlertSound(Enums.kSystemSoundID_Vibrate);
    }
*/
    private double getAdditionalSafeAreaBottom(NSNotification notification) {
        double keyboardHeight = ((NSValue)notification.userInfo().get(UIKit.UIKeyboardFrameEndUserInfoKey())).CGRectValue().size().height();
        double bottomPadding = UIApplication.sharedApplication().keyWindow().safeAreaInsets().bottom();
        return keyboardHeight - bottomPadding;
    }

    /**
     * Note that preferredStatusBarStyle will in fact get called on the child view controller if
     * you hide the navigation bar (set navigationBarHidden to YES), exactly as appropriate.
     */
    @Override
    public long preferredStatusBarStyle() {
        // BlackOpaque is Deprecated and does not work on new devices
        return UIStatusBarStyle.LightContent;
    }

    /**
     * @see CanvasView
     */
    public void setRendererView(UIView canvasView) {
        if (this.renderer == canvasView) {
            return;
        }

        if (this.renderer != null) {
            this.renderer.removeFromSuperview();
        }

        this.renderer = canvasView;
        view().addSubview(renderer);
        renderer.setTranslatesAutoresizingMaskIntoConstraints(false);

/*
        NSLayoutConstraint constraint;
        constraint = NSLayoutConstraint.constraintWithItemAttributeRelatedByToItemAttributeMultiplierConstant(
                view(), NSLayoutAttribute.Left, NSLayoutRelation.Equal, customView, NSLayoutAttribute.Left, 1.0, 0);
        view().addConstraint(constraint);
        constraint = NSLayoutConstraint.constraintWithItemAttributeRelatedByToItemAttributeMultiplierConstant(
                view(), NSLayoutAttribute.Right, NSLayoutRelation.Equal, customView, NSLayoutAttribute.Right, 1.0, 0);
        view().addConstraint(constraint);
        constraint = NSLayoutConstraint.constraintWithItemAttributeRelatedByToItemAttributeMultiplierConstant(
                view(), NSLayoutAttribute.Top, NSLayoutRelation.Equal, customView, NSLayoutAttribute.Top, 1.0, 0);
        view().addConstraint(constraint);
        constraint = NSLayoutConstraint.constraintWithItemAttributeRelatedByToItemAttributeMultiplierConstant(
                view(), NSLayoutAttribute.Bottom, NSLayoutRelation.Equal, customView, NSLayoutAttribute.Bottom, 1.0, 0);
        view().addConstraint(constraint);
*/

        try {
            // safeAreaLayoutGuide was added in iOS 11
            // TODO when running on M1 mac there is a bug: https://github.com/th3rdwave/react-native-safe-area-context/issues/210
            renderer.bottomAnchor().constraintEqualToAnchor(view().safeAreaLayoutGuide().bottomAnchor()).setActive(true);
            renderer.topAnchor().constraintEqualToAnchor(view().safeAreaLayoutGuide().topAnchor()).setActive(true);
            renderer.rightAnchor().constraintEqualToAnchor(view().safeAreaLayoutGuide().rightAnchor()).setActive(true);
            renderer.leftAnchor().constraintEqualToAnchor(view().safeAreaLayoutGuide().leftAnchor()).setActive(true);
        }
        catch (Throwable th) {
            // fallback for old iOS
            // code taken from MOE Planets sample: https://github.com/multi-os-engine/moe-samples-java/blob/moe-master/Planets/ios/src/main/java/org/moe/samples/planets/ios/PlanetsController.java
            NSDictionary views = NSDictionary.dictionaryWithObjectForKey(renderer, "renderer");
            NSArray constrs = NSLayoutConstraint.constraintsWithVisualFormatOptionsMetricsViews(
                    "|-0-[renderer]-0-|", 0, (NSDictionary<String, Object>) NSDictionary.dictionary(), views);
            view().addConstraints(constrs);
            constrs = NSLayoutConstraint.constraintsWithVisualFormatOptionsMetricsViews(
                    "V:|-0-[renderer]-0-|", 0, (NSDictionary<String, Object>) NSDictionary.dictionary(), views);
            view().addConstraints(constrs);
        }

        view().layoutSubviews();
    }

    @Override
    public void viewWillAppear(boolean animated) {
        super.viewWillAppear(animated);

        navigationController().setNavigationBarHidden(true);

        Display display = Display.getDisplay(MIDlet.DEFAULT_MIDLET);

        // only now do we know for SURE that we have BOTH the renderer AND the midlet
        display.setController(this);

        Displayable displayable = display.getCurrent();
        if (displayable instanceof Canvas) {
            ((Canvas)displayable).fireShowNotify();
        }
    }

    @Override
    public void viewDidDisappear(boolean animated) {

        Display display = Display.getDisplay(MIDlet.DEFAULT_MIDLET);
        Displayable displayable = display.getCurrent();
        if (displayable instanceof Canvas) {
            ((Canvas)displayable).fireHideNotify();
        }

        super.viewDidDisappear(animated);
    }

    @Override
    public void didReceiveMemoryWarning() {
        super.didReceiveMemoryWarning();

        System.gc();
        Thread.yield();
        GCUtil.gc();
    }

    @Override
    public void encodeRestorableStateWithCoder(NSCoder coder) {
        super.encodeRestorableStateWithCoder(coder);

        System.out.println("[SwingMEiOS] saveState");

        MIDlet midlet = MIDlet.DEFAULT_MIDLET;
        if (midlet != null) {
            try {
                midlet.saveState();
            }
            catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
