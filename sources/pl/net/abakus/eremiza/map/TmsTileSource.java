package pl.net.abakus.eremiza.map;

import java.net.MalformedURLException;
import java.net.URL;
import org.mapsforge.core.model.Tile;
import org.mapsforge.map.layer.download.tilesource.OnlineTileSource;

/* JADX INFO: loaded from: classes2.dex */
public class TmsTileSource extends OnlineTileSource {
    public TmsTileSource(String[] strArr, int i) {
        super(strArr, i);
    }

    @Override // org.mapsforge.map.layer.download.tilesource.OnlineTileSource, org.mapsforge.map.layer.download.tilesource.TileSource
    public URL getTileUrl(Tile tile) throws MalformedURLException {
        StringBuilder sb = new StringBuilder(128);
        sb.append(getBaseUrl());
        sb.append((int) tile.zoomLevel);
        sb.append('/');
        sb.append(tile.tileX);
        sb.append('/');
        sb.append(tile.tileY);
        sb.append('.').append(getExtension());
        sb.append("?KeyID=gai3eighie9eithahquor7eesi3pho5ahfohPod6");
        return new URL(getProtocol(), getHostName(), this.port, sb.toString());
    }
}
