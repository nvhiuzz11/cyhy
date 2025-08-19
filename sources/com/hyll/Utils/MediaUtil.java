package com.hyll.Utils;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.hyll.Cmd.ActionBleSync;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.DataHelper;
import java.io.IOException;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class MediaUtil {
    private static int loop = 0;
    private static MediaPlayer mp = null;
    private static MediaPlayer mpPanic = null;
    private static MediaPlayer mpStart = null;
    private static boolean panicst = false;
    private static boolean startst = false;
    private static Vibrator vibrator;
    MyApplication mApp;
    private static long[] pattern = {0, 100};
    static String gsLastSuc = "";
    private static MediaPlayer mediaPlayer = new MediaPlayer();

    MediaUtil(MyApplication myApplication) {
        this.mApp = myApplication;
        vibrator = (Vibrator) myApplication.getSystemService("vibrator");
    }

    public static void onCommand(String str) {
        if (str.length() >= 6 && str.substring(0, 3).equals("303")) {
            ActionBleSync.addResponse(str);
            LogManager.i("cmd rsp", str, new Object[0]);
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null && str.startsWith("3031") && !str.equals("30318F")) {
                treeNodeCurdev.set("suc_code", str);
            }
        }
        if (DataHelper.getcfg("config.setting.sound", "1").equals("1")) {
            String str2 = UtilsApp.gsAppCfg().get("widget.raw.command." + str);
            if (str2.isEmpty()) {
                return;
            }
            onMP(str2, MyApplication.getInstance(), 1);
        }
    }

    public static void onSuccess(String str) {
        if (str.length() < 6 || !str.substring(0, 3).equals("303")) {
            return;
        }
        ActionBleSync.addStatus(str);
        TreeNode treeNodeNode = UtilsApp.gsSwap().node("trigger");
        treeNodeNode.set(NotificationCompat.CATEGORY_EVENT, str);
        treeNodeNode.set("action", "end");
        ControllerHelper.sendTrigger(0, treeNodeNode);
        LogManager.i("cmd rsp st", str, new Object[0]);
        if (DataHelper.getcfg("config.setting.sucnoti", "1").equals("1")) {
            final String str2 = UtilsApp.gsAppCfg().get("widget.raw.success." + str);
            if (str2.isEmpty()) {
                return;
            }
            long j = 1000;
            if (!UtilsApp.gsAppCfg().get("application.sys.delay").isEmpty()) {
                j = UtilsApp.gsAppCfg().getInt("application.sys.delay");
                if (j == 0) {
                    onMP(str2, MyApplication.getInstance(), 1);
                    return;
                }
            }
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.Utils.MediaUtil.1
                @Override // java.lang.Runnable
                public void run() {
                    MediaUtil.onMP(str2, MyApplication.getInstance(), 1);
                }
            }, j);
        }
    }

    public static void onAlert(String str) {
        if (DataHelper.getcfg("config.setting.sucnoti", "1").equals("1")) {
            String str2 = UtilsApp.gsAppCfg().get("widget.raw.error." + str);
            if (str2.isEmpty()) {
                return;
            }
            onMP(str2, MyApplication.getInstance(), 1);
        }
    }

    public static void onError(String str) {
        if (DataHelper.getcfg("config.setting.sucnoti", "1").equals("1")) {
            String str2 = UtilsApp.gsAppCfg().get("widget.raw.error." + str);
            if (str2.isEmpty()) {
                return;
            }
            onMP(str2, MyApplication.getInstance(), 1);
        }
    }

    public static void audio(String str) {
        Log.i("lzh", "audio(String type){");
        onMP(str, MyApplication.getInstance(), 1);
    }

    public static void vibrate(int i) {
        if (i > 0) {
            onVibrate();
        }
    }

    public static void onVibrate() {
        if (DataHelper.getcfg("config.setting.virbate", "1").equals("1")) {
            try {
                Vibrator vibrator2 = vibrator;
                if (vibrator2 != null) {
                    vibrator2.vibrate(pattern, -1);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static synchronized void onCalcel() {
        MediaPlayer mediaPlayer2;
        try {
            mediaPlayer2 = mp;
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (mediaPlayer2 != null) {
            mediaPlayer2.stop();
            mp.release();
            mp = null;
        }
    }

    public static synchronized void onMP(final String str, final Context context, int i) {
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Utils.MediaUtil.2
            @Override // java.lang.Runnable
            public void run() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
                AssetFileDescriptor assetFileDescriptorOpenFd;
                try {
                    if (MediaUtil.mp != null) {
                        MediaUtil.mp.stop();
                        MediaUtil.mp.release();
                        MediaPlayer unused = MediaUtil.mp = null;
                    }
                    AssetManager assets = context.getAssets();
                    if (str.indexOf(47) >= 0) {
                        if (str.contains(".mp3")) {
                            assetFileDescriptorOpenFd = assets.openFd(str);
                        } else {
                            assetFileDescriptorOpenFd = assets.openFd(str + ".mp3");
                        }
                        MediaPlayer unused2 = MediaUtil.mp = new MediaPlayer();
                        MediaUtil.mp.setDataSource(assetFileDescriptorOpenFd.getFileDescriptor(), assetFileDescriptorOpenFd.getStartOffset(), assetFileDescriptorOpenFd.getLength());
                        MediaUtil.mp.setAudioStreamType(3);
                        MediaUtil.mp.setLooping(false);
                        MediaUtil.mp.prepare();
                        if (MediaUtil.mp != null) {
                            MediaUtil.mp.start();
                            return;
                        }
                        return;
                    }
                    int identifier = MyApplication.getInstance().getResources().getIdentifier(str, "raw", MyApplication.getInstance().getPackageName());
                    if (identifier > 0) {
                        MediaPlayer unused3 = MediaUtil.mp = new MediaPlayer();
                        MediaUtil.mp.setDataSource(context, Uri.parse("android.resource://" + MyApplication.getInstance().getPackageName() + "/" + identifier));
                        MediaUtil.mp.setAudioStreamType(3);
                        MediaUtil.mp.setLooping(false);
                        MediaUtil.mp.prepare();
                        if (MediaUtil.mp != null) {
                            MediaUtil.mp.start();
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        });
    }

    static class MyOnCompletionListener implements MediaPlayer.OnCompletionListener {
        private MediaPlayer lmp;
        private int loop;

        public MyOnCompletionListener(MediaPlayer mediaPlayer, int i) {
            this.loop = i;
            this.lmp = mediaPlayer;
        }

        @Override // android.media.MediaPlayer.OnCompletionListener
        public void onCompletion(MediaPlayer mediaPlayer) throws IllegalStateException {
            int i = this.loop;
            if (i > 0) {
                this.loop = i - 1;
                this.lmp.start();
            } else {
                this.lmp.release();
            }
        }
    }

    public static void stopUri() throws IllegalStateException {
        MediaPlayer mediaPlayer2 = mp;
        if (mediaPlayer2 != null) {
            mediaPlayer2.stop();
            mp.release();
            mp = null;
        }
    }

    public static void playUri(String str) throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        try {
            MediaPlayer mediaPlayer2 = mp;
            if (mediaPlayer2 != null) {
                mediaPlayer2.stop();
                mp.release();
                mp = null;
            }
            MediaPlayer mediaPlayer3 = new MediaPlayer();
            mp = mediaPlayer3;
            mediaPlayer3.setDataSource(str);
            mp.setAudioStreamType(3);
            mp.setLooping(false);
            mp.prepareAsync();
            mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: com.hyll.Utils.MediaUtil.3
                @Override // android.media.MediaPlayer.OnPreparedListener
                public void onPrepared(MediaPlayer mediaPlayer4) throws IllegalStateException {
                    mediaPlayer4.start();
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public static boolean ring() throws IllegalStateException, IOException, SecurityException, IllegalArgumentException {
        RingtoneManager.getDefaultUri(1);
        try {
            int identifier = MyApplication.getInstance().getResources().getIdentifier("msg.mp3", "raw", MyApplication.getInstance().getPackageName());
            if (identifier > 0) {
                mediaPlayer.setDataSource(MyApplication.getInstance(), Uri.parse("android.resource://" + MyApplication.getInstance().getPackageName() + "/" + identifier));
                mediaPlayer.setAudioStreamType(3);
                mediaPlayer.setLooping(false);
                mediaPlayer.prepare();
                mediaPlayer.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public void stopRing() throws IllegalStateException {
        mediaPlayer.stop();
    }
}
