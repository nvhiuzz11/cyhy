package com.hyll.Utils;

import com.alipay.sdk.m.m.a;
import com.baidu.speech.utils.AsrError;
import com.lzy.okgo.cookie.SerializableCookie;

/* loaded from: classes2.dex */
public class Server {
    public static boolean _checked = false;
    public static String _domain = "s1.zxy268.com";
    public static String _domain2 = "s1.htrack.cn";
    public static String _domain3 = "www.topm2m.net";
    public static String _ip = "119.23.228.82";
    public static String _mqtt = "tcp://d.zxy268.com:3313";
    public static String _mqtt2 = "tcp://d.zxy268.com:3313";
    public static String _mqtt3 = "tcp://d.zxy268.com:3313";
    public static int _portcmd = 3050;
    public static int _portecho = 7777;
    public static int _portfile = 7311;
    public static int _portst = 3010;
    public static int _portst2 = 3011;
    public static int _porttrk = 3012;
    public static String _srv = "www.zxy268.com";
    public static int _timeout = 15000;
    public static String _update = "https://www.zxy268.com/";
    public static String _urlcmd = "https://www.topm2m.net/mobiinv/do";
    public static String _urldomain = "https://www.topm2m.net/";
    public static String _urlhelp = "https://www.zxy268.com/app/";
    public static String _urllog = "https://www.zxy268.com/log/android";
    static String gsSrvConfig = "https://www.zxy268.com/app/";
    public static long lgtime;

    public static boolean checkDomain() {
        return true;
    }

    public static void init(TreeNode treeNode) {
        if (!treeNode.get(SerializableCookie.DOMAIN).isEmpty()) {
            String str = treeNode.get(SerializableCookie.DOMAIN);
            _domain = str;
            _srv = str;
            if (!treeNode.get("domain2").isEmpty()) {
                _domain2 = treeNode.get("domain2");
            } else {
                _domain2 = "";
            }
            if (!treeNode.get("domain3").isEmpty()) {
                _domain3 = treeNode.get("domain3");
            } else {
                _domain3 = "";
            }
        } else {
            _domain = "www.zxy268.com";
            _domain2 = "www.htrack.cn";
            _domain3 = "www.topm2m.net";
            _ip = "119.23.228.82";
            _srv = "www.zxy268.com";
            _update = "https://www.zxy268.com/";
            _portst = AsrError.ERROR_AUDIO_FILE_CLOSE;
            _portcmd = 3050;
        }
        if (!treeNode.get("mqtt").isEmpty()) {
            _mqtt = treeNode.get("mqtt");
            if (!treeNode.get("mqtt2").isEmpty()) {
                _mqtt2 = treeNode.get("mqtt2");
            } else {
                _mqtt2 = "";
            }
            if (!treeNode.get("mqtt3").isEmpty()) {
                _mqtt3 = treeNode.get("mqtt3");
            } else {
                _mqtt3 = "";
            }
        } else {
            _mqtt = "tcp://d.zxy268.com:3313";
            _mqtt2 = "tcp://d.zxy268.com:3313";
            _mqtt3 = "tcp://d.zxy268.com:3313";
        }
        if (!treeNode.get("ip").isEmpty()) {
            _ip = treeNode.get("ip");
        }
        if (!treeNode.get("update").isEmpty()) {
            _update = treeNode.get("update");
        }
        if (!treeNode.get("urlcmd").isEmpty()) {
            _urlcmd = treeNode.get("urlcmd");
        }
        if (!treeNode.get("urldomain").isEmpty()) {
            _urldomain = treeNode.get("urldomain");
        }
        if (!treeNode.get("portcmd").isEmpty()) {
            _portcmd = treeNode.getInt("portcmd");
        }
        if (!treeNode.get("portst").isEmpty()) {
            _portst = treeNode.getInt("portst");
        }
        if (!treeNode.get("portst2").isEmpty()) {
            _portst2 = treeNode.getInt("portst2");
        } else {
            _portst2 = _portst + 1;
        }
        if (!treeNode.get("porttrk").isEmpty()) {
            _porttrk = treeNode.getInt("porttrk");
        } else {
            _porttrk = _portst + 2;
        }
        if (!treeNode.get(a.Z).isEmpty()) {
            _timeout = treeNode.getInt(a.Z);
        }
        if (treeNode.get("config").isEmpty()) {
            return;
        }
        gsSrvConfig = treeNode.get("config");
    }

    public static String getIp() {
        return _ip;
    }

    public static String getDomain() {
        return _domain;
    }

    public static String getMqtt() {
        return _mqtt;
    }

    public static String getMqtt2() {
        return _mqtt2;
    }

    public static String getMqtt3() {
        return _mqtt3;
    }

    public static String getDomain2() {
        return _domain2;
    }

    public static String getDomain3() {
        return _domain3;
    }

    public static String getUrl() {
        return _urlcmd;
    }

    public static String getUrlDomain() {
        return _urldomain;
    }

    public static String getHelp() {
        return "https://" + _domain + "/app/" + Distribute.getDistribute() + "/";
    }

    public static String getUpdate() {
        return _update;
    }

    public static int getPortCmd() {
        return _portcmd;
    }

    public static int getPortStatus() {
        return _portst;
    }

    public static int getPortStatus2() {
        return _portst2;
    }

    public static int getPortTrack() {
        return _porttrk;
    }

    public static String getPortLog() {
        return _urllog;
    }

    public static int getPortFile() {
        return _portfile;
    }

    public static int getTimeout() {
        return _timeout;
    }

    public static String getConfig() {
        return gsSrvConfig;
    }

    public static String getWxMinAuth() {
        return "https://" + _domain + "/wxauth/" + Distribute.getDistribute() + "/";
    }
}
