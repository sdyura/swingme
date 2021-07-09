package net.yura.ios.plaf;

import net.yura.mobile.gui.Icon;
import net.yura.mobile.gui.border.Border;
import net.yura.mobile.gui.border.EmptyBorder;
import net.yura.mobile.gui.border.MatteBorder;
import net.yura.mobile.gui.plaf.Style;
import net.yura.mobile.gui.plaf.SynthLookAndFeel;
import java.io.InputStream;
import javax.microedition.lcdui.Image;
import apple.uikit.UIColor;
import apple.uikit.UIImage;
import apple.uikit.enums.UIImageResizingMode;
import apple.uikit.struct.UIEdgeInsets;

public class IOSLookAndFeel extends SynthLookAndFeel {

    @Override
    protected Border getBorder(String path) {
        MatteBorder ninePatch = (MatteBorder)super.getBorder(path);
        return convertBorder(ninePatch);
    }

    @Override
    protected Border getBorder(String path, int top, int left, int bottom, int right, int t, int l, int b, int r, boolean back, int color) {
        MatteBorder border = (MatteBorder)super.getBorder(path, top, left, bottom, right, t, l, b, r, back, color);
        return convertBorder(border);
    }

    private Border convertBorder(Border border) {
        if (border instanceof MatteBorder) {
            MatteBorder ninePatch = (MatteBorder) border;
            UIImage orgImg = ninePatch.getTileIcon().getImage().getUIImage();
            // TODO what if 'ninePatch.back' (draw center background) is false?
            int[] insets = ninePatch.getImageEdgeInsets();
            UIImage borderImg = orgImg.resizableImageWithCapInsetsResizingMode(new UIEdgeInsets(insets[0], insets[1], insets[2], insets[3]), UIImageResizingMode.Stretch);
            return new IOSBorder(borderImg, ninePatch.getTop(), ninePatch.getLeft(), ninePatch.getBottom(), ninePatch.getRight());
        }
        return border;
    }

    public IOSLookAndFeel() {
        try {
            InputStream data = SynthLookAndFeel.class.getResourceAsStream("/iOS_theme.xml");
            load(data);
            data.close();
        }
        catch (Exception ex) {
            throw new IllegalStateException("can't find synth file 'iOS_theme.xml' for ios theme");
        }

        //UIImage info = UIImage.systemImageNamed("info"); // info.circle info.circle.fill
        //UIImage questionmark = UIImage.systemImageNamed("questionmark"); // questionmark.circle questionmark.circle.fill
        //UIImage exclamationmark = UIImage.systemImageNamed("exclamationmark"); // exclamationmark.circle exclamationmark.circle.fill

        //chevron.backward chevron.forward

        Style defaultStyle = getStyle("");

        Style checkBoxRenderer = new Style(defaultStyle);
        // TODO not working checkBoxRenderer.addBorder(new EmptyBorder(20,10,20,10), Style.ALL);

        Icon folderIcon = getSystemImageInWhite("folder"); // folder.fill
        checkBoxRenderer.addProperty(folderIcon, "folderIcon", Style.ALL);

        Icon imageIcon = getSystemImageInWhite("photo"); // photo.fill
        checkBoxRenderer.addProperty(imageIcon, "imageIcon", Style.ALL);

        Icon soundIcon = getSystemImageInWhite("speaker"); // hifispeaker.fill speaker.fill
        checkBoxRenderer.addProperty(soundIcon, "soundIcon", Style.ALL);

        Icon videoIcon = getSystemImageInWhite("video"); // film.fill video.fill
        checkBoxRenderer.addProperty(videoIcon, "videoIcon", Style.ALL);

        Icon unknownIcon = getSystemImageInWhite("doc"); // doc.fill
        checkBoxRenderer.addProperty(unknownIcon, "unknownIcon", Style.ALL);

        setStyleFor("CheckBoxRenderer", checkBoxRenderer);

        Style menuItem = new Style(defaultStyle);
        menuItem.addProperty(new Icon(new Image(UIImage.systemImageNamed("chevron.right"))), "arrow", Style.ALL);
        setStyleFor("MenuItem", menuItem);
    }

    private static Icon getSystemImageInWhite(String name) {
        UIImage image = UIImage.systemImageNamed(name);
        image = image.imageWithTintColor(UIColor.whiteColor());
        return new Icon(new Image(image));
    }
}
