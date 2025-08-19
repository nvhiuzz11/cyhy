package org.altbeacon.beacon.service;

import android.content.Context;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.altbeacon.beacon.BeaconManager;
import org.altbeacon.beacon.BeaconParser;
import org.altbeacon.beacon.Region;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class ScanState implements Serializable {
    public static int MIN_SCAN_JOB_INTERVAL_MILLIS = 300000;
    private static final String STATUS_PRESERVATION_FILE_NAME = "android-beacon-library-scan-state";
    private static final String TAG = "ScanState";
    private static final String TEMP_STATUS_PRESERVATION_FILE_NAME = "android-beacon-library-scan-state-temp";
    private long mBackgroundBetweenScanPeriod;
    private boolean mBackgroundMode;
    private long mBackgroundScanPeriod;
    private transient Context mContext;
    private long mForegroundBetweenScanPeriod;
    private long mForegroundScanPeriod;
    private transient MonitoringStatus mMonitoringStatus;
    private Map<Region, RangeState> mRangedRegionState = new HashMap();
    private Set<BeaconParser> mBeaconParsers = new HashSet();
    private ExtraDataBeaconTracker mExtraBeaconDataTracker = new ExtraDataBeaconTracker();
    private long mLastScanStartTimeMillis = 0;

    public Boolean getBackgroundMode() {
        return Boolean.valueOf(this.mBackgroundMode);
    }

    public void setBackgroundMode(Boolean bool) {
        this.mBackgroundMode = bool.booleanValue();
    }

    public Long getBackgroundBetweenScanPeriod() {
        return Long.valueOf(this.mBackgroundBetweenScanPeriod);
    }

    public void setBackgroundBetweenScanPeriod(Long l) {
        this.mBackgroundBetweenScanPeriod = l.longValue();
    }

    public Long getBackgroundScanPeriod() {
        return Long.valueOf(this.mBackgroundScanPeriod);
    }

    public void setBackgroundScanPeriod(Long l) {
        this.mBackgroundScanPeriod = l.longValue();
    }

    public Long getForegroundBetweenScanPeriod() {
        return Long.valueOf(this.mForegroundBetweenScanPeriod);
    }

    public void setForegroundBetweenScanPeriod(Long l) {
        this.mForegroundBetweenScanPeriod = l.longValue();
    }

    public Long getForegroundScanPeriod() {
        return Long.valueOf(this.mForegroundScanPeriod);
    }

    public void setForegroundScanPeriod(Long l) {
        this.mForegroundScanPeriod = l.longValue();
    }

    public ScanState(Context context) {
        this.mContext = context;
    }

    public MonitoringStatus getMonitoringStatus() {
        return this.mMonitoringStatus;
    }

    public void setMonitoringStatus(MonitoringStatus monitoringStatus) {
        this.mMonitoringStatus = monitoringStatus;
    }

    public Map<Region, RangeState> getRangedRegionState() {
        return this.mRangedRegionState;
    }

    public void setRangedRegionState(Map<Region, RangeState> map) {
        this.mRangedRegionState = map;
    }

    public ExtraDataBeaconTracker getExtraBeaconDataTracker() {
        return this.mExtraBeaconDataTracker;
    }

    public void setExtraBeaconDataTracker(ExtraDataBeaconTracker extraDataBeaconTracker) {
        this.mExtraBeaconDataTracker = extraDataBeaconTracker;
    }

    public Set<BeaconParser> getBeaconParsers() {
        return this.mBeaconParsers;
    }

    public void setBeaconParsers(Set<BeaconParser> set) {
        this.mBeaconParsers = set;
    }

    public long getLastScanStartTimeMillis() {
        return this.mLastScanStartTimeMillis;
    }

    public void setLastScanStartTimeMillis(long j) {
        this.mLastScanStartTimeMillis = j;
    }

    /* JADX WARN: Removed duplicated region for block: B:109:? A[Catch: all -> 0x00e7, SYNTHETIC, TRY_ENTER, TryCatch #4 {, blocks: (B:10:0x001a, B:11:0x001d, B:61:0x008c, B:62:0x0091, B:64:0x0095, B:65:0x009c, B:66:0x00de, B:49:0x006e, B:57:0x0084, B:70:0x00e3, B:75:0x00eb, B:76:0x00ee), top: B:88:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:46:0x0054 A[Catch: all -> 0x0074, TryCatch #11 {all -> 0x0074, blocks: (B:7:0x0010, B:8:0x0016, B:44:0x0050, B:46:0x0054, B:47:0x005e), top: B:97:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:47:0x005e A[Catch: all -> 0x0074, TRY_LEAVE, TryCatch #11 {all -> 0x0074, blocks: (B:7:0x0010, B:8:0x0016, B:44:0x0050, B:46:0x0054, B:47:0x005e), top: B:97:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:61:0x008c A[Catch: all -> 0x00e7, TRY_ENTER, TryCatch #4 {, blocks: (B:10:0x001a, B:11:0x001d, B:61:0x008c, B:62:0x0091, B:64:0x0095, B:65:0x009c, B:66:0x00de, B:49:0x006e, B:57:0x0084, B:70:0x00e3, B:75:0x00eb, B:76:0x00ee), top: B:88:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:64:0x0095 A[Catch: all -> 0x00e7, TryCatch #4 {, blocks: (B:10:0x001a, B:11:0x001d, B:61:0x008c, B:62:0x0091, B:64:0x0095, B:65:0x009c, B:66:0x00de, B:49:0x006e, B:57:0x0084, B:70:0x00e3, B:75:0x00eb, B:76:0x00ee), top: B:88:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:89:0x006e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:91:0x00eb A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:93:0x001d A[EXC_TOP_SPLITTER, PHI: r4 r5
      0x001d: PHI (r4v7 java.io.ObjectInputStream) = 
      (r4v5 java.io.ObjectInputStream)
      (r4v6 java.io.ObjectInputStream)
      (r4v16 java.io.ObjectInputStream)
      (r4v16 java.io.ObjectInputStream)
      (r4v16 java.io.ObjectInputStream)
     binds: [B:50:0x0071, B:58:0x0087, B:9:0x0018, B:79:0x001d, B:10:0x001a] A[DONT_GENERATE, DONT_INLINE]
      0x001d: PHI (r5v7 org.altbeacon.beacon.service.ScanState) = 
      (r5v2 org.altbeacon.beacon.service.ScanState)
      (r5v3 org.altbeacon.beacon.service.ScanState)
      (r5v18 org.altbeacon.beacon.service.ScanState)
      (r5v18 org.altbeacon.beacon.service.ScanState)
      (r5v18 org.altbeacon.beacon.service.ScanState)
     binds: [B:50:0x0071, B:58:0x0087, B:9:0x0018, B:79:0x001d, B:10:0x001a] A[DONT_GENERATE, DONT_INLINE], SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:98:0x00e3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static org.altbeacon.beacon.service.ScanState restore(android.content.Context r10) {
        /*
            Method dump skipped, instructions count: 241
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: org.altbeacon.beacon.service.ScanState.restore(android.content.Context):org.altbeacon.beacon.service.ScanState");
    }

    /* JADX WARN: Removed duplicated region for block: B:30:0x00a4 A[Catch: all -> 0x00c6, TryCatch #5 {, blocks: (B:9:0x0017, B:10:0x001a, B:28:0x004a, B:30:0x00a4, B:31:0x00ab, B:33:0x00b1, B:34:0x00b8, B:35:0x00bd, B:25:0x0044, B:39:0x00c2, B:44:0x00ca, B:45:0x00cd), top: B:61:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:33:0x00b1 A[Catch: all -> 0x00c6, TryCatch #5 {, blocks: (B:9:0x0017, B:10:0x001a, B:28:0x004a, B:30:0x00a4, B:31:0x00ab, B:33:0x00b1, B:34:0x00b8, B:35:0x00bd, B:25:0x0044, B:39:0x00c2, B:44:0x00ca, B:45:0x00cd), top: B:61:0x0005 }] */
    /* JADX WARN: Removed duplicated region for block: B:59:0x00c2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:62:0x00ca A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:70:? A[Catch: all -> 0x00c6, SYNTHETIC, TRY_ENTER, TryCatch #5 {, blocks: (B:9:0x0017, B:10:0x001a, B:28:0x004a, B:30:0x00a4, B:31:0x00ab, B:33:0x00b1, B:34:0x00b8, B:35:0x00bd, B:25:0x0044, B:39:0x00c2, B:44:0x00ca, B:45:0x00cd), top: B:61:0x0005 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void save() {
        /*
            r9 = this;
            java.lang.Class<org.altbeacon.beacon.service.ScanState> r0 = org.altbeacon.beacon.service.ScanState.class
            monitor-enter(r0)
            r1 = 0
            r2 = 0
            android.content.Context r3 = r9.mContext     // Catch: java.lang.Throwable -> L28 java.io.IOException -> L2e
            java.lang.String r4 = "android-beacon-library-scan-state-temp"
            java.io.FileOutputStream r3 = r3.openFileOutput(r4, r2)     // Catch: java.lang.Throwable -> L28 java.io.IOException -> L2e
            java.io.ObjectOutputStream r4 = new java.io.ObjectOutputStream     // Catch: java.lang.Throwable -> L20 java.io.IOException -> L23
            r4.<init>(r3)     // Catch: java.lang.Throwable -> L20 java.io.IOException -> L23
            r4.writeObject(r9)     // Catch: java.io.IOException -> L1e java.lang.Throwable -> Lbf
            if (r3 == 0) goto L1a
            r3.close()     // Catch: java.io.IOException -> L1a java.lang.Throwable -> Lc6
        L1a:
            r4.close()     // Catch: java.io.IOException -> L4a java.lang.Throwable -> Lc6
            goto L4a
        L1e:
            r1 = move-exception
            goto L32
        L20:
            r2 = move-exception
            r4 = r1
            goto L2b
        L23:
            r4 = move-exception
            r8 = r4
            r4 = r1
            r1 = r8
            goto L32
        L28:
            r2 = move-exception
            r3 = r1
            r4 = r3
        L2b:
            r1 = r2
            goto Lc0
        L2e:
            r3 = move-exception
            r4 = r1
            r1 = r3
            r3 = r4
        L32:
            java.lang.String r5 = org.altbeacon.beacon.service.ScanState.TAG     // Catch: java.lang.Throwable -> Lbf
            java.lang.String r6 = "Error while saving scan status to file: "
            r7 = 1
            java.lang.Object[] r7 = new java.lang.Object[r7]     // Catch: java.lang.Throwable -> Lbf
            java.lang.String r1 = r1.getMessage()     // Catch: java.lang.Throwable -> Lbf
            r7[r2] = r1     // Catch: java.lang.Throwable -> Lbf
            org.altbeacon.beacon.logging.LogManager.e(r5, r6, r7)     // Catch: java.lang.Throwable -> Lbf
            if (r3 == 0) goto L47
            r3.close()     // Catch: java.io.IOException -> L47 java.lang.Throwable -> Lc6
        L47:
            if (r4 == 0) goto L4a
            goto L1a
        L4a:
            java.io.File r1 = new java.io.File     // Catch: java.lang.Throwable -> Lc6
            android.content.Context r3 = r9.mContext     // Catch: java.lang.Throwable -> Lc6
            java.io.File r3 = r3.getFilesDir()     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r4 = "android-beacon-library-scan-state"
            r1.<init>(r3, r4)     // Catch: java.lang.Throwable -> Lc6
            java.io.File r3 = new java.io.File     // Catch: java.lang.Throwable -> Lc6
            android.content.Context r4 = r9.mContext     // Catch: java.lang.Throwable -> Lc6
            java.io.File r4 = r4.getFilesDir()     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r5 = "android-beacon-library-scan-state-temp"
            r3.<init>(r4, r5)     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r4 = org.altbeacon.beacon.service.ScanState.TAG     // Catch: java.lang.Throwable -> Lc6
            java.lang.StringBuilder r5 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> Lc6
            r5.<init>()     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r6 = "Temp file is "
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r6 = r3.getAbsolutePath()     // Catch: java.lang.Throwable -> Lc6
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r5 = r5.toString()     // Catch: java.lang.Throwable -> Lc6
            java.lang.Object[] r6 = new java.lang.Object[r2]     // Catch: java.lang.Throwable -> Lc6
            org.altbeacon.beacon.logging.LogManager.d(r4, r5, r6)     // Catch: java.lang.Throwable -> Lc6
            java.lang.StringBuilder r5 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> Lc6
            r5.<init>()     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r6 = "Perm file is "
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r6 = r1.getAbsolutePath()     // Catch: java.lang.Throwable -> Lc6
            java.lang.StringBuilder r5 = r5.append(r6)     // Catch: java.lang.Throwable -> Lc6
            java.lang.String r5 = r5.toString()     // Catch: java.lang.Throwable -> Lc6
            java.lang.Object[] r6 = new java.lang.Object[r2]     // Catch: java.lang.Throwable -> Lc6
            org.altbeacon.beacon.logging.LogManager.d(r4, r5, r6)     // Catch: java.lang.Throwable -> Lc6
            boolean r5 = r1.delete()     // Catch: java.lang.Throwable -> Lc6
            if (r5 != 0) goto Lab
            java.lang.String r5 = "Error while saving scan status to file: Cannot delete existing file."
            java.lang.Object[] r6 = new java.lang.Object[r2]     // Catch: java.lang.Throwable -> Lc6
            org.altbeacon.beacon.logging.LogManager.e(r4, r5, r6)     // Catch: java.lang.Throwable -> Lc6
        Lab:
            boolean r1 = r3.renameTo(r1)     // Catch: java.lang.Throwable -> Lc6
            if (r1 != 0) goto Lb8
            java.lang.String r1 = "Error while saving scan status to file: Cannot rename temp file."
            java.lang.Object[] r2 = new java.lang.Object[r2]     // Catch: java.lang.Throwable -> Lc6
            org.altbeacon.beacon.logging.LogManager.e(r4, r1, r2)     // Catch: java.lang.Throwable -> Lc6
        Lb8:
            org.altbeacon.beacon.service.MonitoringStatus r1 = r9.mMonitoringStatus     // Catch: java.lang.Throwable -> Lc6
            r1.saveMonitoringStatusIfOn()     // Catch: java.lang.Throwable -> Lc6
            monitor-exit(r0)     // Catch: java.lang.Throwable -> Lc6
            return
        Lbf:
            r1 = move-exception
        Lc0:
            if (r3 == 0) goto Lc8
            r3.close()     // Catch: java.lang.Throwable -> Lc6 java.io.IOException -> Lc8
            goto Lc8
        Lc6:
            r1 = move-exception
            goto Lce
        Lc8:
            if (r4 == 0) goto Lcd
            r4.close()     // Catch: java.lang.Throwable -> Lc6 java.io.IOException -> Lcd
        Lcd:
            throw r1     // Catch: java.lang.Throwable -> Lc6
        Lce:
            monitor-exit(r0)     // Catch: java.lang.Throwable -> Lc6
            throw r1
        */
        throw new UnsupportedOperationException("Method not decompiled: org.altbeacon.beacon.service.ScanState.save():void");
    }

    public int getScanJobIntervalMillis() {
        long jLongValue;
        long jLongValue2;
        if (getBackgroundMode().booleanValue()) {
            jLongValue = getBackgroundScanPeriod().longValue();
            jLongValue2 = getBackgroundBetweenScanPeriod().longValue();
        } else {
            jLongValue = getForegroundScanPeriod().longValue();
            jLongValue2 = getForegroundBetweenScanPeriod().longValue();
        }
        long j = jLongValue + jLongValue2;
        int i = MIN_SCAN_JOB_INTERVAL_MILLIS;
        return j > ((long) i) ? (int) j : i;
    }

    public int getScanJobRuntimeMillis() {
        long jLongValue;
        LogManager.d(TAG, "ScanState says background mode for ScanJob is " + getBackgroundMode(), new Object[0]);
        if (getBackgroundMode().booleanValue()) {
            jLongValue = getBackgroundScanPeriod().longValue();
        } else {
            jLongValue = getForegroundScanPeriod().longValue();
        }
        if (!getBackgroundMode().booleanValue()) {
            int i = MIN_SCAN_JOB_INTERVAL_MILLIS;
            if (jLongValue < i) {
                return i;
            }
        }
        return (int) jLongValue;
    }

    public void applyChanges(BeaconManager beaconManager) {
        this.mBeaconParsers = new HashSet(beaconManager.getBeaconParsers());
        this.mForegroundScanPeriod = beaconManager.getForegroundScanPeriod();
        this.mForegroundBetweenScanPeriod = beaconManager.getForegroundBetweenScanPeriod();
        this.mBackgroundScanPeriod = beaconManager.getBackgroundScanPeriod();
        this.mBackgroundBetweenScanPeriod = beaconManager.getBackgroundBetweenScanPeriod();
        this.mBackgroundMode = beaconManager.getBackgroundMode();
        ArrayList arrayList = new ArrayList(this.mMonitoringStatus.regions());
        ArrayList arrayList2 = new ArrayList(this.mRangedRegionState.keySet());
        ArrayList arrayList3 = new ArrayList(beaconManager.getMonitoredRegions());
        ArrayList arrayList4 = new ArrayList(beaconManager.getRangedRegions());
        String str = TAG;
        LogManager.d(str, "ranged regions: old=" + arrayList2.size() + " new=" + arrayList4.size(), new Object[0]);
        LogManager.d(str, "monitored regions: old=" + arrayList.size() + " new=" + arrayList3.size(), new Object[0]);
        Iterator it = arrayList4.iterator();
        while (it.hasNext()) {
            Region region = (Region) it.next();
            if (!arrayList2.contains(region)) {
                LogManager.d(TAG, "Starting ranging region: " + region, new Object[0]);
                this.mRangedRegionState.put(region, new RangeState(new Callback(this.mContext.getPackageName())));
            }
        }
        Iterator it2 = arrayList2.iterator();
        while (it2.hasNext()) {
            Region region2 = (Region) it2.next();
            if (!arrayList4.contains(region2)) {
                LogManager.d(TAG, "Stopping ranging region: " + region2, new Object[0]);
                this.mRangedRegionState.remove(region2);
            }
        }
        LogManager.d(TAG, "Updated state with " + arrayList4.size() + " ranging regions and " + arrayList3.size() + " monitoring regions.", new Object[0]);
        save();
    }
}
