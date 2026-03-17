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
import java.net.URL;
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
            try {
                // if we have an active app, use the location of the jar to load other files
                MIDlet appClass = ApplicationManager.getInstance().active;
                if (appClass != null) {
                    URL jarUrl = appClass.getClass().getProtectionDomain().getCodeSource().getLocation();
                    File jarFile = new File(jarUrl.toURI());
                    if (jarFile.isFile()) {
                        return jarFile.getParentFile().toURI() + filePath;
                    }
                }
            }
            catch(Exception ex) {}

            // we use 'user.dir' as this allows the current dir to be updated by the app
            return new File(System.getProperty("user.dir")).toURI() + filePath;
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