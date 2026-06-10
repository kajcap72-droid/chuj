package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum StatusEvent {
    EVENT_2("Wyjazd", 2),
    EVENT_3("Przybycie na miejsce", 3),
    EVENT_4("Koniec działań", 4),
    EVENT_5("Powrót do bazy", 5);

    private final String description;
    private final int number;

    StatusEvent(String str, int i) {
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

    public static StatusEvent fromNumber(int i) {
        for (StatusEvent statusEvent : values()) {
            if (statusEvent.getNumber() == i) {
                return statusEvent;
            }
        }
        return null;
    }
}
