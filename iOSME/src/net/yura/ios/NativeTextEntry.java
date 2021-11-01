package net.yura.ios;

import net.yura.mobile.gui.ChangeListener;
import net.yura.mobile.gui.components.Component;
import net.yura.mobile.gui.components.TextComponent;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.TextField;

import apple.uikit.enums.UIKeyboardType;
import apple.uikit.enums.UITextAutocapitalizationType;

public class NativeTextEntry {

    public static void init() {
        TextComponent.STAR = '\u2022'; // Bullet

        TextComponent.staticFocusListener = new ChangeListener() {
            @Override
            public void changeEvent(Component source, int num) {
                if (num == Component.FOCUS_GAINED) {
                    ((TextComponent)source).openNativeEditor();
                }
                else if (num == Component.FOCUS_LOST) {
                    TextComponent.closeNativeEditor();
                }
            }
        };
    }

    public static long keyboardTypeFor(int constraints) {
        switch (constraints & TextField.CONSTRAINT_MASK) {
            case TextField.NUMERIC:
                return UIKeyboardType.NumberPad;
            case TextField.DECIMAL:
                return UIKeyboardType.DecimalPad;
            case TextField.PHONENUMBER:
                return UIKeyboardType.PhonePad;
            case TextField.EMAILADDR:
                return UIKeyboardType.EmailAddress;
            case TextField.URL:
                return UIKeyboardType.URL;
            default: // TextField.ANY:
                return UIKeyboardType.Default;
        }
    }

    public static long autocapitalizationTypeFor(int constraints) {
        if ((constraints & TextField.INITIAL_CAPS_WORD) > 0) {
            return UITextAutocapitalizationType.Words;
        }
        if ((constraints & TextField.INITIAL_CAPS_SENTENCE) > 0) {
            return UITextAutocapitalizationType.Sentences;
        }
        return UITextAutocapitalizationType.None;
    }
}
