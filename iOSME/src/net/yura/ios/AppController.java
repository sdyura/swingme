package net.yura.ios;

import org.moe.natj.general.Pointer;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.midlet.MIDlet;
import apple.foundation.NSArray;
import apple.foundation.NSDictionary;
import apple.uikit.NSLayoutConstraint;
import apple.uikit.UIColor;
import apple.uikit.UIView;
import apple.uikit.UIViewController;
import apple.uikit.enums.UIStatusBarStyle;

public class AppController extends UIViewController {

    private UIView renderer;

    public static native AppController alloc();

    @Override
    public native AppController init();

    protected AppController(Pointer peer) {
        super(peer);
    }

    @Override
    public void viewDidLoad() {
        super.viewDidLoad();

        Display display = Display.getDisplay(MIDlet.DEFAULT_MIDLET);
        display.setController(this);
    }

    @Override
    public long preferredStatusBarStyle() {
        return UIStatusBarStyle.BlackOpaque;
    }

    /**
     * @see CanvasView
     */
    public void setRendererView(UIView renderer) {
        this.renderer = renderer;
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

/*
        NSDictionary views = NSDictionary.dictionaryWithObjectForKey(renderer, "renderer");
        NSArray constrs = NSLayoutConstraint.constraintsWithVisualFormatOptionsMetricsViews(
                "|-0-[renderer]-0-|", 0, (NSDictionary<String, Object>) NSDictionary.dictionary(), views);
        view().addConstraints(constrs);
        constrs = NSLayoutConstraint.constraintsWithVisualFormatOptionsMetricsViews(
                "V:|-0-[renderer]-0-|", 0, (NSDictionary<String, Object>) NSDictionary.dictionary(), views);
        view().addConstraints(constrs);
*/

        renderer.bottomAnchor().constraintEqualToAnchor(view().safeAreaLayoutGuide().bottomAnchor()).setActive(true);
        renderer.topAnchor().constraintEqualToAnchor(view().safeAreaLayoutGuide().topAnchor()).setActive(true);
        renderer.rightAnchor().constraintEqualToAnchor(view().safeAreaLayoutGuide().rightAnchor()).setActive(true);
        renderer.leftAnchor().constraintEqualToAnchor(view().safeAreaLayoutGuide().leftAnchor()).setActive(true);

        view().layoutSubviews();
    }

    @Override
    public void viewWillAppear(boolean animated) {
        super.viewWillAppear(animated);

        navigationController().setNavigationBarHidden(true);

        Display display = Display.getDisplay(MIDlet.DEFAULT_MIDLET);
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
        System.gc();
    }
}
