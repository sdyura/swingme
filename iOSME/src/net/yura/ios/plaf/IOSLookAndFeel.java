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

        Style checkBoxRenderer = makeStyleFor("CheckBoxRenderer");
        UIColor fileChooserIconColor = UIColor.blackColor();

        Icon folderIcon = getSystemImage("folder", fileChooserIconColor); // folder.fill
        if (folderIcon != null) checkBoxRenderer.addProperty(folderIcon, "folderIcon", Style.ALL);

        Icon imageIcon = getSystemImage("photo", fileChooserIconColor); // photo.fill
        if (imageIcon != null) checkBoxRenderer.addProperty(imageIcon, "imageIcon", Style.ALL);

        Icon soundIcon = getSystemImage("speaker", fileChooserIconColor); // hifispeaker.fill speaker.fill
        if (soundIcon != null) checkBoxRenderer.addProperty(soundIcon, "soundIcon", Style.ALL);

        Icon videoIcon = getSystemImage("video", fileChooserIconColor); // film.fill video.fill
        if (videoIcon != null) checkBoxRenderer.addProperty(videoIcon, "videoIcon", Style.ALL);

        Icon unknownIcon = getSystemImage("doc", fileChooserIconColor); // doc.fill
        if (unknownIcon != null) checkBoxRenderer.addProperty(unknownIcon, "unknownIcon", Style.ALL);

        setStyleFor("CheckBoxRenderer", checkBoxRenderer);

        Style menuItem = makeStyleFor("MenuItem");
        Icon arrow = getSystemImage("chevron.right", null);
        if (arrow != null) menuItem.addProperty(arrow, "arrow", Style.ALL);
        setStyleFor("MenuItem", menuItem);


        Style spinner = makeStyleFor("Spinner");
        spinner.addBorder(new EmptyBorder(0, 20, 0, 20), Style.ALL);
        UIColor blue = UIColor.systemBlueColor();
        UIColor gray = UIColor.systemGrayColor();
        Icon iconLeft = getSystemImage("minus.square.fill", null);
        Icon iconRight = getSystemImage("plus.square.fill", null);
        if (iconLeft != null) spinner.addProperty(iconLeft, "iconLeft", Style.ALL);
        if (iconRight != null) spinner.addProperty(iconRight, "iconRight", Style.ALL);
        iconLeft = getSystemImage("minus.square.fill", blue);
        iconRight = getSystemImage("plus.square.fill", blue);
        if (iconLeft != null) spinner.addProperty(iconLeft, "iconLeft", Style.SELECTED);
        if (iconRight != null) spinner.addProperty(iconRight, "iconRight", Style.SELECTED);
        //spinner.addProperty(getSystemImage("minus.square.fill", gray), "iconLeft", Style.DISABLED);
        //spinner.addProperty(getSystemImage("plus.square.fill", gray), "iconRight", Style.DISABLED);
        setStyleFor("Spinner", spinner);




        // TODO make sure list items are big enough to press with finger
        // not working checkBoxRenderer.addBorder(new EmptyBorder(20,10,20,10), Style.ALL);
    }

    /**
     * @see net.yura.mobile.gui.DesktopPane#getDefaultTheme(String)
     */
    private Style makeStyleFor(String name) {
        Style style = getStyle(name);
        if (style != null) {
            return style;
        }
        Style defaultStyle = getStyle("");
        return new Style(defaultStyle);
    }

    private static Icon getSystemImage(String name, UIColor color) {
        UIImage image;
        try {
            image = UIImage.systemImageNamed(name);
        }
        catch (Throwable th) {
            System.out.println("can not find system image: " + name);
            return null;
        }
        if (color != null) {
            image = image.imageWithTintColor(color);
        }
        return new Icon(new Image(image));
    }
}
