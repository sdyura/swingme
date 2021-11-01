package net.yura.ios;

import org.moe.natj.general.Pointer;
import apple.foundation.NSBundle;
import apple.foundation.NSURL;
import apple.uikit.UIScreen;
import apple.uikit.UIViewController;
import apple.uikit.enums.UIViewAutoresizing;
import apple.webkit.WKNavigation;
import apple.webkit.WKWebView;
import apple.webkit.protocol.WKNavigationDelegate;
import apple.webkit.protocol.WKUIDelegate;

public class WebViewControllear extends UIViewController implements WKUIDelegate, WKNavigationDelegate {

    public static final String PROTOCOL_ASSET = "file:///android_asset/";

    private WKWebView myWebView;
    private String url;

    public static native WebViewControllear alloc();

    @Override
    public native WebViewControllear init();

    protected WebViewControllear(Pointer peer) {
        super(peer);
    }

    public void setURL(String url) {
        this.url = url;
    }

    @Override
    public void viewDidLoad() {
        super.viewDidLoad();

        myWebView = WKWebView.alloc().initWithFrame(UIScreen.mainScreen().bounds());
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

            myWebView.loadFileURLAllowingReadAccessToURL(htmlFileUrl, mainBundle.resourceURL());
        }


        //let documentDirUrl = try! FileManager.default.url(for: .documentDirectory, in: .userDomainMask, appropriateFor: nil, create: false)
        //let indexFileUrl = documentDirUrl.appendingPathComponent("index.html")
        //webView.loadFileURL(indexFileUrl, allowingReadAccessTo: documentDirUrl)
    }

    @Override
    public void webViewDidFinishNavigation(WKWebView webView, WKNavigation navigation) {
        setTitle(myWebView.title());
    }
}
