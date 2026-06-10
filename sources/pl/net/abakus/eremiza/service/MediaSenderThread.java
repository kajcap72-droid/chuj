package pl.net.abakus.eremiza.service;

import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.RemoteCallbackList;
import androidx.core.app.NotificationCompat;
import androidx.core.view.accessibility.AccessibilityEventCompat;
import androidx.exifinterface.media.ExifInterface;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.LinkedBlockingQueue;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.UploadingMediaListActivity;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Datagram;
import pl.net.abakus.eremiza.framework.HttpConnection;
import pl.net.abakus.eremiza.framework.NetworkException;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.MediaEntry;
import pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback;

/* JADX INFO: loaded from: classes2.dex */
public class MediaSenderThread implements Runnable {
    private RemoteCallbackList<ITerminalServiceCallback> callbackList;
    private volatile boolean cancelPendingMedia;
    private SimpleDateFormat fileSdf = new SimpleDateFormat("dd-MM-yy-HH-mm-ss", Locale.getDefault());
    private LinkedBlockingQueue<MediaEntry> mediaQueue;
    private Thread mediaSenderThread;
    private TerminalService service;
    private volatile boolean shouldStop;
    private boolean uploadingNotificationShown;

    public MediaSenderThread(TerminalService terminalService, LinkedBlockingQueue<MediaEntry> linkedBlockingQueue, RemoteCallbackList<ITerminalServiceCallback> remoteCallbackList) {
        this.service = terminalService;
        this.mediaQueue = linkedBlockingQueue;
        this.callbackList = remoteCallbackList;
    }

    public void start() {
        this.shouldStop = false;
        Thread thread = new Thread(this);
        this.mediaSenderThread = thread;
        thread.start();
    }

    public void close() {
        this.shouldStop = true;
        Thread thread = this.mediaSenderThread;
        if (thread != null) {
            try {
                thread.join(1000L);
            } catch (Exception e) {
                Utils.log(e, "Błąd w MediaSenderThread: ");
            }
            this.mediaSenderThread.interrupt();
            this.mediaSenderThread = null;
        }
    }

    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Can't find top splitter block for handler:B:98:0x0005
        	at jadx.core.utils.BlockUtils.getTopSplitterForHandler(BlockUtils.java:1182)
        	at jadx.core.dex.visitors.regions.maker.ExcHandlersRegionMaker.collectHandlerRegions(ExcHandlersRegionMaker.java:53)
        	at jadx.core.dex.visitors.regions.maker.ExcHandlersRegionMaker.process(ExcHandlersRegionMaker.java:38)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:27)
        */
    @Override // java.lang.Runnable
    public void run() {
        /*
            Method dump skipped, instruction units count: 357
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.service.MediaSenderThread.run():void");
    }

    public void cancelPendingMedia() {
        this.cancelPendingMedia = true;
        this.service.getNotificationManager().cancel(2);
        this.uploadingNotificationShown = false;
    }

    public void setMediaCancelled(MediaEntry mediaEntry) {
        mediaEntry.setCancelled(true);
        new DatabaseAdapter(this.service).saveMediaEntry(mediaEntry);
        try {
            new File(mediaEntry.getFilePath()).delete();
        } catch (Exception e) {
            Utils.log(e, "Błąd w MediaSenderThread: ");
        }
    }

    private boolean sendDataToFileDB(MediaEntry mediaEntry) throws Exception {
        File file = new File(mediaEntry.getFilePath());
        File scaledMediaFile = getScaledMediaFile(mediaEntry.getFilePath(), mediaEntry.getContentType());
        boolean z = true;
        if (scaledMediaFile.exists() && scaledMediaFile.canRead() && scaledMediaFile.length() > 0) {
            String str = (this.service.getConfig().getFileDbAddress() + "UploadFile?fileName=" + file.getName()) + "&forbidSave=true&fileDT=" + this.fileSdf.format(mediaEntry.getAquireTime());
            if (mediaEntry.getLatitude() != null && mediaEntry.getLongitude() != null) {
                str = (str + "&lat=" + mediaEntry.getLatitude().toString()) + "&lon=" + mediaEntry.getLongitude().toString();
            }
            HttpConnection httpConnection = new HttpConnection();
            try {
                httpConnection.open(str, HttpConnection.RequestMethod.PUT, 60000);
                httpConnection.setHeader("Content-Type", mediaEntry.getContentType());
                httpConnection.setHeader("Token", mediaEntry.getTokenBase64());
                if (!httpConnection.send(scaledMediaFile)) {
                    if (httpConnection.getResponseCode() == 403) {
                        mediaEntry.setTokenBase64(null);
                        mediaEntry.setTokenTime(null);
                        new DatabaseAdapter(this.service).saveMediaEntry(mediaEntry);
                        throw new Exception("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse());
                    }
                    throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
                }
                if (Utils.isStringNullOrEmptyOrWhitespace(httpConnection.getResponse())) {
                    throw new Exception("Empty response from FileDB server!");
                }
                mediaEntry.setSentToFileDB(true);
                mediaEntry.setFileDbLink(httpConnection.getResponse());
            } finally {
                httpConnection.close();
            }
        } else {
            mediaEntry.setCancelled(true);
            this.service.showExceptionToUser(null, "Błąd przesyłania multimediów", true);
            z = false;
        }
        new DatabaseAdapter(this.service).saveMediaEntry(mediaEntry);
        try {
            if (file.exists() && !file.equals(scaledMediaFile)) {
                file.delete();
            }
            scaledMediaFile.delete();
            return z;
        } catch (Exception e) {
            Utils.log(e, "Błąd w MediaSenderThread: ");
            return z;
        }
    }

    private void setUploadToken(MediaEntry mediaEntry) throws Exception {
        HttpConnection httpConnection = new HttpConnection();
        try {
            httpConnection.open(this.service.getConfig().getApiPath() + "Terminal/GetFileDbToken", HttpConnection.RequestMethod.GET);
            httpConnection.setHeader("Content-Type", "application/xml");
            httpConnection.setHeader("JWT", Utils.createJwtHeader(this.service.getConfig().getApiUserLogin(), this.service.getConfig().getApiPasswordHash()));
            if (!httpConnection.execute()) {
                throw new NetworkException("Status code = " + httpConnection.getResponseCode() + ". " + httpConnection.getResponse(), httpConnection.getResponseCode());
            }
            if (Utils.isStringNullOrEmpty(httpConnection.getResponse())) {
                throw new Exception("Serwer API nie zwrócił tokena autoryzacyjnego");
            }
            mediaEntry.setTokenBase64(httpConnection.getResponse());
            mediaEntry.setTokenTime(Calendar.getInstance().getTime());
            new DatabaseAdapter(this.service).saveMediaEntry(mediaEntry);
        } finally {
            httpConnection.close();
        }
    }

    private void sendDataToApi(MediaEntry mediaEntry) throws Exception {
        this.service.sendDatagramToApiSync(new Datagram(HttpConnection.RequestMethod.PUT, this.service.getConfig().getApiPath() + "Terminal/CreateMedia", mediaEntry, "Pomyślnie wysłano zdjęcie", "Błąd wysyłania zdjęcia: "));
        mediaEntry.setSentToApi(true);
        new DatabaseAdapter(this.service).saveMediaEntry(mediaEntry);
    }

    private File getScaledMediaFile(String str, String str2) {
        File file = new File(str);
        return (file.exists() && file.canRead() && file.length() > 0 && Constants.CONTENT_TYPE_IMAGE.equals(str2)) ? scaleImage(str, Boolean.valueOf(Connectivity.isConnectedFast(this.service))) : file;
    }

    private File scaleImage(String str, Boolean bool) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(str, options);
        int i = options.outWidth;
        int i2 = options.outHeight;
        if (i > 0 && i2 > 0) {
            double dMax = Math.max(i, i2);
            double d = bool.booleanValue() ? 1920.0d : 1024.0d;
            if (dMax > d) {
                Bitmap bitmapCreateScaledBitmap = null;
                try {
                    System.gc();
                    double d2 = dMax / d;
                    options.inJustDecodeBounds = false;
                    options.inSampleSize = (int) Math.floor(d2);
                    options.inPurgeable = true;
                    Bitmap bitmapDecodeFile = BitmapFactory.decodeFile(str, options);
                    bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmapDecodeFile, (int) (((double) i) / d2), (int) (((double) i2) / d2), true);
                    String str2 = str.substring(0, str.lastIndexOf(".")) + "_scaled.jpg";
                    BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(str2, false));
                    try {
                        bitmapCreateScaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, bufferedOutputStream);
                        bufferedOutputStream.flush();
                        bitmapDecodeFile.recycle();
                        System.gc();
                        try {
                            ExifInterface exifInterface = new ExifInterface(str2);
                            Utils.copyExif(new ExifInterface(str), exifInterface);
                            exifInterface.setAttribute(ExifInterface.TAG_IMAGE_LENGTH, Integer.toString(bitmapCreateScaledBitmap.getHeight()));
                            exifInterface.setAttribute(ExifInterface.TAG_IMAGE_WIDTH, Integer.toString(bitmapCreateScaledBitmap.getWidth()));
                            exifInterface.saveAttributes();
                        } catch (Exception e) {
                            Utils.log(e, "Błąd zapisu EXIF multimediów: ");
                        }
                        return new File(str2);
                    } finally {
                        try {
                            bufferedOutputStream.close();
                        } catch (Exception e2) {
                            Utils.log(e2, "Błąd w MediaSenderThread: ");
                        }
                    }
                } catch (Throwable th) {
                    try {
                        Utils.log(th, "Błąd skalowania multimediów: ");
                        if (bitmapCreateScaledBitmap != null) {
                            bitmapCreateScaledBitmap.recycle();
                        }
                        System.gc();
                    } finally {
                        if (bitmapCreateScaledBitmap != null) {
                            bitmapCreateScaledBitmap.recycle();
                        }
                        System.gc();
                    }
                }
            }
        }
        return new File(str);
    }

    private void handleMediaEntryProcessed(MediaEntry mediaEntry) {
        if (!this.uploadingNotificationShown) {
            Intent intent = new Intent(this.service.getApplicationContext(), (Class<?>) UploadingMediaListActivity.class);
            intent.setFlags(AccessibilityEventCompat.TYPE_VIEW_TARGETED_BY_SCROLL);
            intent.putExtra("media", mediaEntry);
            this.service.getNotificationManager().notify(2, new NotificationCompat.Builder(this.service.getApplicationContext(), "service").setTicker("Trwa wysyłanie multimediów").setContentTitle("Trwa wysyłanie multimediów").setContentText("Kliknij aby zobaczyć status").setPriority(-1).setSmallIcon(R.drawable.upload).setContentIntent(PendingIntent.getActivity(this.service.getApplicationContext(), (int) (Calendar.getInstance().getTimeInMillis() / 1000), intent, 201326592)).build());
            this.uploadingNotificationShown = true;
        }
        synchronized (this.service.getBroadcastSync()) {
            int iBeginBroadcast = this.callbackList.beginBroadcast();
            for (int i = 0; i < iBeginBroadcast; i++) {
                try {
                    ((ITerminalServiceCallback) this.callbackList.getBroadcastItem(i)).handleMediaEntryChanged(mediaEntry, true);
                } catch (Exception e) {
                    Utils.log(e, "Błąd zmiany stanu wysyłania multimediów: ");
                    this.service.showExceptionToUser(e, "Błąd zmiany stanu wysyłania multimediów: ");
                }
            }
            this.callbackList.finishBroadcast();
        }
    }
}
