// ME4SE - A MicroEdition Emulation for J2SE
//
// Copyright (C) 2001 Stefan Haustein, Oberhausen (Rhld.), Germany
//
// Contributors: Sebastian Vastag
//
// STATUS:
//
// This program is free software; you can redistribute it and/or
// modify it under the terms of the GNU General Public License as
// published by the Free Software Foundation; either version 2 of the
// License, or (at your option) any later version. This program is
// distributed in the hope that it will be useful, but WITHOUT ANY
// WARRANTY; without even the implied warranty of MERCHANTABILITY or
// FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public
// License for more details. You should have received a copy of the
// GNU General Public License along with this program; if not, write
// to the Free Software Foundation, Inc., 59 Temple Place - Suite 330,
// Boston, MA 02111-1307, USA.

package org.me4se;

import java.applet.Applet;
import java.net.MalformedURLException;
import java.net.URL;
import javax.microedition.midlet.ApplicationManager;

public class MIDletRunner extends Applet {

  private static int startCount;

  /**
   * Implementation of the applet start() method, invoked automatically when the
   * emulator is started as an Applet.
   */

  public void start() {
    java.lang.System.out.println("Applet start was called.");

    startCount++;

    if (!ApplicationManager.isInitialized()) {
      ApplicationLauncher.startMIDlet(null, -1, this, null);
    } else {
      boolean restartable = ApplicationManager.getBooleanProperty("me4se.restartable", true);

      java.lang.System.out
          .println("Calling ApplicationManager.manager.start(); restartable: "
              + restartable + " start count: " + startCount);

      if (restartable || startCount > 2) { // avoid death spiral
        ApplicationLauncher.startMIDlet(null, -1, this, null);
      } else {
        String containerUrl = getDocumentBase().toString();
        int cut = containerUrl.indexOf("frld=");
        if (cut == -1) {
          containerUrl += containerUrl.indexOf('?') == -1 ? '?' : '&';
        } else {
          containerUrl = containerUrl.substring(0, cut);
        }

        try {
          getAppletContext().showDocument(
              new URL(containerUrl + "frld="
                  + Long.toString(System.currentTimeMillis(), 36)));
        } catch (MalformedURLException e) {
          e.printStackTrace();
          throw new RuntimeException("" + e);
        }
      }
    }
  }

  /**
   * Implementation of the applet stop() method, invoked automatically when the
   * emulator Applet is stopped.
   */

  public void stop() {

    boolean restartable = ApplicationManager.getBooleanProperty("me4se.restartable", true);

    java.lang.System.out.println("Applet stop() was called. Restartable: " + restartable);

    if (restartable) {
      ApplicationManager.getInstance().pause();
    }
  }

  /**
   * Implementation of the applet destroy() method, invoked automatically when
   * the emulator Applet is destroyed.
   */

  public void destroy() {
    java.lang.System.out.println("Applet destroy() was called.");
    ApplicationManager.getInstance().destroy(true, true);
  }

  public boolean isFocusTraversable() {
    return false;
  }
  
  /**
   * This class is an Applet and no longer works on java-26
   * @deprecated use {@link ApplicationLauncher#main(java.lang.String[])} instead
   */
  public static void main(String[] argv) {
    ApplicationLauncher.main(argv);
  }
}
