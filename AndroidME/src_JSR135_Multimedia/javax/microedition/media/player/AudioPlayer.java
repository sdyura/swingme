package javax.microedition.media.player;

import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import net.yura.android.AndroidMeApp;
import java.io.IOException;
import javax.microedition.media.Control;
import javax.microedition.media.MediaException;

public class AudioPlayer extends BasicPlayer {

    private final MediaPlayer player;

    public AudioPlayer(String locator) throws MediaException, IOException {

        player = new MediaPlayer();

        if (locator.startsWith("file:///android_asset/")) {
            String name = locator.substring("file:///android_asset/".length());
            AssetFileDescriptor afd = AndroidMeApp.getContext().getAssets().openFd(name);
            player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
        }
        else {
            //mediaplayer.setDataSource(context, Uri.parse("android.resource://urpackagename/res/raw/urmp3name");
            //player.setDataSource(locator); // need to ONLY pass the path
            throw new MediaException("can not handle: " + locator);
        }
    }

    @Override
    public void setLoopCount(int count) throws IllegalArgumentException, IllegalStateException {
        super.setLoopCount(count);

        player.setLooping(count == -1);
        // TODO support looping other numbers
    }

    @Override
    protected void doRealize() throws MediaException {

    }

    @Override
    protected void doPrefetch() throws MediaException {
        try {
            player.prepare();
        }
        catch (IOException ex) {
            MediaException mex = new MediaException("unable to prepare");
            mex.initCause(ex);
            throw mex;
        }
    }

    @Override
    protected void doStart() throws MediaException {
        player.start();
    }

    @Override
    protected void doStop() {
        player.stop();
    }

    @Override
    protected void doDeallocate() {
        player.release();
    }

    @Override
    protected void doClose() {

    }

    @Override
    protected long doSetMediaTime(long now) throws MediaException {
        player.seekTo((int) (now / 1000L));
        return player.getCurrentPosition() * 1000L;
    }

    @Override
    protected long doGetMediaTime() {
        return player.getCurrentPosition() * 1000L;
    }

    @Override
    protected long doGetDuration() {
        return player.getDuration() * 1000L;
    }

    @Override
    protected Control[] doGetControls() {
        return new Control[0];
    }

    @Override
    protected Control doGetControl(String type) {
        return null;
    }

    @Override
    public String getContentType() {
        return null;
    }
}
