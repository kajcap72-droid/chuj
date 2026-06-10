package pl.net.abakus.eremiza.controls;

import android.app.TimePickerDialog;
import android.view.View;
import android.widget.EditText;
import android.widget.TimePicker;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class TimeOnClickListener implements View.OnClickListener {
    private DialogContainer dialogContainer;
    private EditText timeEdit;
    private SimpleDateFormat timeFormat;

    public TimeOnClickListener(EditText editText, SimpleDateFormat simpleDateFormat, DialogContainer dialogContainer) {
        this.timeEdit = editText;
        this.timeFormat = simpleDateFormat;
        this.dialogContainer = dialogContainer;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        final Calendar calendar = Calendar.getInstance();
        try {
            calendar.setTime(this.timeFormat.parse(this.timeEdit.getText().toString()));
        } catch (ParseException e) {
            Utils.log(e, "Błąd parsowania czasu: ");
        }
        this.dialogContainer.setDialog(new TimePickerDialog(view.getContext(), new TimePickerDialog.OnTimeSetListener() { // from class: pl.net.abakus.eremiza.controls.TimeOnClickListener.1
            @Override // android.app.TimePickerDialog.OnTimeSetListener
            public void onTimeSet(TimePicker timePicker, int i, int i2) {
                calendar.set(11, i);
                calendar.set(12, i2);
                calendar.set(13, 0);
                calendar.set(14, 0);
                TimeOnClickListener.this.timeEdit.setText(TimeOnClickListener.this.timeFormat.format(calendar.getTime()));
            }
        }, calendar.get(11), calendar.get(12), true));
        this.dialogContainer.getDialog().show();
    }
}
