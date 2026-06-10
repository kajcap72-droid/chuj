package pl.net.abakus.eremiza.framework;

import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import java.util.concurrent.atomic.AtomicBoolean;

/* JADX INFO: loaded from: classes2.dex */
public class SoftKeyboard implements View.OnFocusChangeListener {
    private static final int CLEAR_FOCUS = 0;
    private int[] coords;
    private Handler handler = new Handler(new Handler.Callback() { // from class: pl.net.abakus.eremiza.framework.SoftKeyboard.1
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message message) {
            if (message.what != 0) {
                return false;
            }
            if (SoftKeyboard.this.tempView == null) {
                return true;
            }
            SoftKeyboard.this.tempView.clearFocus();
            SoftKeyboard.this.tempView = null;
            return true;
        }
    });
    private volatile boolean isKeyboardShow;
    private ViewGroup layout;
    private int layoutBottom;
    private SoftKeyboardChangesThread softKeyboardThread;
    private View tempView;

    public interface SoftKeyboardChanged {
        void onSoftKeyboardHide();

        void onSoftKeyboardShow();
    }

    public SoftKeyboard(ViewGroup viewGroup) {
        this.layout = viewGroup;
        keyboardHideByDefault();
        initEditTexts(viewGroup);
        this.coords = new int[2];
        this.isKeyboardShow = false;
        SoftKeyboardChangesThread softKeyboardChangesThread = new SoftKeyboardChangesThread();
        this.softKeyboardThread = softKeyboardChangesThread;
        softKeyboardChangesThread.start();
    }

    public void setSoftKeyboardCallback(SoftKeyboardChanged softKeyboardChanged) {
        this.softKeyboardThread.setCallback(softKeyboardChanged);
    }

    public void unRegisterSoftKeyboardCallback() {
        this.softKeyboardThread.stopThread();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getLayoutCoordinates() {
        this.layout.getLocationOnScreen(this.coords);
        return this.coords[1] + this.layout.getHeight();
    }

    private void keyboardHideByDefault() {
        this.layout.setFocusable(true);
        this.layout.setFocusableInTouchMode(true);
    }

    private void initEditTexts(ViewGroup viewGroup) {
        int childCount = viewGroup.getChildCount();
        for (int i = 0; i <= childCount - 1; i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt instanceof ViewGroup) {
                initEditTexts((ViewGroup) childAt);
            }
            if (childAt instanceof EditText) {
                EditText editText = (EditText) childAt;
                editText.setOnFocusChangeListener(this);
                editText.setCursorVisible(true);
            }
        }
    }

    @Override // android.view.View.OnFocusChangeListener
    public void onFocusChange(View view, boolean z) {
        if (z) {
            this.tempView = view;
            if (this.isKeyboardShow) {
                return;
            }
            this.layoutBottom = getLayoutCoordinates();
            this.softKeyboardThread.keyboardOpened();
            this.isKeyboardShow = true;
        }
    }

    private class SoftKeyboardChangesThread extends Thread {
        private SoftKeyboardChanged callback;
        private AtomicBoolean started = new AtomicBoolean(true);

        public SoftKeyboardChangesThread() {
        }

        public void setCallback(SoftKeyboardChanged softKeyboardChanged) {
            this.callback = softKeyboardChanged;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            while (this.started.get()) {
                synchronized (this) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                int layoutCoordinates = SoftKeyboard.this.getLayoutCoordinates();
                while (layoutCoordinates == SoftKeyboard.this.layoutBottom && this.started.get()) {
                    layoutCoordinates = SoftKeyboard.this.getLayoutCoordinates();
                }
                if (this.started.get()) {
                    this.callback.onSoftKeyboardShow();
                }
                while (layoutCoordinates >= SoftKeyboard.this.layoutBottom && this.started.get()) {
                    layoutCoordinates = SoftKeyboard.this.getLayoutCoordinates();
                }
                while (layoutCoordinates != SoftKeyboard.this.layoutBottom && this.started.get()) {
                    synchronized (this) {
                        try {
                            wait(500L);
                        } catch (InterruptedException e2) {
                            Thread.currentThread().interrupt();
                        }
                    }
                    layoutCoordinates = SoftKeyboard.this.getLayoutCoordinates();
                }
                if (this.started.get()) {
                    this.callback.onSoftKeyboardHide();
                }
                if (SoftKeyboard.this.isKeyboardShow && this.started.get()) {
                    SoftKeyboard.this.isKeyboardShow = false;
                }
                if (this.started.get()) {
                    SoftKeyboard.this.handler.obtainMessage(0).sendToTarget();
                }
            }
        }

        public void keyboardOpened() {
            synchronized (this) {
                notify();
            }
        }

        public void stopThread() {
            synchronized (this) {
                this.started.set(false);
                notify();
            }
        }
    }
}
