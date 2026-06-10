package pl.net.abakus.eremiza.model;

import pl.net.abakus.eremiza.model.enums.BsisKind;

/* JADX INFO: loaded from: classes2.dex */
public class Bsis {
    private String cryptonym;
    private long id;
    private Integer kind;
    private transient BsisKind kindEnum;
    private String name;

    public long getId() {
        return this.id;
    }

    public void setId(long j) {
        this.id = j;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String str) {
        this.name = str;
    }

    public BsisKind getKind() {
        Integer num;
        if (this.kindEnum == null && (num = this.kind) != null) {
            this.kindEnum = BsisKind.fromNumber(num.intValue());
        }
        return this.kindEnum;
    }

    public void setKind(BsisKind bsisKind) {
        this.kindEnum = bsisKind;
        this.kind = bsisKind != null ? Integer.valueOf(bsisKind.getNumber()) : null;
    }

    public String getCryptonym() {
        return this.cryptonym;
    }

    public void setCryptonym(String str) {
        this.cryptonym = str;
    }
}
