package net.yura.ios;

import java.util.Map;
import apple.foundation.NSData;
import apple.foundation.NSDictionary;
import apple.foundation.NSMutableDictionary;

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
}
