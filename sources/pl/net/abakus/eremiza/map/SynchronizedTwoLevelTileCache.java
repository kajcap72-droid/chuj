package pl.net.abakus.eremiza.map;

import java.util.Set;
import org.mapsforge.map.layer.cache.TileCache;
import org.mapsforge.map.layer.cache.TwoLevelTileCache;
import org.mapsforge.map.layer.queue.Job;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class SynchronizedTwoLevelTileCache extends TwoLevelTileCache {
    public SynchronizedTwoLevelTileCache(TileCache tileCache, TileCache tileCache2) {
        super(tileCache, tileCache2);
    }

    @Override // org.mapsforge.map.layer.cache.TwoLevelTileCache, org.mapsforge.map.layer.cache.TileCache
    public synchronized void setWorkingSet(Set<Job> set) {
        try {
            super.setWorkingSet(set);
        } catch (Exception e) {
            Utils.log(e, "Błąd ustawiania working set cache: ");
        }
    }
}
