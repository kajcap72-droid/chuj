package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum NoteStatus {
    NEW("Nowa"),
    CHANGED("Zmieniona"),
    SENT("Wysłana"),
    ERROR("Błąd");

    private final String description;

    NoteStatus(String str) {
        this.description = str;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.description;
    }
}
