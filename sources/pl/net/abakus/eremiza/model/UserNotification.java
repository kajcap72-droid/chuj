package pl.net.abakus.eremiza.model;

/* JADX INFO: loaded from: classes2.dex */
public class UserNotification {
    private boolean sendAdmin;
    private boolean sendAlarm;
    private boolean sendAlarmStatus;
    private boolean sendByNotification;
    private boolean sendCcAlarm;
    private boolean sendCcAlarmStatus;
    private boolean sendChat;
    private boolean sendNote;

    public boolean getSendByNotification() {
        return this.sendByNotification;
    }

    public void setSendByNotification(boolean z) {
        this.sendByNotification = z;
    }

    public boolean getSendAlarm() {
        return this.sendAlarm;
    }

    public void setSendAlarm(boolean z) {
        this.sendAlarm = z;
    }

    public boolean getSendAlarmStatus() {
        return this.sendAlarmStatus;
    }

    public void setSendAlarmStatus(boolean z) {
        this.sendAlarmStatus = z;
    }

    public boolean getSendCcAlarm() {
        return this.sendCcAlarm;
    }

    public void setSendCcAlarm(boolean z) {
        this.sendCcAlarm = z;
    }

    public boolean getSendCcAlarmStatus() {
        return this.sendCcAlarmStatus;
    }

    public void setSendCcAlarmStatus(boolean z) {
        this.sendCcAlarmStatus = z;
    }

    public boolean getSendChat() {
        return this.sendChat;
    }

    public void setSendChat(boolean z) {
        this.sendChat = z;
    }

    public boolean getSendNote() {
        return this.sendNote;
    }

    public void setSendNote(boolean z) {
        this.sendNote = z;
    }

    public boolean getSendAdmin() {
        return this.sendAdmin;
    }

    public void setSendAdmin(boolean z) {
        this.sendAdmin = z;
    }
}
