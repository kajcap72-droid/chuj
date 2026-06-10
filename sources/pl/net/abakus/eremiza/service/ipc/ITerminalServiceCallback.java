package pl.net.abakus.eremiza.service.ipc;

import android.location.Location;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import pl.net.abakus.eremiza.model.GeoPos;
import pl.net.abakus.eremiza.model.MediaEntry;
import pl.net.abakus.eremiza.model.SyncMessage;

/* JADX INFO: loaded from: classes2.dex */
public interface ITerminalServiceCallback extends IInterface {
    public static final String DESCRIPTOR = "pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback";

    public static class Default implements ITerminalServiceCallback {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
        public void handleMediaEntryChanged(MediaEntry mediaEntry, boolean z) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
        public void handleNewGpsData(Location location, int i) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
        public void handleNewGpxTrackPoint(GeoPos geoPos, float f) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
        public void handleNewSyncMessage(SyncMessage syncMessage) throws RemoteException {
        }
    }

    void handleMediaEntryChanged(MediaEntry mediaEntry, boolean z) throws RemoteException;

    void handleNewGpsData(Location location, int i) throws RemoteException;

    void handleNewGpxTrackPoint(GeoPos geoPos, float f) throws RemoteException;

    void handleNewSyncMessage(SyncMessage syncMessage) throws RemoteException;

    public static abstract class Stub extends Binder implements ITerminalServiceCallback {
        static final int TRANSACTION_handleMediaEntryChanged = 3;
        static final int TRANSACTION_handleNewGpsData = 1;
        static final int TRANSACTION_handleNewGpxTrackPoint = 4;
        static final int TRANSACTION_handleNewSyncMessage = 2;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, ITerminalServiceCallback.DESCRIPTOR);
        }

        public static ITerminalServiceCallback asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(ITerminalServiceCallback.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof ITerminalServiceCallback)) {
                return (ITerminalServiceCallback) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface(ITerminalServiceCallback.DESCRIPTOR);
            }
            if (i == 1598968902) {
                parcel2.writeString(ITerminalServiceCallback.DESCRIPTOR);
                return true;
            }
            if (i == 1) {
                handleNewGpsData((Location) _Parcel.readTypedObject(parcel, Location.CREATOR), parcel.readInt());
                parcel2.writeNoException();
            } else if (i == 2) {
                handleNewSyncMessage((SyncMessage) _Parcel.readTypedObject(parcel, SyncMessage.CREATOR));
                parcel2.writeNoException();
            } else if (i == 3) {
                handleMediaEntryChanged((MediaEntry) _Parcel.readTypedObject(parcel, MediaEntry.CREATOR), parcel.readInt() != 0);
                parcel2.writeNoException();
            } else if (i == 4) {
                handleNewGpxTrackPoint((GeoPos) _Parcel.readTypedObject(parcel, GeoPos.CREATOR), parcel.readFloat());
                parcel2.writeNoException();
            } else {
                return super.onTransact(i, parcel, parcel2, i2);
            }
            return true;
        }

        private static class Proxy implements ITerminalServiceCallback {
            private IBinder mRemote;

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return ITerminalServiceCallback.DESCRIPTOR;
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
            public void handleNewGpsData(Location location, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalServiceCallback.DESCRIPTOR);
                    _Parcel.writeTypedObject(parcelObtain, location, 0);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
            public void handleNewSyncMessage(SyncMessage syncMessage) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalServiceCallback.DESCRIPTOR);
                    _Parcel.writeTypedObject(parcelObtain, syncMessage, 0);
                    this.mRemote.transact(2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
            public void handleMediaEntryChanged(MediaEntry mediaEntry, boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalServiceCallback.DESCRIPTOR);
                    _Parcel.writeTypedObject(parcelObtain, mediaEntry, 0);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(3, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback
            public void handleNewGpxTrackPoint(GeoPos geoPos, float f) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalServiceCallback.DESCRIPTOR);
                    _Parcel.writeTypedObject(parcelObtain, geoPos, 0);
                    parcelObtain.writeFloat(f);
                    this.mRemote.transact(4, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }

    public static class _Parcel {
        /* JADX INFO: Access modifiers changed from: private */
        public static <T> T readTypedObject(Parcel parcel, Parcelable.Creator<T> creator) {
            if (parcel.readInt() != 0) {
                return creator.createFromParcel(parcel);
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static <T extends Parcelable> void writeTypedObject(Parcel parcel, T t, int i) {
            if (t != null) {
                parcel.writeInt(1);
                t.writeToParcel(parcel, i);
            } else {
                parcel.writeInt(0);
            }
        }
    }
}
