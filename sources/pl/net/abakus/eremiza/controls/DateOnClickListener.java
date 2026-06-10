package pl.net.abakus.eremiza.controls;

import android.app.DatePickerDialog;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class DateOnClickListener implements View.OnClickListener {
    private EditText dateEdit;
    private SimpleDateFormat dateFormat;
    private DialogContainer dialogContainer;

    public DateOnClickListener(EditText editText, SimpleDateFormat simpleDateFormat, DialogContainer dialogContainer) {
        this.dateEdit = editText;
        this.dateFormat = simpleDateFormat;
        this.dialogContainer = dialogContainer;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        final Calendar calendar = Calendar.getInstance();
        try {
            calendar.setTime(this.dateFormat.parse(this.dateEdit.getText().toString()));
        } catch (ParseException e) {
            Utils.log(e, "Błąd parsowania daty: ");
        }
        this.dialogContainer.setDialog(new DatePickerDialog(view.getContext(), new DatePickerDialog.OnDateSetListener() { // from class: pl.net.abakus.eremiza.controls.DateOnClickListener.1
            @Override // android.app.DatePickerDialog.OnDateSetListener
            public void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
                calendar.set(i, i2, i3);
                DateOnClickListener.this.dateEdit.setText(DateOnClickListener.this.dateFormat.format(calendar.getTime()));
            }
        }, calendar.get(1), calendar.get(2), calendar.get(5)));
        this.dialogContainer.getDialog().show();
    }
}
