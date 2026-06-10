package pl.net.abakus.eremiza.framework;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.AppOpsManager;
import android.app.Fragment;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ContentUris;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.method.LinkMovementMethod;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.os.EnvironmentCompat;
import androidx.exifinterface.media.ExifInterface;
import com.codebutchery.androidgpx.data.GPXDocument;
import com.codebutchery.androidgpx.data.GPXSegment;
import com.codebutchery.androidgpx.data.GPXTrack;
import com.codebutchery.androidgpx.data.GPXTrackPoint;
import com.google.gson.JsonObject;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.mapsforge.core.model.LatLong;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import org.mapsforge.map.android.util.AndroidUtil;
import org.mapsforge.map.layer.cache.FileSystemTileCache;
import org.mapsforge.map.layer.cache.InMemoryTileCache;
import org.mapsforge.map.layer.cache.TileCache;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.map.SynchronizedTwoLevelTileCache;
import pl.net.abakus.eremiza.model.GeoPos;
import pl.net.abakus.eremiza.model.Gps;
import pl.net.abakus.eremiza.model.User;
import pl.net.abakus.eremiza.model.UserNotification;
import pl.net.abakus.eremiza.service.ipc.ServiceConfiguration;

/* JADX INFO: loaded from: classes2.dex */
public class Utils {
    private static final int DEFAULT_BUFFER_SIZE = 4096;
    private static String externalFilesDir;
    private static Paint markerTextPaint;

    public static void setExternalFilesDir(String str) {
        externalFilesDir = str;
    }

    public static double round(double d, int i) {
        return Math.round(d * r0) / Math.pow(10.0d, i);
    }

    public static long copyFile(File file, File file2) throws Throwable {
        BufferedOutputStream bufferedOutputStream;
        BufferedInputStream bufferedInputStream = null;
        try {
            BufferedInputStream bufferedInputStream2 = new BufferedInputStream(new FileInputStream(file));
            try {
                bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file2));
                try {
                    long jCopyStream = copyStream(bufferedInputStream2, bufferedOutputStream);
                    try {
                        bufferedInputStream2.close();
                    } catch (Exception e) {
                        log(e, "Błąd zamykania strumienia wejściowego: ");
                    }
                    try {
                        bufferedOutputStream.close();
                    } catch (Exception e2) {
                        log(e2, "Błąd zamykania strumienia wyjściowego: ");
                    }
                    return jCopyStream;
                } catch (Throwable th) {
                    th = th;
                    bufferedInputStream = bufferedInputStream2;
                    if (bufferedInputStream != null) {
                        try {
                            bufferedInputStream.close();
                        } catch (Exception e3) {
                            log(e3, "Błąd zamykania strumienia wejściowego: ");
                        }
                    }
                    if (bufferedOutputStream != null) {
                        try {
                            bufferedOutputStream.close();
                            throw th;
                        } catch (Exception e4) {
                            log(e4, "Błąd zamykania strumienia wyjściowego: ");
                            throw th;
                        }
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
                bufferedOutputStream = null;
            }
        } catch (Throwable th3) {
            th = th3;
            bufferedOutputStream = null;
        }
    }

    public static long copyStream(InputStream inputStream, OutputStream outputStream) throws IOException {
        return copyStream(inputStream, outputStream, 4096);
    }

    public static long copyStream(InputStream inputStream, OutputStream outputStream, int i) throws IOException {
        byte[] bArr = new byte[i];
        long j = 0;
        while (true) {
            int i2 = inputStream.read(bArr);
            if (-1 != i2) {
                outputStream.write(bArr, 0, i2);
                j += (long) i2;
            } else {
                outputStream.flush();
                return j;
            }
        }
    }

    public static boolean isStringNullOrEmpty(String str) {
        return str == null || "".equals(str);
    }

    public static boolean isStringNullOrEmptyOrWhitespace(String str) {
        return str == null || "".equals(str.trim());
    }

    public static String getEmptyIfNull(Object obj) {
        return obj != null ? obj.toString() : "";
    }

    public static boolean equals(Object obj, Object obj2) {
        if (obj == null && obj2 == null) {
            return true;
        }
        if (obj != null && obj2 == null) {
            return false;
        }
        if (obj != null || obj2 == null) {
            return obj.equals(obj2);
        }
        return false;
    }

    public static boolean equals(String str, String str2) {
        if (isStringNullOrEmpty(str) && isStringNullOrEmpty(str2)) {
            return true;
        }
        if (!isStringNullOrEmpty(str) && isStringNullOrEmpty(str2)) {
            return false;
        }
        if (!isStringNullOrEmpty(str) || isStringNullOrEmpty(str2)) {
            return str.equals(str2);
        }
        return false;
    }

    public static UserNotification createUserNotificationConfig() {
        UserNotification userNotification = new UserNotification();
        userNotification.setSendByNotification(false);
        userNotification.setSendAlarm(true);
        userNotification.setSendAlarmStatus(true);
        userNotification.setSendCcAlarm(true);
        userNotification.setSendCcAlarmStatus(false);
        userNotification.setSendChat(true);
        userNotification.setSendNote(true);
        userNotification.setSendAdmin(true);
        return userNotification;
    }

    public static String createJwtHeader(String str, String str2) {
        try {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("typ", "JWT");
            jsonObject.addProperty("alg", "HS256");
            String strEncodeToString = Base64.encodeToString(jsonObject.toString().getBytes("UTF-8"), 11);
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("iss", "https://terminal.eremiza.abakus.net.pl");
            jsonObject2.addProperty("aud", "https://api.eremiza.abakus.net.pl");
            jsonObject2.addProperty("sub", str);
            jsonObject2.addProperty("exp", Long.valueOf(180 + jCurrentTimeMillis));
            jsonObject2.addProperty("iat", Long.valueOf(jCurrentTimeMillis));
            jsonObject2.addProperty("nbf", Long.valueOf(jCurrentTimeMillis - 60));
            String strEncodeToString2 = Base64.encodeToString(jsonObject2.toString().getBytes("UTF-8"), 11);
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(str2.getBytes("UTF-8"), "HmacSHA256"));
            mac.update((strEncodeToString + "." + strEncodeToString2).getBytes("UTF-8"));
            return strEncodeToString + "." + strEncodeToString2 + "." + Base64.encodeToString(mac.doFinal(), 11);
        } catch (Exception e) {
            log(e, "Błąd tworzenia nagłówka JWT: ");
            return null;
        }
    }

    public static <T> T[] addToArray(T[] tArr, T t) {
        Class<?> componentType;
        T[] tArr2;
        if (tArr != null) {
            componentType = tArr.getClass().getComponentType();
        } else if (t.getClass().getInterfaces().length > 0) {
            componentType = t.getClass().getInterfaces()[0];
        } else {
            componentType = t.getClass();
        }
        if (tArr == null) {
            try {
                tArr2 = (T[]) ((Object[]) Array.newInstance(componentType, 1));
            } catch (Exception e) {
                log(e, "Błąd tworzenia tablicy: ");
                return null;
            }
        } else {
            try {
                Object[] objArr = (Object[]) Array.newInstance(componentType, tArr.length + 1);
                System.arraycopy(tArr, 0, objArr, 1, tArr.length);
                tArr2 = (T[]) objArr;
            } catch (Exception e) {
                log(e, "Błąd rozszerzania tablicy: ");
                return null;
            }
        }
        tArr2[0] = t;
        return tArr2;
    }

    public static <T> T[] concatArrays(T[] tArr, T[]... tArr2) {
        T[] tArr3;
        int length = tArr.length;
        for (T[] tArr4 : tArr2) {
            length += tArr4.length;
        }
        try {
            tArr3 = (T[]) ((Object[]) Arrays.class.getMethod("copyOf", Object[].class, Integer.TYPE).invoke(null, tArr, Integer.valueOf(length)));
        } catch (Exception e) {
            log(e, "Błąd kopiowania tablicy przez refleksję, użyto fallback: ");
            tArr3 = (T[]) ((Object[]) Array.newInstance(tArr.getClass().getComponentType(), length));
            System.arraycopy(tArr, 0, tArr3, 0, tArr.length);
        }
        int length2 = tArr.length;
        for (T[] tArr5 : tArr2) {
            System.arraycopy(tArr5, 0, tArr3, length2, tArr5.length);
            length2 += tArr5.length;
        }
        return tArr3;
    }

    public static String generateSHA(String str) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-1");
            messageDigest.update(str.getBytes("UTF-8"));
            return Base64.encodeToString(messageDigest.digest(), 2);
        } catch (Exception e) {
            log(e);
            return null;
        }
    }

    public static String generateSCrypt(String str) {
        try {
            return Base64.encodeToString(SCrypt.hash(str.getBytes(StandardCharsets.UTF_8), "wW0dF8cY9jZ2qH2qQ5oK0yT6iZ0zQ4fA".getBytes(StandardCharsets.UTF_8), 16384, 8, 1, 64), 2);
        } catch (Exception e) {
            log(e);
            return null;
        }
    }

    /* JADX WARN: Can't wrap try/catch for region: R(11:0|2|29|3|(6:4|(3:6|(2:8|35)(1:36)|9)(1:34)|32|16|20|21)|10|32|16|20|21|(2:(0)|(1:31))) */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String convertStreamToString(java.io.InputStream r4) {
        /*
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            java.io.BufferedReader r1 = new java.io.BufferedReader     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            java.io.InputStreamReader r2 = new java.io.InputStreamReader     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            r2.<init>(r4)     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            r1.<init>(r2)     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
        Lf:
            java.lang.String r2 = r1.readLine()     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            if (r2 == 0) goto L24
            int r3 = r0.length()     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            if (r3 <= 0) goto L20
            java.lang.String r3 = "\n"
            r0.append(r3)     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
        L20:
            r0.append(r2)     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            goto Lf
        L24:
            r1.close()     // Catch: java.lang.Throwable -> L28 java.lang.Exception -> L2a
            goto L2e
        L28:
            r0 = move-exception
            goto L3b
        L2a:
            r1 = move-exception
            log(r1)     // Catch: java.lang.Throwable -> L28
        L2e:
            r4.close()     // Catch: java.lang.Exception -> L32
            goto L36
        L32:
            r4 = move-exception
            r4.printStackTrace()
        L36:
            java.lang.String r4 = r0.toString()
            return r4
        L3b:
            r4.close()     // Catch: java.lang.Exception -> L3f
            goto L43
        L3f:
            r4 = move-exception
            r4.printStackTrace()
        L43:
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.framework.Utils.convertStreamToString(java.io.InputStream):java.lang.String");
    }

    public static Date combineDateAndTime(String str, String str2) throws ParseException {
        return combineDateAndTime(str, str2, new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()), new SimpleDateFormat("HH:mm:ss", Locale.getDefault()));
    }

    public static Date combineDateAndTime(String str, String str2, SimpleDateFormat simpleDateFormat, SimpleDateFormat simpleDateFormat2) throws ParseException {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(simpleDateFormat.parse(str));
        try {
            Calendar calendar2 = Calendar.getInstance();
            calendar2.setTime(simpleDateFormat2.parse(str2));
            calendar.add(11, calendar2.get(11));
            calendar.add(12, calendar2.get(12));
            calendar.add(13, calendar2.get(13));
            calendar.add(14, calendar2.get(14));
        } catch (Exception e) {
            log(e, "Błąd parsowania czasu: ");
        }
        return calendar.getTime();
    }

    public static String coordinatesDoubleToString(double d) {
        DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols();
        if (d == 0.0d) {
            return "00° 00' 00" + decimalFormatSymbols.getDecimalSeparator() + "00\"";
        }
        double d2 = d * 3600.0d;
        int iFloor = (int) Math.floor(d2 / 3600.0d);
        double d3 = d2 - ((double) (iFloor * 3600));
        int iFloor2 = (int) Math.floor(d3 / 60.0d);
        double dRound = round(d3 - ((double) (iFloor2 * 60)), 2);
        if (dRound == 60.0d) {
            dRound = 59.99d;
        }
        return String.format(Locale.getDefault(), "%02d° %02d' %02.2f\"", Integer.valueOf(iFloor), Integer.valueOf(iFloor2), Double.valueOf(dRound));
    }

    public static int calculateDistance(LatLong latLong, LatLong latLong2) {
        double d = latLong.latitude * 0.017453292519943295d;
        double d2 = latLong.longitude * 0.017453292519943295d;
        double d3 = latLong2.latitude * 0.017453292519943295d;
        double d4 = latLong2.longitude * 0.017453292519943295d;
        double dCos = Math.cos(d);
        double dCos2 = Math.cos(d3);
        return (int) (Math.acos((Math.cos(d2) * dCos * dCos2 * Math.cos(d4)) + (dCos * Math.sin(d2) * dCos2 * Math.sin(d4)) + (Math.sin(d) * Math.sin(d3))) * 6378137.0d);
    }

    public static boolean isLocationAccurate(Location location) {
        return location != null && location.getLatitude() != 0.0d && location.getLongitude() != 0.0d && location.hasAccuracy() && location.getAccuracy() < 500.0f && Calendar.getInstance().getTimeInMillis() - location.getTime() < 180000;
    }

    public static Gps locationToGps(Location location) {
        if (location == null) {
            return null;
        }
        Gps gps = new Gps();
        gps.setGpsTime(new Date(location.getTime()));
        gps.setLatitude(location.getLatitude());
        gps.setLongitude(location.getLongitude());
        gps.setSpeed(location.hasSpeed() ? Double.valueOf(((double) location.getSpeed()) * 3.6d) : null);
        gps.setCourse(location.hasBearing() ? Integer.valueOf((int) location.getBearing()) : null);
        gps.setAccuracy(location.hasAccuracy() ? Integer.valueOf((int) location.getAccuracy()) : null);
        return gps;
    }

    public static ServiceConfiguration createConfig(SharedPreferences sharedPreferences, Resources resources, String str, String str2, Long l, Long l2, Long l3, boolean z, boolean z2) {
        ServiceConfiguration serviceConfiguration = new ServiceConfiguration();
        serviceConfiguration.setApiUserLogin(str);
        serviceConfiguration.setApiPasswordHash(str2);
        serviceConfiguration.setUserCcOrgId(l);
        serviceConfiguration.setUserBsisId(l2);
        serviceConfiguration.setUserBsisOuId(l3);
        serviceConfiguration.setCarMode(z);
        serviceConfiguration.setShowDescription(z2);
        String string = sharedPreferences.getString(resources.getString(R.string.API_PATH_SETTING), resources.getString(R.string.DEFAULT_API_PATH));
        if (!string.endsWith("/")) {
            string = string + "/";
        }
        String string2 = sharedPreferences.getString(resources.getString(R.string.FILE_DB_ADDRESS_SETTING), "");
        if (!isStringNullOrEmpty(string2) && !string2.endsWith("/")) {
            string2 = string2 + "/";
        }
        serviceConfiguration.setApiPath(string);
        serviceConfiguration.setFileDbAddress(string2);
        serviceConfiguration.setShowErrors(sharedPreferences.getBoolean(resources.getString(R.string.SHOW_ERRORS_SETTING), false));
        serviceConfiguration.setLocalize(sharedPreferences.getBoolean(resources.getString(R.string.LOCALIZE_SETTING), true));
        serviceConfiguration.setLocalizeInterval(sharedPreferences.getInt(resources.getString(R.string.LOCALIZE_INTERVAL_SETTING), 1));
        serviceConfiguration.setShowAlarmDialog(sharedPreferences.getBoolean(resources.getString(R.string.SHOW_ALARM_DIALOG_SETTING), true));
        serviceConfiguration.setCarAutoNavigate(sharedPreferences.getBoolean(resources.getString(R.string.CAR_AUTO_NAVIGATE_SETTING), true));
        return serviceConfiguration;
    }

    public static void changeButtonColor(Button button, Integer num) {
        Drawable drawableMutate = button.getBackground().mutate();
        if (num != null) {
            drawableMutate.setColorFilter(new PorterDuffColorFilter(num.intValue(), PorterDuff.Mode.SRC_ATOP));
        } else {
            drawableMutate.clearColorFilter();
        }
    }

    public static void log(Throwable th) {
        log(th, (String) null);
    }

    public static void log(Throwable th, String str) {
        if (str == null) {
            str = "";
        }
        StringWriter stringWriter = new StringWriter();
        th.printStackTrace(new PrintWriter(stringWriter));
        String str2 = (str + (isStringNullOrEmpty(str) ? "" : "\n")) + stringWriter.toString();
        th.printStackTrace();
        log(str2, true);
    }

    public static void log(String str) {
        log(str, false);
    }

    private static void log(String str, boolean z) {
        try {
            String str2 = z ? "[ - " + Calendar.getInstance().getTime().toString() + "] " + str + "\n" : "[ + " + Calendar.getInstance().getTime().toString() + "] " + str + "\n";
            File file = new File(getLogFilePath("txt"));
            if (file.length() > Constants.MAX_LOG_FILE_SIZE) {
                File file2 = new File(getLogFilePath("old"));
                if (file2.exists()) {
                    file2.delete();
                }
                file.renameTo(file2);
            }
            BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(file, true));
            try {
                bufferedOutputStream.write(str2.getBytes());
                bufferedOutputStream.flush();
                try {
                    bufferedOutputStream.close();
                } catch (Exception e) {
                    log("Błąd zamykania pliku logu: " + e);
                }
            } finally {
            }
        } catch (Exception e2) {
            log("Błąd zapisu do pliku logu: " + e2);
        }
    }

    public static String getMainFilepath() {
        String str = externalFilesDir;
        return str.endsWith("/") ? str : str + "/";
    }

    public static String getLogFilePath(String str) {
        try {
            String str2 = getMainFilepath() + "log/";
            File file = new File(str2);
            if (!file.exists()) {
                file.mkdirs();
            }
            return str2 + "eRemiza_exception_log." + str;
        } catch (Exception e) {
            log(e, "Błąd tworzenia ścieżki pliku logu: ");
            return null;
        }
    }

    public static void showDialogGpsDisabled(final Fragment fragment, final int i) {
        AlertDialog.Builder builder = new AlertDialog.Builder(fragment.getActivity());
        builder.setTitle(R.string.error_gps_disabled).setMessage(R.string.query_gps_disabled).setCancelable(false).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).setPositiveButton(R.string.system_settings, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.framework.Utils.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                fragment.startActivityForResult(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"), i);
            }
        });
        builder.show();
    }

    public static String removeCharAt(String str, int i) {
        StringBuilder sb = new StringBuilder(str.length() - 1);
        sb.append(str.substring(0, i)).append(str.substring(i + 1));
        return sb.toString();
    }

    public static String replaceCharAt(String str, int i, char c) {
        StringBuilder sb = new StringBuilder(str.length());
        sb.append(str.substring(0, i)).append(c).append(str.substring(i + 1));
        return sb.toString();
    }

    public static String insertCharAt(String str, int i, char c) {
        StringBuilder sb = new StringBuilder(str.length() + 1);
        if (i > str.length()) {
            sb.append(str.substring(0, str.length())).append(c);
        } else {
            sb.append(str.substring(0, i)).append(c).append(str.substring(i));
        }
        return sb.toString();
    }

    public static boolean isUrlCorrect(String str) {
        return str != null && str.matches("^(?:(?:https?|ftp)://)(?:\\S+(?::\\S*)?@)?(?:(?:[1-9]\\d?|1\\d\\d|2[01]\\d|22[0-3])(?:\\.(?:1?\\d{1,2}|2[0-4]\\d|25[0-5])){2}(?:\\.(?:[1-9]\\d?|1\\d\\d|2[0-4]\\d|25[0-4]))|(?:(?:[a-z\\u00a1-\\uffff0-9]+-?)*[a-z\\u00a1-\\uffff0-9]+)(?:\\.(?:[a-z\\u00a1-\\uffff0-9]+-?)*[a-z\\u00a1-\\uffff0-9]+)*(?:\\.(?:[a-z\\u00a1-\\uffff]{2,})))(?::\\d{2,5})?(?:/[^\\s]*)?$");
    }

    public static boolean isEmailCorrect(String str) {
        return str != null && str.matches("(?:[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*|\"(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21\\x23-\\x5b\\x5d-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])*\")@(?:(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+[a-z0-9](?:[a-z0-9-]*[a-z0-9])?|\\[(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?|[a-z0-9-]*[a-z0-9]:(?:[\\x01-\\x08\\x0b\\x0c\\x0e-\\x1f\\x21-\\x5a\\x53-\\x7f]|\\\\[\\x01-\\x09\\x0b\\x0c\\x0e-\\x7f])+)\\])");
    }

    public static boolean isTablet(DisplayMetrics displayMetrics) {
        return Math.min(((float) displayMetrics.heightPixels) / displayMetrics.density, ((float) displayMetrics.widthPixels) / displayMetrics.density) >= 550.0f;
    }

    public static TileCache createTileCache(Context context, String str, int i, float f, double d) {
        int iRound = Math.round(AndroidUtil.getMinimumCacheSize(context, i, d, f));
        InMemoryTileCache inMemoryTileCache = new InMemoryTileCache(iRound);
        File externalCacheDir = context.getExternalCacheDir();
        if (externalCacheDir != null) {
            String str2 = externalCacheDir.getAbsolutePath() + File.separator + str;
            File file = new File(str2);
            if (file.exists() || file.mkdir()) {
                int iEstimateSizeOfFileSystemCache = AndroidUtil.estimateSizeOfFileSystemCache(str2, iRound, i);
                if (file.canWrite() && iEstimateSizeOfFileSystemCache > 0) {
                    try {
                        return new SynchronizedTwoLevelTileCache(inMemoryTileCache, new FileSystemTileCache(iEstimateSizeOfFileSystemCache, file, AndroidGraphicFactory.INSTANCE));
                    } catch (Exception e) {
                        log(e);
                    }
                }
            }
        }
        return inMemoryTileCache;
    }

    public static AlertDialog showDialogAbout(final Context context, final HttpFileUploadResponse httpFileUploadResponse) {
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(context, R.style.AppTheme_Dialog);
        View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_about, new LinearLayout(contextThemeWrapper));
        AlertDialog.Builder builder = new AlertDialog.Builder(contextThemeWrapper);
        builder.setView(viewInflate);
        ((TextView) viewInflate.findViewById(R.id.textViewMail)).setMovementMethod(LinkMovementMethod.getInstance());
        TextView textView = (TextView) viewInflate.findViewById(R.id.textViewVersion);
        try {
            textView.setText(context.getString(R.string.app_name) + "\nWersja " + context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName);
        } catch (Exception unused) {
            textView.setVisibility(8);
        }
        ImageView imageView = (ImageView) viewInflate.findViewById(R.id.imageViewAbakusLogo);
        if (isTablet(context.getResources().getDisplayMetrics())) {
            imageView.getLayoutParams().height *= 2;
            imageView.getLayoutParams().width *= 2;
        }
        if (httpFileUploadResponse != null) {
            imageView.setOnLongClickListener(new View.OnLongClickListener() { // from class: pl.net.abakus.eremiza.framework.Utils.2
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    String string;
                    File file = new File(Utils.getLogFilePath("txt"));
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yy-HH-mm-ss", Locale.getDefault());
                    if (Operations.getInstance().getCurrentUser() != null) {
                        string = Long.toString(Operations.getInstance().getCurrentUser().getId());
                    } else {
                        User currentUser = new DatabaseAdapter(context).getCurrentUser();
                        if (currentUser == null) {
                            string = EnvironmentCompat.MEDIA_UNKNOWN;
                        } else {
                            string = Long.toString(currentUser.getId());
                        }
                    }
                    String str = "eRemiza_" + string + "_" + simpleDateFormat.format(Calendar.getInstance().getTime()) + ".log";
                    if (file.exists() && file.isFile() && file.length() > 0) {
                        new Thread(new HttpFileUpload(Constants.LOG_SERVER_URL, file, str, "terminalst", "uzY78K35roqw0mt", httpFileUploadResponse)).start();
                        return true;
                    }
                    Toast.makeText(context, "Hurra! Brak logu błędów do przesłania!", 0).show();
                    return true;
                }
            });
        }
        return builder.setPositiveButton(R.string.ok, (DialogInterface.OnClickListener) null).show();
    }

    public static boolean isLandscape(Activity activity) {
        return isLandscape(activity, activity.getWindowManager());
    }

    public static boolean isLandscape(Context context, WindowManager windowManager) {
        int screenOrientation = getScreenOrientation(context, windowManager);
        return screenOrientation == 0 || screenOrientation == 11 || screenOrientation == 8 || screenOrientation == 6;
    }

    public static int getScreenOrientation(Activity activity) {
        return getScreenOrientation(activity, activity.getWindowManager());
    }

    public static int getScreenOrientation(Context context, WindowManager windowManager) {
        int rotation = windowManager.getDefaultDisplay().getRotation();
        int i = context.getResources().getConfiguration().orientation;
        if (i == 1) {
            return (rotation == 0 || rotation == 3) ? 1 : 9;
        }
        if (i == 2) {
            return (rotation == 0 || rotation == 1) ? 0 : 8;
        }
        return -1;
    }

    public static Bitmap rotateBitmap(Resources resources, int i, int i2) {
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(resources, i2);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmapDecodeResource.getWidth(), bitmapDecodeResource.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Matrix matrix = new Matrix();
        matrix.setRotate(i, canvas.getWidth() / 2, canvas.getHeight() / 2);
        canvas.drawBitmap(bitmapDecodeResource, matrix, null);
        return bitmapCreateBitmap;
    }

    private static Paint getMarkerTextPaint(Resources resources) {
        if (markerTextPaint == null) {
            Paint paint = new Paint();
            markerTextPaint = paint;
            paint.setColor(-1);
            markerTextPaint.setStyle(Paint.Style.FILL);
            markerTextPaint.setTextSize(resources.getDimension(R.dimen.marker_text_size));
            markerTextPaint.setFakeBoldText(true);
            markerTextPaint.setAntiAlias(true);
            markerTextPaint.setShadowLayer(2.0f, 0.0f, 0.0f, -1);
        }
        return markerTextPaint;
    }

    public static Drawable getMarkerIcon(Resources resources, Integer num, int i, String str) {
        Bitmap bitmapCreateBitmap;
        Paint markerTextPaint2 = getMarkerTextPaint(resources);
        Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(resources, i);
        if (num != null) {
            Bitmap bitmapRotateBitmap = rotateBitmap(resources, num.intValue(), R.drawable.marker_arrow);
            bitmapCreateBitmap = Bitmap.createBitmap(bitmapRotateBitmap.getWidth(), bitmapRotateBitmap.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmapCreateBitmap);
            canvas.drawBitmap(bitmapDecodeResource, (bitmapRotateBitmap.getWidth() - bitmapDecodeResource.getWidth()) / 2.0f, (bitmapRotateBitmap.getHeight() - bitmapDecodeResource.getHeight()) / 2.0f, (Paint) null);
            canvas.drawBitmap(bitmapRotateBitmap, 0.0f, 0.0f, (Paint) null);
            if (str != null) {
                Rect rect = new Rect();
                markerTextPaint2.getTextBounds(str, 0, str.length(), rect);
                canvas.drawText(str, (bitmapRotateBitmap.getWidth() / 2.0f) - rect.exactCenterX(), (bitmapRotateBitmap.getHeight() / 2.0f) - rect.exactCenterY(), markerTextPaint2);
            }
        } else {
            bitmapCreateBitmap = Bitmap.createBitmap(bitmapDecodeResource.getWidth(), bitmapDecodeResource.getHeight(), Bitmap.Config.ARGB_8888);
            Canvas canvas2 = new Canvas(bitmapCreateBitmap);
            canvas2.drawBitmap(bitmapDecodeResource, 0.0f, 0.0f, (Paint) null);
            if (str != null) {
                Rect rect2 = new Rect();
                markerTextPaint2.getTextBounds(str, 0, str.length(), rect2);
                canvas2.drawText(str, (bitmapDecodeResource.getWidth() / 2.0f) - rect2.exactCenterX(), (bitmapDecodeResource.getHeight() / 2.0f) - rect2.exactCenterY(), markerTextPaint2);
            }
        }
        return new BitmapDrawable(resources, bitmapCreateBitmap);
    }

    public static boolean isAutomapaRunning(Context context) {
        Field declaredField;
        try {
            ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
            try {
                declaredField = ActivityManager.RunningAppProcessInfo.class.getDeclaredField("flags");
            } catch (Exception unused) {
                declaredField = null;
            }
            if (declaredField != null) {
                for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : activityManager.getRunningAppProcesses()) {
                    if (runningAppProcessInfo.processName.startsWith("pl.aqurat.automapa")) {
                        return declaredField.getInt(runningAppProcessInfo) > 0;
                    }
                }
            }
        } catch (Exception e) {
            log(e);
        }
        return false;
    }

    public static boolean isGoogleMapsRunning(Context context) {
        Field declaredField;
        try {
            ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
            try {
                declaredField = ActivityManager.RunningAppProcessInfo.class.getDeclaredField("flags");
            } catch (Exception unused) {
                declaredField = null;
            }
            if (declaredField != null) {
                for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : activityManager.getRunningAppProcesses()) {
                    if (runningAppProcessInfo.processName.startsWith("com.google.android.apps.maps")) {
                        return declaredField.getInt(runningAppProcessInfo) > 0;
                    }
                }
            }
        } catch (Exception e) {
            log(e);
        }
        return false;
    }

    public static String getNewImagePath() {
        File file = new File(getMainFilepath() + "images/");
        if (!file.exists()) {
            file.mkdirs();
            try {
                new File(file.getPath() + File.separator + ".nomedia").createNewFile();
            } catch (Exception e) {
                log(e);
            }
        }
        return file.getPath() + File.separator + getNewImageName();
    }

    public static String getNewImageName() {
        return Operations.getInstance().getCurrentUser().getId() + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Calendar.getInstance().getTime()) + ".jpg";
    }

    public static File getGpxDirPath() {
        File file = new File(getMainFilepath() + "tracks/");
        if (!file.exists()) {
            file.mkdirs();
        }
        return file;
    }

    public static String getNewGpxPath() {
        return getGpxDirPath().getPath() + File.separator + new SimpleDateFormat("dd-MM-yyyy_HH-mm-ss", Locale.getDefault()).format(Calendar.getInstance().getTime()) + ".gpx";
    }

    public static ArrayList<GeoPos> convertGpxDocument(GPXDocument gPXDocument) {
        if (gPXDocument == null || gPXDocument.getTracks() == null) {
            return null;
        }
        ArrayList<GeoPos> arrayList = new ArrayList<>();
        Iterator<GPXTrack> it = gPXDocument.getTracks().iterator();
        while (it.hasNext()) {
            Iterator<GPXSegment> it2 = it.next().getSegments().iterator();
            while (it2.hasNext()) {
                for (GPXTrackPoint gPXTrackPoint : it2.next().getTrackPoints()) {
                    arrayList.add(new GeoPos(gPXTrackPoint.getLatitude().floatValue(), gPXTrackPoint.getLongitude().floatValue()));
                }
            }
        }
        return arrayList;
    }

    public static boolean canDrawOverlays(Context context) {
        if (Settings.canDrawOverlays(context)) {
            return true;
        }
        AppOpsManager appOpsManager = (AppOpsManager) context.getSystemService("appops");
        if (appOpsManager != null) {
            try {
                if (appOpsManager.checkOp("android:system_alert_window", Binder.getCallingUid(), context.getPackageName()) == 0) {
                    return true;
                }
            } catch (Exception e) {
                log(e, "Błąd sprawdzania uprawnień overlays: ");
            }
        }
        return false;
    }

    public static void checkNotificationChannels(NotificationManager notificationManager) {
        if (Build.VERSION.SDK_INT >= 26) {
            if (notificationManager.getNotificationChannel("alarm") != null) {
                notificationManager.deleteNotificationChannel("alarm");
            }
            if (notificationManager.getNotificationChannel(Constants.COMBAT_TEST_NOTIFICATION_CHANNEL_OLD) != null) {
                notificationManager.deleteNotificationChannel(Constants.COMBAT_TEST_NOTIFICATION_CHANNEL_OLD);
            }
            if (notificationManager.getNotificationChannel("chat_message") != null) {
                notificationManager.deleteNotificationChannel("chat_message");
            }
            if (notificationManager.getNotificationChannel(Constants.ALARM_STATUS_NOTIFICATION_CHANNEL_OLD) != null) {
                notificationManager.deleteNotificationChannel(Constants.ALARM_STATUS_NOTIFICATION_CHANNEL_OLD);
            }
            if (notificationManager.getNotificationChannel(Constants.ALARM_NOTIFICATION_CHANNEL) == null) {
                AudioAttributes audioAttributesBuild = new AudioAttributes.Builder().setContentType(4).setUsage(4).build();
                NotificationChannel notificationChannel = new NotificationChannel(Constants.ALARM_NOTIFICATION_CHANNEL, "Alarmy", 4);
                notificationChannel.setShowBadge(false);
                notificationChannel.enableLights(true);
                notificationChannel.enableVibration(true);
                notificationChannel.setSound(Uri.parse("android.resource://pl.net.abakus.eremiza/raw/alarm"), audioAttributesBuild);
                notificationChannel.setLockscreenVisibility(1);
                notificationManager.createNotificationChannel(notificationChannel);
            }
            if (notificationManager.getNotificationChannel(Constants.CC_ALARM_NOTIFICATION_CHANNEL) == null) {
                NotificationChannel notificationChannel2 = new NotificationChannel(Constants.CC_ALARM_NOTIFICATION_CHANNEL, "Alarmy z innej jednostki", 3);
                notificationChannel2.setShowBadge(false);
                notificationChannel2.enableLights(true);
                notificationChannel2.enableVibration(true);
                notificationChannel2.setLockscreenVisibility(1);
                notificationManager.createNotificationChannel(notificationChannel2);
            }
            if (notificationManager.getNotificationChannel(Constants.COMBAT_TEST_NOTIFICATION_CHANNEL) == null) {
                AudioAttributes audioAttributesBuild2 = new AudioAttributes.Builder().setContentType(4).setUsage(4).build();
                NotificationChannel notificationChannel3 = new NotificationChannel(Constants.COMBAT_TEST_NOTIFICATION_CHANNEL, "Testy gotowości", 4);
                notificationChannel3.setShowBadge(false);
                notificationChannel3.enableLights(true);
                notificationChannel3.enableVibration(true);
                notificationChannel3.setSound(Uri.parse("android.resource://pl.net.abakus.eremiza/raw/alarm"), audioAttributesBuild2);
                notificationChannel3.setLockscreenVisibility(1);
                notificationManager.createNotificationChannel(notificationChannel3);
            }
            if (notificationManager.getNotificationChannel(Constants.CHAT_MESSAGE_NOTIFICATION_CHANNEL) == null) {
                AudioAttributes audioAttributesBuild3 = new AudioAttributes.Builder().setContentType(4).setUsage(5).build();
                NotificationChannel notificationChannel4 = new NotificationChannel(Constants.CHAT_MESSAGE_NOTIFICATION_CHANNEL, "Czat", 3);
                notificationChannel4.setShowBadge(false);
                notificationChannel4.enableLights(true);
                notificationChannel4.enableVibration(true);
                notificationChannel4.setSound(Uri.parse("android.resource://pl.net.abakus.eremiza/raw/chat_message"), audioAttributesBuild3);
                notificationChannel4.setLockscreenVisibility(1);
                notificationManager.createNotificationChannel(notificationChannel4);
            }
            if (notificationManager.getNotificationChannel(Constants.ALARM_STATUS_NOTIFICATION_CHANNEL) == null) {
                AudioAttributes audioAttributesBuild4 = new AudioAttributes.Builder().setContentType(4).setUsage(5).build();
                NotificationChannel notificationChannel5 = new NotificationChannel(Constants.ALARM_STATUS_NOTIFICATION_CHANNEL, "Potwierdzenia udziału", 1);
                notificationChannel5.setShowBadge(false);
                notificationChannel5.enableLights(true);
                notificationChannel5.enableVibration(true);
                notificationChannel5.setSound(Uri.parse("android.resource://pl.net.abakus.eremiza/raw/status"), audioAttributesBuild4);
                notificationChannel5.setLockscreenVisibility(1);
                notificationManager.createNotificationChannel(notificationChannel5);
            }
            if (notificationManager.getNotificationChannel(Constants.OTHER_NOTIFICATION_CHANNEL) == null) {
                NotificationChannel notificationChannel6 = new NotificationChannel(Constants.OTHER_NOTIFICATION_CHANNEL, "Inne", 3);
                notificationChannel6.setShowBadge(false);
                notificationChannel6.enableLights(true);
                notificationChannel6.enableVibration(true);
                notificationChannel6.setLockscreenVisibility(1);
                notificationManager.createNotificationChannel(notificationChannel6);
            }
            if (notificationManager.getNotificationChannel("service") == null) {
                NotificationChannel notificationChannel7 = new NotificationChannel("service", "Usługa w tle", 2);
                notificationChannel7.setShowBadge(false);
                notificationChannel7.setSound(null, null);
                notificationChannel7.setLockscreenVisibility(1);
                notificationManager.createNotificationChannel(notificationChannel7);
            }
        }
    }

    public static void copyExif(ExifInterface exifInterface, ExifInterface exifInterface2) {
        if (exifInterface.getAttribute(ExifInterface.TAG_DATETIME) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_DATETIME, exifInterface.getAttribute(ExifInterface.TAG_DATETIME));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_FLASH) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_FLASH, exifInterface.getAttribute(ExifInterface.TAG_FLASH));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_FOCAL_LENGTH) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_FOCAL_LENGTH, exifInterface.getAttribute(ExifInterface.TAG_FOCAL_LENGTH));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_GPS_DATESTAMP) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_GPS_DATESTAMP, exifInterface.getAttribute(ExifInterface.TAG_GPS_DATESTAMP));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_GPS_LATITUDE) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_GPS_LATITUDE, exifInterface.getAttribute(ExifInterface.TAG_GPS_LATITUDE));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, exifInterface.getAttribute(ExifInterface.TAG_GPS_LATITUDE_REF));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_GPS_LONGITUDE) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_GPS_LONGITUDE, exifInterface.getAttribute(ExifInterface.TAG_GPS_LONGITUDE));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF, exifInterface.getAttribute(ExifInterface.TAG_GPS_LONGITUDE_REF));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_GPS_PROCESSING_METHOD) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_GPS_PROCESSING_METHOD, exifInterface.getAttribute(ExifInterface.TAG_GPS_PROCESSING_METHOD));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_GPS_TIMESTAMP) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_GPS_TIMESTAMP, exifInterface.getAttribute(ExifInterface.TAG_GPS_TIMESTAMP));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_MAKE) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_MAKE, exifInterface.getAttribute(ExifInterface.TAG_MAKE));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_MODEL) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_MODEL, exifInterface.getAttribute(ExifInterface.TAG_MODEL));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_ORIENTATION) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_ORIENTATION, exifInterface.getAttribute(ExifInterface.TAG_ORIENTATION));
        }
        if (exifInterface.getAttribute(ExifInterface.TAG_WHITE_BALANCE) != null) {
            exifInterface2.setAttribute(ExifInterface.TAG_WHITE_BALANCE, exifInterface.getAttribute(ExifInterface.TAG_WHITE_BALANCE));
        }
    }

    public static String getRealPathFromURI(Uri uri, Context context) {
        Uri uri2 = null;
        if (DocumentsContract.isDocumentUri(context, uri)) {
            if ("com.android.externalstorage.documents".equals(uri.getAuthority())) {
                String[] strArrSplit = DocumentsContract.getDocumentId(uri).split(":");
                if ("primary".equalsIgnoreCase(strArrSplit[0])) {
                    return Environment.getExternalStorageDirectory() + "/" + strArrSplit[1];
                }
            } else {
                if ("com.android.providers.downloads.documents".equals(uri.getAuthority())) {
                    return getDataColumn(context, ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), Long.valueOf(DocumentsContract.getDocumentId(uri)).longValue()), null, null);
                }
                if ("com.android.providers.media.documents".equals(uri.getAuthority())) {
                    String[] strArrSplit2 = DocumentsContract.getDocumentId(uri).split(":");
                    String str = strArrSplit2[0];
                    if ("image".equals(str)) {
                        uri2 = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                    } else if ("video".equals(str)) {
                        uri2 = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                    } else if ("audio".equals(str)) {
                        uri2 = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                    }
                    return getDataColumn(context, uri2, "_id=?", new String[]{strArrSplit2[1]});
                }
            }
        } else {
            if ("content".equalsIgnoreCase(uri.getScheme())) {
                if ("com.google.android.apps.photos.content".equals(uri.getAuthority())) {
                    return uri.getLastPathSegment();
                }
                return getDataColumn(context, uri, null, null);
            }
            if ("file".equalsIgnoreCase(uri.getScheme())) {
                return uri.getPath();
            }
        }
        return null;
    }

    private static String getDataColumn(Context context, Uri uri, String str, String[] strArr) throws Throwable {
        Throwable th;
        Cursor cursor = null;
        try {
            Cursor cursorQuery = context.getContentResolver().query(uri, new String[]{"_data"}, str, strArr, null);
            if (cursorQuery != null) {
                try {
                    if (cursorQuery.moveToFirst()) {
                        String string = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("_data"));
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return string;
                    }
                } catch (Throwable th2) {
                    th = th2;
                    cursor = cursorQuery;
                    if (cursor != null) {
                        cursor.close();
                        throw th;
                    }
                    throw th;
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            return null;
        } catch (Throwable th3) {
            th = th3;
        }
    }
}
