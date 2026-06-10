package pl.net.abakus.eremiza.framework;

public class Utils {
    public static boolean isStringNullOrEmpty(String str) {
        return str == null || str.isEmpty();
    }

    public static double round(double value, int places) {
        double factor = Math.pow(10, places);
        return Math.round(value * factor) / factor;
    }
}
