package javax.microedition.lcdui;

import net.yura.ios.AppController;

import java.lang.reflect.Method;
import java.util.Vector;
import javax.microedition.midlet.MIDlet;

import apple.uikit.UIView;

public abstract class Displayable {
	protected CommandListener commandListener;
	private Vector<Command> commands = new Vector<Command>();
	private Display currentDisplay;

	public void addCommand(Command command) {
		boolean added = false;
		for (int i = 0; i < this.commands.size(); i++) {
			Command found = this.commands.elementAt(i);
			if (found.getPriority() > command.getPriority()) {
				this.commands.insertElementAt(command, i);
				added = true;
				break;
			}
		}
		if (!added) {
			this.commands.addElement(command);
		}
	}

	public void removeCommand(Command command) {
		this.commands.removeElement(command);
	}

	public Vector<Command> getCommands() {
		return this.commands;
	}

	/**
	 * NOT MIDP!
	 */
	public CommandListener getCommandListener() {
		return this.commandListener;
	}

	public void setCommandListener(CommandListener commandListener) {
		this.commandListener = commandListener;
	}

	public int getWidth() {
		UIView view = this.getView();
		int w = (view == null) ? 0 : (int)view.frame().size().width();

		return w;//(w <= 0) ? AndroidMeActivity.DEFAULT_ACTIVITY.getScreenWidth() : w;
	}

	public int getHeight() {
		UIView view = this.getView();
		int h = (view == null) ? 0 : (int)view.frame().size().height();

                return h;//(h <= 0) ? AndroidMeActivity.DEFAULT_ACTIVITY.getScreenHeight() : h;
	}

	public Display getCurrentDisplay() {
		return currentDisplay;
	}

	public void setCurrentDisplay(Display currentDisplay) {
		this.currentDisplay = currentDisplay;
	}

	public abstract void initDisplayable(AppController controller);

	public abstract UIView getView();


	public boolean isShown() {
		throw new UnsupportedOperationException();
	    //return AndroidMeActivity.DEFAULT_ACTIVITY != null && Display.getDisplay(AndroidMeApp.getMIDlet()).getCurrent() == this;
	}
        private String title;
	public void setTitle(String object) {
	    title = object;

		throw new UnsupportedOperationException();
		/*
	    if (isShown()) {
	        AndroidMeApp.getIntance().invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            AndroidMeActivity.DEFAULT_ACTIVITY.setTitle(title);

                            if (invalidateOptionsMenu!=null) {
                                invalidateOptionsMenu.invoke( AndroidMeActivity.DEFAULT_ACTIVITY, (Object[])null);
                            }
                        }
                        catch (Throwable ex) {
                            //#debug debug
                            ex.printStackTrace();
                        }
                    }
                });
	    }
	    */
	}
	public String getTitle() {
	    return title;
	}
}
