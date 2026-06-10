package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum AlarmCallStatus {
    RINGING(0),
    ANSWERED(1),
    REJECTED(2),
    MISSED(3);

    private final int number;

    AlarmCallStatus(int i) {
        this.number = i;
    }

    public int getNumber() {
        return this.number;
    }

    public static AlarmCallStatus fromNumber(int i) {
        for (AlarmCallStatus alarmCallStatus : values()) {
            if (alarmCallStatus.getNumber() == i) {
                return alarmCallStatus;
            }
        }
        return null;
    }
}
