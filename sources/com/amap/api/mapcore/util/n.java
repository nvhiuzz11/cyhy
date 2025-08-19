package com.amap.api.mapcore.util;

import android.content.Context;
import android.graphics.Point;
import android.graphics.PointF;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.GestureDetector;
import android.view.MotionEvent;
import com.amap.api.mapcore.util.ad;
import com.amap.api.mapcore.util.ae;
import com.amap.api.mapcore.util.ag;
import com.amap.api.mapcore.util.ah;
import com.amap.api.maps.model.AMapGestureListener;
import com.autonavi.base.ae.gmap.gesture.EAMapPlatformGestureInfo;
import com.autonavi.base.amap.api.mapcore.IAMapDelegate;
import com.autonavi.base.amap.mapcore.message.HoverGestureMapMessage;
import com.autonavi.base.amap.mapcore.message.MoveGestureMapMessage;
import com.autonavi.base.amap.mapcore.message.RotateGestureMapMessage;
import com.autonavi.base.amap.mapcore.message.ScaleGestureMapMessage;

/* compiled from: GlMapGestureDetector.java */
/* loaded from: classes.dex */
public final class n {
    IAMapDelegate a;
    Context b;
    GestureDetector c;
    public AMapGestureListener d;
    private ag e;
    private ae f;
    private ad g;
    private ah h;
    private int r;
    private int s;
    private boolean i = false;
    private int j = 0;
    private int k = 0;
    private int l = 0;
    private int m = 0;
    private int n = 0;
    private boolean o = false;
    private boolean p = false;
    private boolean q = true;
    private Handler t = new Handler(Looper.getMainLooper());

    static /* synthetic */ int g(n nVar) {
        int i = nVar.k;
        nVar.k = i + 1;
        return i;
    }

    static /* synthetic */ int h(n nVar) {
        int i = nVar.l;
        nVar.l = i + 1;
        return i;
    }

    static /* synthetic */ int l(n nVar) {
        int i = nVar.j;
        nVar.j = i + 1;
        return i;
    }

    static /* synthetic */ int m(n nVar) {
        int i = nVar.m;
        nVar.m = i + 1;
        return i;
    }

    static /* synthetic */ boolean n(n nVar) {
        nVar.q = true;
        return true;
    }

    public final void a(AMapGestureListener aMapGestureListener) {
        this.d = aMapGestureListener;
    }

    public final void a() {
        this.j = 0;
        this.l = 0;
        this.k = 0;
        this.m = 0;
        this.n = 0;
    }

    public n(IAMapDelegate iAMapDelegate) {
        byte b2 = 0;
        this.b = iAMapDelegate.getContext();
        this.a = iAMapDelegate;
        a aVar = new a(this, b2);
        GestureDetector gestureDetector = new GestureDetector(this.b, aVar, this.t);
        this.c = gestureDetector;
        gestureDetector.setOnDoubleTapListener(aVar);
        this.e = new ag(this.b, new d(this, b2));
        this.f = new ae(this.b, new c(this, b2));
        this.g = new ad(this.b, new b(this, b2));
        this.h = new ah(this.b, new e(this, b2));
    }

    public final void a(int i, int i2) {
        this.r = i;
        this.s = i2;
        ag agVar = this.e;
        if (agVar != null) {
            agVar.a(i, i2);
        }
        ae aeVar = this.f;
        if (aeVar != null) {
            aeVar.a(i, i2);
        }
        ad adVar = this.g;
        if (adVar != null) {
            adVar.a(i, i2);
        }
        ah ahVar = this.h;
        if (ahVar != null) {
            ahVar.a(i, i2);
        }
    }

    public final int b() {
        return this.r;
    }

    public final int c() {
        return this.s;
    }

    public final boolean a(MotionEvent motionEvent) {
        if (this.n < motionEvent.getPointerCount()) {
            this.n = motionEvent.getPointerCount();
        }
        if ((motionEvent.getAction() & 255) == 0) {
            this.p = false;
            this.q = false;
        }
        if (motionEvent.getAction() == 6 && motionEvent.getPointerCount() > 0) {
            this.p = true;
        }
        if (this.o && this.n >= 2) {
            this.o = false;
        }
        try {
            int[] iArr = {0, 0};
            IAMapDelegate iAMapDelegate = this.a;
            if (iAMapDelegate != null && iAMapDelegate.getGLMapView() != null) {
                this.a.getGLMapView().getLocationOnScreen(iArr);
            }
            if (this.d != null) {
                if (motionEvent.getAction() == 0) {
                    this.d.onDown(motionEvent.getX(), motionEvent.getY());
                } else if (motionEvent.getAction() == 1) {
                    this.d.onUp(motionEvent.getX(), motionEvent.getY());
                }
            }
            this.c.onTouchEvent(motionEvent);
            this.g.b(motionEvent, iArr[0], iArr[1]);
            if (!this.i || this.m <= 0) {
                this.h.b(motionEvent, iArr[0], iArr[1]);
                if (!this.o) {
                    this.e.a(motionEvent);
                    this.f.b(motionEvent, iArr[0], iArr[1]);
                }
            }
            return true;
        } catch (Throwable th) {
            th.printStackTrace();
            return false;
        }
    }

    /* compiled from: GlMapGestureDetector.java */
    private class a implements GestureDetector.OnDoubleTapListener, GestureDetector.OnGestureListener {
        float a;
        long b;
        private int d;
        private EAMapPlatformGestureInfo e;

        @Override // android.view.GestureDetector.OnGestureListener
        public final boolean onSingleTapUp(MotionEvent motionEvent) {
            return false;
        }

        private a() {
            this.d = 0;
            this.a = 0.0f;
            this.e = new EAMapPlatformGestureInfo();
            this.b = 0L;
        }

        /* synthetic */ a(n nVar, byte b) {
            this();
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public final boolean onDown(MotionEvent motionEvent) {
            n.this.o = false;
            return true;
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public final boolean onFling(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
            if (n.this.d != null) {
                n.this.d.onFling(f, f2);
            }
            try {
                if (n.this.a.getUiSettings().isScrollGesturesEnabled() && n.this.m <= 0 && n.this.k <= 0 && n.this.l == 0 && !n.this.q) {
                    this.e.mGestureState = 3;
                    this.e.mGestureType = 3;
                    this.e.mLocation = new float[]{motionEvent2.getX(), motionEvent2.getY()};
                    int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.e);
                    n.this.a.onFling();
                    n.this.a.getGLMapEngine().startMapSlidAnim(engineIDWithGestureInfo, new Point((int) motionEvent2.getX(), (int) motionEvent2.getY()), f, f2);
                }
                return true;
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onFling");
                th.printStackTrace();
                return true;
            }
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public final void onLongPress(MotionEvent motionEvent) {
            if (n.this.n == 1) {
                this.e.mGestureState = 3;
                this.e.mGestureType = 7;
                this.e.mLocation = new float[]{motionEvent.getX(), motionEvent.getY()};
                n.this.a.onLongPress(n.this.a.getEngineIDWithGestureInfo(this.e), motionEvent);
                if (n.this.d != null) {
                    n.this.d.onLongPress(motionEvent.getX(), motionEvent.getY());
                }
            }
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public final boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent2, float f, float f2) {
            if (n.this.d == null) {
                return false;
            }
            n.this.d.onScroll(f, f2);
            return false;
        }

        @Override // android.view.GestureDetector.OnGestureListener
        public final void onShowPress(MotionEvent motionEvent) {
            try {
                this.e.mGestureState = 3;
                this.e.mGestureType = 7;
                this.e.mLocation = new float[]{motionEvent.getX(), motionEvent.getY()};
                n.this.a.getGLMapEngine().clearAnimations(n.this.a.getEngineIDWithGestureInfo(this.e), false);
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }

        @Override // android.view.GestureDetector.OnDoubleTapListener
        public final boolean onDoubleTap(MotionEvent motionEvent) {
            n.this.c.setIsLongpressEnabled(false);
            this.d = motionEvent.getPointerCount();
            if (n.this.d != null) {
                n.this.d.onDoubleTap(motionEvent.getX(), motionEvent.getY());
            }
            return false;
        }

        @Override // android.view.GestureDetector.OnDoubleTapListener
        public final boolean onDoubleTapEvent(MotionEvent motionEvent) {
            if (this.d < motionEvent.getPointerCount()) {
                this.d = motionEvent.getPointerCount();
            }
            int action = motionEvent.getAction() & 255;
            if (this.d != 1) {
                return false;
            }
            try {
                if (!n.this.a.getUiSettings().isZoomGesturesEnabled()) {
                    return false;
                }
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onDoubleTapEvent");
                th.printStackTrace();
            }
            if (action == 0) {
                this.e.mGestureState = 1;
                this.e.mGestureType = 9;
                this.e.mLocation = new float[]{motionEvent.getX(), motionEvent.getY()};
                int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.e);
                this.a = motionEvent.getY();
                n.this.a.addGestureMapMessage(engineIDWithGestureInfo, ScaleGestureMapMessage.obtain(100, 1.0f, 0, 0));
                this.b = SystemClock.uptimeMillis();
                return true;
            }
            if (action == 2) {
                n.this.o = true;
                float y = this.a - motionEvent.getY();
                if (Math.abs(y) < 20.0f) {
                    return true;
                }
                this.e.mGestureState = 2;
                this.e.mGestureType = 9;
                this.e.mLocation = new float[]{motionEvent.getX(), motionEvent.getY()};
                n.this.a.addGestureMapMessage(n.this.a.getEngineIDWithGestureInfo(this.e), ScaleGestureMapMessage.obtain(101, (y * 4.0f) / n.this.a.getMapHeight(), 0, 0));
                this.a = motionEvent.getY();
                return true;
            }
            this.e.mGestureState = 3;
            this.e.mGestureType = 9;
            this.e.mLocation = new float[]{motionEvent.getX(), motionEvent.getY()};
            int engineIDWithGestureInfo2 = n.this.a.getEngineIDWithGestureInfo(this.e);
            n.this.c.setIsLongpressEnabled(true);
            n.this.a.addGestureMapMessage(engineIDWithGestureInfo2, ScaleGestureMapMessage.obtain(102, 1.0f, 0, 0));
            if (action != 1) {
                n.this.o = false;
                return true;
            }
            n.this.a.setGestureStatus(engineIDWithGestureInfo2, 3);
            long jUptimeMillis = SystemClock.uptimeMillis() - this.b;
            if (n.this.o && jUptimeMillis >= 200) {
                n.this.o = false;
                return true;
            }
            return n.this.a.onDoubleTap(engineIDWithGestureInfo2, motionEvent);
        }

        @Override // android.view.GestureDetector.OnDoubleTapListener
        public final boolean onSingleTapConfirmed(MotionEvent motionEvent) {
            if (n.this.n != 1) {
                return false;
            }
            this.e.mGestureState = 3;
            this.e.mGestureType = 8;
            this.e.mLocation = new float[]{motionEvent.getX(), motionEvent.getY()};
            int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.e);
            if (n.this.d != null) {
                try {
                    n.this.d.onSingleTap(motionEvent.getX(), motionEvent.getY());
                } catch (Throwable th) {
                    th.printStackTrace();
                }
            }
            return n.this.a.onSingleTapConfirmed(engineIDWithGestureInfo, motionEvent);
        }
    }

    /* compiled from: GlMapGestureDetector.java */
    private class d extends ag.a {
        private boolean b;
        private boolean c;
        private boolean d;
        private Point e;
        private float[] f;
        private float g;
        private float[] h;
        private float i;
        private EAMapPlatformGestureInfo j;

        private d() {
            this.b = false;
            this.c = false;
            this.d = false;
            this.e = new Point();
            this.f = new float[10];
            this.g = 0.0f;
            this.h = new float[10];
            this.i = 0.0f;
            this.j = new EAMapPlatformGestureInfo();
        }

        /* synthetic */ d(n nVar, byte b) {
            this();
        }

        /* JADX WARN: Removed duplicated region for block: B:21:0x00af A[Catch: all -> 0x0118, TRY_LEAVE, TryCatch #4 {all -> 0x0118, blocks: (B:8:0x0086, B:10:0x0094, B:19:0x00ab, B:21:0x00af), top: B:88:0x0086 }] */
        /* JADX WARN: Removed duplicated region for block: B:31:0x00cf  */
        /* JADX WARN: Removed duplicated region for block: B:42:0x0116  */
        /* JADX WARN: Removed duplicated region for block: B:49:0x0130 A[Catch: all -> 0x01a8, TryCatch #3 {all -> 0x01a8, blocks: (B:47:0x0122, B:49:0x0130, B:51:0x013a, B:53:0x013e, B:55:0x0148, B:57:0x0150, B:58:0x0152, B:60:0x0156, B:71:0x0177, B:66:0x0168), top: B:86:0x0122 }] */
        /* JADX WARN: Removed duplicated region for block: B:71:0x0177 A[Catch: all -> 0x01a8, TRY_LEAVE, TryCatch #3 {all -> 0x01a8, blocks: (B:47:0x0122, B:49:0x0130, B:51:0x013a, B:53:0x013e, B:55:0x0148, B:57:0x0150, B:58:0x0152, B:60:0x0156, B:71:0x0177, B:66:0x0168), top: B:86:0x0122 }] */
        @Override // com.amap.api.mapcore.util.ag.a
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public final boolean a(com.amap.api.mapcore.util.ag r18) {
            /*
                Method dump skipped, instructions count: 433
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.n.d.a(com.amap.api.mapcore.util.ag):boolean");
        }

        @Override // com.amap.api.mapcore.util.ag.a
        public final boolean b(ag agVar) {
            this.j.mGestureState = 1;
            this.j.mGestureType = 4;
            this.j.mLocation = new float[]{agVar.a().getX(), agVar.a().getY()};
            int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.j);
            int iB = (int) agVar.b();
            int iC = (int) agVar.c();
            this.d = false;
            this.e.x = iB;
            this.e.y = iC;
            this.b = false;
            this.c = false;
            n.this.a.addGestureMapMessage(engineIDWithGestureInfo, ScaleGestureMapMessage.obtain(100, 1.0f, iB, iC));
            try {
                if (n.this.a.getUiSettings().isRotateGesturesEnabled() && !n.this.a.isLockMapAngle(engineIDWithGestureInfo)) {
                    n.this.a.addGestureMapMessage(engineIDWithGestureInfo, RotateGestureMapMessage.obtain(100, n.this.a.getMapAngle(engineIDWithGestureInfo), iB, iC));
                }
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onScaleRotateBegin");
                th.printStackTrace();
            }
            return true;
        }

        /* JADX WARN: Removed duplicated region for block: B:49:0x0129  */
        @Override // com.amap.api.mapcore.util.ag.a
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public final void c(com.amap.api.mapcore.util.ag r12) {
            /*
                Method dump skipped, instructions count: 330
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.n.d.c(com.amap.api.mapcore.util.ag):void");
        }
    }

    /* compiled from: GlMapGestureDetector.java */
    private class c implements ae.a {
        private EAMapPlatformGestureInfo b;

        private c() {
            this.b = new EAMapPlatformGestureInfo();
        }

        /* synthetic */ c(n nVar, byte b) {
            this();
        }

        @Override // com.amap.api.mapcore.util.ae.a
        public final boolean a(ae aeVar) {
            if (n.this.i) {
                return true;
            }
            try {
                if (n.this.a.getUiSettings().isScrollGesturesEnabled()) {
                    if (!n.this.p) {
                        this.b.mGestureState = 2;
                        this.b.mGestureType = 3;
                        this.b.mLocation = new float[]{aeVar.c().getX(), aeVar.c().getY()};
                        int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.b);
                        PointF pointFD = aeVar.d();
                        float f = n.this.j == 0 ? 4.0f : 1.0f;
                        if (Math.abs(pointFD.x) <= f && Math.abs(pointFD.y) <= f) {
                            return false;
                        }
                        if (n.this.j == 0) {
                            n.this.a.getGLMapEngine().clearAnimations(engineIDWithGestureInfo, false);
                        }
                        n.this.a.addGestureMapMessage(engineIDWithGestureInfo, MoveGestureMapMessage.obtain(101, pointFD.x, pointFD.y));
                        n.l(n.this);
                    }
                }
                return true;
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onMove");
                th.printStackTrace();
                return true;
            }
        }

        @Override // com.amap.api.mapcore.util.ae.a
        public final boolean b(ae aeVar) {
            try {
                if (!n.this.a.getUiSettings().isScrollGesturesEnabled()) {
                    return true;
                }
                this.b.mGestureState = 1;
                this.b.mGestureType = 3;
                this.b.mLocation = new float[]{aeVar.c().getX(), aeVar.c().getY()};
                n.this.a.addGestureMapMessage(n.this.a.getEngineIDWithGestureInfo(this.b), MoveGestureMapMessage.obtain(100, 0.0f, 0.0f));
                return true;
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onMoveBegin");
                th.printStackTrace();
                return true;
            }
        }

        @Override // com.amap.api.mapcore.util.ae.a
        public final void c(ae aeVar) {
            try {
                if (n.this.a.getUiSettings().isScrollGesturesEnabled()) {
                    this.b.mGestureState = 3;
                    this.b.mGestureType = 3;
                    this.b.mLocation = new float[]{aeVar.c().getX(), aeVar.c().getY()};
                    int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.b);
                    if (n.this.j > 0) {
                        n.this.a.setGestureStatus(engineIDWithGestureInfo, 5);
                    }
                    n.this.a.addGestureMapMessage(engineIDWithGestureInfo, MoveGestureMapMessage.obtain(102, 0.0f, 0.0f));
                }
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onMoveEnd");
                th.printStackTrace();
            }
        }
    }

    /* compiled from: GlMapGestureDetector.java */
    private class b implements ad.a {
        private EAMapPlatformGestureInfo b;

        private b() {
            this.b = new EAMapPlatformGestureInfo();
        }

        /* synthetic */ b(n nVar, byte b) {
            this();
        }

        @Override // com.amap.api.mapcore.util.ad.a
        public final boolean a(ad adVar) {
            this.b.mGestureState = 2;
            this.b.mGestureType = 6;
            boolean z = false;
            this.b.mLocation = new float[]{adVar.c().getX(), adVar.c().getY()};
            try {
                if (!n.this.a.getUiSettings().isTiltGesturesEnabled()) {
                    return true;
                }
                int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.b);
                if (n.this.a.isLockMapCameraDegree(engineIDWithGestureInfo) || n.this.l > 3) {
                    return false;
                }
                float f = adVar.d().x;
                float f2 = adVar.d().y;
                if (!n.this.i) {
                    PointF pointFA = adVar.a(0);
                    PointF pointFA2 = adVar.a(1);
                    if ((pointFA.y > 10.0f && pointFA2.y > 10.0f) || (pointFA.y < -10.0f && pointFA2.y < -10.0f)) {
                        z = true;
                    }
                    if (z && Math.abs(f2) > 10.0f && Math.abs(f) < 10.0f) {
                        n.this.i = true;
                    }
                }
                if (n.this.i) {
                    n.this.i = true;
                    float f3 = f2 / 6.0f;
                    if (Math.abs(f3) > 1.0f) {
                        n.this.a.addGestureMapMessage(engineIDWithGestureInfo, HoverGestureMapMessage.obtain(101, f3));
                        n.m(n.this);
                    }
                }
                return true;
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onHove");
                th.printStackTrace();
                return true;
            }
        }

        @Override // com.amap.api.mapcore.util.ad.a
        public final boolean b(ad adVar) {
            this.b.mGestureState = 1;
            this.b.mGestureType = 6;
            this.b.mLocation = new float[]{adVar.c().getX(), adVar.c().getY()};
            try {
                if (!n.this.a.getUiSettings().isTiltGesturesEnabled()) {
                    return true;
                }
                int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.b);
                if (n.this.a.isLockMapCameraDegree(engineIDWithGestureInfo)) {
                    return false;
                }
                n.this.a.addGestureMapMessage(engineIDWithGestureInfo, HoverGestureMapMessage.obtain(100, n.this.a.getCameraDegree(engineIDWithGestureInfo)));
                return true;
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onHoveBegin");
                th.printStackTrace();
                return true;
            }
        }

        @Override // com.amap.api.mapcore.util.ad.a
        public final void c(ad adVar) {
            this.b.mGestureState = 3;
            this.b.mGestureType = 6;
            this.b.mLocation = new float[]{adVar.c().getX(), adVar.c().getY()};
            try {
                if (n.this.a.getUiSettings().isTiltGesturesEnabled()) {
                    int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.b);
                    if (n.this.a.isLockMapCameraDegree(engineIDWithGestureInfo)) {
                        return;
                    }
                    if (n.this.a.getCameraDegree(engineIDWithGestureInfo) >= 0.0f && n.this.m > 0) {
                        n.this.a.setGestureStatus(engineIDWithGestureInfo, 7);
                    }
                    n.this.i = false;
                    n.this.a.addGestureMapMessage(engineIDWithGestureInfo, HoverGestureMapMessage.obtain(102, n.this.a.getCameraDegree(engineIDWithGestureInfo)));
                }
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onHoveEnd");
                th.printStackTrace();
            }
        }
    }

    /* compiled from: GlMapGestureDetector.java */
    private class e extends ah.b {
        EAMapPlatformGestureInfo a;

        private e() {
            this.a = new EAMapPlatformGestureInfo();
        }

        /* synthetic */ e(n nVar, byte b) {
            this();
        }

        @Override // com.amap.api.mapcore.util.ah.b, com.amap.api.mapcore.util.ah.a
        public final void a(ah ahVar) {
            try {
                if (n.this.a.getUiSettings().isZoomGesturesEnabled() && Math.abs(ahVar.d()) <= 10.0f && Math.abs(ahVar.e()) <= 10.0f && ahVar.b() < 200) {
                    n.n(n.this);
                    this.a.mGestureState = 2;
                    this.a.mGestureType = 2;
                    this.a.mLocation = new float[]{ahVar.c().getX(), ahVar.c().getY()};
                    int engineIDWithGestureInfo = n.this.a.getEngineIDWithGestureInfo(this.a);
                    n.this.a.setGestureStatus(engineIDWithGestureInfo, 4);
                    n.this.a.zoomOut(engineIDWithGestureInfo);
                }
            } catch (Throwable th) {
                gd.c(th, "GLMapGestrureDetector", "onZoomOut");
                th.printStackTrace();
            }
        }
    }
}
