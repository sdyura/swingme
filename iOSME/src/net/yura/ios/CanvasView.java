package net.yura.ios;

import org.moe.natj.general.Pointer;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import apple.coregraphics.struct.CGPoint;
import apple.coregraphics.struct.CGRect;
import apple.coregraphics.struct.CGSize;
import apple.foundation.NSEnumerator;
import apple.foundation.NSSet;
import apple.uikit.UIBezierPath;
import apple.uikit.UIColor;
import apple.uikit.UIEvent;
import apple.uikit.UITouch;
import apple.uikit.UIView;
import apple.uikit.c.UIKit;
import apple.uikit.enums.UIViewContentMode;

public class CanvasView extends UIView {

    public static native CanvasView alloc();

    @Override
    public native CanvasView init();

    @Override
    public native CanvasView initWithFrame(CGRect frame);

    protected CanvasView(Pointer peer) {
        super(peer);

        //setContentMode(UIViewContentMode.Redraw); // does not work here for some reason
        //setFocusable(true);
        //setFocusableInTouchMode(true);
    }

    private Canvas canvas;
    private Graphics graphics = new Graphics();
    private double width, height;

    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
        setContentMode(UIViewContentMode.Redraw); // tells it to repaint if size changes
        setNeedsDisplay();
    }

    @Override
    public void drawRect(CGRect rect) {

        if (canvas == null) {
            UIColor.orangeColor().set();
            CGPoint cgPoint = new CGPoint(100, 100);
            UIBezierPath.bezierPathWithArcCenterRadiusStartAngleEndAngleClockwise(cgPoint, 10, 0, 2 * Math.PI, true).fill();
        }

        CGRect bounds = bounds();
        CGSize size = bounds.size();

        // Check for size changes...
        if (width != size.width() || height != size.height()) {

            // Notify Canvas clients
            try {
                canvas.fireSizeChanged(canvas.getWidth(), canvas.getHeight());
            }
            catch (Throwable e) {
                //Logger.warn(null, e);
                e.printStackTrace(); // TODO
            }

            width = size.width();
            height = size.height();
        }

        graphics.setContext(UIKit.UIGraphicsGetCurrentContext());
        canvas.doPaint(graphics);
    }

    @Override
    public boolean isMultipleTouchEnabled() {
        return true;
    }

    /**
     * @see net.yura.mobile.gui.DesktopPane#PRESSED
     */
    private static final int POINTER_PRESSED = 1;
    /**
     * @see net.yura.mobile.gui.DesktopPane#DRAGGED
     */
    private static final int POINTER_DRAGGED = 0;
    /**
     * @see net.yura.mobile.gui.DesktopPane#RELEASED
     */
    private static final int POINTER_RELEASED = 2;

    private void fireMultitouchEvent(NSSet<? extends UITouch> touches, int type) {
        int count = (int)touches.count();
        int[] xs = new int[count];
        int[] ys = new int[count];
        int[] types = new int[count];

        int c=0;
        NSEnumerator<? extends UITouch> it = touches.objectEnumerator();
        UITouch touch = it.nextObject();
        while (touch != null) {
            CGPoint point = touch.locationInView(this);
            xs[c] = (int)point.x();
            ys[c] = (int)point.y();
            types[c] = type;

            touch = it.nextObject();
            c++;
        }

        canvas.multitouchEvent(types, xs, ys);
    }

    @Override
    public void touchesBeganWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesBeganWithEvent(touches, event);

        UITouch touch = touches.anyObject();
        CGPoint point = touch.locationInView(this);

        canvas.firePointerPressed((int) point.x(), (int) point.y());

        if (touches.count() > 1) {
            fireMultitouchEvent(touches, POINTER_PRESSED);
        }
    }

    @Override
    public void touchesMovedWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesMovedWithEvent(touches, event);

        UITouch touch = touches.anyObject();
        CGPoint point = touch.locationInView(this);

        canvas.firePointerDragged((int)point.x(), (int)point.y());

        if (touches.count() > 1) {
            fireMultitouchEvent(touches, POINTER_DRAGGED);
        }
    }

    @Override
    public void touchesEndedWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesEndedWithEvent(touches, event);

        UITouch touch = touches.anyObject();
        CGPoint point = touch.locationInView(this);

        if (touches.count() > 1) {
            fireMultitouchEvent(touches, POINTER_RELEASED);
        }

        canvas.firePointerReleased((int) point.x(), (int) point.y());
    }

/*
        @Override
        public boolean onKeyDown(int keyCode, KeyEvent event) {

            int keyCount = event.getRepeatCount();

            if ( isKeyHandled(keyCode) ) {
                this.restartKeyboardInput = true;

                if (keyCode == KeyEvent.KEYCODE_MENU) {
                    keyMenuCount = keyCount;
                    if (keyMenuCount == 1) {
                        toggleNativeTextInput();
                    }
                }
                else if (keyCode == KeyEvent.KEYCODE_BACK) {
                    keyBackCount = keyCount;
                    if (keyCount == 1) {
                        // kill the application on a "long back key" press
                        // TODO: Should show some native Android UI for confirmation
                        AndroidMeApp.getMIDlet().notifyDestroyed();
                    }
                }
                else {
                    int meKeyCode = getKeyCode(event);
                    if (keyCount == 0) {
                        keyPressed(meKeyCode);
                    } else {
                        keyRepeated(meKeyCode);
                    }
                }
                return true;
            }
            else if (keyCode == KeyEvent.KEYCODE_MENU && keyCount == 0) {
                // HACK: Work around for issue:
                // http://code.google.com/p/android/issues/detail?id=11833
                //#debug debug
                Log.d("YURA", "[AndroidMeActivity] onMenuKeyDown");
                if (menu!=null) {
                    menu.close();
                }
            }

            return super.onKeyDown(keyCode, event);
        }

        @Override
        public boolean onKeyUp(int keyCode, KeyEvent event) {

            if ( isKeyHandled(keyCode) ) {
                this.restartKeyboardInput = true;

                int meKeyCode = getKeyCode(event);
                if (keyCode == KeyEvent.KEYCODE_MENU) {
                    if (keyMenuCount == 0) {
                        // Simulate a press on menu
                        keyPressed(meKeyCode);
                        keyReleased(meKeyCode);
                    }
                    keyMenuCount = -1;
                }
                else if (keyCode == KeyEvent.KEYCODE_BACK) {
                    if (keyBackCount == 0) {
                        // Simulate a press on menu
                        keyPressed(meKeyCode);
                        keyReleased(meKeyCode);
                    }
                    keyBackCount = -1;
                }
                else {
                    keyReleased(meKeyCode);
                }

                return true;
            }

            return super.onKeyUp(keyCode, event);
        }
*/
}