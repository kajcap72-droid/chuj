package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.Date;
import pl.net.abakus.eremiza.model.enums.NoteStatus;

/* JADX INFO: loaded from: classes2.dex */
public class ChatMessage implements Parcelable {
    public static final Parcelable.Creator<ChatMessage> CREATOR = new Parcelable.Creator<ChatMessage>() { // from class: pl.net.abakus.eremiza.model.ChatMessage.1
        @Override // android.os.Parcelable.Creator
        public ChatMessage createFromParcel(Parcel parcel) {
            return new ChatMessage(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public ChatMessage[] newArray(int i) {
            return new ChatMessage[i];
        }
    };
    private Date aquired;
    private Long bsisId;
    private String bsisName;
    private String content;
    private boolean deleted;
    private transient Long id;
    private Date modified;
    private long ouId;
    private transient boolean read;
    private long recVerNo;
    private Long remizaId;
    private transient NoteStatus status = NoteStatus.NEW;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public ChatMessage() {
    }

    public ChatMessage(Parcel parcel) {
        long j = parcel.readLong();
        if (j != Long.MIN_VALUE) {
            setId(Long.valueOf(j));
        } else {
            setId(null);
        }
        long j2 = parcel.readLong();
        if (j2 != Long.MIN_VALUE) {
            setRemizaId(Long.valueOf(j2));
        } else {
            setRemizaId(null);
        }
        long j3 = parcel.readLong();
        if (j3 != Long.MIN_VALUE) {
            setBsisId(Long.valueOf(j3));
        } else {
            setBsisId(null);
        }
        setOuId(parcel.readLong());
        setBsisName(parcel.readString());
        setAquired(new Date(parcel.readLong()));
        setContent(parcel.readString());
        setRead(parcel.readInt() == 1);
        setStatus(NoteStatus.values()[parcel.readInt()]);
        setModified(new Date(parcel.readLong()));
        setRecVerNo(parcel.readLong());
        setDeleted(parcel.readInt() == 1);
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(getId() != null ? getId().longValue() : Long.MIN_VALUE);
        parcel.writeLong(getRemizaId() != null ? getRemizaId().longValue() : Long.MIN_VALUE);
        parcel.writeLong(getBsisId() != null ? getBsisId().longValue() : Long.MIN_VALUE);
        parcel.writeLong(getOuId());
        parcel.writeString(getBsisName());
        parcel.writeLong(getAquired().getTime());
        parcel.writeString(getContent());
        parcel.writeInt(isRead() ? 1 : 0);
        parcel.writeInt(getStatus().ordinal());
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

    public long getOuId() {
        return this.ouId;
    }

    public void setOuId(long j) {
        this.ouId = j;
    }

    public Long getBsisId() {
        return this.bsisId;
    }

    public void setBsisId(Long l) {
        this.bsisId = l;
    }

    public String getBsisName() {
        return this.bsisName;
    }

    public void setBsisName(String str) {
        this.bsisName = str;
    }

    public Date getAquired() {
        return this.aquired;
    }

    public void setAquired(Date date) {
        this.aquired = date;
    }

    public String getContent() {
        return this.content;
    }

    public void setContent(String str) {
        this.content = str;
    }

    public boolean isRead() {
        return this.read;
    }

    public void setRead(boolean z) {
        this.read = z;
    }

    public NoteStatus getStatus() {
        return this.status;
    }

    public void setStatus(NoteStatus noteStatus) {
        this.status = noteStatus;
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

    public boolean isValid() {
        return (getAquired() == null || getModified() == null) ? false : true;
    }
}
