package net.yura.ios.plaf;

import net.yura.mobile.gui.border.Border;
import net.yura.mobile.gui.border.MatteBorder;
import net.yura.mobile.gui.plaf.SynthLookAndFeel;
import java.io.InputStream;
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
            throw new IllegalStateException("can not find resource files for ios theme");
        }
    }
}
