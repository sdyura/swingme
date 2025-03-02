package net.yura.ios;

import net.yura.mobile.gui.DesktopPane;
import net.yura.mobile.gui.components.Component;
import net.yura.mobile.gui.components.Panel;
import net.yura.mobile.gui.components.ScrollPane;
import net.yura.mobile.gui.components.Window;
import java.util.List;
import apple.coregraphics.c.CoreGraphics;
import apple.corefoundation.struct.CGPoint;
import apple.corefoundation.struct.CGRect;
import apple.corefoundation.struct.CGSize;
import apple.uikit.UIScreen;
import apple.uikit.UIScrollView;
import apple.uikit.UIViewController;
import apple.uikit.protocol.UIScrollViewDelegate;

public class ScrollToTopGestureRecognizer implements UIScrollViewDelegate {

    public static void init(UIViewController vc) {

        // for unknown reasons, the UIScrollView needs to have the width of the screen
        UIScrollView scrollView = UIScrollView.alloc().initWithFrame(new CGRect(CoreGraphics.CGPointZero(),
                new CGSize(UIScreen.mainScreen().bounds().size().width(),0)));

        scrollView.setDelegate(new ScrollToTopGestureRecognizer());
        scrollView.setContentSize(new CGSize(0.0f,1.0f));
        scrollView.setContentOffsetAnimated(new CGPoint(0.0f,1.0f), false);
        vc.view().addSubview(scrollView);
    }

    @Override
    public boolean scrollViewShouldScrollToTop(UIScrollView ignore) {
        Window window = DesktopPane.getDesktopPane().getSelectedFrame();
        ScrollPane scrollPane = findScrollPane(window);
        if (scrollPane != null) {
            scrollPane.getView().setLocation(scrollPane.getView().getX(), scrollPane.getViewPortY());
            scrollPane.repaint();
        }
        return false;
    }

    private ScrollPane findScrollPane(Panel panel) {
        List<Component> components = panel.getComponents();
        for (Component component : components) {
            if (component instanceof ScrollPane && ((Panel) component).getComponentCount() == 1 && ((ScrollPane) component).getViewPortY() != ((ScrollPane) component).getView().getY()) {
                return (ScrollPane)component;
            }
            else if (component instanceof Panel) {
                ScrollPane scrollPane = findScrollPane((Panel)component);
                if (scrollPane != null) {
                    return scrollPane;
                }
            }
        }
        return null;
    }
}
