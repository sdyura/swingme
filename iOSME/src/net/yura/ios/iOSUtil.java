package net.yura.ios;

import org.moe.natj.general.ptr.BytePtr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import apple.foundation.NSArray;
import apple.foundation.NSData;
import apple.foundation.NSDictionary;
import apple.foundation.NSLocale;
import apple.foundation.NSMutableDictionary;
import apple.foundation.NSOperationQueue;
import apple.foundation.NSString;
import apple.foundation.NSThread;

public class iOSUtil {

    /**
     *  Convert a Java [Map] to [NSDictionary].
     */
    public static <K, V> NSDictionary<K, V> toNSDictionary(Map<K, V> map) {
        NSMutableDictionary dict = NSMutableDictionary.alloc().initWithCapacity(map.size());
        //map.forEach(dict::put);

        for (Map.Entry<K, V> entry : map.entrySet()) {
            dict.put(entry.getKey(), entry.getValue());
        }

        return dict;
    }

    public static byte[] toBytes(NSData data) {
        return data.bytes().getBytePtr().toByteArray((int)data.length());
    }

    public static NSData toNSData(byte[] imgData, int offset, int length) {
        // https://discuss.multi-os-engine.org/t/stream-to-nsdata-and-moe-pointer-magic/306
        BytePtr ptr;
        if (offset == 0 && length == imgData.length) {
            ptr = PtrFactory.newByteArray(imgData);
        } else {
            ptr = PtrFactory.newByteArray(length);
            ptr.copyFrom(imgData, offset, 0, length);
        }
        return NSData.dataWithBytesLength(ptr, length);
    }

    public static <T> NSArray<T> arrayWithObjects(T... items) {
        if (items.length == 0) {
            return (NSArray<T>)NSArray.array();
        }
        else if (items.length == 1) {
            return (NSArray<T>)NSArray.arrayWithObject(items[0]);
        }
        else {
            T[] others = Arrays.copyOfRange(items, 1, items.length);
            return (NSArray<T>)NSArray.arrayWithObjects(items[0], (Object[]) others);
        }
    }

    public static NSString toNSString(String str) {
        if (str.isEmpty()) {
            return NSString.string();
        }
        // ios does not like (throws exception on some devices) strings ending in a HighSurrogate, so we strip it
        // org.moe.natj.objc.ObjCException: *** -[NSPlaceholderString initWithString:]: nil argument
        if (Character.isHighSurrogate(str.charAt(str.length() - 1))) {
            str = str.substring(0, str.length() - 1);
        }
        return NSString.stringWithString(str);
    }

    public static Locale toLocale(NSLocale iOSlocale) {
/* test locale conversion method is actually correct
        java.util.List<String> iosLocales = NSLocale.availableLocaleIdentifiers();
        java.util.List<Locale> javaLocales = Arrays.asList(Locale.getAvailableLocales());
        for (String locale : iosLocales) {
            Locale test = Locale.forLanguageTag(locale.replace('_','-'));
            if (!javaLocales.contains(test)) {
                throw new RuntimeException("fail for " + locale);
            }
        }
*/
        String locale = iOSlocale.localeIdentifier();
        return Locale.forLanguageTag(locale.replace('_','-'));
    }

    public static void callOnMainThread(Runnable thing) {
        if (NSThread.isMainThread_static()) {
            thing.run();
        }
        else {
            NSOperationQueue.mainQueue().addOperationWithBlock(new NSOperationQueue.Block_addOperationWithBlock() {
                @Override
                public void call_addOperationWithBlock() {
                    thing.run();
                }
            });
        }
    }
}
