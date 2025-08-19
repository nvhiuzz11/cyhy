package org.altbeacon.beacon;

import java.util.Collection;

/* loaded from: classes2.dex */
public interface RangeNotifier {
    void didRangeBeaconsInRegion(Collection<Beacon> collection, Region region);
}
