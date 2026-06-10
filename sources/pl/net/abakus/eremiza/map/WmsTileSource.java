package pl.net.abakus.eremiza.map;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Locale;
import org.mapsforge.core.model.Tile;
import org.mapsforge.map.layer.download.tilesource.AbstractTileSource;

/* JADX INFO: loaded from: classes2.dex */
public class WmsTileSource extends AbstractTileSource {
    private static final double ORIGIN_SHIFT = 2.0037508342789244E7d;
    private boolean alpha;
    private String baseUrl;
    private String extension;
    private String layerName;
    private String name;
    private int parallelRequestsLimit;
    private String projectionKind;
    private String protocol;
    private String serviceName;
    private int tileSize;
    private boolean transparent;
    private boolean use3857Projection;
    private byte zoomLevelMax;
    private byte zoomLevelMin;

    public WmsTileSource(String[] strArr, int i) {
        super(strArr, i);
        this.alpha = false;
        this.baseUrl = "/";
        this.extension = "png";
        this.parallelRequestsLimit = 8;
        this.protocol = "http";
        this.tileSize = 256;
        this.zoomLevelMax = (byte) 20;
        this.zoomLevelMin = (byte) 5;
        this.serviceName = "WMS";
        this.projectionKind = "EPSG:3857";
        this.transparent = true;
        this.use3857Projection = true;
    }

    public String getName() {
        return this.name;
    }

    @Override // org.mapsforge.map.layer.download.tilesource.TileSource
    public int getParallelRequestsLimit() {
        return this.parallelRequestsLimit;
    }

    public int getTileSize() {
        return this.tileSize;
    }

    @Override // org.mapsforge.map.layer.download.tilesource.TileSource
    public URL getTileUrl(Tile tile) throws MalformedURLException {
        BoundingBox boundingBoxTile2boundingBox = tile2boundingBox(tile.tileX, tile.tileY, tile.zoomLevel);
        StringBuilder sb = new StringBuilder();
        sb.append(this.baseUrl);
        sb.append("?service=");
        sb.append(this.serviceName);
        sb.append("&request=GetMap&version=1.1.1&layers=");
        sb.append(this.layerName);
        sb.append("&styles=&format=image/");
        sb.append(this.extension.replace(".", ""));
        sb.append("&transparent=");
        sb.append(this.transparent ? "true" : "false");
        sb.append("&height=");
        sb.append(this.tileSize);
        sb.append("&width=");
        sb.append(this.tileSize);
        sb.append("&srs=");
        sb.append(this.projectionKind);
        sb.append("&crs=");
        sb.append(this.projectionKind);
        sb.append("&tiled=true&bbox=");
        sb.append(String.format(Locale.US, "%f", Double.valueOf(boundingBoxTile2boundingBox.west)));
        sb.append(",");
        sb.append(String.format(Locale.US, "%f", Double.valueOf(boundingBoxTile2boundingBox.south)));
        sb.append(",");
        sb.append(String.format(Locale.US, "%f", Double.valueOf(boundingBoxTile2boundingBox.east)));
        sb.append(",");
        sb.append(String.format(Locale.US, "%f", Double.valueOf(boundingBoxTile2boundingBox.north)));
        return new URL(this.protocol, getHostName(), this.port, sb.toString());
    }

    @Override // org.mapsforge.map.layer.download.tilesource.TileSource
    public byte getZoomLevelMax() {
        return this.zoomLevelMax;
    }

    @Override // org.mapsforge.map.layer.download.tilesource.TileSource
    public byte getZoomLevelMin() {
        return this.zoomLevelMin;
    }

    @Override // org.mapsforge.map.layer.download.tilesource.TileSource
    public boolean hasAlpha() {
        return this.alpha;
    }

    public WmsTileSource setAlpha(boolean z) {
        this.alpha = z;
        return this;
    }

    public String getBaseUrl() {
        return this.baseUrl;
    }

    public WmsTileSource setBaseUrl(String str) {
        this.baseUrl = str;
        return this;
    }

    public String getExtension() {
        return this.extension;
    }

    public WmsTileSource setExtension(String str) {
        this.extension = str;
        return this;
    }

    public WmsTileSource setName(String str) {
        this.name = str;
        return this;
    }

    public WmsTileSource setParallelRequestsLimit(int i) {
        this.parallelRequestsLimit = i;
        return this;
    }

    public String getProtocol() {
        return this.protocol;
    }

    public WmsTileSource setProtocol(String str) {
        this.protocol = str;
        return this;
    }

    public WmsTileSource setTileSize(int i) {
        this.tileSize = i;
        return this;
    }

    public WmsTileSource setZoomLevelMax(byte b) {
        this.zoomLevelMax = b;
        return this;
    }

    public WmsTileSource setZoomLevelMin(byte b) {
        this.zoomLevelMin = b;
        return this;
    }

    public String getServiceName() {
        return this.serviceName;
    }

    public WmsTileSource setServiceName(String str) {
        this.serviceName = str;
        return this;
    }

    public String getLayerName() {
        return this.layerName;
    }

    public WmsTileSource setLayerName(String str) {
        this.layerName = str;
        return this;
    }

    public String getProjectionKind() {
        return this.projectionKind;
    }

    public WmsTileSource setProjectionKind(String str) {
        this.projectionKind = str;
        this.use3857Projection = str.toLowerCase(Locale.getDefault()).equals("epsg:3857");
        return this;
    }

    public boolean isTransparent() {
        return this.transparent;
    }

    public WmsTileSource setTransparent(boolean z) {
        this.transparent = z;
        return this;
    }

    private BoundingBox tile2boundingBox(int i, int i2, int i3) {
        BoundingBox boundingBox = new BoundingBox();
        if (this.use3857Projection) {
            boundingBox.north = yToWgs84toEPSGLat(i2, i3);
            boundingBox.south = yToWgs84toEPSGLat(i2 + 1, i3);
            boundingBox.west = xToWgs84toEPSGLon(i, i3);
            boundingBox.east = xToWgs84toEPSGLon(i + 1, i3);
            return boundingBox;
        }
        boundingBox.north = yToWgs84Lat(i2, i3);
        boundingBox.south = yToWgs84Lat(i2 + 1, i3);
        boundingBox.west = xToWgs84Lon(i, i3);
        boundingBox.east = xToWgs84Lon(i + 1, i3);
        return boundingBox;
    }

    private static double xToWgs84toEPSGLon(int i, int i2) {
        return ((((((double) i) / Math.pow(2.0d, i2)) * 360.0d) - 180.0d) * ORIGIN_SHIFT) / 180.0d;
    }

    private static double yToWgs84toEPSGLat(int i, int i2) {
        return ((Math.log(Math.tan(((Math.toDegrees(Math.atan(Math.sinh(3.141592653589793d - ((((double) i) * 6.283185307179586d) / Math.pow(2.0d, i2))))) + 90.0d) * 3.141592653589793d) / 360.0d)) / 0.017453292519943295d) * ORIGIN_SHIFT) / 180.0d;
    }

    private static double xToWgs84Lon(int i, int i2) {
        return ((((double) i) / Math.pow(2.0d, i2)) * 360.0d) - 180.0d;
    }

    private static double yToWgs84Lat(int i, int i2) {
        return Math.toDegrees(Math.atan(Math.sinh(Math.toRadians(((((double) (-i)) / Math.pow(2.0d, i2)) * 360.0d) + 180.0d))));
    }

    private class BoundingBox {
        double east;
        double north;
        double south;
        double west;

        private BoundingBox() {
        }
    }
}
