package zune.keeplivelibrary;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes2.dex */
public interface IProgressAidlInterface extends IInterface {

    public static class Default implements IProgressAidlInterface {
        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }

        @Override // zune.keeplivelibrary.IProgressAidlInterface
        public String getServiceName() throws RemoteException {
            return null;
        }
    }

    String getServiceName() throws RemoteException;

    public static abstract class Stub extends Binder implements IProgressAidlInterface {
        private static final String DESCRIPTOR = "zune.keeplivelibrary.IProgressAidlInterface";
        static final int TRANSACTION_getServiceName = 1;

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        public Stub() {
            attachInterface(this, DESCRIPTOR);
        }

        public static IProgressAidlInterface asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IProgressAidlInterface)) {
                return (IProgressAidlInterface) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i != 1) {
                if (i == 1598968902) {
                    parcel2.writeString(DESCRIPTOR);
                    return true;
                }
                return super.onTransact(i, parcel, parcel2, i2);
            }
            parcel.enforceInterface(DESCRIPTOR);
            String serviceName = getServiceName();
            parcel2.writeNoException();
            parcel2.writeString(serviceName);
            return true;
        }

        private static class Proxy implements IProgressAidlInterface {
            public static IProgressAidlInterface sDefaultImpl;
            private IBinder mRemote;

            public String getInterfaceDescriptor() {
                return Stub.DESCRIPTOR;
            }

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            @Override // zune.keeplivelibrary.IProgressAidlInterface
            public String getServiceName() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(Stub.DESCRIPTOR);
                    if (!this.mRemote.transact(1, parcelObtain, parcelObtain2, 0) && Stub.getDefaultImpl() != null) {
                        return Stub.getDefaultImpl().getServiceName();
                    }
                    parcelObtain2.readException();
                    return parcelObtain2.readString();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }

        public static boolean setDefaultImpl(IProgressAidlInterface iProgressAidlInterface) {
            if (Proxy.sDefaultImpl != null) {
                throw new IllegalStateException("setDefaultImpl() called twice");
            }
            if (iProgressAidlInterface == null) {
                return false;
            }
            Proxy.sDefaultImpl = iProgressAidlInterface;
            return true;
        }

        public static IProgressAidlInterface getDefaultImpl() {
            return Proxy.sDefaultImpl;
        }
    }
}
