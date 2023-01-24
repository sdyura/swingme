package net.yura.ios;

import org.moe.natj.general.Pointer;
import apple.foundation.NSBundle;
import apple.foundation.NSData;
import apple.foundation.NSError;
import apple.foundation.NSURL;
import apple.uikit.UINavigationBarAppearance;
import apple.uikit.UIScreen;
import apple.uikit.UIViewController;
import apple.uikit.enums.UIUserInterfaceStyle;
import apple.uikit.enums.UIViewAutoresizing;
import apple.webkit.WKNavigation;
import apple.webkit.WKUserContentController;
import apple.webkit.WKUserScript;
import apple.webkit.WKWebView;
import apple.webkit.WKWebViewConfiguration;
import apple.webkit.enums.WKUserScriptInjectionTime;
import apple.webkit.protocol.WKNavigationDelegate;
import apple.webkit.protocol.WKUIDelegate;

/**
 * WARNING!! this ViewController needs to work in Light and Dark theme on iOS!
 * All changes must be tested in both Light and Dark!
 */
public class WebViewController extends UIViewController implements WKUIDelegate, WKNavigationDelegate {

    public static final String PROTOCOL_ASSET = "file:///android_asset/";

    private WKWebView myWebView;
    private String url;

    public static native WebViewController alloc();

    @Override
    public native WebViewController init();

    protected WebViewController(Pointer peer) {
        super(peer);
    }

    public void setURL(String url) {
        this.url = url;
    }

    @Override
    public void viewDidLoad() {
        super.viewDidLoad();

        // this UserScript is needed as otherwise the font is teeny tiny when the page opens, and zooming only causes side scrolling.
        // https://stackoverflow.com/questions/26295277/wkwebview-equivalent-for-uiwebviews-scalespagetofit
        String jScript = "var meta = document.createElement('meta'); meta.setAttribute('name', 'viewport'); meta.setAttribute('content', 'width=device-width'); document.getElementsByTagName('head')[0].appendChild(meta);\n" +
                // support light and dark theme in standard pages and text files.
                "var style = document.createElement('style'); style.innerHTML = ':root {color-scheme: light dark;}'; document.head.appendChild(style);";
        WKUserScript wkUScript = WKUserScript.alloc().initWithSourceInjectionTimeForMainFrameOnly(jScript, WKUserScriptInjectionTime.End, true);

        WKUserContentController wkUController = WKUserContentController.alloc().init();
        wkUController.addUserScript(wkUScript);

        WKWebViewConfiguration wkWebConfig = WKWebViewConfiguration.alloc().init();
        wkWebConfig.setUserContentController(wkUController);

        myWebView = WKWebView.alloc().initWithFrameConfiguration(UIScreen.mainScreen().bounds(), wkWebConfig);
        myWebView.setUIDelegate(this);
        myWebView.setNavigationDelegate(this);

        // support screen rotation
        myWebView.setAutoresizingMask(UIViewAutoresizing.FlexibleWidth | UIViewAutoresizing.FlexibleHeight);

        view().addSubview(myWebView);

        openURL(url);
    }

    @Override
    public void viewWillAppear(boolean animated) {
        super.viewWillAppear(animated);

        navigationController().setNavigationBarHidden(false);
    }

    private void openURL(String url) {

        if (url.startsWith(PROTOCOL_ASSET)) {
            int dot = url.lastIndexOf('.');
            int slash = url.lastIndexOf('/');
            String ext = url.substring(dot + 1);
            String name = url.substring(slash + 1, dot);

            NSBundle mainBundle = NSBundle.mainBundle();
            NSURL htmlFileUrl;

            if (slash > PROTOCOL_ASSET.length()) {
                String path = url.substring(PROTOCOL_ASSET.length(), slash);
                htmlFileUrl = mainBundle.URLForResourceWithExtensionSubdirectory(name, ext, path);
            }
            else {
                htmlFileUrl = mainBundle.URLForResourceWithExtension(name, ext);
            }

            if (htmlFileUrl == null) {
                throw new IllegalArgumentException("can not find resource for " + url);
            }

            if ("txt".equalsIgnoreCase(ext)) {
                // we want to load text as UTF-8, as by default iOS seems to use some other encoding
                NSData data = NSData.dataWithContentsOfURL(htmlFileUrl);
                myWebView.loadDataMIMETypeCharacterEncodingNameBaseURL(data, "text/plain", "UTF-8", mainBundle.resourceURL());
                setTitle(name);
            }
            else {
                myWebView.loadFileURLAllowingReadAccessToURL(htmlFileUrl, mainBundle.resourceURL());
            }
        }


        //let documentDirUrl = try! FileManager.default.url(for: .documentDirectory, in: .userDomainMask, appropriateFor: nil, create: false)
        //let indexFileUrl = documentDirUrl.appendingPathComponent("index.html")
        //webView.loadFileURL(indexFileUrl, allowingReadAccessTo: documentDirUrl)
    }

    @Override
    public void webViewDidFinishNavigation(WKWebView webView, WKNavigation navigation) {
        String title = myWebView.title();

        if (!"".equals(title)) {
            setTitle(title);
        }
        else {
            // for some unknown reason the normal method does not work on iPhone mini, so we just JS method instead.
            myWebView.evaluateJavaScriptCompletionHandler("document.title", new WKWebView.Block_evaluateJavaScriptCompletionHandler() {
                @Override
                public void call_evaluateJavaScriptCompletionHandler(Object title, NSError error) {
                    if (error == null) {
                        String titleString = String.valueOf(title);
                        if (!"".equals(titleString)) {
                            setTitle(titleString);
                        }
                    }
                    else {
                        System.err.println("Error getting title: " + error);
                    }
                }
            });
        }

        // if we are in dark mode, check if page is white, as we may get white title on white background
        if (traitCollection().userInterfaceStyle() == UIUserInterfaceStyle.Dark) {
            myWebView.evaluateJavaScriptCompletionHandler("window.getComputedStyle(document.body, null).getPropertyValue('background-color')", new WKWebView.Block_evaluateJavaScriptCompletionHandler() {
                @Override
                public void call_evaluateJavaScriptCompletionHandler(Object color, NSError error) {
                    // if the background is hard coded to white
                    if ("rgb(255, 255, 255)".equals(color)) {
                        // we do NOT want the 'TransparentBackground' as then we will get white title on white background
                        UINavigationBarAppearance appearance = UINavigationBarAppearance.alloc().init();
                        appearance.configureWithOpaqueBackground();
                        //appearance.setTitleTextAttributes((NSDictionary<String, ?>) NSDictionary.dictionaryWithObjectForKey(UIColor.blackColor(), UIKit.NSForegroundColorAttributeName()));
                        navigationItem().setScrollEdgeAppearance(appearance);
                    }
                }
            });
        }
    }
}
