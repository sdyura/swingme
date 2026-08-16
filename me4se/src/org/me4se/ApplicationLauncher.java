package org.me4se;

import java.util.Enumeration;
import java.util.Properties;
import javax.microedition.midlet.ApplicationManager;

public class ApplicationLauncher {

  /**
   * Starts the MIDlet with the given class name.
   * 
   * @param className
   *          Class name of the MIDlet to be launched.
   * 
   * @param container
   *          UI-Component where the Emulator shall be embedded. If null, an AWT
   *          Frame will be created automatically.
   * 
   * @param properties
   *          Additional emulator properties, may be null.
   */
  public static void startMIDlet(String className, java.awt.Panel container,
      Properties emulatorProperties) {
    JadFile jad = new JadFile();
    jad.setValue("MIDlet-1", ",," + className);

    startMIDlet(jad, 0, container, emulatorProperties);
  }
    
  /**
   * Starts the MIDlet or MIDlet suite specified by the given JAD file. Please
   * note that it is not possible to start two or more MIDlets in the same VM.
   * 
   * @param jadFile
   *          MIDlet descriptor file.
   * 
   * @param index
   *          The index (1..number of MIDlets) of the MIDlet to be started. If
   *          the index is <= 0, a MIDlet selector will be shown if necessary.
   * 
   * @param container
   *          UI-Component where the Emulator shall be embedded. If null, an AWT
   *          Frame will be created automatically. To enable headless operation,
   *          the frame will remain invisible until the MIDlet accesses the
   *          display.
   * 
   * @param properties
   *          Additional emulator properties, may be null.
   */
  public static void startMIDlet(JadFile jadFile, int index,
      java.awt.Panel container, Properties emulatorProperies) {
    if (ApplicationManager.isInitialized()) {
      ApplicationManager.getInstance().destroy(true, true);
    }

    ApplicationManager.createInstance(container, emulatorProperies).launch(
        jadFile, index);
  }

  /**
   * This method permits to start the emulator from the command line.
   */
  public static void main(String[] argv) {

    Properties param = new Properties();
    JadFile jadFile = null;

    for (int i = 0; i < argv.length; i++) {

      if (argv[i].startsWith("-")) {
        param.put(argv[i].substring(1), argv[i + 1]);
        i++;
      } else {
        int p = argv[i].indexOf(".jad");
        if (p != -1 && p == argv[i].length() - 4) {
          param.put("jad", argv[i]);
        } else {
          jadFile = new JadFile();
          jadFile.setValue("MIDlet-1", ",," + argv[i]);
        }
      }
    }

    Enumeration keys = param.keys();
    while (keys.hasMoreElements()) {
      String key = (String) keys.nextElement();
      if (key.startsWith("JAD:")) {
        jadFile.setValue(key.substring(4), (String) param.get(key));
      }

    }

    startMIDlet(jadFile, 0, null, param);
  }
}
