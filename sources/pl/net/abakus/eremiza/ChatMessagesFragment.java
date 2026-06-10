package pl.net.abakus.eremiza;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.app.ListFragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.view.ViewCompat;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import pl.net.abakus.eremiza.events.ISyncMessageReceivedListener;
import pl.net.abakus.eremiza.events.SyncMessageEventObject;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.framework.Connectivity;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.SoftKeyboard;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.CatalogValue;
import pl.net.abakus.eremiza.model.ChatMessage;
import pl.net.abakus.eremiza.model.enums.CatalogKind;
import pl.net.abakus.eremiza.model.enums.NoteStatus;
import pl.net.abakus.eremiza.model.enums.SyncKind;

/* JADX INFO: loaded from: classes2.dex */
public class ChatMessagesFragment extends ListFragment {
    private static boolean showing;
    private Button buttonMore;
    private Button buttonSend;
    private AlertDialog dialog;
    private EditText editTextContent;
    private Handler handler;
    private ViewGroup mainView;
    private SoftKeyboard softKeyboard;
    private List<CatalogValue> templateList = new ArrayList();
    private List<ChatMessage> chatMessageList = new ArrayList();
    private SimpleDateFormat timeFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
    private SimpleDateFormat hourFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private SimpleDateFormat sameDayFormat = new SimpleDateFormat("ddMMyyyy", Locale.getDefault());
    private ISyncMessageReceivedListener syncMessageReceivedListener = new ISyncMessageReceivedListener() { // from class: pl.net.abakus.eremiza.ChatMessagesFragment.2
        @Override // pl.net.abakus.eremiza.events.ISyncMessageReceivedListener
        public void onNewSyncMessageReceived(final SyncMessageEventObject syncMessageEventObject) {
            if (syncMessageEventObject.getSyncMessage().getSyncKind() == SyncKind.CHAT_MESSAGE) {
                ChatMessagesFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.ChatMessagesFragment.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        int size = ChatMessagesFragment.this.chatMessageList.size() - 1;
                        if (syncMessageEventObject.getSyncMessage().getChatMessage() != null) {
                            size = ChatMessagesFragment.this.getChatMessageIndex(syncMessageEventObject.getSyncMessage().getChatMessage());
                            if (size >= 0) {
                                ChatMessagesFragment.this.chatMessageList.remove(size);
                                if (!syncMessageEventObject.getSyncMessage().getChatMessage().isDeleted()) {
                                    ChatMessagesFragment.this.chatMessageList.add(size, syncMessageEventObject.getSyncMessage().getChatMessage());
                                }
                            } else if (!syncMessageEventObject.getSyncMessage().getChatMessage().isDeleted()) {
                                ChatMessagesFragment.this.chatMessageList.add(syncMessageEventObject.getSyncMessage().getChatMessage());
                                size = ChatMessagesFragment.this.chatMessageList.size() - 1;
                            }
                            if (ChatMessagesFragment.this.chatMessageList.size() > 1) {
                                Collections.sort(ChatMessagesFragment.this.chatMessageList, new Comparator<ChatMessage>() { // from class: pl.net.abakus.eremiza.ChatMessagesFragment.2.1.1
                                    @Override // java.util.Comparator
                                    public int compare(ChatMessage chatMessage, ChatMessage chatMessage2) {
                                        return chatMessage.getAquired().compareTo(chatMessage2.getAquired());
                                    }
                                });
                            }
                        } else if (Operations.getInstance().getCurrentUser() != null && ChatMessagesFragment.this.getActivity() != null) {
                            ChatMessagesFragment.this.chatMessageList = new DatabaseAdapter(ChatMessagesFragment.this.getActivity()).getChatMessageList(Operations.getInstance().getCurrentUser().getBsisOuId(), 10, 0);
                            Collections.reverse(ChatMessagesFragment.this.chatMessageList);
                            if (ChatMessagesFragment.this.chatMessageList.size() < 10) {
                                ChatMessagesFragment.this.buttonMore.setEnabled(false);
                            }
                            size = ChatMessagesFragment.this.chatMessageList.size() - 1;
                        }
                        ChatMessagesFragment.this.reloadChatMessageList(size);
                    }
                });
            }
        }
    };

    public interface ChatMessageCallbacks {
        void onShowChatMessage(ChatMessage chatMessage, Integer num);
    }

    public ChatMessagesFragment() {
        showing = false;
        setArguments(new Bundle());
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        showing = false;
        super.onCreate(bundle);
        setHasOptionsMenu(true);
        this.handler = new Handler();
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        this.softKeyboard = new SoftKeyboard(this.mainView);
        if (Operations.getInstance().getCurrentUser() != null) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(getActivity());
            this.templateList = databaseAdapter.getCatalogValueList(CatalogKind.CHAT_MESSAGE_TEMPLATE, String.valueOf(Operations.getInstance().getCurrentUser().getBsisOuId()));
            List<ChatMessage> chatMessageList = databaseAdapter.getChatMessageList(Operations.getInstance().getCurrentUser().getBsisOuId(), 10, 0);
            this.chatMessageList = chatMessageList;
            Collections.reverse(chatMessageList);
        }
        setHandlers();
        if (this.chatMessageList.size() < 10) {
            this.buttonMore.setEnabled(false);
        }
        reloadChatMessageList(this.chatMessageList.size() - 1);
        Operations.getInstance().addSyncMessageReceivedListener(this.syncMessageReceivedListener);
    }

    @Override // android.app.Fragment
    public void onStart() {
        super.onStart();
        loadFromArguments(getArguments());
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        showing = true;
        ViewGroup viewGroup2 = (ViewGroup) layoutInflater.inflate(R.layout.fragment_chat_messages, viewGroup, false);
        this.mainView = viewGroup2;
        this.buttonMore = (Button) viewGroup2.findViewById(R.id.buttonMore);
        this.buttonSend = (Button) this.mainView.findViewById(R.id.buttonSend);
        this.editTextContent = (EditText) this.mainView.findViewById(R.id.editTextContent);
        return this.mainView;
    }

    @Override // android.app.ListFragment, android.app.Fragment
    public void onDestroyView() {
        showing = false;
        Operations.getInstance().removeSyncMessageReceivedListener(this.syncMessageReceivedListener);
        Operations.getInstance().clearNotification(7);
        if (Operations.getInstance().getCurrentUser() != null) {
            new DatabaseAdapter(getActivity()).setChatMessagesRead(Operations.getInstance().getCurrentUser().getBsisOuId());
        }
        this.softKeyboard.unRegisterSoftKeyboardCallback();
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        super.onDestroyView();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.chat, menu);
        menu.findItem(R.id.action_choose_template).setVisible(this.templateList.size() > 0);
        super.onCreateOptionsMenu(menu, menuInflater);
    }

    @Override // android.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_choose_template) {
            chooseTemplate();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    public static boolean isShowing() {
        return showing;
    }

    public void loadFromArguments(Bundle bundle) {
        Operations.getInstance().clearNotification(7);
        if (bundle != null && bundle.containsKey("chat_message")) {
            int chatMessageIndex = getChatMessageIndex((ChatMessage) bundle.getParcelable("chat_message"));
            if (chatMessageIndex < 0 || getView() == null) {
                return;
            }
            setSelection(chatMessageIndex);
            return;
        }
        if (this.chatMessageList == null || getView() == null) {
            return;
        }
        setSelection(this.chatMessageList.size() - 1);
    }

    private void setHandlers() {
        this.buttonSend.setOnClickListener(new ButtonSendOnClickListener());
        this.buttonMore.setOnClickListener(new ButtonMoreOnClickListener());
        this.softKeyboard.setSoftKeyboardCallback(new SoftKeyboardChangedListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reloadChatMessageList(int i) {
        Activity activity = getActivity();
        if (activity != null) {
            ArrayList arrayList = new ArrayList();
            Calendar calendar = Calendar.getInstance();
            Date time = calendar.getTime();
            calendar.add(5, -1);
            Date time2 = calendar.getTime();
            Iterator<ChatMessage> it = this.chatMessageList.iterator();
            while (it.hasNext()) {
                addItem(arrayList, it.next(), time, time2);
            }
            setListAdapter(new ColorAdapter(activity, arrayList, R.layout.chat_message_list_item, new String[]{"bsisName", "aquired"}, new int[]{R.id.textViewBsisName, R.id.textViewAquired}));
            if (getView() != null) {
                setSelection(i);
            }
        }
    }

    private void addItem(List<Map<String, Object>> list, ChatMessage chatMessage, Date date, Date date2) {
        HashMap map = new HashMap();
        map.put("bsisName", chatMessage.getBsisName());
        if (chatMessage.getStatus() == NoteStatus.SENT) {
            long minutes = TimeUnit.MILLISECONDS.toMinutes(date.getTime() - chatMessage.getAquired().getTime());
            if (minutes < 60) {
                map.put("aquired", minutes + " min. temu");
            } else if (this.sameDayFormat.format(date).equals(this.sameDayFormat.format(chatMessage.getAquired()))) {
                map.put("aquired", "Dzisiaj, " + this.hourFormat.format(chatMessage.getAquired()));
            } else if (this.sameDayFormat.format(date2).equals(this.sameDayFormat.format(chatMessage.getAquired()))) {
                map.put("aquired", "Wczoraj, " + this.hourFormat.format(chatMessage.getAquired()));
            } else {
                map.put("aquired", this.timeFormat.format(chatMessage.getAquired()));
            }
        } else if (chatMessage.getStatus() == NoteStatus.ERROR) {
            map.put("aquired", "błąd wysyłania");
        } else {
            map.put("aquired", "wysyłanie...");
        }
        list.add(map);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getChatMessageIndex(ChatMessage chatMessage) {
        if (chatMessage == null || this.chatMessageList == null) {
            return -1;
        }
        for (int i = 0; i < this.chatMessageList.size(); i++) {
            if (Utils.equals(this.chatMessageList.get(i).getId(), chatMessage.getId())) {
                return i;
            }
        }
        return -1;
    }

    private void chooseTemplate() {
        ArrayList arrayList = new ArrayList();
        Iterator<CatalogValue> it = this.templateList.iterator();
        while (it.hasNext()) {
            arrayList.add(it.next().getName());
        }
        this.dialog = new AlertDialog.Builder(getActivity()).setTitle(R.string.choose_template).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).setItems((CharSequence[]) arrayList.toArray(new CharSequence[0]), new DialogInterface.OnClickListener() { // from class: pl.net.abakus.eremiza.ChatMessagesFragment.1
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                ChatMessagesFragment.this.dialog = new ProgressDialog(ChatMessagesFragment.this.getActivity());
                ChatMessagesFragment.this.dialog.setCancelable(false);
                ChatMessagesFragment.this.dialog.setTitle("Wysyłanie");
                ChatMessagesFragment.this.dialog.setMessage("Trwa wysyłanie wiadomości...");
                ChatMessagesFragment.this.dialog.show();
                ChatMessagesFragment chatMessagesFragment = ChatMessagesFragment.this;
                chatMessagesFragment.new SendChatMessagesTask(chatMessagesFragment, chatMessagesFragment.dialog).execute(((CatalogValue) ChatMessagesFragment.this.templateList.get(i)).getName());
            }
        }).show();
    }

    private class ButtonSendOnClickListener implements View.OnClickListener {
        private ButtonSendOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!Utils.isStringNullOrEmptyOrWhitespace(ChatMessagesFragment.this.editTextContent.getText().toString())) {
                ChatMessagesFragment.this.dialog = new ProgressDialog(ChatMessagesFragment.this.getActivity());
                ChatMessagesFragment.this.dialog.setCancelable(false);
                ChatMessagesFragment.this.dialog.setTitle("Wysyłanie");
                ChatMessagesFragment.this.dialog.setMessage("Trwa wysyłanie wiadomości...");
                ChatMessagesFragment.this.dialog.show();
                ChatMessagesFragment chatMessagesFragment = ChatMessagesFragment.this;
                chatMessagesFragment.new SendChatMessagesTask(chatMessagesFragment, chatMessagesFragment.dialog).execute(ChatMessagesFragment.this.editTextContent.getText().toString());
                return;
            }
            Toast.makeText(ChatMessagesFragment.this.getActivity(), "Proszę wprowadzić treść wiadomości!", 1).show();
        }
    }

    private class ButtonMoreOnClickListener implements View.OnClickListener {
        private ButtonMoreOnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Connectivity.isConnected(ChatMessagesFragment.this.getActivity())) {
                ChatMessagesFragment.this.dialog = new ProgressDialog(ChatMessagesFragment.this.getActivity());
                ChatMessagesFragment.this.dialog.setTitle("Ładowanie");
                ChatMessagesFragment.this.dialog.setMessage("Trwa ładowanie listy wiadomości...");
                ChatMessagesFragment.this.dialog.show();
                ChatMessagesFragment chatMessagesFragment = ChatMessagesFragment.this;
                chatMessagesFragment.new GetChatMessagesTask(chatMessagesFragment, chatMessagesFragment.dialog).execute(10, Integer.valueOf(ChatMessagesFragment.this.chatMessageList.size()));
                return;
            }
            if (Operations.getInstance().getCurrentUser() != null) {
                List<ChatMessage> chatMessageList = new DatabaseAdapter(ChatMessagesFragment.this.getActivity()).getChatMessageList(Operations.getInstance().getCurrentUser().getBsisOuId(), 10, ChatMessagesFragment.this.chatMessageList.size());
                if (chatMessageList.size() > 0) {
                    Collections.reverse(chatMessageList);
                    ChatMessagesFragment.this.chatMessageList.addAll(0, chatMessageList);
                    ChatMessagesFragment.this.reloadChatMessageList(0);
                    if (chatMessageList.size() < 10) {
                        ChatMessagesFragment.this.buttonMore.setEnabled(false);
                        return;
                    }
                    return;
                }
                Toast.makeText(ChatMessagesFragment.this.getActivity(), "Brak kolejnych wiadomości", 1).show();
                ChatMessagesFragment.this.buttonMore.setEnabled(false);
            }
        }
    }

    private class SoftKeyboardChangedListener implements SoftKeyboard.SoftKeyboardChanged {
        @Override // pl.net.abakus.eremiza.framework.SoftKeyboard.SoftKeyboardChanged
        public void onSoftKeyboardHide() {
        }

        private SoftKeyboardChangedListener() {
        }

        @Override // pl.net.abakus.eremiza.framework.SoftKeyboard.SoftKeyboardChanged
        public void onSoftKeyboardShow() {
            ChatMessagesFragment.this.handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.ChatMessagesFragment.SoftKeyboardChangedListener.1
                @Override // java.lang.Runnable
                public void run() {
                    if (ChatMessagesFragment.this.getView() == null || !ChatMessagesFragment.this.isAdded()) {
                        return;
                    }
                    ChatMessagesFragment.this.setSelection(ChatMessagesFragment.this.chatMessageList.size() - 1);
                }
            }, 500L);
        }
    }

    private class SendChatMessagesTask extends AsyncTask<String, Void, ApiSendStatus> {
        private final AlertDialog busyDialog;
        private ChatMessage chatMessage;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public SendChatMessagesTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public ApiSendStatus doInBackground(String... strArr) {
            ChatMessage chatMessage = new ChatMessage();
            this.chatMessage = chatMessage;
            chatMessage.setRead(true);
            this.chatMessage.setContent(strArr[0]);
            return Operations.getInstance().sendChatMessage(this.chatMessage, true);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(ApiSendStatus apiSendStatus) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            ChatMessagesFragment.this.chatMessageList.add(this.chatMessage);
            Iterator it = ChatMessagesFragment.this.chatMessageList.iterator();
            while (it.hasNext()) {
                ((ChatMessage) it.next()).setRead(true);
            }
            ChatMessagesFragment chatMessagesFragment = ChatMessagesFragment.this;
            chatMessagesFragment.reloadChatMessageList(chatMessagesFragment.chatMessageList.size() - 1);
            ChatMessagesFragment.this.editTextContent.setText("");
            Operations.getInstance().clearNotification(7);
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }
    }

    private class GetChatMessagesTask extends AsyncTask<Integer, Void, List<ChatMessage>> {
        private final AlertDialog busyDialog;
        private final Context context;
        private final WeakReference<Fragment> fragmentWeakRef;

        public GetChatMessagesTask(Fragment fragment, AlertDialog alertDialog) {
            this.context = fragment.getActivity();
            this.busyDialog = alertDialog;
            this.fragmentWeakRef = new WeakReference<>(fragment);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public List<ChatMessage> doInBackground(Integer... numArr) {
            DatabaseAdapter databaseAdapter = new DatabaseAdapter(this.context);
            List<ChatMessage> chatMessageList = Operations.getInstance().getChatMessageList(numArr[0].intValue(), numArr[1].intValue());
            for (int size = chatMessageList.size() - 1; size >= 0; size--) {
                try {
                    if (chatMessageList.get(size).isValid()) {
                        chatMessageList.get(size).setId(databaseAdapter.getChatMessageId(chatMessageList.get(size).getRemizaId()));
                        chatMessageList.get(size).setRead(databaseAdapter.isChatMessageRead(chatMessageList.get(size).getId()));
                        chatMessageList.get(size).setStatus(NoteStatus.SENT);
                        databaseAdapter.saveChatMessage(chatMessageList.get(size));
                    }
                } catch (Exception e) {
                    Utils.log(e);
                }
                if (chatMessageList.get(size).isDeleted() || !chatMessageList.get(size).isValid()) {
                    chatMessageList.remove(size);
                }
            }
            return chatMessageList;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(List<ChatMessage> list) {
            if (this.context == null || this.fragmentWeakRef.get() == null || !this.fragmentWeakRef.get().isAdded()) {
                return;
            }
            if (list.size() > 0) {
                Collections.reverse(list);
                ChatMessagesFragment.this.chatMessageList.addAll(0, list);
                ChatMessagesFragment.this.reloadChatMessageList(0);
                if (list.size() < 10) {
                    ChatMessagesFragment.this.buttonMore.setEnabled(false);
                }
            } else {
                Toast.makeText(this.context, "Brak kolejnych wiadomości", 1).show();
                ChatMessagesFragment.this.buttonMore.setEnabled(false);
            }
            AlertDialog alertDialog = this.busyDialog;
            if (alertDialog == null || !alertDialog.isShowing()) {
                return;
            }
            this.busyDialog.dismiss();
        }
    }

    private class ColorAdapter extends SimpleAdapter {
        private Long currentBsisId;
        private int normalMargin;
        private int wideMargin;

        public ColorAdapter(Context context, List<? extends Map<String, ?>> list, int i, String[] strArr, int[] iArr) {
            super(context, list, i, strArr, iArr);
            if (Operations.getInstance().getCurrentUser() != null) {
                this.currentBsisId = Long.valueOf(Operations.getInstance().getCurrentUser().getBsisId());
            }
            this.wideMargin = (int) context.getResources().getDimension(R.dimen.wide_margin);
            this.normalMargin = (int) context.getResources().getDimension(R.dimen.normal_margin);
        }

        @Override // android.widget.SimpleAdapter, android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            View view2 = super.getView(i, view, viewGroup);
            ChatMessage chatMessage = (ChatMessage) ChatMessagesFragment.this.chatMessageList.get(i);
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) ((LinearLayout) view2.findViewById(R.id.layoutItem)).getLayoutParams();
            LinearLayout linearLayout = (LinearLayout) view2.findViewById(R.id.layoutHeader);
            TextView textView = (TextView) view2.findViewById(R.id.textViewBsisName);
            TextView textView2 = (TextView) view2.findViewById(R.id.textViewAquired);
            TextView textView3 = (TextView) view2.findViewById(R.id.textViewContent);
            Long l = this.currentBsisId;
            if (l != null && l.equals(chatMessage.getBsisId())) {
                textView.setTextColor(-1);
                textView2.setTextColor(-1);
                textView3.setTextColor(-1);
                int i2 = this.normalMargin;
                layoutParams.setMargins(i2, i2, this.wideMargin, i2);
                linearLayout.setBackgroundResource(R.drawable.cell_shape_chat_message_sent_header);
                textView3.setBackgroundResource(R.drawable.cell_shape_chat_message_sent);
            } else {
                textView.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                textView2.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                textView3.setTextColor(ViewCompat.MEASURED_STATE_MASK);
                int i3 = this.wideMargin;
                int i4 = this.normalMargin;
                layoutParams.setMargins(i3, i4, i4, i4);
                if (chatMessage.isRead()) {
                    linearLayout.setBackgroundResource(R.drawable.cell_shape_chat_message_received_read_header);
                    textView3.setBackgroundResource(R.drawable.cell_shape_chat_message_received_read);
                } else {
                    linearLayout.setBackgroundResource(R.drawable.cell_shape_chat_message_received_unread_header);
                    textView3.setBackgroundResource(R.drawable.cell_shape_chat_message_received_unread);
                }
            }
            textView3.setMovementMethod(LinkMovementMethod.getInstance());
            textView3.setText(!Utils.isStringNullOrEmpty(chatMessage.getContent()) ? Html.fromHtml(chatMessage.getContent(), 0) : "");
            return view2;
        }
    }
}
