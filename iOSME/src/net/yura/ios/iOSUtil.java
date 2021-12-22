package net.yura.ios;

import java.util.Arrays;
import java.util.Map;
import apple.foundation.NSArray;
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
}
