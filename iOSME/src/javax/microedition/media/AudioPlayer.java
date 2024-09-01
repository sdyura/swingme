package javax.microedition.media;

import net.yura.ios.iOSUtil;
import org.moe.natj.general.ptr.Ptr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import java.io.IOException;
import java.io.InputStream;
import apple.avfaudio.AVAudioPlayer;
import apple.avfaudio.AVAudioSession;
import apple.foundation.NSData;
import apple.foundation.NSError;
import apple.foundation.NSURL;
import apple.uniformtypeidentifiers.UTType;
import libcore.io.Streams;

class AudioPlayer implements Player {

    private static final AVAudioSession audioSession = AVAudioSession.sharedInstance();

    //AVPlayer player works equally well with local and remote media files
    //AVAudioPlayer Apple recommends that you use this class for audio playback unless you are playing audio captured from a network stream
    AVAudioPlayer player;

    private final static double SECONDS_MICROSECOND = 1_000_000D;

    public AudioPlayer(InputStream ins, String mimeType) throws IOException, MediaException {

        UTType type = UTType.typeWithMIMEType(mimeType);
        if (type == null) {
            throw new MediaException("unknown media type: " + mimeType);
        }

        byte[] bytes = Streams.readFully(ins);
        NSData data = iOSUtil.toNSData(bytes, 0, bytes.length);

        Ptr<NSError> outError = PtrFactory.newObjectReference(NSError.class);
        player = AVAudioPlayer.alloc().initWithDataFileTypeHintError(data, type.identifier(), outError);
        if (outError.get() != null) {
            throw new IOException("AVAudioPlayer Error: " + outError.get());
        }
    }

    public AudioPlayer(String locator) throws IOException {
        NSURL nsUrl = iOSUtil.toNSURL(locator);

        Ptr<NSError> outError = PtrFactory.newObjectReference(NSError.class);
        player = AVAudioPlayer.alloc().initWithContentsOfURLError(nsUrl, outError);
        if (outError.get() != null) {
            throw new IOException("AVAudioPlayer Error: " + outError.get());
        }
    }

    @Override
    public Control getControl(String controlType) {
        // TODO control things like volume
        return null;
    }

    @Override
    public Control[] getControls() {
        return new Control[0];
    }

    @Override
    public void addPlayerListener(PlayerListener playerListener) {
        // TODO
        //player.setDelegate(new AVAudioPlayerDelegate() {...});
    }

    @Override
    public void close() {
        // does not seem to be needed
    }

    @Override
    public void deallocate() {
        //player.dealloc(); not this
    }

    @Override
    public String getContentType() {
        //player.format();
        //player.url();
        return null; // TODO
    }

    @Override
    public long getDuration() {
        return (long) (player.duration() * SECONDS_MICROSECOND);
    }

    @Override
    public long getMediaTime() {
        return (long) (player.currentTime() * SECONDS_MICROSECOND);
    }

    /**
     * UNREALIZED -> REALIZED -> PREFETCHED -> STARTED
     */
    @Override
    public int getState() {
        return player.isPlaying() ? STARTED : REALIZED;
    }

    @Override
    public void prefetch() throws MediaException {
        // not needed
        //player.prepareToPlay();
    }

    @Override
    public void realize() throws MediaException {
        // not needed
    }

    @Override
    public void removePlayerListener(PlayerListener playerListener) {

    }

    @Override
    public void setLoopCount(int count) {
        player.setNumberOfLoops(count);
    }

    @Override
    public long setMediaTime(long now) throws MediaException {
        player.setCurrentTime(now / SECONDS_MICROSECOND);
        return (long) (player.currentTime() * SECONDS_MICROSECOND);
    }

    @Override
    public void start() throws MediaException {

        //boolean isOtherAudioPlaying = AVAudioSession.sharedInstance().isOtherAudioPlaying();
        // if user is watching video or playing music, then do not play sound
        if (audioSession.secondaryAudioShouldBeSilencedHint()) {
            return;
        }

        boolean success = player.play();
        if (!success) {
            System.out.println("unable to start playback! " + this);
        }
    }

    @Override
    public void stop() throws MediaException {
        player.stop();
    }
}
