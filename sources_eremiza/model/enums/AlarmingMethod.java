package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum AlarmingMethod {
    NONE("Brak", 0),
    MOBILE_APPLICATION("Aplikacja mobilna", 1),
    PHONE_CONNECTION("Połącznie telefoniczne", 2);

    private final String description;
    private final int number;

    AlarmingMethod(String str, int i) {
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

    public static AlarmingMethod fromNumber(int i) {
        for (AlarmingMethod alarmingMethod : values()) {
            if (alarmingMethod.getNumber() == i) {
                return alarmingMethod;
            }
        }
        return null;
    }
}
