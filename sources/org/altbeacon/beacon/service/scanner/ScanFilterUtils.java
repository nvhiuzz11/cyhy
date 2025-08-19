package org.altbeacon.beacon.service.scanner;

import android.bluetooth.le.ScanFilter;
import android.os.ParcelUuid;
import android.util.Log;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ble.BluetoothControl;
import com.hyll.export.UtilsVar;
import java.util.ArrayList;
import java.util.List;
import org.altbeacon.beacon.BeaconParser;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class ScanFilterUtils {
    public static final String TAG = "ScanFilterUtils";

    class ScanFilterData {
        public byte[] filter;
        public int manufacturer;
        public byte[] mask;
        public Long serviceUuid = null;

        ScanFilterData() {
        }
    }

    public List<ScanFilter> createWildcardScanFilters() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new ScanFilter.Builder().build());
        return arrayList;
    }

    public List<ScanFilterData> createScanFilterDataForBeaconParser(BeaconParser beaconParser) {
        ArrayList arrayList = new ArrayList();
        for (int i : beaconParser.getHardwareAssistManufacturers()) {
            Long serviceUuid = beaconParser.getServiceUuid();
            long jLongValue = beaconParser.getMatchingBeaconTypeCode().longValue();
            int matchingBeaconTypeCodeStartOffset = beaconParser.getMatchingBeaconTypeCodeStartOffset();
            int matchingBeaconTypeCodeEndOffset = beaconParser.getMatchingBeaconTypeCodeEndOffset();
            int i2 = (matchingBeaconTypeCodeEndOffset + 1) - 2;
            byte[] bArr = new byte[0];
            byte[] bArr2 = new byte[0];
            if (i2 > 0) {
                bArr = new byte[i2];
                bArr2 = new byte[i2];
                byte[] bArrLongToByteArray = BeaconParser.longToByteArray(jLongValue, (matchingBeaconTypeCodeEndOffset - matchingBeaconTypeCodeStartOffset) + 1);
                for (int i3 = 2; i3 <= matchingBeaconTypeCodeEndOffset; i3++) {
                    int i4 = i3 - 2;
                    if (i3 < matchingBeaconTypeCodeStartOffset) {
                        bArr[i4] = 0;
                        bArr2[i4] = 0;
                    } else {
                        bArr[i4] = bArrLongToByteArray[i3 - matchingBeaconTypeCodeStartOffset];
                        bArr2[i4] = -1;
                    }
                }
            }
            ScanFilterData scanFilterData = new ScanFilterData();
            scanFilterData.manufacturer = i;
            scanFilterData.filter = bArr;
            scanFilterData.mask = bArr2;
            scanFilterData.serviceUuid = serviceUuid;
            arrayList.add(scanFilterData);
        }
        return arrayList;
    }

    public List<ScanFilter> createScanFiltersForBeaconParsers(List<BeaconParser> list) {
        ArrayList arrayList = new ArrayList();
        ScanFilter.Builder builder = new ScanFilter.Builder();
        if (!BluetoothControl.MY_SERVICE_UUID_SERVICE.isEmpty()) {
            String str = BluetoothControl.MY_SERVICE_UUID_SERVICE.length() == 4 ? String.format("0000%s-0000-1000-8000-00805f9b34fb", BluetoothControl.MY_SERVICE_UUID_SERVICE) : BluetoothControl.MY_SERVICE_UUID_SERVICE;
            ParcelUuid parcelUuidFromString = ParcelUuid.fromString(str);
            ParcelUuid parcelUuidFromString2 = ParcelUuid.fromString("FFFFFFFF-FFFF-FFFF-FFFF-FFFFFFFFFFFF");
            if (LogManager.isVerboseLoggingEnabled()) {
                LogManager.d(TAG, "making scan filter for service: " + str + " " + parcelUuidFromString, new Object[0]);
                LogManager.d(TAG, "making scan filter with service mask: FFFFFFFF-FFFF-FFFF-FFFF-FFFFFFFFFFFF " + parcelUuidFromString2, new Object[0]);
            }
            builder.setServiceUuid(parcelUuidFromString, parcelUuidFromString2);
            ScanFilter scanFilterBuild = builder.build();
            if (LogManager.isVerboseLoggingEnabled()) {
                LogManager.d(TAG, "Set up a scan filter: " + scanFilterBuild, new Object[0]);
            }
            arrayList.add(scanFilterBuild);
        }
        return arrayList;
    }

    public List<ScanFilter> createScanFiltersForBackgroundUUID() {
        String str;
        ArrayList arrayList = new ArrayList();
        ScanFilter.Builder builder = new ScanFilter.Builder();
        if (!BluetoothControl.MY_SERVICE_UUID_SERVICE.isEmpty()) {
            if (BluetoothControl.MY_SERVICE_UUID_SERVICE.length() == 4) {
                str = String.format("0000%s-0000-1000-8000-00805f9b34fb", BluetoothControl.MY_SERVICE_UUID_SERVICE);
            } else {
                str = BluetoothControl.MY_SERVICE_UUID_SERVICE;
                UtilsApp.checkAppStatus();
                Log.e("UtilsApp.checkInit ", "ScanFilterHelper ");
            }
            ParcelUuid parcelUuidFromString = ParcelUuid.fromString(str);
            ParcelUuid parcelUuidFromString2 = ParcelUuid.fromString("FFFFFFFF-FFFF-FFFF-FFFF-FFFFFFFFFFFF");
            if (LogManager.isVerboseLoggingEnabled()) {
                LogManager.d(TAG, "making scan filter for service: " + str + " " + parcelUuidFromString, new Object[0]);
                LogManager.d(TAG, "making scan filter with service mask: FFFFFFFF-FFFF-FFFF-FFFF-FFFFFFFFFFFF " + parcelUuidFromString2, new Object[0]);
            }
            builder.setServiceUuid(parcelUuidFromString, parcelUuidFromString2);
            ScanFilter scanFilterBuild = builder.build();
            if (LogManager.isVerboseLoggingEnabled()) {
                LogManager.d(TAG, "Set up a scan filter: " + scanFilterBuild, new Object[0]);
            }
            arrayList.add(scanFilterBuild);
        }
        return arrayList;
    }

    public List<ScanFilter> createScanFiltersForBackgroundName() {
        ArrayList arrayList = new ArrayList();
        ScanFilter.Builder builder = new ScanFilter.Builder();
        if (MyApplication.isBackground()) {
            builder.setDeviceName(UtilsField.btname());
            ScanFilter scanFilterBuild = builder.build();
            if (LogManager.isVerboseLoggingEnabled()) {
                LogManager.d(TAG, "Set up a scan filter: " + scanFilterBuild, new Object[0]);
            }
            arrayList.add(scanFilterBuild);
            ScanFilter.Builder builder2 = new ScanFilter.Builder();
            builder2.setDeviceName("OBDBLE");
            ScanFilter scanFilterBuild2 = builder2.build();
            if (LogManager.isVerboseLoggingEnabled()) {
                LogManager.d(TAG, "Set up a scan filter: " + scanFilterBuild2, new Object[0]);
            }
            arrayList.add(scanFilterBuild2);
            ScanFilter.Builder builder3 = new ScanFilter.Builder();
            builder3.setDeviceName("hyllibeacon");
            ScanFilter scanFilterBuild3 = builder3.build();
            if (LogManager.isVerboseLoggingEnabled()) {
                LogManager.d(TAG, "Set up a scan filter: " + scanFilterBuild3, new Object[0]);
            }
            arrayList.add(scanFilterBuild3);
            if (!UtilsVar.getBTMac(UtilsField.tid()).isEmpty()) {
                ScanFilter.Builder builder4 = new ScanFilter.Builder();
                builder4.setDeviceAddress(UtilsVar.getBTMac(UtilsField.tid()));
                ScanFilter scanFilterBuild4 = builder4.build();
                arrayList.add(scanFilterBuild4);
                if (LogManager.isVerboseLoggingEnabled()) {
                    LogManager.d(TAG, "Set up a scan filter: " + scanFilterBuild4, new Object[0]);
                }
            }
        }
        return arrayList;
    }
}
