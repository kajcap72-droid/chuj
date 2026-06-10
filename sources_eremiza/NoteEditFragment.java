package pl.net.abakus.eremiza;

import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import pl.net.abakus.eremiza.NotesFragment;
import pl.net.abakus.eremiza.controls.DateOnClickListener;
import pl.net.abakus.eremiza.controls.DialogContainer;
import pl.net.abakus.eremiza.controls.TimeOnClickListener;
import pl.net.abakus.eremiza.events.ConnectionStateChangedEventObject;
import pl.net.abakus.eremiza.events.IConnectionStateChangedListener;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.framework.Constants;
import pl.net.abakus.eremiza.framework.FontSizeListAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Bsis;
import pl.net.abakus.eremiza.model.Note;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.model.enums.NoteStatus;

/* JADX INFO: loaded from: classes2.dex */
public class NoteEditFragment extends Fragment {
    private static final String NOTE_TEXT = "note_text";
    private NotesFragment.NotesCallbacks activityCallbacks;
    private Button buttonAddPerson;
    private Button buttonAddTime;
    private Button buttonSave;
    private AlertDialog dialog;
    private EditText editTextContent;
    private Note note;
    private String noteText;
    private DialogContainer dialogContainer = new DialogContainer();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private IConnectionStateChangedListener connectionStateChangedListener = new IConnectionStateChangedListener() { // from class: pl.net.abakus.eremiza.NoteEditFragment.1
        @Override // pl.net.abakus.eremiza.events.IConnectionStateChangedListener
        public void onConnectionStateChanged(ConnectionStateChangedEventObject connectionStateChangedEventObject) {
            NoteEditFragment.this.buttonAddPerson.setVisibility(connectionStateChangedEventObject.isConnected() ? 0 : 8);
        }
    };

    public NoteEditFragment() {
        setArguments(new Bundle());
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        setHandlers();
        this.buttonAddPerson.setVisibility(Operations.getInstance().isConnected() ? 0 : 8);
        Operations.getInstance().addConnectionStateChangedListener(this.connectionStateChangedListener);
        if (bundle != null) {
            this.noteText = bundle.getString(NOTE_TEXT, "");
        }
    }

    @Override // android.app.Fragment
    public void onStart() {
        super.onStart();
        if (getArguments() != null && getArguments().containsKey(Constants.NOTE_INTENT)) {
            loadNote((Note) getArguments().getParcelable(Constants.NOTE_INTENT));
        } else {
            loadNote(null);
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_note_edit, viewGroup, false);
        this.editTextContent = (EditText) viewInflate.findViewById(R.id.editTextContent);
        this.buttonSave = (Button) viewInflate.findViewById(R.id.buttonSave);
        this.buttonAddTime = (Button) viewInflate.findViewById(R.id.buttonAddTime);
        this.buttonAddPerson = (Button) viewInflate.findViewById(R.id.buttonAddPerson);
        return viewInflate;
    }

    @Override // android.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        EditText editText = this.editTextContent;
        if (editText != null && editText.getText() != null) {
            bundle.putString(NOTE_TEXT, this.editTextContent.getText().toString());
        }
        super.onSaveInstanceState(bundle);
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            this.activityCallbacks = (NotesFragment.NotesCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement NotesCallbacks.");
        }
    }

    @Override // android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.activityCallbacks = null;
    }

    @Override // android.app.Fragment
    public void onDestroyView() {
        Operations.getInstance().removeConnectionStateChangedListener(this.connectionStateChangedListener);
        this.dialogContainer.dismiss();
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        super.onDestroyView();
    }

    public void loadNote(Note note) {
        if (note != null) {
            this.note = note;
        } else {
            Note note2 = new Note();
            this.note = note2;
            note2.setStatus(NoteStatus.NEW);
        }
        if (Utils.isStringNullOrEmpty(this.noteText)) {
            this.noteText = this.note.getContent();
        }
        this.editTextContent.setText(this.noteText);
        String str = this.noteText;
        if (str != null) {
            this.editTextContent.setSelection(str.length());
        }
        this.noteText = null;
    }

    private void setHandlers() {
        this.buttonSave.setOnClickListener(new ButtonSaveOnClickListener());
        this.buttonAddTime.setOnClickListener(new ButtonAddTimeOnClickListener());
        this.buttonAddPerson.setOnClickListener(new ButtonAddPersonOnClickListener());
    }

    private class ButtonSaveOnClickListener implements View.OnClickListener {
        private ButtonSaveOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!Utils.isStringNullOrEmpty(NoteEditFragment.this.editTextContent.getText().toString())) {
                NoteEditFragment.this.dialog = new ProgressDialog(NoteEditFragment.this.getActivity());
                NoteEditFragment.this.dialog.setCancelable(false);
                NoteEditFragment.this.dialog.setTitle("Wysyłanie");
                NoteEditFragment.this.dialog.setMessage("Trwa wysyłanie notatki...");
                NoteEditFragment.this.dialog.show();
                NoteEditFragment.this.note.setContent(NoteEditFragment.this.editTextContent.getText().toString());
                NoteEditFragment noteEditFragment = NoteEditFragment.this;
                noteEditFragment.new SendNoteTask(noteEditFragment, noteEditFragment.dialog).execute(NoteEditFragment.this.note);
                return;
            }
            Toast.makeText(NoteEditFragment.this.getActivity(), "Proszę wprowadzić treść notatki!", 1).show();
        }
    }

    private class ButtonAddTimeOnClickListener implements View.OnClickListener {
        private EditText editTextDateFrom;
        private EditText editTextDateTo;
        private EditText editTextTimeFrom;
        private EditText editTextTimeTo;

        private ButtonAddTimeOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(NoteEditFragment.this.getActivity(), R.style.AppTheme_Dialog);
            View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_choose_activities_time, new LinearLayout(contextThemeWrapper));
            AlertDialog.Builder positiveButton = new AlertDialog.Builder(contextThemeWrapper).setView(viewInflate).setTitle(R.string.choose_activities_time).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).setPositiveButton(R.string.add_to_note, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.NoteEditFragment.ButtonAddTimeOnClickListener.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    ButtonAddTimeOnClickListener.this.addActivitiesTimeToNote();
                }
            });
            Button button = (Button) viewInflate.findViewById(R.id.buttonDateFrom);
            Button button2 = (Button) viewInflate.findViewById(R.id.buttonTimeFrom);
            Button button3 = (Button) viewInflate.findViewById(R.id.buttonDateTo);
            Button button4 = (Button) viewInflate.findViewById(R.id.buttonTimeTo);
            this.editTextDateFrom = (EditText) viewInflate.findViewById(R.id.editTextDateFrom);
            this.editTextTimeFrom = (EditText) viewInflate.findViewById(R.id.editTextTimeFrom);
            this.editTextDateTo = (EditText) viewInflate.findViewById(R.id.editTextDateTo);
            this.editTextTimeTo = (EditText) viewInflate.findViewById(R.id.editTextTimeTo);
            button.setOnClickListener(new DateOnClickListener(this.editTextDateFrom, NoteEditFragment.this.dateFormat, NoteEditFragment.this.dialogContainer));
            this.editTextDateFrom.setOnClickListener(new DateOnClickListener(this.editTextDateFrom, NoteEditFragment.this.dateFormat, NoteEditFragment.this.dialogContainer));
            button2.setOnClickListener(new TimeOnClickListener(this.editTextTimeFrom, NoteEditFragment.this.timeFormat, NoteEditFragment.this.dialogContainer));
            this.editTextTimeFrom.setOnClickListener(new TimeOnClickListener(this.editTextTimeFrom, NoteEditFragment.this.timeFormat, NoteEditFragment.this.dialogContainer));
            button3.setOnClickListener(new DateOnClickListener(this.editTextDateTo, NoteEditFragment.this.dateFormat, NoteEditFragment.this.dialogContainer));
            this.editTextDateTo.setOnClickListener(new DateOnClickListener(this.editTextDateTo, NoteEditFragment.this.dateFormat, NoteEditFragment.this.dialogContainer));
            button4.setOnClickListener(new TimeOnClickListener(this.editTextTimeTo, NoteEditFragment.this.timeFormat, NoteEditFragment.this.dialogContainer));
            this.editTextTimeTo.setOnClickListener(new TimeOnClickListener(this.editTextTimeTo, NoteEditFragment.this.timeFormat, NoteEditFragment.this.dialogContainer));
            NoteEditFragment.this.dialog = positiveButton.create();
            NoteEditFragment.this.dialog.show();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addActivitiesTimeToNote() {
            StringBuilder sb = new StringBuilder();
            String string = this.editTextDateFrom.getText().toString();
            String string2 = this.editTextTimeFrom.getText().toString();
            String string3 = this.editTextDateTo.getText().toString();
            String string4 = this.editTextTimeTo.getText().toString();
            if (!Utils.isStringNullOrEmpty(string) || !Utils.isStringNullOrEmpty(string2)) {
                sb.append("od");
                if (!Utils.isStringNullOrEmpty(string)) {
                    sb.append(" ");
                    sb.append(string);
                }
                if (!Utils.isStringNullOrEmpty(string2)) {
                    sb.append(" ");
                    sb.append(string2);
                }
            }
            if (!Utils.isStringNullOrEmpty(string3) || !Utils.isStringNullOrEmpty(string4)) {
                if (sb.length() > 0) {
                    sb.append(" ");
                }
                sb.append("do");
                if (!Utils.isStringNullOrEmpty(string3)) {
                    sb.append(" ");
                    sb.append(string3);
                }
                if (!Utils.isStringNullOrEmpty(string4)) {
                    sb.append(" ");
                    sb.append(string4);
                }
            }
            int selectionStart = NoteEditFragment.this.editTextContent.getSelectionStart();
            NoteEditFragment.this.editTextContent.getText().replace(selectionStart, NoteEditFragment.this.editTextContent.getSelectionEnd(), sb.toString());
            NoteEditFragment.this.editTextContent.setSelection(selectionStart + sb.length());
        }
    }

    private class ButtonAddPersonOnClickListener implements View.OnClickListener {
        private ButtonAddPersonOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            NoteEditFragment.this.dialog = new ProgressDialog(NoteEditFragment.this.getActivity());
            NoteEditFragment.this.dialog.setTitle("Pobieranie");
            NoteEditFragment.this.dialog.setMessage("Trwa pobieranie ludzi...");
            NoteEditFragment.this.dialog.show();
            NoteEditFragment noteEditFragment = NoteEditFragment.this;
            noteEditFragment.new ChooseBsisPersonTask(noteEditFragment, noteEditFragment.dialog, NoteEditFragment.this.dialogContainer).execute(NoteEditFragment.this.editTextContent);
        }
    }

    private class SendNoteTask extends AsyncTask<Note, Void, ApiSendStatus> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public SendNoteTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ApiSendStatus doInBackground(Note... noteArr) {
            return Operations.getInstance().sendNote(noteArr[0], true);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ApiSendStatus apiSendStatus) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog != null && alertDialog.isShowing()) {
                this.busyDialog.dismiss();
            }
            NoteEditFragment.this.activityCallbacks.onShowPreviousFragment();
        }
    }

    private class ChooseBsisPersonTask extends AsyncTask<EditText, Void, List<Bsis>> {
        private ListView bsisListView;
        private ArrayList<Map<String, Object>> bsisMapList;
        private final AlertDialog busyDialog;
        private final Context context;
        private EditText editText;
        private final WeakReference<Fragment> fragmentWeakRef;
        private final DialogContainer innerDialog;

        public ChooseBsisPersonTask(Fragment fragment, AlertDialog alertDialog, DialogContainer dialogContainer) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.innerDialog = dialogContainer;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public List<Bsis> doInBackground(EditText... editTextArr) {
            this.editText = editTextArr[0];
            return Operations.getInstance().getSimpleBsisList(BsisKind.PERSON);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(List<Bsis> list) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (list.size() > 0) {
                showBsisDialog(list);
            } else {
                Toast.makeText(this.context, "Brak osób do dodania", 1).show();
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }

        private void showBsisDialog(List<Bsis> list) {
            ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(this.context, R.style.AppTheme_Dialog);
            View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_choose_bsis, new LinearLayout(contextThemeWrapper));
            AlertDialog.Builder positiveButton = new AlertDialog.Builder(contextThemeWrapper).setView(viewInflate).setTitle(R.string.choose_participation_in_activities).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).setPositiveButton(R.string.add_to_note, new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.NoteEditFragment.ChooseBsisPersonTask.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    ChooseBsisPersonTask.this.addCheckedBsisToNote();
                }
            });
            this.bsisListView = (ListView) viewInflate.findViewById(R.id.bsisList);
            this.bsisMapList = new ArrayList<>();
            for (Bsis bsis : list) {
                HashMap map = new HashMap();
                map.put("name", bsis.getName());
                this.bsisMapList.add(map);
            }
            this.bsisListView.setAdapter((ListAdapter) new FontSizeListAdapter(this.context, this.bsisMapList, android.R.layout.simple_list_item_multiple_choice, new String[]{"name"}, new int[]{android.R.id.text1}, R.dimen.text_size));
            AlertDialog alertDialogCreate = positiveButton.create();
            alertDialogCreate.show();
            this.innerDialog.setDialog(alertDialogCreate);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void addCheckedBsisToNote() {
            StringBuilder sb = new StringBuilder();
            SparseBooleanArray checkedItemPositions = this.bsisListView.getCheckedItemPositions();
            ArrayList arrayList = new ArrayList();
            for (int i = 0; i < checkedItemPositions.size(); i++) {
                if (checkedItemPositions.valueAt(i)) {
                    arrayList.add(this.bsisMapList.get(checkedItemPositions.keyAt(i)).get("name").toString());
                }
            }
            for (int i2 = 0; i2 < arrayList.size(); i2++) {
                sb.append((String) arrayList.get(i2));
                if (i2 != arrayList.size() - 1) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            int selectionStart = this.editText.getSelectionStart();
            this.editText.getText().replace(selectionStart, this.editText.getSelectionEnd(), sb.toString());
            this.editText.setSelection(selectionStart + sb.length());
        }
    }
}
