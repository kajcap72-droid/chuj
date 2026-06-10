package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Date;
import pl.net.abakus.eremiza.model.enums.NoteStatus;

/* JADX INFO: loaded from: classes2.dex */
public class Note implements Parcelable {
    public static final Parcelable.Creator<Note> CREATOR = new Parcelable.Creator<Note>() { // from class: pl.net.abakus.eremiza.model.Note.1
        @Override // android.os.Parcelable.Creator
        public Note createFromParcel(Parcel parcel) {
            return new Note(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public Note[] newArray(int i) {
            return new Note[i];
        }
    };
    private Date aquired;
    private long bsisId;
    private String content;
    private boolean deleted;
    private transient Long id;
    private Date modified;
    private long recVerNo;
    private Long remizaId;
    private transient NoteStatus status = NoteStatus.NEW;
    private String title;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public Note() {
    }

    public Note(Parcel parcel) {
        long j = parcel.readLong();
        if (j != Long.MIN_VALUE) {
            setId(Long.valueOf(j));
        } else {
            setId(null);
        }
        setBsisId(parcel.readLong());
        setAquired(new Date(parcel.readLong()));
        setTitle(parcel.readString());
        setContent(parcel.readString());
        setStatus(NoteStatus.values()[parcel.readInt()]);
        long j2 = parcel.readLong();
        if (j2 != Long.MIN_VALUE) {
            setRemizaId(Long.valueOf(j2));
        } else {
            setRemizaId(null);
        }
        setModified(new Date(parcel.readLong()));
        setRecVerNo(parcel.readLong());
        setDeleted(parcel.readInt() == 1);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(getId() != null ? getId().longValue() : Long.MIN_VALUE);
        parcel.writeLong(getBsisId());
        parcel.writeLong(getAquired().getTime());
        parcel.writeString(getTitle());
        parcel.writeString(getContent());
        parcel.writeInt(getStatus().ordinal());
        parcel.writeLong(getRemizaId() != null ? getRemizaId().longValue() : Long.MIN_VALUE);
        parcel.writeLong(getModified().getTime());
        parcel.writeLong(getRecVerNo());
        parcel.writeInt(isDeleted() ? 1 : 0);
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long l) {
        this.id = l;
    }

    public Long getRemizaId() {
        return this.remizaId;
    }

    public void setRemizaId(Long l) {
        this.remizaId = l;
    }

    public long getBsisId() {
        return this.bsisId;
    }

    public void setBsisId(long j) {
        this.bsisId = j;
    }

    public Date getAquired() {
        return this.aquired;
    }

    public void setAquired(Date date) {
        this.aquired = date;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String str) {
        this.title = str;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String str) {
        this.content = str;
    }

    public Date getModified() {
        return this.modified;
    }

    public void setModified(Date date) {
        this.modified = date;
    }

    public long getRecVerNo() {
        return this.recVerNo;
    }

    public void setRecVerNo(long j) {
        this.recVerNo = j;
    }

    public boolean isDeleted() {
        return this.deleted;
    }

    public void setDeleted(boolean z) {
        this.deleted = z;
    }

    public NoteStatus getStatus() {
        return this.status;
    }

    public void setStatus(NoteStatus noteStatus) {
        this.status = noteStatus;
    }

    public boolean isValid() {
        return (getAquired() == null || getModified() == null) ? false : true;
    }
}
