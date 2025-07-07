package vn.f19.vlo.fw.utils;

public class CommonUtils {

    public static String convertPhone(String phone) {
        if (phone.startsWith("+84")) {
            return phone.replaceFirst("\\+84", "0");
        }
        return phone;
    }

}
