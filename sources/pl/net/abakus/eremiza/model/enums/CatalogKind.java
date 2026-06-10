package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum CatalogKind {
    INCIDENT_KIND(0),
    INCIDENT_SUB_KIND(1),
    CHAT_MESSAGE_TEMPLATE(2);

    private final int number;

    CatalogKind(int i) {
        this.number = i;
    }

    public int getNumber() {
        return this.number;
    }

    public static CatalogKind fromNumber(int i) {
        for (CatalogKind catalogKind : values()) {
            if (catalogKind.getNumber() == i) {
                return catalogKind;
            }
        }
        return null;
    }
}
