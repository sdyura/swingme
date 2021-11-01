package javax.microedition.lcdui;

import net.yura.ios.AppController;
import org.moe.natj.objc.SEL;
import java.util.Hashtable;
import javax.microedition.midlet.MIDlet;
import apple.foundation.NSOperationQueue;
import apple.uikit.UIApplication;

public class Display {

    public static final int COLOR_BACKGROUND = 0;
    public static final int COLOR_FOREGROUND = 1;
    public static final int COLOR_BORDER     = 2;
    public static final int COLOR_HIGHLIGHTED_BACKGROUND     = 3;
    public static final int COLOR_HIGHLIGHTED_FOREGROUND     = 4;
    public static final int COLOR_HIGHLIGHTED_BORDER         = 5;


    public static final int LIST_ELEMENT             = 0;
    public static final int ALERT                    = 1;
    public static final int CHOICE_GROUP_ELEMENT     = 2;

    private static final Hashtable<MIDlet, Display> DISPLAYS = new Hashtable<MIDlet, Display>( 1 );

    public static Display getDisplay(MIDlet midlet) {
        Display display = DISPLAYS.get(midlet);
        if( display == null )
        {
            display = new Display(midlet);
            DISPLAYS.put(midlet, display);
        }
        return display;
    }

    private AppController appController;

    private Displayable current;
    //TODO: Create accessor
    public Displayable hiddenDisplay;
    private MIDlet midlet;

    private Display(MIDlet midlet) {
        this.midlet = midlet;
    }

    public Displayable getCurrent() {
        return this.current;
    }

    public int getColor( int colorSpecifier ) {
        // TODO :is there any way to look this up
        int color;
        switch( colorSpecifier ) {
        case COLOR_BACKGROUND:
            color = 0x000000;
            break;
        case COLOR_FOREGROUND:
            color = 0xFFFFFF;
            break;
        case COLOR_BORDER:
            color = 0x888888;
            break;
        case COLOR_HIGHLIGHTED_BACKGROUND:
            color = 0xff8600;
            break;
        case COLOR_HIGHLIGHTED_FOREGROUND:
            color = 0x000000;
            break;
        case COLOR_HIGHLIGHTED_BORDER:
            color = 0xAAAAAA;
            break;
        default:
            color = 0xFF0000;
            break;
        }
        return color;
    }

    public int getBestImageWidth( int imageType ) {
        return 48;
    }

    public int getBestImageHeight( int imageType ) {
        return 48;
    }

    public MIDlet getMIDlet()
    {
        return this.midlet;
    }

    public void setController(AppController appController) {
        this.appController = appController;

        if (current instanceof Canvas) {
            current.initDisplayable(appController);
        }
    }

    public void setCurrent(final Displayable newCurrent) {

        if (newCurrent == null) {
            // https://stackoverflow.com/questions/5360846/suspend-the-application
            UIApplication.sharedApplication().performSelector(new SEL("suspend"));
            return;
        }

        // Hide Keyboard, any time a new Displayable is set
        if (!(newCurrent instanceof TextBox) && current instanceof Canvas) {
            //((Canvas) current).hideSoftKeyboard();
        }

        //if (activity == null) {
        //    hiddenDisplay = newCurrent;
        //    return;
        //}
        hiddenDisplay = null;

        if (newCurrent != current) {

            newCurrent.setCurrentDisplay(Display.this);

            if (appController != null) {
                newCurrent.initDisplayable(appController);
            }

            current = newCurrent;
            /*
            AndroidMeApp.getIntance().invokeAndWait(new Runnable() {
                public void run() {

                    // TextBox is special... we don't really have any UI
                    if (newCurrent instanceof TextBox) {
                        newCurrent.initDisplayable(null);
                        return;
                    }

                    Displayable old = current;
                    current = newCurrent;

                    if (old != null) {
                        old.setCurrentDisplay(null);
                    }

                    newCurrent.setCurrentDisplay(Display.this);
                    newCurrent.initDisplayable(Display.this.midlet);

                    View view = newCurrent.getView();
                    if (view != null) {
                        activity.setContentView(view);
                        view.requestFocus();

                        // YURA tiny optimization, so we do not need to draw any background bitmaps!
                        view.getRootView().setBackgroundDrawable(null);
                    }
                    else {
                        throw new RuntimeException("view is null");
                    }
                }
            });

            // Wait for the view to be set...
            //YURA: remove this AndroidMeApp.getIntance().invokeAndWait(new Thread());
            */
        }
    }

    /**
     * clean up if Activity is destroyed
     */
    public void killUI() {
        if (current!=null) {
            //View view = current.getView();
            //Object parent = view.getParent();
            //if (parent instanceof ViewGroup) {
            //    ((ViewGroup)parent).removeView(view);
            //}
            hiddenDisplay = current;
            current=null;
        }
    }

    /**
     * @see apple.c.Globals#dispatch_main()
     */
    public void callSerially(Runnable runner) {
        // (in Swift) DispatchQueue.main.async
        // this is the c method, but we will use objective-c instead as its a higher level API
        //apple.c.Globals.dispatch_async(apple.c.Globals.dispatch_get_main_queue(), new apple.c.Globals.Block_dispatch_async() {
        //    @Override
        //    public void call_dispatch_async() {
        //        runner.run();
        //    }
        //});

        // do not use lambda "Runnable::run" that gives the "Lookup not found error"
        NSOperationQueue.mainQueue().addOperationWithBlock(new NSOperationQueue.Block_addOperationWithBlock() {
            @Override
            public void call_addOperationWithBlock() {
                runner.run();
            }
        });
    }

    /**
     * @return true if the vibrator can be controlled by the application and this display is in the foreground, false otherwise
     */
    public boolean vibrate(int duration) {
        // TODO vibrate
        return true;
    }

    public void flashBacklight(int duration) {
        // TODO Auto-generated method stub
    }

    public int numAlphaLevels() {
        // TODO Auto-generated method stub
        return 255;
    }

    public int numColors() {
        // TODO Auto-generated method stub
        return 0x00FFFFFF;
    }
}
