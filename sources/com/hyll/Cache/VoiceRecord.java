package com.hyll.Cache;

import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.DbUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import java.util.Iterator;

/* loaded from: classes2.dex */
public class VoiceRecord {
    public VoiceDelegate delegate;
    private int _cmd = 0;
    final int CMD_LOAD_NEW = 1;
    final int CMD_LOAD_PREV = 2;
    private int init = 1;

    public interface VoiceDelegate {
        int setNew(TreeNode treeNode);

        int setPrev(TreeNode treeNode);
    }

    void onNew(TreeNode treeNode) {
    }

    public void setNew(TreeNode treeNode) {
    }

    public void setPrev(TreeNode treeNode) {
    }

    public void initData(String str) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (DbUtil.getInstance().getLong(str + "_voice_load_ed", -1L) > 0 && this.delegate != null) {
            this.delegate.setNew(DbUtil.getDatabase().getVoice(str + "_" + (jCurrentTimeMillis - 2592000), str + "_" + (jCurrentTimeMillis + 84000)));
        } else {
            this.init = 1;
        }
        loadNew(str);
    }

    public void loadNew(String str) {
        TreeNode treeNodeGsSwap = UtilsApp.gsSwap();
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        long j = DbUtil.getInstance().getLong(str + "_voice_load_ed", -1L);
        if (j <= 0) {
            treeNodeGsSwap.set("record.bgdt", (jCurrentTimeMillis - 2592000) + "");
            treeNodeGsSwap.set("record.eddt", (jCurrentTimeMillis + 880000) + "");
        } else {
            treeNodeGsSwap.set("record.bgdt", j + "");
            treeNodeGsSwap.set("record.eddt", (jCurrentTimeMillis + 880000) + "");
        }
        CmdHelper.callAction("actions.report.900401_next", 0, "");
        this._cmd = 1;
    }

    public void loadPrev(String str, long j) {
        TreeNode treeNodeNode = UtilsApp.gsSwap().node("null");
        if (j > 0 && this.delegate != null) {
            treeNodeNode = DbUtil.getDatabase().getVoice(str + "_" + j);
        }
        this.delegate.setPrev(treeNodeNode);
    }

    public void onData(String str, String str2, TreeNode treeNode) {
        TreeNode treeNode2 = treeNode;
        Iterator<String> it = treeNode2.enumerator(-1).iterator();
        long j = DbUtil.getInstance().getLong(str + "_voice_load_ed", -1L);
        long j2 = DbUtil.getInstance().getLong(str + "_voice_load_bg", -1L);
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        long j3 = j;
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode2.node(it.next());
            String str3 = "http://" + treeNodeNode.get("server") + "/" + treeNodeNode.get("path") + treeNodeNode.get("file");
            Iterator<String> it2 = it;
            long j4 = jCurrentTimeMillis;
            DbUtil.getDatabase().setVoice(str + "_" + treeNodeNode.get("sdt"), treeNodeNode.get("recsec"), treeNodeNode.get("sdt"), str3);
            long j5 = treeNodeNode.getLong("sdt");
            treeNodeNode.set("uri", str3);
            if (j5 > j3) {
                j3 = j5;
            }
            if (j5 < j2) {
                j2 = j5;
            }
            it = it2;
            treeNode2 = treeNode;
            jCurrentTimeMillis = j4;
        }
        long j6 = jCurrentTimeMillis;
        if (j3 != j) {
            DbUtil.getInstance().setString(str + "_voice_load_ed", j3 + "");
        }
        if (this.init == 1) {
            this.init = 0;
            if (DbUtil.getInstance().getLong(str + "_voice_load_ed", -1L) <= 0 || this.delegate == null) {
                return;
            }
            this.delegate.setPrev(DbUtil.getDatabase().getVoice(str + "_" + (j6 + 84000)));
            return;
        }
        if (j3 <= j || j <= 0 || this.delegate == null) {
            return;
        }
        this.delegate.setNew(DbUtil.getDatabase().getVoice(str + "_" + j, str + "_" + (j6 + 84000)));
    }
}
