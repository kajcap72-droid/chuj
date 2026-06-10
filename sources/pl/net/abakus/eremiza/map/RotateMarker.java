package pl.net.abakus.eremiza.map;

import org.mapsforge.core.graphics.Bitmap;
import org.mapsforge.core.graphics.Canvas;
import org.mapsforge.core.model.BoundingBox;
import org.mapsforge.core.model.LatLong;
import org.mapsforge.core.model.Point;
import org.mapsforge.core.model.Rectangle;
import org.mapsforge.core.util.MercatorProjection;
import org.mapsforge.map.android.graphics.AndroidGraphicFactory;
import org.mapsforge.map.layer.overlay.Marker;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class RotateMarker extends Marker {
    private double horizontalOffset;
    private float rotation;
    private double verticalOffset;

    public RotateMarker(LatLong latLong, Bitmap bitmap, int i, int i2) {
        super(latLong, bitmap, i, i2);
    }

    public void setVerticalOffset(double d) {
        this.verticalOffset = d;
        super.setVerticalOffset((int) d);
    }

    public void setHorizontalOffset(double d) {
        this.horizontalOffset = d;
        super.setHorizontalOffset((int) d);
    }

    public void setRotation(float f) {
        this.rotation = f;
    }

    @Override // org.mapsforge.map.layer.overlay.Marker, org.mapsforge.map.layer.Layer
    public synchronized void draw(BoundingBox boundingBox, byte b, Canvas canvas, Point point) {
        try {
            if (getLatLong() == null || getBitmap() == null) {
                return;
            }
        } catch (NullPointerException e) {
            Utils.log(e, "Błąd rysowania RotateMarker (null): ");
            return;
        } catch (Exception e2) {
            Utils.log(e2, "Błąd rysowania RotateMarker: ");
            return;
        }
        if (getLatLong() != null && getBitmap() != null) {
            long mapSize = MercatorProjection.getMapSize(b, this.displayModel.getTileSize());
            double dLongitudeToPixelX = MercatorProjection.longitudeToPixelX(getLatLong().longitude, mapSize);
            double dLatitudeToPixelY = MercatorProjection.latitudeToPixelY(getLatLong().latitude, mapSize);
            double width = ((double) getBitmap().getWidth()) / 2.0d;
            double height = ((double) getBitmap().getHeight()) / 2.0d;
            int iRound = (int) Math.round(((dLongitudeToPixelX - point.x) - width) + this.horizontalOffset);
            int iRound2 = (int) Math.round(((dLatitudeToPixelY - point.y) - height) + this.verticalOffset);
            Rectangle rectangle = new Rectangle(iRound, iRound2, getBitmap().getWidth() + iRound, getBitmap().getHeight() + iRound2);
            if (new Rectangle(0.0d, 0.0d, canvas.getWidth(), canvas.getHeight()).intersects(rectangle)) {
                if (this.rotation > 0.0f) {
                    android.graphics.Canvas canvas2 = AndroidGraphicFactory.getCanvas(canvas);
                    canvas2.save();
                    canvas2.rotate(this.rotation, (float) rectangle.getCenterX(), (float) rectangle.getCenterY());
                    canvas.drawBitmap(getBitmap(), iRound, iRound2);
                    canvas2.restore();
                } else {
                    canvas.drawBitmap(getBitmap(), iRound, iRound2);
                }
            }
        }
    }
}
