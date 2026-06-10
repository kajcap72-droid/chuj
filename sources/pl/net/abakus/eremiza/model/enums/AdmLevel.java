package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum AdmLevel {
    VOIVODESHIP("Województwo", 2),
    DISTRICT("Powiat", 4),
    MUNICIPALITY("Gmina", 5);

    private final String description;
    private final int number;

    AdmLevel(String str, int i) {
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

    public static AdmLevel fromNumber(int i) {
        for (AdmLevel admLevel : values()) {
            if (admLevel.getNumber() == i) {
                return admLevel;
            }
        }
        return null;
    }
}
