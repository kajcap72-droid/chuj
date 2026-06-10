package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum AlarmKind {
    MOBILE("Aplikacja mobilna", 0),
    SWD("SWD-ST", 1),
    TGB("TGB", 2),
    COMBAT_TEST("Gotowość bojowa", 3);

    private final String description;
    private final int number;

    AlarmKind(String str, int i) {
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

    public static AlarmKind fromNumber(int i) {
        for (AlarmKind alarmKind : values()) {
            if (alarmKind.getNumber() == i) {
                return alarmKind;
            }
        }
        return null;
    }
}
