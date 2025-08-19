package com.baidu.speech.asr;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import com.baidu.speech.EventListener;
import com.baidu.speech.EventManager;
import com.baidu.speech.utils.LogUtil;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class EventManagerWp implements EventManager {
    private static final String TAG = "EventManagerWp";
    private static final String version = "1.1.0.20161226";
    private Exception initException;
    private Context mContext;
    private WakeUpControl mEnginer;
    private ArrayList<EventListener> listeners = new ArrayList<>();
    private Handler mHandler = new Handler(Looper.getMainLooper());

    public EventManagerWp(Context context) {
        this.initException = null;
        this.mContext = context;
        try {
            this.mEnginer = new WakeUpControl(context);
        } catch (Exception e) {
            e.printStackTrace();
            this.initException = e;
        }
    }

    public static final String getSDKVersion() {
        return version;
    }

    @Override // com.baidu.speech.EventManager
    public void registerListener(EventListener eventListener) {
        if (eventListener == null || this.listeners.contains(eventListener)) {
            return;
        }
        this.listeners.add(eventListener);
    }

    @Override // com.baidu.speech.EventManager
    public void send(String str, String str2, byte[] bArr, int i, int i2) throws Throwable {
        LogUtil.v(TAG, "send cmd : " + str + " send params : " + str2);
        AnalysisInterceptor.getInstance(this.mContext).send(str, str2, bArr, i, i2);
        if (TextUtils.isEmpty(str)) {
            return;
        }
        if (SpeechConstant.WAKEUP_START.equals(str) && this.initException != null) {
            Iterator<EventListener> it = this.listeners.iterator();
            while (it.hasNext()) {
                final EventListener next = it.next();
                this.mHandler.post(new Runnable() { // from class: com.baidu.speech.asr.EventManagerWp.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (next != null) {
                            LogUtil.v(EventManagerWp.TAG, "onEvent mCommand : wp.error and wp.exit  onEvent mParam : " + EventManagerWp.this.initException.getMessage());
                            next.onEvent(SpeechConstant.CALLBACK_EVENT_WAKEUP_ERROR, EventManagerWp.this.initException.getMessage(), null, 0, 0);
                            next.onEvent(SpeechConstant.CALLBACK_EVENT_WAKEUP_STOPED, EventManagerWp.this.initException.getMessage(), null, 0, 0);
                        }
                    }
                });
            }
        }
        WakeUpControl wakeUpControl = this.mEnginer;
        if (wakeUpControl == null || str == null) {
            return;
        }
        wakeUpControl.setListener(new EventListener() { // from class: com.baidu.speech.asr.EventManagerWp.2
            @Override // com.baidu.speech.EventListener
            public void onEvent(final String str3, final String str4, final byte[] bArr2, final int i3, final int i4) {
                synchronized (EventManagerWp.this.listeners) {
                    Iterator it2 = EventManagerWp.this.listeners.iterator();
                    while (it2.hasNext()) {
                        final EventListener eventListener = (EventListener) it2.next();
                        EventManagerWp.this.mHandler.post(new Runnable() { // from class: com.baidu.speech.asr.EventManagerWp.2.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (eventListener != null) {
                                    LogUtil.v(EventManagerWp.TAG, "onEvent mCommand : " + str3 + " onEvent mParam : " + str4);
                                    eventListener.onEvent(str3, str4, bArr2, i3, i4);
                                    AnalysisInterceptor.getInstance(EventManagerWp.this.mContext).onEvent(str3, str4, bArr2, i3, i4, false);
                                }
                            }
                        });
                    }
                }
            }
        });
        this.mEnginer.postEvent(str, str2);
    }

    @Override // com.baidu.speech.EventManager
    public void unregisterListener(EventListener eventListener) {
        this.listeners.remove(eventListener);
    }
}
