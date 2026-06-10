package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum SyncKind {
    ALARM(0),
    NOTE(1),
    ALARM_STATUS(2),
    CHAT_MESSAGE(3),
    ALARM_DELIVERY(4),
    NEW_USER(5);

    private final int number;

    SyncKind(int i) {
        this.number = i;
    }

    public int getNumber() {
        return this.number;
    }

    public static SyncKind fromNumber(int i) {
        for (SyncKind syncKind : values()) {
            if (syncKind.getNumber() == i) {
                return syncKind;
            }
        }
        return null;
    }
}
