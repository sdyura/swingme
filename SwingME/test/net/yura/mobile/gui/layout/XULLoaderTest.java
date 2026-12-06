package net.yura.mobile.gui.layout;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.Vector;
import javax.microedition.midlet.ApplicationManager;
import net.yura.mobile.gui.DesktopPane;
import net.yura.mobile.gui.Font;
import net.yura.mobile.gui.components.Button;
import net.yura.mobile.gui.components.ComboBox;
import net.yura.mobile.gui.components.List;
import net.yura.mobile.gui.components.Spinner;
import net.yura.mobile.gui.components.TextComponent;
import net.yura.mobile.gui.plaf.Style;
import net.yura.mobile.gui.plaf.SynthLookAndFeel;
import net.yura.mobile.io.JSONUtil;
import net.yura.mobile.io.XMLUtil;
import net.yura.mobile.util.Option;
import net.yura.mobile.util.Url;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class XULLoaderTest {

    /**
     * every element XULLoader can create that holds a value the user can enter, see {@link #DISPLAY_XML} for the ones that do not
     */
    static final String FORM_XML = "<panel>"
            + "<textfield name=\"textfield\"/>"
            + "<passwordfield name=\"passwordfield\"/>"
            + "<numericfield name=\"numericfield\"/>"
            + "<textarea name=\"textarea\"/>"
            + "<checkbox name=\"checkbox\"/>"
            + "<checkbox name=\"radio1\" group=\"group\" selected=\"true\"/>"
            + "<checkbox name=\"radio2\" group=\"group\"/>"
            + "<checkboxmenuitem name=\"checkboxmenuitem\"/>"
            + "<togglebutton name=\"toggle1\" group=\"toggles\" selected=\"true\"/>"
            + "<togglebutton name=\"toggle2\" group=\"toggles\"/>"
            + "<combobox name=\"combobox\" selected=\"0\"><choice name=\"a\" text=\"A\"/><choice name=\"b\" text=\"B\"/><choice name=\"c\" text=\"C\"/></combobox>"
            + "<list name=\"list\"><item name=\"a\" text=\"A\"/><item name=\"b\" text=\"B\"/><item name=\"c\" text=\"C\"/></list>"
            + "<spinbox name=\"spinbox\" minimum=\"0\" maximum=\"10\" text=\"1\"/>"
            + "<datespinbox name=\"datespinbox\"/>"
            + "<slider name=\"slider\"/>"
            + "</panel>";

    /**
     * components that only display something are not form data
     */
    static final String DISPLAY_XML = "<panel>"
            + "<textarea name=\"textpane\" property=\"halign=left\" text=\"pane\"/>"
            + "<label name=\"label\" text=\"label\"/>"
            + "<progressbar name=\"progressbar\"/>"
            + "</panel>";

    /**
     * the components that can hold items of any type
     */
    static final String ITEMS_XML = "<panel><combobox name=\"combobox\"/><list name=\"list\"/><spinbox name=\"spinner\"/></panel>";

    /**
     * a custom app object, like apps put in lists
     */
    static class AppObject {
        public String toString() {
            return "app object";
        }
    }

    /**
     * one item of each type, form data has the key for an Option, the String form for a custom object
     * and the item itself for anything else
     */
    static final Object[] ITEMS = {"text", Integer.valueOf(5), Long.valueOf(6), Double.valueOf(1.5), Float.valueOf(2.5f), Short.valueOf((short) 7),
            Byte.valueOf((byte) 8), Character.valueOf('c'), Boolean.TRUE, new Option("key", "Option"), new AppObject()};
    static final Object[] ITEM_FORM_VALUES = {"text", Integer.valueOf(5), Long.valueOf(6), Double.valueOf(1.5), Float.valueOf(2.5f), Short.valueOf((short) 7),
            Byte.valueOf((byte) 8), Character.valueOf('c'), Boolean.TRUE, "key", "app object"};

    interface Conversion {
        Hashtable convert(Hashtable data) throws Exception;
    }

    static final Conversion NONE = data -> data;

    static final Conversion JSON = data -> {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        new JSONUtil().save(out, data);
        return (Hashtable) new JSONUtil().load(new ByteArrayInputStream(out.toByteArray()));
    };

    static final Conversion XML = data -> {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        new XMLUtil().save(out, data);
        return (Hashtable) new XMLUtil().load(new InputStreamReader(new ByteArrayInputStream(out.toByteArray()), StandardCharsets.UTF_8));
    };

    static final Conversion QUERY_STRING = data -> Url.toHashtable(Url.toQueryString(data));

    @BeforeClass
    public static void setupDesktop() {
        ApplicationManager.createInstance(new java.awt.Panel(), null);
        DesktopPane desktop = new DesktopPane(null, 0, null);
        Style style = new Style();
        style.addFont(new Font(javax.microedition.lcdui.Font.FACE_PROPORTIONAL, javax.microedition.lcdui.Font.STYLE_PLAIN, javax.microedition.lcdui.Font.SIZE_MEDIUM), Style.ALL);
        SynthLookAndFeel lookAndFeel = new SynthLookAndFeel();
        lookAndFeel.setStyleFor("", style);
        desktop.setLookAndFeel(lookAndFeel);
    }

    @Test
    public void testFormDataRoundTrip() throws Exception {
        assertFormDataRoundTrip(NONE);
        assertItemsRoundTrip(NONE);
    }

    @Test
    public void testFormDataRoundTripWithJSONUtil() throws Exception {
        assertFormDataRoundTrip(JSON);
        assertItemsRoundTrip(JSON);
    }

    @Test
    public void testFormDataRoundTripWithXMLUtil() throws Exception {
        assertFormDataRoundTrip(XML);
        assertItemsRoundTrip(XML);
    }

    @Test
    public void testFormDataRoundTripWithQueryString() throws Exception {
        assertFormDataRoundTrip(QUERY_STRING);
        assertItemsRoundTrip(QUERY_STRING);
    }

    @Test
    public void testNoSelectionIsNotFormData() throws Exception {
        // like radio buttons in a html form, nothing is included when nothing is selected,
        // a combobox only has nothing selected when it has no items
        String xml = "<panel><combobox name=\"combobox\"/><list name=\"list\"/>"
                + "<checkbox name=\"radio1\" group=\"group\"/><checkbox name=\"radio2\" group=\"group\"/></panel>";
        XULLoader loader = XULLoader.inflate(new StringReader(xml), null);
        ((List) loader.find("list")).setListData(new Vector(Arrays.asList(ITEMS)));
        assertEquals(new Hashtable(), loader.getFormData());
    }

    @Test
    public void testDisplayComponentsAreNotFormData() throws Exception {
        XULLoader loader = XULLoader.inflate(new StringReader(DISPLAY_XML), null);
        assertEquals(new Hashtable(), loader.getFormData());
    }

    @Test
    public void testHiddenComponentsAreFormData() throws Exception {
        // like hidden fields in a html form
        String xml = "<panel><textfield name=\"textfield\" text=\"text\" visible=\"false\"/><checkbox name=\"checkbox\" selected=\"true\" visible=\"false\"/>"
                + "<checkbox name=\"radio1\" group=\"group\" visible=\"false\"/><checkbox name=\"radio2\" group=\"group\" selected=\"true\" visible=\"false\"/></panel>";
        XULLoader loader = XULLoader.inflate(new StringReader(xml), null);
        Hashtable expected = new Hashtable();
        expected.put("textfield", "text");
        expected.put("checkbox", Boolean.TRUE);
        expected.put("group", "radio2");
        assertEquals(expected, loader.getFormData());
    }

    private static void assertFormDataRoundTrip(Conversion conversion) throws Exception {
        XULLoader source = XULLoader.inflate(new StringReader(FORM_XML), null);
        ((TextComponent) source.find("textfield")).setText("text & more=stuff");
        ((TextComponent) source.find("passwordfield")).setText("secret");
        ((TextComponent) source.find("numericfield")).setText("123");
        ((TextComponent) source.find("textarea")).setText("multi\nline");
        ((Button) source.find("checkbox")).setSelected(true);
        ((Button) source.find("radio1")).setSelected(false);
        ((Button) source.find("radio2")).setSelected(true);
        ((Button) source.find("checkboxmenuitem")).setSelected(true);
        ((Button) source.find("toggle2")).setSelected(true);
        ((ComboBox) source.find("combobox")).setSelectedIndex(2);
        ((List) source.find("list")).setSelectedIndex(1);
        source.find("spinbox").setValue(7);
        source.find("datespinbox").setValue(5);
        source.find("slider").setValue(42);

        Hashtable expected = new Hashtable();
        expected.put("textfield", "text & more=stuff");
        expected.put("passwordfield", "secret");
        expected.put("numericfield", "123");
        expected.put("textarea", "multi\nline");
        expected.put("checkbox", Boolean.TRUE);
        expected.put("group", "radio2");
        expected.put("checkboxmenuitem", Boolean.TRUE);
        expected.put("toggles", "toggle2");
        expected.put("combobox", "c");
        expected.put("list", "b");
        expected.put("spinbox", Integer.valueOf(7));
        expected.put("datespinbox", Integer.valueOf(5));
        expected.put("slider", Integer.valueOf(42));

        Hashtable data = source.getFormData();
        assertEquals(expected, data);

        XULLoader target = XULLoader.inflate(new StringReader(FORM_XML), null);
        Hashtable defaults = target.getFormData();
        for (Object name : expected.keySet()) {
            assertNotEquals("value must differ from default to test setFormData: " + name, expected.get(name), defaults.get(name));
        }

        target.setFormData(conversion.convert(data));

        assertEquals(expected, target.getFormData());
    }

    /**
     * select each type of item in turn and check it is saved with the right type and can be restored
     */
    private static void assertItemsRoundTrip(Conversion conversion) throws Exception {
        for (int i = 0; i < ITEMS.length; i++) {
            XULLoader source = loadItems();
            ((ComboBox) source.find("combobox")).setSelectedIndex(i);
            ((List) source.find("list")).setSelectedIndex(i);
            source.find("spinner").setValue(ITEMS[i]);

            Hashtable data = source.getFormData();
            for (String name : new String[] {"combobox", "list", "spinner"}) {
                assertEquals(name, ITEM_FORM_VALUES[i], data.get(name));
                assertEquals(name, ITEM_FORM_VALUES[i].getClass(), data.get(name).getClass());
            }

            XULLoader target = loadItems();
            int other = (i + 1) % ITEMS.length;
            ((ComboBox) target.find("combobox")).setSelectedIndex(other);
            ((List) target.find("list")).setSelectedIndex(other);
            target.find("spinner").setValue(ITEMS[other]);

            target.setFormData(conversion.convert(data));

            assertEquals(i, ((ComboBox) target.find("combobox")).getSelectedIndex());
            assertEquals(i, ((List) target.find("list")).getSelectedIndex());
            assertEquals(ITEMS[i], target.find("spinner").getValue());
            assertEquals(data, target.getFormData());
        }
    }

    private static XULLoader loadItems() throws Exception {
        XULLoader loader = XULLoader.inflate(new StringReader(ITEMS_XML), null);
        ((ComboBox) loader.find("combobox")).setItems(new Vector(Arrays.asList(ITEMS)));
        ((List) loader.find("list")).setListData(new Vector(Arrays.asList(ITEMS)));
        ((Spinner) loader.find("spinner")).setList(new Vector(Arrays.asList(ITEMS)));
        return loader;
    }
}
