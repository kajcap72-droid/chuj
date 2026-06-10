package pl.net.abakus.eremiza.map;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.mapsforge.core.graphics.Bitmap;
import org.mapsforge.core.model.LatLong;
import org.mapsforge.core.model.Point;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import pl.net.abakus.eremiza.R;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class InfoMarker extends RotateMarker {
    private Activity activity;
    private Bitmap bitmap;
    private String description;
    private Drawable image;
    private View infoWindow;
    private boolean isInfoWindowVisible;
    private Drawable marker;
    private String title;

    public InfoMarker(Activity activity) {
        this(activity, null, null, 0, 0);
    }

    public InfoMarker(Activity activity, LatLong latLong, Bitmap bitmap, int i, int i2) {
        super(latLong, bitmap, i, i2);
        this.activity = activity;
    }

    public void setTitle(String str) {
        this.title = str;
    }

    public String getTitle() {
        return this.title;
    }

    public void setDescription(String str) {
        this.description = str;
    }

    public String getDescription() {
        return this.description;
    }

    public void setImage(Drawable drawable) {
        this.image = drawable;
    }

    public synchronized void setMarker(Drawable drawable) {
        this.marker = drawable;
        Bitmap bitmapConvertToBitmap = AndroidGraphicFactory.convertToBitmap(drawable);
        this.bitmap = bitmapConvertToBitmap;
        super.setBitmap(bitmapConvertToBitmap);
    }

    public boolean isInfoWindowVisible() {
        return this.isInfoWindowVisible;
    }

    public void showInfoWindow() {
        Bitmap bitmap;
        if (this.isInfoWindowVisible) {
            return;
        }
        this.isInfoWindowVisible = true;
        View infoWindow = getInfoWindow();
        ImageView imageView = (ImageView) infoWindow.findViewById(R.id.bubble_marker);
        ImageView imageView2 = (ImageView) infoWindow.findViewById(R.id.bubble_image);
        TextView textView = (TextView) infoWindow.findViewById(R.id.bubble_title);
        TextView textView2 = (TextView) infoWindow.findViewById(R.id.bubble_description);
        imageView.setImageDrawable(this.marker);
        Drawable drawable = this.image;
        if (drawable != null) {
            imageView2.setImageDrawable(drawable);
            imageView2.setVisibility(0);
        } else {
            imageView2.setVisibility(8);
        }
        if (Utils.isStringNullOrEmpty(this.title)) {
            textView.setText("");
        } else {
            textView.setText(Html.fromHtml(this.title.replace("\r\n", "\n").replace("\r", "\n").replace("\n", "<BR>"), 0));
        }
        if (Utils.isStringNullOrEmpty(this.description)) {
            textView2.setText("");
        } else {
            textView2.setText(Html.fromHtml(this.description.replace("\r\n", "\n").replace("\r", "\n").replace("\n", "<BR>"), 0));
        }
        try {
            if (getBitmap() != null) {
                getBitmap().incrementRefCount();
                super.setBitmap(viewToBitmap(this.activity, infoWindow));
                if (getBitmap() == null || (bitmap = this.bitmap) == null || bitmap.isDestroyed()) {
                    return;
                }
                setVerticalOffset((((double) (-getBitmap().getHeight())) / 2.0d) + (((double) this.bitmap.getHeight()) / 2.0d));
                requestRedraw();
            }
        } catch (Exception e) {
            Utils.log(e);
        }
    }

    public void hideInfoWindow() {
        Bitmap bitmap;
        if (!this.isInfoWindowVisible || (bitmap = this.bitmap) == null || bitmap.isDestroyed()) {
            return;
        }
        this.isInfoWindowVisible = false;
        super.setBitmap(this.bitmap);
        setVerticalOffset(0.0d);
        requestRedraw();
    }

    public void toggleInfoWindow() {
        if (this.isInfoWindowVisible) {
            hideInfoWindow();
        } else {
            showInfoWindow();
        }
    }

    @Override // org.mapsforge.map.layer.overlay.Marker, org.mapsforge.map.layer.Layer
    public synchronized void onDestroy() {
        super.onDestroy();
        Bitmap bitmap = this.bitmap;
        if (bitmap != null) {
            bitmap.decrementRefCount();
        }
    }

    @Override // org.mapsforge.map.layer.Layer
    public boolean onTap(LatLong latLong, Point point, Point point2) {
        if (!contains(point, point2)) {
            return false;
        }
        toggleInfoWindow();
        return true;
    }

    private View getInfoWindow() {
        if (this.infoWindow == null) {
            this.infoWindow = ((LayoutInflater) this.activity.getSystemService("layout_inflater")).inflate(R.layout.bonuspack_bubble, new LinearLayout(this.activity));
        }
        return this.infoWindow;
    }

    private Bitmap viewToBitmap(Context context, View view) {
        view.measure(View.MeasureSpec.getSize(view.getMeasuredWidth()), View.MeasureSpec.getSize(view.getMeasuredHeight()));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
        view.setDrawingCacheEnabled(true);
        BitmapDrawable bitmapDrawable = new BitmapDrawable(context.getResources(), android.graphics.Bitmap.createBitmap(view.getDrawingCache()));
        view.setDrawingCacheEnabled(false);
        return AndroidGraphicFactory.convertToBitmap(bitmapDrawable);
    }
}
