package pl.net.abakus.eremiza;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import pl.net.abakus.eremiza.events.IMediaEntryChangedListener;
import pl.net.abakus.eremiza.events.MediaEntryEventObject;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.FontSizeListAdapter;
import pl.net.abakus.eremiza.framework.InsetManager;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.model.MediaEntry;

/* JADX INFO: loaded from: classes2.dex */
public class UploadingMediaListActivity extends AppCompatActivity {
    private Handler handler;
    private ListView mediaListView;
    private ArrayList<Map<String, Object>> mediaList = new ArrayList<>();
    private SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private IMediaEntryChangedListener mediaEntryChangedListener = new IMediaEntryChangedListener() { // from class: pl.net.abakus.eremiza.UploadingMediaListActivity.1
        @Override // pl.net.abakus.eremiza.events.IMediaEntryChangedListener
        public void onMediaEntryChanged(final MediaEntryEventObject mediaEntryEventObject) {
            UploadingMediaListActivity.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.UploadingMediaListActivity.1.1
                @Override // java.lang.Runnable
                public void run() {
                    Map itemByMediaId = UploadingMediaListActivity.this.getItemByMediaId(mediaEntryEventObject.getMediaEntry().getId().longValue());
                    if (itemByMediaId == null) {
                        UploadingMediaListActivity.this.addItem(UploadingMediaListActivity.this.mediaList, mediaEntryEventObject.getMediaEntry());
                    } else if (!mediaEntryEventObject.getMediaEntry().isSentToApi() || !mediaEntryEventObject.getMediaEntry().isSentToFileDB()) {
                        UploadingMediaListActivity.this.setItemData(itemByMediaId, mediaEntryEventObject.getMediaEntry());
                    } else {
                        UploadingMediaListActivity.this.mediaList.remove(itemByMediaId);
                    }
                    UploadingMediaListActivity.this.mediaListView.setAdapter((ListAdapter) UploadingMediaListActivity.this.new ColorAdapter(UploadingMediaListActivity.this, UploadingMediaListActivity.this.mediaList, android.R.layout.two_line_list_item, new String[]{DatabaseAdapter.COL_NOTE_TITLE, "info"}, new int[]{android.R.id.text1, android.R.id.text2}));
                }
            });
        }
    };
    private final Comparator<Map<String, Object>> mediaEntryComparator = new Comparator<Map<String, Object>>() { // from class: pl.net.abakus.eremiza.UploadingMediaListActivity.2
        @Override // java.util.Comparator
        public int compare(Map<String, Object> map, Map<String, Object> map2) {
            return ((MediaEntry) map.get("media")).getAquireTime().compareTo(((MediaEntry) map2.get("media")).getAquireTime());
        }
    };

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_uploading_media_list);
        this.handler = new Handler();
        this.mediaListView = (ListView) findViewById(R.id.listViewMedia);
        setSupportActionBar((Toolbar) findViewById(R.id.toolbar));
        findViewById(R.id.buttonClearMediaQueue).setOnClickListener(new ButtonClearMediaQueueOnClickListener());
        reloadMediaList();
        Operations.getInstance().addMediaEntryChangedListener(this.mediaEntryChangedListener);
        if (Build.VERSION.SDK_INT >= 35) {
            InsetManager.handleInsets(findViewById(R.id.appBar), InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.PADDING, InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.IGNORE);
            InsetManager.handleInsets(findViewById(R.id.listViewMedia), InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.IGNORE, InsetManager.InsetUsage.MARGIN, InsetManager.InsetUsage.MARGIN, true);
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        Operations.getInstance().removeMediaEntryChangedListener(this.mediaEntryChangedListener);
        super.onDestroy();
    }

    private void reloadMediaList() {
        this.mediaListView.setAdapter((ListAdapter) new ColorAdapter(this, getData(), android.R.layout.two_line_list_item, new String[]{DatabaseAdapter.COL_NOTE_TITLE, "info"}, new int[]{android.R.id.text1, android.R.id.text2}));
    }

    private List<Map<String, Object>> getData() {
        this.mediaList = new ArrayList<>();
        if (Operations.getInstance().getCurrentUser() != null) {
            Iterator<MediaEntry> it = new DatabaseAdapter(this).getMediaEntries(Operations.getInstance().getCurrentUser().getBsisId(), true).iterator();
            while (it.hasNext()) {
                addItem(this.mediaList, it.next());
            }
            Collections.sort(this.mediaList, this.mediaEntryComparator);
        }
        return this.mediaList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addItem(List<Map<String, Object>> list, MediaEntry mediaEntry) {
        HashMap map = new HashMap();
        setItemData(map, mediaEntry);
        list.add(map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Map<String, Object> getItemByMediaId(long j) {
        for (Map<String, Object> map : this.mediaList) {
            if (((MediaEntry) map.get("media")).getId().longValue() == j) {
                return map;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setItemData(Map<String, Object> map, MediaEntry mediaEntry) {
        if (map != null) {
            if (Constants.CONTENT_TYPE_IMAGE.equals(mediaEntry.getContentType())) {
                map.put(DatabaseAdapter.COL_NOTE_TITLE, "Zdjęcie z godz. " + this.sdf.format(mediaEntry.getAquireTime()));
            } else {
                map.put(DatabaseAdapter.COL_NOTE_TITLE, "Wideo z godz. " + this.sdf.format(mediaEntry.getAquireTime()));
            }
            map.put("info", "Wysłano do FileDB: " + (mediaEntry.isSentToFileDB() ? getString(R.string.yes) : getString(R.string.no)) + "\nWysłano do API: " + (mediaEntry.isSentToApi() ? getString(R.string.yes) : getString(R.string.no)));
            map.put("media", mediaEntry);
        }
    }

    private class ButtonClearMediaQueueOnClickListener implements View.OnClickListener {
        private ButtonClearMediaQueueOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Operations.getInstance().clearMediaQueue();
            UploadingMediaListActivity.this.finish();
        }
    }

    private class ColorAdapter extends FontSizeListAdapter {
        private Long currentProcessedId;
        private ColorStateList defaultTextColor;

        public ColorAdapter(Context context, List<? extends Map<String, ?>> list, int i, String[] strArr, int[] iArr) {
            super(context, list, i, strArr, iArr);
            this.currentProcessedId = Operations.getInstance().getCurrentProcessedMediaId();
        }

        @Override // pl.net.abakus.eremiza.framework.FontSizeListAdapter, android.widget.SimpleAdapter, android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            Long l;
            View view2 = super.getView(i, view, viewGroup);
            TextView textView = (TextView) view2.findViewById(android.R.id.text1);
            TextView textView2 = (TextView) view2.findViewById(android.R.id.text2);
            if (this.defaultTextColor == null) {
                this.defaultTextColor = textView.getTextColors();
            }
            MediaEntry mediaEntry = (MediaEntry) ((Map) UploadingMediaListActivity.this.mediaList.get(i)).get("media");
            if (mediaEntry != null && (l = this.currentProcessedId) != null && l.equals(mediaEntry.getId())) {
                textView.setTextColor(Color.rgb(0, 100, 0));
                textView2.setTextColor(Color.rgb(0, 100, 0));
                return view2;
            }
            textView.setTextColor(this.defaultTextColor);
            textView2.setTextColor(this.defaultTextColor);
            return view2;
        }
    }
}
