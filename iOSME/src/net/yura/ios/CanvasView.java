package net.yura.ios;

import org.moe.natj.general.Pointer;
import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import apple.coregraphics.struct.CGPoint;
import apple.coregraphics.struct.CGRect;
import apple.coregraphics.struct.CGSize;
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
        //UIColor.blackColor().set();
        //UIBezierPath.bezierPathWithRect(this.bounds()).fill();

        //if (canvas == null) {
            UIColor.orangeColor().set();
            CGPoint cgPoint = new CGPoint(100, 100);
            UIBezierPath.bezierPathWithArcCenterRadiusStartAngleEndAngleClockwise(cgPoint, 10, 0, 2 * Math.PI, true).fill();
        //}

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
    public void touchesBeganWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesBeganWithEvent(touches, event);

        UITouch touch = touches.anyObject();

        CGPoint point = touch.locationInView(this);

        canvas.firePointerPressed((int)point.x(), (int)point.y());
    }

    @Override
    public void touchesEndedWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesEndedWithEvent(touches, event);

        UITouch touch = touches.anyObject();

        CGPoint point = touch.locationInView(this);

        canvas.firePointerReleased((int)point.x(), (int)point.y());
    }

    @Override
    public void touchesMovedWithEvent(NSSet<? extends UITouch> touches, UIEvent event) {
        super.touchesMovedWithEvent(touches, event);

        UITouch touch = touches.anyObject();

        CGPoint point = touch.locationInView(this);

        canvas.firePointerDragged((int)point.x(), (int)point.y());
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



        private static final int POINTER_DRAGGED = 0;
        private static final int POINTER_PRESSED = 1;
        private static final int POINTER_RELEASED = 2;

        private static final int MULTI_TOUCH_MIN_DIST = 5;

        private int eventX;
        private int eventY;
        private int eventType = -1;

        private int[] touchType;
        private int[] touchX;
        private int[] touchY;

//        private int[] touchDebug;

        @Override
        public boolean onTouchEvent(MotionEvent event) {

            //System.out.println("[AndroidME] onTouchEvent "+event);

            int actionCode = event.getAction() & 0xFF; // 0xFF == MotionEvent.ACTION_MASK

            int pointerCount = getPointerCount(event);
            int ySlide = getHeight() - canvasH;
            int x = Math.round(event.getX());
            int y = Math.round(event.getY() - ySlide);

            int action;
            switch (actionCode) {
                case MotionEvent.ACTION_DOWN: //$FALL-THROUGH$
                case 0x5: // ACTION_POINTER_DOWN (API Level 5)
                    action = POINTER_PRESSED;
                    break;
                case MotionEvent.ACTION_MOVE:
                    action = POINTER_DRAGGED;
                    break;
                case MotionEvent.ACTION_CANCEL:
                    // A cancel can happen if the virtual keyboard is displayed.
                    // x & y will be zero, so we simulate a POINTER_RELEASED
                    // using the last known x/y values.
                    action = POINTER_RELEASED;
                    x = eventX;
                    y = eventY;
                    break;
                default:
                    // Handles ACTION_UP, ACTION_CANCEL, ACTION_OUTSIDE, etc...
                    action = POINTER_RELEASED;
                    break;
            }

            // Rounding can create "repeated" events... Ignore them.
            if (action != eventType || x != eventX || y != eventY) {

                eventType = action;
                eventX = x;
                eventY = y;

                try {
                    if (restartKeyboardInput) {
                        restartKeyboardInput = false;
                        restartInput();
                    }

                    switch (action) {
                        case POINTER_PRESSED:
                            if (pointerCount == 1) {
                                Canvas.this.pointerPressed(x, y);
                            }
                            break;
                        case POINTER_DRAGGED:
                            Canvas.this.pointerDragged(x, y);
                            break;
                        default:
                            if (pointerCount == 1) {
                                Canvas.this.pointerReleased(x, y);
                            }
                            break;
                    }
                } catch (Throwable e) {
                    Logger.warn("error with " + action + " " + x + "," + y + " " + pointerCount, e);
                }
            }

            if (pointerCount > 1) {
                try {
                    // TODO: This code is hardcoded to only handle the first two points
                    // The HTC hardware for Nexus and Desire have serious limitation,
                    // sinse they are NOT true multitouch displays. They suffer from
                    // "shadowing" and are unreliable if the pressure between the two
                    // fingers are different...  Sensibility in x/y is also diferent.
                    // See: http://goo.gl/PMX9, http://goo.gl/g7it and http://goo.gl/RfWN

                    if (touchType == null) {

                        touchType = new int[2];
                        touchX = new int[2];
                        touchY = new int[2];

                        Arrays.fill(touchType, POINTER_RELEASED);
                    }

                    int pX0 = Math.round(getX(event, 0));
                    int pY0 = Math.round(getY(event, 0) - ySlide);

                    int pX1 = Math.round(getX(event, 1));
                    int pY1 = Math.round(getY(event, 1) - ySlide);

//                    touchDebug = new int[] {pX0, pY0, pX1, pY1};
//                    invalidate();

                    boolean fwEvent = false;

                    if (action == POINTER_DRAGGED &&  touchType[0] == POINTER_RELEASED) {
                        // POINTER_PRESSED was ignored
                        action = POINTER_PRESSED;
                    }
                    else if (action == POINTER_RELEASED &&  touchType[0] != POINTER_RELEASED) {
                        // POINTER_RELEASED can not be ignored, if there was a POINTER_PRESSED
                        fwEvent = true;
                    }

                    fwEvent |= updateMultitouch(touchX, pX0, pX1);
                    fwEvent |= updateMultitouch(touchY, pY0, pY1);

                    if (fwEvent) {
                        touchType[0] = action;
                        touchType[1] = action;
                        Canvas.this.multitouchEvent(clone(touchType),
                                clone(touchX), clone(touchY));
                    }
                }
                catch (Throwable e) {
                }
            }

            return true;
        }
        */
}