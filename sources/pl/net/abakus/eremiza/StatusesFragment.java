package pl.net.abakus.eremiza;

import android.app.AlertDialog;
import android.app.Fragment;
import android.os.Bundle;
import android.os.Handler;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.InputDeviceCompat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import pl.net.abakus.eremiza.events.IStatusSentListener;
import pl.net.abakus.eremiza.events.StatusEventObject;
import pl.net.abakus.eremiza.framework.ApiSendStatus;
import pl.net.abakus.eremiza.framework.DatabaseAdapter;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.Status;
import pl.net.abakus.eremiza.model.enums.StatusEvent;
import pl.net.abakus.eremiza.model.enums.StatusState;

/* JADX INFO: loaded from: classes2.dex */
public class StatusesFragment extends Fragment {
    private Button buttonEvent2;
    private Button buttonEvent3;
    private Button buttonEvent4;
    private Button buttonEvent5;
    private AlertDialog dialog;
    private Handler handler;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault());
    private IStatusSentListener statusSentListener = new IStatusSentListener() { // from class: pl.net.abakus.eremiza.StatusesFragment.4
        @Override // pl.net.abakus.eremiza.events.IStatusSentListener
        public void onNewStatusSent(final StatusEventObject statusEventObject) {
            StatusesFragment.this.handler.post(new Runnable() { // from class: pl.net.abakus.eremiza.StatusesFragment.4.1
                @Override // java.lang.Runnable
                public void run() {
                    if (statusEventObject.getStatus() != null) {
                        StatusesFragment.this.changeButtonState(statusEventObject.getStatus().getStatusEvent(), statusEventObject.getSendStatus() == ApiSendStatus.OK ? StatusState.SET : StatusState.ERROR, statusEventObject.getStatus().getAquireTime());
                    } else {
                        StatusesFragment.this.checkButtonStates();
                    }
                }
            });
        }
    };

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
        this.handler = new Handler();
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        setHandlers();
        checkButtonStates();
        Operations.getInstance().addStatusSentListener(this.statusSentListener);
        this.handler.postDelayed(new Runnable() { // from class: pl.net.abakus.eremiza.StatusesFragment.1
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager inputMethodManager;
                if (StatusesFragment.this.getActivity() == null || (inputMethodManager = (InputMethodManager) StatusesFragment.this.getActivity().getSystemService("input_method")) == null || StatusesFragment.this.getView() == null || StatusesFragment.this.getView().getWindowToken() == null) {
                    return;
                }
                inputMethodManager.hideSoftInputFromWindow(StatusesFragment.this.getView().getWindowToken(), 0);
            }
        }, 50L);
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_statuses, viewGroup, false);
        Button button = (Button) viewInflate.findViewById(R.id.buttonEvent2);
        this.buttonEvent2 = button;
        button.setText(StatusEvent.EVENT_2.toString());
        Button button2 = (Button) viewInflate.findViewById(R.id.buttonEvent3);
        this.buttonEvent3 = button2;
        button2.setText(StatusEvent.EVENT_3.toString());
        Button button3 = (Button) viewInflate.findViewById(R.id.buttonEvent4);
        this.buttonEvent4 = button3;
        button3.setText(StatusEvent.EVENT_4.toString());
        Button button4 = (Button) viewInflate.findViewById(R.id.buttonEvent5);
        this.buttonEvent5 = button4;
        button4.setText(StatusEvent.EVENT_5.toString());
        return viewInflate;
    }

    @Override // android.app.Fragment
    public void onDestroyView() {
        Operations.getInstance().removeStatusSentListener(this.statusSentListener);
        AlertDialog alertDialog = this.dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.dialog.dismiss();
        }
        super.onDestroyView();
    }

    @Override // android.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.statuses, menu);
        super.onCreateOptionsMenu(menu, menuInflater);
    }

    @Override // android.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == R.id.action_clear_statuses) {
            Operations.getInstance().clearStatuses();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    public static void changeButtonColor(Button button, StatusState statusState) {
        int i = AnonymousClass5.$SwitchMap$pl$net$abakus$eremiza$model$enums$StatusState[statusState.ordinal()];
        if (i == 1) {
            button.setEnabled(false);
            Utils.changeButtonColor(button, Integer.valueOf(InputDeviceCompat.SOURCE_ANY));
            return;
        }
        if (i == 2) {
            button.setEnabled(true);
            Utils.changeButtonColor(button, Integer.valueOf(SupportMenu.CATEGORY_MASK));
        } else if (i == 3) {
            button.setEnabled(true);
            Utils.changeButtonColor(button, -16711936);
        } else {
            if (i != 4) {
                return;
            }
            button.setEnabled(true);
            Utils.changeButtonColor(button, null);
        }
    }

    private void setHandlers() {
        this.buttonEvent2.setOnClickListener(new ButtonEvent2OnClickListener());
        this.buttonEvent3.setOnClickListener(new ButtonEvent3OnClickListener());
        this.buttonEvent4.setOnClickListener(new ButtonEvent4OnClickListener());
        this.buttonEvent5.setOnClickListener(new ButtonEvent5OnClickListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendStatus(final StatusEvent statusEvent) {
        ContextThemeWrapper contextThemeWrapper = new ContextThemeWrapper(getActivity(), R.style.AppTheme_Dialog);
        View viewInflate = LayoutInflater.from(contextThemeWrapper).inflate(R.layout.dialog_yes_no, new LinearLayout(contextThemeWrapper));
        AlertDialog.Builder builder = new AlertDialog.Builder(contextThemeWrapper);
        builder.setView(viewInflate);
        builder.setCancelable(false).setTitle(R.string.confirmation).setMessage("Czy na pewno chcesz wysłać status \"" + statusEvent.toString() + "\"?");
        this.dialog = builder.create();
        ((Button) viewInflate.findViewById(R.id.buttonYes)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.StatusesFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (StatusesFragment.this.dialog.isShowing()) {
                    StatusesFragment.this.dialog.dismiss();
                }
                Date time = Calendar.getInstance().getTime();
                StatusesFragment.this.changeButtonState(statusEvent, StatusState.PENDING, time);
                Operations.getInstance().sendStatus(statusEvent, time);
            }
        });
        ((Button) viewInflate.findViewById(R.id.buttonNo)).setOnClickListener(new View.OnClickListener() { // from class: pl.net.abakus.eremiza.StatusesFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (StatusesFragment.this.dialog.isShowing()) {
                    StatusesFragment.this.dialog.dismiss();
                }
            }
        });
        this.dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkButtonStates() {
        if (Operations.getInstance().getCurrentUser() != null) {
            List<Status> statuses = new DatabaseAdapter(getActivity()).getStatuses(Operations.getInstance().getCurrentUser().getBsisId());
            for (StatusEvent statusEvent : StatusEvent.values()) {
                Iterator<Status> it = statuses.iterator();
                while (true) {
                    if (it.hasNext()) {
                        Status next = it.next();
                        if (next.getStatusEvent() == statusEvent) {
                            changeButtonState(statusEvent, next.getState(), next.getAquireTime());
                            break;
                        }
                    } else {
                        changeButtonState(statusEvent, StatusState.NEW, null);
                        break;
                    }
                }
            }
        }
    }

    /* JADX INFO: renamed from: pl.net.abakus.eremiza.StatusesFragment$5, reason: invalid class name */
    static /* synthetic */ class AnonymousClass5 {
        static final /* synthetic */ int[] $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent;
        static final /* synthetic */ int[] $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusState;

        static {
            int[] iArr = new int[StatusEvent.values().length];
            $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent = iArr;
            try {
                iArr[StatusEvent.EVENT_2.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent[StatusEvent.EVENT_3.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent[StatusEvent.EVENT_4.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent[StatusEvent.EVENT_5.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            int[] iArr2 = new int[StatusState.values().length];
            $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusState = iArr2;
            try {
                iArr2[StatusState.PENDING.ordinal()] = 1;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusState[StatusState.ERROR.ordinal()] = 2;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusState[StatusState.SET.ordinal()] = 3;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$pl$net$abakus$eremiza$model$enums$StatusState[StatusState.NEW.ordinal()] = 4;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeButtonState(StatusEvent statusEvent, StatusState statusState, Date date) {
        int i = AnonymousClass5.$SwitchMap$pl$net$abakus$eremiza$model$enums$StatusEvent[statusEvent.ordinal()];
        String str = "";
        if (i == 1) {
            changeButtonColor(this.buttonEvent2, statusState);
            Button button = this.buttonEvent2;
            StringBuilder sbAppend = new StringBuilder().append(StatusEvent.EVENT_2.toString());
            if (date != null && statusState != StatusState.NEW) {
                str = "\n\n" + this.sdf.format(date);
            }
            button.setText(sbAppend.append(str).toString());
            return;
        }
        if (i == 2) {
            changeButtonColor(this.buttonEvent3, statusState);
            Button button2 = this.buttonEvent3;
            StringBuilder sbAppend2 = new StringBuilder().append(StatusEvent.EVENT_3.toString());
            if (date != null && statusState != StatusState.NEW) {
                str = "\n\n" + this.sdf.format(date);
            }
            button2.setText(sbAppend2.append(str).toString());
            return;
        }
        if (i == 3) {
            changeButtonColor(this.buttonEvent4, statusState);
            Button button3 = this.buttonEvent4;
            StringBuilder sbAppend3 = new StringBuilder().append(StatusEvent.EVENT_4.toString());
            if (date != null && statusState != StatusState.NEW) {
                str = "\n\n" + this.sdf.format(date);
            }
            button3.setText(sbAppend3.append(str).toString());
            return;
        }
        if (i != 4) {
            return;
        }
        changeButtonColor(this.buttonEvent5, statusState);
        Button button4 = this.buttonEvent5;
        StringBuilder sbAppend4 = new StringBuilder().append(StatusEvent.EVENT_5.toString());
        if (date != null && statusState != StatusState.NEW) {
            str = "\n\n" + this.sdf.format(date);
        }
        button4.setText(sbAppend4.append(str).toString());
    }

    private class ButtonEvent2OnClickListener implements View.OnClickListener {
        private ButtonEvent2OnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            StatusesFragment.this.sendStatus(StatusEvent.EVENT_2);
        }
    }

    private class ButtonEvent3OnClickListener implements View.OnClickListener {
        private ButtonEvent3OnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            StatusesFragment.this.sendStatus(StatusEvent.EVENT_3);
        }
    }

    private class ButtonEvent4OnClickListener implements View.OnClickListener {
        private ButtonEvent4OnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            StatusesFragment.this.sendStatus(StatusEvent.EVENT_4);
        }
    }

    private class ButtonEvent5OnClickListener implements View.OnClickListener {
        private ButtonEvent5OnClickListener() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            StatusesFragment.this.sendStatus(StatusEvent.EVENT_5);
        }
    }
}
