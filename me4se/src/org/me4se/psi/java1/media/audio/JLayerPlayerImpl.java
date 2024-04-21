package org.me4se.psi.java1.media.audio;

import java.util.logging.Level;
import java.util.logging.Logger;
import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.advanced.PlaybackListener;
import org.me4se.impl.BasicMMPlayer;

public class JLayerPlayerImpl extends BasicMMPlayer implements Runnable {

    private static Logger logger = Logger.getLogger(JLayerPlayerImpl.class.getName());
    
    private AdvancedPlayer player;
    private Thread playThread;
    
    public JLayerPlayerImpl() {
        super(true);
    }

    public void realizeImpl() throws Exception {
   //     System.out.println("BasicMMPlayer.realizeImpl()");
    }

    public void prefetchImpl() throws Exception {
//        logger.info("prefetchImpl " + this);
    }

    public void startImpl() throws Exception {
        logger.info("startImpl " + this);

        playThread = new Thread(this, toString());
        playThread.start();
    }

    public void stopImpl() throws Exception {
        logger.info("stopImpl " + this);

        playThread.interrupt(); // on its own, this does nothing
        playThread = null;
        
        player.stop(); // once we stop it, we cant reuse it, so just set it to null
        player = null;
    }

    public void deallocateImpl(){
     //   System.out.println("BasicMMPlayer.deallocateImpl()");
    }
    
    public void closeImpl(){
        // stop already calls close
        //player.close();
    }

    public void run() {
        logger.info("run " + loopCount + " " + this);
        try {
            for (int c = 0; c != loopCount && !Thread.interrupted(); c++) {
                logger.info("play " + c + " " + this);
                
                // player = new Player(fis);
                player = new AdvancedPlayer(dataSource.getInputStream());
                player.setPlayBackListener(new PlaybackListener() {});

                player.play();
            }
        }
        catch (Exception ex) {
            logger.log(Level.WARNING, "Error! " + this, ex);
        }
        logger.info("end " + this);
    }
    
    public String toString() {
        return "JLayerPlayerImpl-" + String.valueOf(dataSource);
    }
}
