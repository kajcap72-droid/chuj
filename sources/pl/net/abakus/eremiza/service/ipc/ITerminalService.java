package pl.net.abakus.eremiza.service.ipc;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import java.util.List;
import pl.net.abakus.eremiza.model.Alarm;
import pl.net.abakus.eremiza.model.GeoPos;
import pl.net.abakus.eremiza.model.MediaEntry;
import pl.net.abakus.eremiza.service.ipc.ITerminalServiceCallback;

/* JADX INFO: loaded from: classes2.dex */
public interface ITerminalService extends IInterface {
    public static final String DESCRIPTOR = "pl.net.abakus.eremiza.service.ipc.ITerminalService";

    public static class Default implements ITerminalService {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void clearMediaQueue() throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void configure(ServiceConfiguration serviceConfiguration, boolean z) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void dismissStatusButton() throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public List<GeoPos> getGpxRecording() throws RemoteException {
            return null;
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public int getGpxRecordingState() throws RemoteException {
            return 0;
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public int getLocationReportingState() throws RemoteException {
            return 0;
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void registerCallback(ITerminalServiceCallback iTerminalServiceCallback) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void sendMedia(MediaEntry mediaEntry) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void setConnectionState(boolean z) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void setLocationReporting(int i, int i2, int i3) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void setPrevLocationReporting() throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void showOngoingAlarm(Alarm alarm, boolean z) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void showStatusButton(boolean z) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void startGpxRecording(boolean z) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void stopGpxRecording(boolean z) throws RemoteException {
        }

        @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
        public void unregisterCallback(ITerminalServiceCallback iTerminalServiceCallback) throws RemoteException {
        }
    }

    void clearMediaQueue() throws RemoteException;

    void configure(ServiceConfiguration serviceConfiguration, boolean z) throws RemoteException;

    void dismissStatusButton() throws RemoteException;

    List<GeoPos> getGpxRecording() throws RemoteException;

    int getGpxRecordingState() throws RemoteException;

    int getLocationReportingState() throws RemoteException;

    void registerCallback(ITerminalServiceCallback iTerminalServiceCallback) throws RemoteException;

    void sendMedia(MediaEntry mediaEntry) throws RemoteException;

    void setConnectionState(boolean z) throws RemoteException;

    void setLocationReporting(int i, int i2, int i3) throws RemoteException;

    void setPrevLocationReporting() throws RemoteException;

    void showOngoingAlarm(Alarm alarm, boolean z) throws RemoteException;

    void showStatusButton(boolean z) throws RemoteException;

    void startGpxRecording(boolean z) throws RemoteException;

    void stopGpxRecording(boolean z) throws RemoteException;

    void unregisterCallback(ITerminalServiceCallback iTerminalServiceCallback) throws RemoteException;

    public static abstract class Stub extends Binder implements ITerminalService {
        static final int TRANSACTION_clearMediaQueue = 10;
        static final int TRANSACTION_configure = 3;
        static final int TRANSACTION_dismissStatusButton = 16;
        static final int TRANSACTION_getGpxRecording = 11;
        static final int TRANSACTION_getGpxRecordingState = 12;
        static final int TRANSACTION_getLocationReportingState = 4;
        static final int TRANSACTION_registerCallback = 1;
        static final int TRANSACTION_sendMedia = 9;
        static final int TRANSACTION_setConnectionState = 8;
        static final int TRANSACTION_setLocationReporting = 5;
        static final int TRANSACTION_setPrevLocationReporting = 6;
        static final int TRANSACTION_showOngoingAlarm = 7;
        static final int TRANSACTION_showStatusButton = 15;
        static final int TRANSACTION_startGpxRecording = 13;
        static final int TRANSACTION_stopGpxRecording = 14;
        static final int TRANSACTION_unregisterCallback = 2;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, ITerminalService.DESCRIPTOR);
        }

        public static ITerminalService asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(ITerminalService.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof ITerminalService)) {
                return (ITerminalService) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i >= 1 && i <= 16777215) {
                parcel.enforceInterface(ITerminalService.DESCRIPTOR);
            }
            if (i == 1598968902) {
                parcel2.writeString(ITerminalService.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case 1:
                    registerCallback(ITerminalServiceCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case 2:
                    unregisterCallback(ITerminalServiceCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case 3:
                    configure((ServiceConfiguration) _Parcel.readTypedObject(parcel, ServiceConfiguration.CREATOR), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 4:
                    int locationReportingState = getLocationReportingState();
                    parcel2.writeNoException();
                    parcel2.writeInt(locationReportingState);
                    return true;
                case 5:
                    setLocationReporting(parcel.readInt(), parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case 6:
                    setPrevLocationReporting();
                    parcel2.writeNoException();
                    return true;
                case 7:
                    showOngoingAlarm((Alarm) _Parcel.readTypedObject(parcel, Alarm.CREATOR), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 8:
                    setConnectionState(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 9:
                    sendMedia((MediaEntry) _Parcel.readTypedObject(parcel, MediaEntry.CREATOR));
                    parcel2.writeNoException();
                    return true;
                case 10:
                    clearMediaQueue();
                    parcel2.writeNoException();
                    return true;
                case 11:
                    List<GeoPos> gpxRecording = getGpxRecording();
                    parcel2.writeNoException();
                    _Parcel.writeTypedList(parcel2, gpxRecording, 1);
                    return true;
                case 12:
                    int gpxRecordingState = getGpxRecordingState();
                    parcel2.writeNoException();
                    parcel2.writeInt(gpxRecordingState);
                    return true;
                case 13:
                    startGpxRecording(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 14:
                    stopGpxRecording(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 15:
                    showStatusButton(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case 16:
                    dismissStatusButton();
                    parcel2.writeNoException();
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements ITerminalService {
            private IBinder mRemote;

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return ITerminalService.DESCRIPTOR;
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void registerCallback(ITerminalServiceCallback iTerminalServiceCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    parcelObtain.writeStrongInterface(iTerminalServiceCallback);
                    this.mRemote.transact(1, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void unregisterCallback(ITerminalServiceCallback iTerminalServiceCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    parcelObtain.writeStrongInterface(iTerminalServiceCallback);
                    this.mRemote.transact(2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void configure(ServiceConfiguration serviceConfiguration, boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    _Parcel.writeTypedObject(parcelObtain, serviceConfiguration, 0);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(3, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public int getLocationReportingState() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    this.mRemote.transact(4, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void setLocationReporting(int i, int i2, int i3) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    parcelObtain.writeInt(i3);
                    this.mRemote.transact(5, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void setPrevLocationReporting() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    this.mRemote.transact(6, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void showOngoingAlarm(Alarm alarm, boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    _Parcel.writeTypedObject(parcelObtain, alarm, 0);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(7, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void setConnectionState(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(8, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void sendMedia(MediaEntry mediaEntry) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    _Parcel.writeTypedObject(parcelObtain, mediaEntry, 0);
                    this.mRemote.transact(9, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void clearMediaQueue() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    this.mRemote.transact(10, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public List<GeoPos> getGpxRecording() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    this.mRemote.transact(11, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.createTypedArrayList(GeoPos.CREATOR);
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public int getGpxRecordingState() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    this.mRemote.transact(12, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void startGpxRecording(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(13, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void stopGpxRecording(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(14, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void showStatusButton(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    parcelObtain.writeInt(z ? 1 : 0);
                    this.mRemote.transact(15, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // pl.net.abakus.eremiza.service.ipc.ITerminalService
            public void dismissStatusButton() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(ITerminalService.DESCRIPTOR);
                    this.mRemote.transact(16, parcelObtain, parcelObtain2, 0);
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

        /* JADX INFO: Access modifiers changed from: private */
        public static <T extends Parcelable> void writeTypedList(Parcel parcel, List<T> list, int i) {
            if (list == null) {
                parcel.writeInt(-1);
                return;
            }
            int size = list.size();
            parcel.writeInt(size);
            for (int i2 = 0; i2 < size; i2++) {
                writeTypedObject(parcel, list.get(i2), i);
            }
        }
    }
}
