package net.yura.ios;

import org.moe.natj.general.ptr.ConstVoidPtr;
import org.moe.natj.general.ptr.Ptr;
import org.moe.natj.general.ptr.impl.PtrFactory;
import org.moe.natj.objc.ObjCRuntime;
import java.util.Map;
import apple.corefoundation.opaque.CFDataRef;
import apple.corefoundation.opaque.CFDictionaryRef;
import apple.foundation.NSData;
import apple.foundation.NSDictionary;
import apple.foundation.NSString;
import apple.foundation.enums.Enums;
import apple.security.c.Security;

public class KeychainUtil {

    public static boolean delete(String group, String service, String key) {

        // Build a query to identify the item to delete
        NSDictionary<?,?> deleteQuery = iOSUtil.toNSDictionary(Map.of(
                Security.kSecClass(),           Security.kSecClassGenericPassword(),
                Security.kSecAttrAccessGroup(), group,
                Security.kSecAttrService(),     service,
                Security.kSecAttrAccount(),     key));

        // Delete the item
        int deleteResult = Security.SecItemDelete(ObjCRuntime.cast(deleteQuery, CFDictionaryRef.class));
        System.out.println("del done " + Integer.toHexString(deleteResult) + " success: " + (deleteResult == apple.security.enums.Enums.errSecSuccess));

        return deleteResult == apple.security.enums.Enums.errSecSuccess;
    }

    public static boolean save(String group, String service, String key, String value) {

        // save
        NSDictionary<?,?> saveQuery = NSDictionary.alloc().initWithObjectsAndKeys(
                ObjCRuntime.cast(Security.kSecClassGenericPassword(), NSString.class), Security.kSecClass(),
                NSString.stringWithString(group),                                               Security.kSecAttrAccessGroup(),
                NSString.stringWithString(service),                                             Security.kSecAttrService(),
                NSString.stringWithString(key),                                                 Security.kSecAttrAccount(),
                NSString.stringWithString(value).dataUsingEncoding(Enums.NSUTF8StringEncoding), Security.kSecValueData(),
                null);

        int saveResult = Security.SecItemAdd(ObjCRuntime.cast(saveQuery, CFDictionaryRef.class), null);
        System.out.println("saving done " + Integer.toHexString(saveResult) + " success: " + (saveResult == apple.security.enums.Enums.errSecSuccess));

        return saveResult == apple.security.enums.Enums.errSecSuccess;
    }

    public static String load(String group, String service, String key) {

        // read
        NSDictionary<?,?> readQuery = iOSUtil.toNSDictionary(Map.of(
                Security.kSecClass(),           Security.kSecClassGenericPassword(),
                Security.kSecAttrAccessGroup(), group,
                Security.kSecAttrService(),     service,
                Security.kSecAttrAccount(),     key,
                Security.kSecReturnData(),      true));

        Ptr<CFDataRef> result = PtrFactory.newOpaquePtrReference(CFDataRef.class);
        int readResult = Security.SecItemCopyMatching(ObjCRuntime.cast(readQuery, CFDictionaryRef.class), (Ptr<ConstVoidPtr>) (Object) result);

        if (readResult == apple.security.enums.Enums.errSecSuccess) {
            NSData data = ObjCRuntime.cast(result.get(), NSData.class);
            NSString secret = NSString.alloc().initWithDataEncoding(data, Enums.NSUTF8StringEncoding);
            System.out.println("Secret: " + secret);
            return secret.toString();
        }
        else {
            System.out.println("Secret not found " + Integer.toHexString(readResult));
            return null;
        }
    }
}
