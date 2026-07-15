// ME4SE - A MicroEdition Emulation for J2SE 
//
// Copyright (C) 2001 Stefan Haustein, Oberhausen (Rhld.), Germany
//
// Contributors:
//
// STATUS: API complete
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

package javax.microedition.io;

import java.io.*;
import java.net.URI;
import javax.microedition.midlet.ApplicationManager;
import javax.microedition.midlet.MIDlet;
import org.me4se.impl.ConnectionImpl;

/**
 * @API MIDP-1.0
 */
public class Connector {

        /**
         * yura.net SwingME
         * Used as a marker for URLs that points to a file on disk in the current dir
         */
        public static final String PROTOCOL_ASSET = "file:///android_asset/";

	/**
	 * @API MIDP-1.0
	 */
	public static final int READ = 1;

	/**
	 * @API MIDP-1.0
	 */
	public static final int WRITE = 2;

	/**
	 * @API MIDP-1.0
	 */
	public static final int READ_WRITE = READ | WRITE;

	/**
	 * @API MIDP-1.0
	 */
	public static Connection open(String name) throws IOException {
		return open(name, READ_WRITE, false);
	}

	/**
	 * @API MIDP-1.0
	 */
	public static Connection open(String name, int mode) throws IOException {
		return open(name, mode, false);
	}

	/**
	 * @API MIDP-1.0
	 */
	public static Connection open(String url, int mode, boolean timeOuts)
			throws IOException {

                if (url.startsWith(PROTOCOL_ASSET)) {
                    url = convertToExternalPath(url);
                }

//		System.out.println("open()...");
		
		int cut = url.indexOf(':');

		if (cut == -1)
			throw new IOException(": not found!");

		String protocol = url.substring(0, cut).toLowerCase();

		String name = "gcf." + protocol + "."
				+ Character.toUpperCase(protocol.charAt(0))
				+ protocol.substring(1) + "ConnectionImpl";

		try {
//			System.out.println("try to load " + name);
			
			ConnectionImpl connection = (ConnectionImpl) ApplicationManager.instantiate(name);
			
//			System.out.println("loaded.");
			
			connection.open(url, mode, timeOuts);
			return connection;

		} catch (ClassNotFoundException e) {
			throw new IOException("Protocol not found: " + e,e);
		}
	}

        public static String convertToExternalPath(String url) throws IOException {
            String filePath = url.substring(PROTOCOL_ASSET.length());
            // for applets we sould need to do something else, but no point supporting that any more

            // we use 'user.dir' as this allows the current dir to be updated by the app
            File expectedUserDir = new File(System.getProperty("user.dir"));
            // we try this first, as this is actually what SHOULD work
            if (exists(expectedUserDir, filePath)) {
                return expectedUserDir.toURI() + filePath;
            }

            // but if the app was run from an unrelated folder and the resource is not found
            String classPath = System.getProperty("java.class.path");
            // if its run from a -jar command, we will only have 1 jar here
            if (classPath != null && classPath.indexOf(':') < 0 && classPath.indexOf(';') < 0 && classPath.indexOf(File.pathSeparatorChar) < 0) {
                File jarFile = new File(classPath);
                if (jarFile.exists()) {
                    File userDir = jarFile.getParentFile();
                    if (exists(userDir, filePath)) {
                        return userDir.toURI() + filePath;
                    }
                }
            }

            String classOrJar = System.getProperty("sun.java.command");
            // this can contain either the jar if the app is run with -jar, or the main class if the app is run with -cp
            if (classOrJar != null && !classOrJar.endsWith(".jar") && !classOrJar.startsWith("org.me4se.")) {
                try {
                    Class mainClass = Class.forName(classOrJar);
                    File jarFile = new File(mainClass.getProtectionDomain().getCodeSource().getLocation().toURI());
                    if (jarFile.isFile()) {
                        File userDir = jarFile.getParentFile();
                        if (exists(userDir, filePath)) {
                            return userDir.toURI() + filePath;
                        }
                    }
                }
                catch (Throwable th) {}
            }

            try {
                // if we have an active app, use the location of the jar to load other files
                MIDlet midlet = ApplicationManager.getInstance().active;
                // this is not very good as this could be using ME4SEPanel and in that case the midlet is net.yura.me4se.SingleFrameApplication
                if (midlet != null) {
                    File jarFile = new File(midlet.getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
                    if (jarFile.isFile()) {
                        File userDir = jarFile.getParentFile();
                        if (exists(userDir, filePath)) {
                            return userDir.toURI() + filePath;
                        }
                    }
                }
            }
            catch(Exception ex) { }

            // its not found, but we return it anyway, so any error shows the expectedFileUrl
            return expectedUserDir.toURI() + filePath;
        }

        /**
         * Check if a external resource exists, allow both url and file path encoding
         * 
         * @param filePath may be encoded in different ways, url or just path, we dont know and we want to support all
         */
        private static boolean exists(File dir, String filePath) {

            // an easy test, but not technically correct url encoded file path
            if (new File(dir, filePath).exists()) {
                return true;
            }

            try {
                // this is the code path for CORRECT URL encoded file path
                if (filePath.indexOf(' ') < 0) {
                    // this will NOT work if filePath has spaces! ONLY works if its already correctly encoded, e.g. %20
                    if (new File(new URI(dir.toURI() + filePath)).exists()) {
                        return true;
                    }
                }
            }
            catch (Throwable ex) { }

            try {
                    // this ONLY works if its NOT properly url encoded, e.g. spaces as ' ', no %20, as that will escape the %
                    return new File(dir.toURI().resolve(new URI(null, null, filePath, null))).exists();
            }
            catch (Throwable ex) { }

            return false;
        }
        
	/**
	 * @API MIDP-1.0
	 */
	public static InputStream openInputStream(String name) throws IOException {
		return ((InputConnection) open(name)).openInputStream();
	}

	/**
	 * @API MIDP-1.0
	 */
	public static OutputStream openOutputStream(String name) throws IOException {
		return ((OutputConnection) open(name)).openOutputStream();
	}

	/**
	 * @API MIDP-1.0
	 */
	public static DataInputStream openDataInputStream(String name)
			throws IOException {
		return ((InputConnection) open(name)).openDataInputStream();
	}

	/**
	 * @API MIDP-1.0
	 */
	public static OutputStream openDataOutputStream(String name)
			throws IOException {
		return ((OutputConnection) open(name)).openDataOutputStream();
	}
}