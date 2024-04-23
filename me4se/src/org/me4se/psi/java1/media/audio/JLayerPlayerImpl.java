package org.me4se.psi.java1.media.audio;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.microedition.media.PlayerListener;
import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.advanced.PlaybackListener;
import org.me4se.impl.BasicMMPlayer;

/**
 * This class is only needed for playing LARGE mp3 files on java 1.5
 * all other versions of java are able to play mp3 files directly with WavePlayerImpl
 * @see WavePlayerImpl
 */
public class JLayerPlayerImpl extends BasicMMPlayer {

    private static Logger logger = Logger.getLogger(JLayerPlayerImpl.class.getName());

    private static ExecutorService executorService = Executors.newSingleThreadExecutor();
    
    private final AtomicReference player = new AtomicReference();

    public JLayerPlayerImpl() {
        super(false);
    }

    public void realizeImpl() throws Exception {
   //     System.out.println("BasicMMPlayer.realizeImpl()");
    }

    public void prefetchImpl() throws Exception {
//        logger.info("prefetchImpl " + this);
    }

    public void startImpl() throws Exception {
        player.set(new Player());
    }

    public void stopImpl() throws Exception {
        ((Player)player.get()).stop();
    }

    public void deallocateImpl() {
     //   System.out.println("BasicMMPlayer.deallocateImpl()");
    }
    
    public void closeImpl() {
        // stop already calls close
        //player.close();
    }
    
    private class Player extends PlaybackListener implements Runnable {
        
        private volatile AdvancedPlayer currentJLayerPlayer;
        
        public Player() {
            new Thread(this, "JLayerPlayer-" + String.valueOf(dataSource)).start();
        }
        
        public void stop() {
            //playThread.interrupt(); // this does not work
            player.compareAndSet(this, null);
            final AdvancedPlayer player = currentJLayerPlayer;
            if (player != null) {
                // we need to only do close from own thread as
                // there are many locks in the sound framework
                // and we dont want to lock the AWT Event thread
                executorService.submit(new Runnable() {
                    public void run() {
                        player.close(); // stop() is the same as close, but also fires PlaybackListener
                    }
                });
            }
        }

        public boolean isRunning() {
            return player.get() == this;
        }
        
        public void run() {
            startListenerNotification(PlayerListener.STARTED, null);
            try {
                for (int c = 0; c != loopCount && isRunning(); c++) {

                    // player = new Player(fis);
                    currentJLayerPlayer = new AdvancedPlayer(getInputStream());
                    //currentJLayerPlayer.setPlayBackListener(this);

                    if (!isRunning()) {
                        currentJLayerPlayer.close();
                        currentJLayerPlayer = null;
                        break;
                    }

                    currentJLayerPlayer.play(); // thread goes into player
                    currentJLayerPlayer = null;
                }
            }
            catch (Exception ex) {
                logger.log(Level.WARNING, "Error in " + Thread.currentThread(), ex);
            }
            player.compareAndSet(this, null);
            startListenerNotification(PlayerListener.STOPPED, null);
        }
        
        private InputStream getInputStream() {
            try {
                String url = dataSource.getLocator();
                if (url != null) {
                    return new BufferedInputStream(new URL(url).openStream());
                }
            }
            catch (Exception ex) {
                logger.log(Level.INFO, "failed to get InputStream from url", ex);
            }
            return dataSource.getInputStream();
        }
    }
}
