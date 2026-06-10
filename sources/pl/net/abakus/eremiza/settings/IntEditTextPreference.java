package pl.net.abakus.eremiza.settings;

import android.content.Context;
import android.preference.EditTextPreference;
import android.util.AttributeSet;
import pl.net.abakus.eremiza.framework.Utils;

/* JADX INFO: loaded from: classes2.dex */
public class IntEditTextPreference extends EditTextPreference {
    private int maxValue;
    private int minValue;

    public IntEditTextPreference(Context context) {
        super(context);
        this.minValue = Integer.MIN_VALUE;
        this.maxValue = Integer.MAX_VALUE;
    }

    public IntEditTextPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.minValue = Integer.MIN_VALUE;
        this.maxValue = Integer.MAX_VALUE;
    }

    public IntEditTextPreference(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.minValue = Integer.MIN_VALUE;
        this.maxValue = Integer.MAX_VALUE;
    }

    public IntEditTextPreference(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        this.minValue = Integer.MIN_VALUE;
        this.maxValue = Integer.MAX_VALUE;
    }

    public int getMinValue() {
        return this.minValue;
    }

    public void setMinValue(int i) {
        this.minValue = i;
    }

    public int getMaxValue() {
        return this.maxValue;
    }

    public void setMaxValue(int i) {
        this.maxValue = i;
    }

    @Override // android.preference.EditTextPreference
    public void setText(String str) {
        int iIntValue;
        try {
            iIntValue = Integer.valueOf(str).intValue();
        } catch (Exception e) {
            Utils.log(e, "Błąd parsowania wartości IntEditTextPreference: ");
            iIntValue = 0;
        }
        int i = this.maxValue;
        if (iIntValue > i) {
            super.setText(String.valueOf(i));
            return;
        }
        int i2 = this.minValue;
        if (iIntValue < i2) {
            super.setText(String.valueOf(i2));
        } else {
            super.setText(String.valueOf(iIntValue));
        }
    }

    @Override // android.preference.Preference
    protected String getPersistedString(String str) {
        int persistedInt = getPersistedInt(-1);
        int i = this.maxValue;
        if (persistedInt > i) {
            return String.valueOf(i);
        }
        int i2 = this.minValue;
        if (persistedInt < i2) {
            return String.valueOf(i2);
        }
        return String.valueOf(persistedInt);
    }

    @Override // android.preference.Preference
    protected boolean persistString(String str) {
        int iIntValue;
        try {
            iIntValue = Integer.valueOf(str).intValue();
        } catch (Exception e) {
            Utils.log(e, "Błąd parsowania wartości IntEditTextPreference: ");
            iIntValue = 0;
        }
        int i = this.maxValue;
        if (iIntValue > i) {
            return persistInt(i);
        }
        int i2 = this.minValue;
        if (iIntValue < i2) {
            return persistInt(i2);
        }
        return persistInt(iIntValue);
    }
}
