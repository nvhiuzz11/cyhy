package com.vector.update_app.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import com.autonavi.amap.mapcore.AMapEngineUtils;
import com.hyll.Controller.ConfigActivity;
import com.vector.update_app.HttpManager;
import com.vector.update_app.UpdateAppBean;
import com.vector.update_app.utils.AppUpdateUtils;
import java.io.File;

/* loaded from: classes2.dex */
public class DownloadService extends Service {
    private static final String CHANNEL_ID = "app_update_id";
    private static final CharSequence CHANNEL_NAME = "app_update_channel";
    private static final int NOTIFY_ID = 0;
    private static final String TAG = "DownloadService";
    public static boolean isRunning = false;
    private NotificationCompat.Builder mBuilder;
    private NotificationManager mNotificationManager;
    private DownloadBinder binder = new DownloadBinder();
    private boolean mDismissNotificationProgress = false;

    public interface DownloadCallback {
        void onError(String str);

        boolean onFinish(File file);

        boolean onInstallAppAndAppOnForeground(File file);

        void onProgress(float f, long j);

        void onStart();

        void setMax(long j);
    }

    public static void bindService(Context context, ServiceConnection serviceConnection) {
        Intent intent = new Intent(context, (Class<?>) DownloadService.class);
        context.startService(intent);
        context.bindService(intent, serviceConnection, 1);
        isRunning = true;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        isRunning = false;
        return super.onUnbind(intent);
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.mNotificationManager = (NotificationManager) getSystemService("notification");
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.binder;
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.mNotificationManager = null;
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setUpNotification() {
        if (this.mDismissNotificationProgress) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_ID, CHANNEL_NAME, 4);
            notificationChannel.enableVibration(false);
            notificationChannel.enableLights(false);
            this.mNotificationManager.createNotificationChannel(notificationChannel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID);
        this.mBuilder = builder;
        builder.setContentTitle("开始下载").setContentText("正在连接服务器").setSmallIcon(ConfigActivity._mainAct.getIcon()).setLargeIcon(AppUpdateUtils.drawableToBitmap(AppUpdateUtils.getAppIcon(this))).setOngoing(true).setAutoCancel(true).setWhen(System.currentTimeMillis());
        this.mNotificationManager.notify(0, this.mBuilder.build());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startDownload(UpdateAppBean updateAppBean, DownloadCallback downloadCallback) {
        this.mDismissNotificationProgress = updateAppBean.isDismissNotificationProgress();
        String apkFileUrl = updateAppBean.getApkFileUrl();
        if (TextUtils.isEmpty(apkFileUrl)) {
            stop("新版本下载路径错误");
            return;
        }
        String apkName = AppUpdateUtils.getApkName(updateAppBean);
        File file = new File(updateAppBean.getTargetPath());
        if (!file.exists()) {
            file.mkdirs();
        }
        updateAppBean.getHttpManager().download(apkFileUrl, file + File.separator + updateAppBean.getNewVersion(), apkName, new FileDownloadCallBack(downloadCallback));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stop(String str) {
        NotificationCompat.Builder builder = this.mBuilder;
        if (builder != null) {
            builder.setContentTitle(AppUpdateUtils.getAppName(this)).setContentText(str);
            Notification notificationBuild = this.mBuilder.build();
            notificationBuild.flags = 16;
            this.mNotificationManager.notify(0, notificationBuild);
        }
        close();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void close() {
        stopSelf();
        isRunning = false;
    }

    public class DownloadBinder extends Binder {
        public DownloadBinder() {
        }

        public void start(UpdateAppBean updateAppBean, DownloadCallback downloadCallback) {
            DownloadService.this.startDownload(updateAppBean, downloadCallback);
        }

        public void stop(String str) {
            DownloadService.this.stop(str);
        }
    }

    class FileDownloadCallBack implements HttpManager.FileCallback {
        private final DownloadCallback mCallBack;
        int oldRate = 0;

        public FileDownloadCallBack(DownloadCallback downloadCallback) {
            this.mCallBack = downloadCallback;
        }

        @Override // com.vector.update_app.HttpManager.FileCallback
        public void onBefore() {
            DownloadService.this.setUpNotification();
            DownloadCallback downloadCallback = this.mCallBack;
            if (downloadCallback != null) {
                downloadCallback.onStart();
            }
        }

        @Override // com.vector.update_app.HttpManager.FileCallback
        public void onProgress(float f, long j) {
            int iRound = Math.round(100.0f * f);
            if (this.oldRate != iRound) {
                DownloadCallback downloadCallback = this.mCallBack;
                if (downloadCallback != null) {
                    downloadCallback.setMax(j);
                    this.mCallBack.onProgress(f, j);
                }
                if (DownloadService.this.mBuilder != null) {
                    DownloadService.this.mBuilder.setContentTitle("正在下载：" + AppUpdateUtils.getAppName(DownloadService.this)).setContentText(iRound + "%").setProgress(100, iRound, false).setWhen(System.currentTimeMillis());
                    Notification notificationBuild = DownloadService.this.mBuilder.build();
                    notificationBuild.flags = 24;
                    DownloadService.this.mNotificationManager.notify(0, notificationBuild);
                }
                this.oldRate = iRound;
            }
        }

        @Override // com.vector.update_app.HttpManager.FileCallback
        public void onError(String str) {
            Toast.makeText(DownloadService.this, "更新新版本出错，" + str, 0).show();
            DownloadCallback downloadCallback = this.mCallBack;
            if (downloadCallback != null) {
                downloadCallback.onError(str);
            }
            try {
                DownloadService.this.mNotificationManager.cancel(0);
                DownloadService.this.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override // com.vector.update_app.HttpManager.FileCallback
        public void onResponse(File file) {
            DownloadCallback downloadCallback = this.mCallBack;
            if (downloadCallback == null || downloadCallback.onFinish(file)) {
                try {
                    try {
                        if (AppUpdateUtils.isAppOnForeground(DownloadService.this) || DownloadService.this.mBuilder == null) {
                            DownloadService.this.mNotificationManager.cancel(0);
                            DownloadCallback downloadCallback2 = this.mCallBack;
                            if (downloadCallback2 == null || !downloadCallback2.onInstallAppAndAppOnForeground(file)) {
                                AppUpdateUtils.installApp(DownloadService.this, file);
                            }
                        } else {
                            DownloadService.this.mBuilder.setContentIntent(PendingIntent.getActivity(DownloadService.this, 0, AppUpdateUtils.getInstallAppIntent(DownloadService.this, file), AMapEngineUtils.HALF_MAX_P20_WIDTH)).setContentTitle(AppUpdateUtils.getAppName(DownloadService.this)).setContentText("下载完成，请点击安装").setProgress(0, 0, false).setDefaults(-1);
                            Notification notificationBuild = DownloadService.this.mBuilder.build();
                            notificationBuild.flags = 16;
                            DownloadService.this.mNotificationManager.notify(0, notificationBuild);
                        }
                        DownloadService.this.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } finally {
                    DownloadService.this.close();
                }
            }
        }
    }
}
