package pl.net.abakus.eremiza;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ListFragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Note;
import pl.net.abakus.eremiza.model.enums.NoteStatus;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/* JADX INFO: loaded from: classes2.dex */
public class NotesFragment extends ListFragment {
    private NotesCallbacks activityCallbacks;
    private Button buttonMore;
    private Button buttonNote;
    private AlertDialog dialog;
    private Handler handler;
    private List<Note> noteList = new ArrayList();
    private SimpleDateFormat sdf = new SimpleDateFormat("dd-MM HH:mm", Locale.getDefault());
    private ISyncMessageReceivedListener syncMessageReceivedListener = new ISyncMessageReceivedListener() { // from class: pl.net.abakus.eremiza.NotesFragment.1
        @Override // pl.net.abakus.eremiza.events.ISyncMessageReceivedListener
        public void onNewSyncMessageReceived(final SyncMessageEventObject syncMessageEventObject) {
            if (syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.NOTE) {
                NotesFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.NotesFragment.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        int i = 0;
                        if (syncMessageEventObject.getSyncMessage().getNote() != null) {
                            int noteIndex = NotesFragment.this.getNoteIndex(syncMessageEventObject.getSyncMessage().getNote());
                            if (noteIndex >= 0) {
                                NotesFragment.this.noteList.remove(noteIndex);
                                if (!syncMessageEventObject.getSyncMessage().getNote().isDeleted()) {
                                    NotesFragment.this.noteList.add(noteIndex, syncMessageEventObject.getSyncMessage().getNote());
                                }
                            } else if (!syncMessageEventObject.getSyncMessage().getNote().isDeleted()) {
                                NotesFragment.this.noteList.add(0, syncMessageEventObject.getSyncMessage().getNote());
                            }
                            i = noteIndex;
                        } else if (Operations.getInstance().getCurrentUser() != null && NotesFragment.this.getActivity() != null) {
                            NotesFragment.this.noteList = new DatabaseAdapter(NotesFragment.this.getActivity()).getNoteList(Operations.getInstance().getCurrentUser().getBsisId(), 10, 0);
                            if (NotesFragment.this.noteList.size() < 10) {
                                NotesFragment.this.buttonMore.setEnabled(false);
                            }
                        }
                        NotesFragment.this.reloadNoteList(i);
                    }
                });
            }
        }
    };

    public interface NotesCallbacks {
        void onShowNote(Note note, Integer num);

        void onShowPreviousFragment();
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.handler = new Handler();
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        setHandlers();
        registerForContextMenu(getListView());
        if (Operations.getInstance().getCurrentUser() != null) {
            List<Note> noteList = new DatabaseAdapter(getActivity()).getNoteList(Operations.getInstance().getCurrentUser().getBsisId(), 10, 0);
            this.noteList = noteList;
            if (noteList.size() < 10) {
                this.buttonMore.setEnabled(false);
            }
        }
        reloadNoteList(0);
        Operations.getInstance().addSyncMessageReceivedListener(this.syncMessageReceivedListener);
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_notes, viewGroup, false);
        this.buttonMore = (Button) viewInflate.findViewById(R.id.buttonMore);
        this.buttonNote = (Button) viewInflate.findViewById(R.id.buttonNote);
        return viewInflate;
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public void onDestroyView() {
        Operations.getInstance().removeSyncMessageReceivedListener(this.syncMessageReceivedListener);
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        super.onDestroyView();
    }

    @Override // android.app.Fragment, android.view.View.OnCreateContextMenuListener
    public void onCreateContextMenu(ContextMenu contextMenu, View view, ContextMenu.ContextMenuInfo contextMenuInfo) {
        super.onCreateContextMenu(contextMenu, view, contextMenuInfo);
        getActivity().getMenuInflater().inflate(R.menu.note, contextMenu);
        contextMenu.setHeaderTitle(R.string.choose_option);
    }

    @Override // android.app.Fragment
    public boolean onContextItemSelected(MenuItem menuItem) {
        AdapterView.AdapterContextMenuInfo adapterContextMenuInfo = (AdapterView.AdapterContextMenuInfo) menuItem.getMenuInfo();
        int itemId = menuItem.getItemId();
        if (itemId == R.id.action_delete) {
            deleteNote(this.noteList.get(adapterContextMenuInfo.position));
            return true;
        }
        if (itemId == R.id.action_edit) {
            this.activityCallbacks.onShowNote(this.noteList.get(adapterContextMenuInfo.position), null);
            return true;
        }
        return super.onContextItemSelected(menuItem);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            this.activityCallbacks = (NotesCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement NotesCallbacks.");
        }
    }

    @Override // android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.activityCallbacks = null;
    }

    private void setHandlers() {
        this.buttonNote.setOnClickListener(new ButtonNoteOnClickListener());
        this.buttonMore.setOnClickListener(new ButtonMoreOnClickListener());
    }

    private void deleteNote(Note note) {
        ProgressDialog progressDialog = new ProgressDialog(getActivity());
        this.dialog = progressDialog;
        progressDialog.setCancelable(false);
        this.dialog.setTitle("Usuwanie");
        this.dialog.setMessage("Trwa usuwanie notatki...");
        this.dialog.show();
        new DeleteNoteTask(this, this.dialog).execute(note);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reloadNoteList(int i) {
        Activity activity = getActivity();
        if (activity != null) {
            ArrayList arrayList = new ArrayList();
            Iterator<Note> it = this.noteList.iterator();
            while (it.hasNext()) {
                addItem(arrayList, it.next());
            }
            setListAdapter(new SimpleAdapter(activity, arrayList, R.layout.note_list_item, new String[]{DatabaseAdapter.COL_NOTE_TITLE, "info"}, new int[]{R.id.text1, R.id.text2}));
            if (getView() != null) {
                setSelection(i);
            }
        }
    }

    private void addItem(List<Map<String, Object>> list, Note note) {
        HashMap map = new HashMap();
        map.put("info", this.sdf.format(note.getAquired()));
        if (note.getContent() != null) {
            map.put(DatabaseAdapter.COL_NOTE_TITLE, Html.fromHtml(note.getContent(), 0));
        }
        list.add(map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getNoteIndex(Note note) {
        for (int i = 0; i < this.noteList.size(); i++) {
            if (Utils.equals(this.noteList.get(i).getId(), note.getId())) {
                return i;
            }
        }
        return -1;
    }

    private class ButtonNoteOnClickListener implements View.OnClickListener {
        private ButtonNoteOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            NotesFragment.this.activityCallbacks.onShowNote(null, null);
        }
    }

    private class ButtonMoreOnClickListener implements View.OnClickListener {
        private ButtonMoreOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Connectivity.isConnected(NotesFragment.this.getActivity())) {
                NotesFragment.this.dialog = new ProgressDialog(NotesFragment.this.getActivity());
                NotesFragment.this.dialog.setTitle("Ładowanie");
                NotesFragment.this.dialog.setMessage("Trwa ładowanie listy notatek...");
                NotesFragment.this.dialog.show();
                NotesFragment notesFragment = NotesFragment.this;
                notesFragment.new GetNotesTask(notesFragment, notesFragment.dialog).execute(10, Integer.valueOf(NotesFragment.this.noteList.size()));
                return;
            }
            if (Operations.getInstance().getCurrentUser() != null) {
                List<Note> noteList = new DatabaseAdapter(NotesFragment.this.getActivity()).getNoteList(Operations.getInstance().getCurrentUser().getBsisId(), 10, NotesFragment.this.noteList.size());
                if (noteList.size() > 0) {
                    NotesFragment.this.noteList.addAll(noteList);
                    NotesFragment notesFragment2 = NotesFragment.this;
                    notesFragment2.reloadNoteList(notesFragment2.noteList.size() - noteList.size());
                    if (noteList.size() < 10) {
                        NotesFragment.this.buttonMore.setEnabled(false);
                        return;
                    }
                    return;
                }
                Toast.makeText(NotesFragment.this.getActivity(), "Brak kolejnych notatek", 1).show();
                NotesFragment.this.buttonMore.setEnabled(false);
            }
        }
    }

    private class DeleteNoteTask extends AsyncTask<Note, Void, ApiSendStatus> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;
        private Note note;

        public DeleteNoteTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ApiSendStatus doInBackground(Note... noteArr) {
            Note note = noteArr[0];
            this.note = note;
            note.setDeleted(true);
            return Operations.getInstance().sendNote(this.note, true);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ApiSendStatus apiSendStatus) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            int noteIndex = NotesFragment.this.getNoteIndex(this.note);
            NotesFragment.this.noteList.remove(this.note);
            NotesFragment.this.reloadNoteList(noteIndex - 1);
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }
    }

    private class GetNotesTask extends AsyncTask<Integer, Void, List<Note>> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public GetNotesTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public List<Note> doInBackground(Integer... numArr) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.context);
            List<Note> noteList = Operations.getInstance().getNoteList(numArr[0].intValue(), numArr[1].intValue());
            for (int size = noteList.size() - 1; size >= 0; size--) {
                try {
                    if (noteList.get(size).isValid()) {
                        noteList.get(size).setId(databaseAdapter.getNoteId(noteList.get(size).getRemizaId()));
                        noteList.get(size).setStatus(NoteStatus.SENT);
                        databaseAdapter.saveNote(noteList.get(size));
                    }
                } catch (Exception e) {
                    Utils.log(e);
                }
                if (noteList.get(size).isDeleted() || !noteList.get(size).isValid()) {
                    noteList.remove(size);
                }
            }
            return noteList;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(List<Note> list) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (list.size() > 0) {
                NotesFragment.this.noteList.addAll(list);
                NotesFragment notesFragment = NotesFragment.this;
                notesFragment.reloadNoteList(notesFragment.noteList.size() - list.size());
                if (list.size() < 10) {
                    NotesFragment.this.buttonMore.setEnabled(false);
                }
            } else {
                Toast.makeText(this.context, "Brak kolejnych notatek", 1).show();
                NotesFragment.this.buttonMore.setEnabled(false);
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }
    }
}
