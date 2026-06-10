package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum AlarmNotificationStatus {
    NOTIFIED("Brak", 0),
    CONFIRMED("Potwierdzony", 1),
    DECLINED("Odrzucony", 2),
    DELIVERED("Dostarczony", 3);

    private final String description;
    private final int number;

    AlarmNotificationStatus(String str, int i) {
        this.description = str;
        this.number = i;
    }

    public int getNumber() {
        return this.number;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.description;
    }

    public static AlarmNotificationStatus fromNumber(int i) {
        for (AlarmNotificationStatus alarmNotificationStatus : values()) {
            if (alarmNotificationStatus.getNumber() == i) {
                return alarmNotificationStatus;
            }
        }
        return null;
    }
}
