package com.hyll.Utils;

import android.graphics.Color;
import com.alipay.sdk.m.u.i;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import okhttp3.HttpUrl;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class TreeNode {
    public static final int arrayValue = 18;
    public static final int attrValue = 8;
    public static final int booleanValue = 257;
    public static final char gsAttrPrefixChr = '#';
    public static TreeNode gsEditDev = null;
    public static final int intValue = 17;
    public static final int listValue = 16;
    public static final int nodeValue = 6;
    public static final int nullValue = 0;
    public static final int objectValue = 34;
    public static final int realValue = 65;
    public static final int stringValue = 129;
    public static final int strtipValue = 513;
    public static final int suiteValue = 4;
    public static final int treeAll = -1;
    public static final int treeLeaf = 1;
    public static final int treeLeafAll = -15;
    public static final int treeNode = 2;
    public static final int treeNodeAll = -14;
    public static final int treeNotAttr = 7;
    public static final int uintValue = 33;
    public static final int variantValue = 1025;
    protected ConcurrentHashMap<String, String> _attrs;
    protected String _perkey;
    protected String _subkey;
    protected int _type;
    protected String _str = "";
    protected ConcurrentHashMap<String, TreeNode> _map = new ConcurrentHashMap<>();

    public TreeNode() {
    }

    public TreeNode(int i) {
        checkType(i);
    }

    public void checkAttr() {
        if (this._type == 0) {
            checkType(34);
        }
        if (this._attrs == null) {
            this._attrs = new ConcurrentHashMap<>();
        }
    }

    public void checkType(int i) {
        int i2 = this._type;
        if (i2 == i) {
            return;
        }
        if ((i2 & 1) > 0 && (i & 2) > 0) {
            this._map.clear();
            this._type = i;
            return;
        }
        if (i2 == 18 || i2 == 34) {
            if (i == 18 || i == 34) {
                this._type = i;
                return;
            } else {
                if (i == 129) {
                    return;
                }
                Iterator<String> it = this._map.keySet().iterator();
                while (it.hasNext()) {
                    it.next();
                }
                this._map.clear();
            }
        } else if (i2 == 129) {
            if (this._str == null) {
                this._str = new String();
            }
            this._str = "";
        }
        if (i == 18 || i == 34) {
            this._map.clear();
        } else if (i == 129) {
            this._str = "";
        }
        this._type = i;
    }

    public void setType(int i) {
        checkType(i);
    }

    public void internalSet(String str) {
        checkType(stringValue);
        this._str = str;
    }

    public int set(String str, long j) {
        set(str, j + "");
        return 0;
    }

    public int set(String str, String str2) {
        if (str2 == null) {
            str2 = "";
        }
        getKey(str);
        if (str.isEmpty()) {
            return -1;
        }
        if (str.charAt(0) == '#') {
            setAttrs(str, str2);
        } else if (this._perkey.equals("swap")) {
            UtilsApp.gsSwap().set(this._subkey, str2);
        } else if (this._perkey.equals("trans")) {
            UtilsApp.gsTrans().set(this._subkey, str2);
        } else if (this._perkey.equals("sysrun")) {
            UtilsField.config().set(this._subkey, str2);
        } else {
            int iIndexOf = str.indexOf(35);
            if (iIndexOf != -1) {
                TreeNode treeNodeNode = node(str.substring(0, iIndexOf - 1));
                if (treeNodeNode != null) {
                    return treeNodeNode.set(str.substring(iIndexOf), str2);
                }
                return -1;
            }
            TreeNode treeNodeNode2 = node(str);
            if (treeNodeNode2 == null) {
                return -1;
            }
            treeNodeNode2.internalSet(str2);
        }
        return 0;
    }

    public void setAttrs(String str, String str2) {
        checkAttr();
        this._attrs.put(str, str2);
    }

    public int getRgb(String str) {
        int i = getInt(str);
        return Color.rgb((16711680 & i) >> 16, (65280 & i) >> 8, i & 255);
    }

    public String get(String str, String str2) {
        String str3 = get(str);
        return str3.isEmpty() ? str2 : str3;
    }

    public String get(String str) {
        if (str.isEmpty()) {
            return internalGet();
        }
        if (str.charAt(0) == '#') {
            return internalGet(str);
        }
        int iIndexOf = str.indexOf(35);
        if (iIndexOf == -1) {
            TreeNode treeNodeNodeGet = nodeGet(str);
            if (treeNodeNodeGet != null) {
                return treeNodeNodeGet.get("");
            }
        } else {
            TreeNode treeNodeNodeGet2 = nodeGet(str.substring(0, iIndexOf - 1));
            if (treeNodeNodeGet2 != null) {
                return treeNodeNodeGet2.get(str.substring(iIndexOf));
            }
        }
        return "";
    }

    public String getBoolStr(String str) {
        return getInt(str) > 0 ? "1" : "0";
    }

    public int getInt(String str) {
        String str2 = get(str);
        if (str2.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(str2);
        } catch (NumberFormatException unused) {
            return 0;
        }
    }

    public int getInt(String str, int i) {
        String str2 = get(str);
        if (str2.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(str2, i);
        } catch (NumberFormatException unused) {
            return 0;
        }
    }

    public long getLong(String str) {
        String str2 = get(str);
        if (str2.isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(str2);
        } catch (Exception e) {
            e.printStackTrace();
            return 0L;
        }
    }

    public float getFloat(String str) {
        String str2 = get(str);
        if (str2.isEmpty()) {
            return 0.0f;
        }
        try {
            return Float.parseFloat(str2);
        } catch (Exception unused) {
            return 0.0f;
        }
    }

    public double getDouble(String str) {
        String str2 = get(str);
        if (str2.isEmpty()) {
            return 0.0d;
        }
        return Double.parseDouble(str2);
    }

    public Set<String> enumerator(int i) {
        TreeSet treeSet = new TreeSet();
        int i2 = this._type;
        if (i2 == 18 || i2 == 34) {
            treeSet.addAll(this._map.keySet());
            ConcurrentHashMap<String, String> concurrentHashMap = this._attrs;
            if (concurrentHashMap != null && (i & 8) > 0) {
                treeSet.addAll(concurrentHashMap.keySet());
            }
        } else {
            ConcurrentHashMap<String, String> concurrentHashMap2 = this._attrs;
            if (concurrentHashMap2 != null && (i & 8) > 0) {
                treeSet.addAll(concurrentHashMap2.keySet());
            }
        }
        return treeSet;
    }

    public boolean has(String str) {
        getKey(str);
        String str2 = this._perkey;
        String str3 = this._subkey;
        if (str3.isEmpty() && str2.isEmpty()) {
            return true;
        }
        if (this._attrs != null && str2.charAt(0) == '#') {
            return !this._attrs.get(str2).isEmpty();
        }
        TreeNode treeNode2 = this._map.get(str2);
        if (treeNode2 != null) {
            return treeNode2.has(str3);
        }
        return false;
    }

    public void erase(String str) {
        if (str.isEmpty()) {
            return;
        }
        int i = this._type;
        if ((i == 18 || i == 34) && this._map.get(str) != null) {
            this._map.remove(str);
        }
    }

    public int size() {
        int i = this._type;
        if (i == 18 || i == 34) {
            return this._map.size();
        }
        return i != 0 ? 1 : 0;
    }

    String internalGet() {
        if (this._type != 129) {
            return "";
        }
        if (this._str == null) {
            this._str = "";
        }
        return this._str;
    }

    String internalGet(String str) {
        String str2;
        ConcurrentHashMap<String, String> concurrentHashMap = this._attrs;
        return (concurrentHashMap == null || (str2 = concurrentHashMap.get(str)) == null) ? "" : str2;
    }

    TreeNode internalNode(String str) {
        if (str.isEmpty()) {
            return this;
        }
        if (str.charAt(str.length() - 1) == ']') {
            checkType(18);
            TreeNode treeNode2 = this._map.get(str);
            if (treeNode2 != null) {
                return treeNode2;
            }
            TreeNode treeNode3 = new TreeNode(0);
            this._map.put(str, treeNode3);
            return treeNode3;
        }
        int i = this._type;
        if (i != 18 && i != 34) {
            checkType(34);
        }
        TreeNode treeNode4 = this._map.get(str);
        if (treeNode4 == null) {
            treeNode4 = new TreeNode(0);
            try {
                this._map.put(str, treeNode4);
            } catch (ClassCastException e) {
                e.printStackTrace();
            }
        }
        return treeNode4;
    }

    TreeNode internalNodeGet(String str) {
        if (str.isEmpty() || str.charAt(0) == '#') {
            return this;
        }
        int i = this._type;
        if (i == 34 || i == 18) {
            return this._map.get(str);
        }
        return null;
    }

    public void clear() {
        ConcurrentHashMap<String, TreeNode> concurrentHashMap = this._map;
        if (concurrentHashMap != null) {
            concurrentHashMap.clear();
        }
        this._str = "";
        if (this._attrs != null) {
            this._attrs = null;
        }
        this._type = 0;
    }

    public int type() {
        return this._type;
    }

    public TreeNode nodeGet(String str) {
        getKey(str);
        String str2 = this._perkey;
        String str3 = this._subkey;
        if (str2.equals("sysrun")) {
            return UtilsField.config().node(str3);
        }
        if (str2.equals("runtime")) {
            return UtilsField.runtime().node(str3);
        }
        if (str2.equals("sw_trans")) {
            TreeNode treeNodeNode = !UtilsApp.gsTrans().get("cur_trans").isEmpty() ? UtilsApp.gsTrans().node(UtilsApp.gsTrans().get("cur_trans")).node(str3) : null;
            return treeNodeNode == null ? internalNodeGet(str3) : treeNodeNode;
        }
        if (str2.equals("sys_trans")) {
            return UtilsApp.gsTrans().node(str3);
        }
        if (str2.equals("sys_devs")) {
            return UtilsField.devices().node(str3);
        }
        if (str2.equals("swap")) {
            return UtilsApp.gsSwap().node(str3);
        }
        if (str2.equals("trans")) {
            return UtilsApp.gsTrans().node(str3);
        }
        if (str2.equals("@lloc") && !get("tid").isEmpty()) {
            return UtilsApp.getState().node(get("tid")).node(str3);
        }
        if (str2.equals("lloc") && get("sys_dev").equals("1") && !get("tid").isEmpty()) {
            return UtilsApp.getState().node(get("tid")).node(str3);
        }
        TreeNode treeNodeInternalNodeGet = internalNodeGet(str2);
        return (treeNodeInternalNodeGet == null || str3.isEmpty()) ? treeNodeInternalNodeGet : treeNodeInternalNodeGet.nodeGet(str3);
    }

    public TreeNode nodeOri(String str) {
        getKey(str);
        String str2 = this._perkey;
        String str3 = this._subkey;
        TreeNode treeNodeInternalNode = internalNode(str2);
        return (treeNodeInternalNode == null || str3.isEmpty()) ? treeNodeInternalNode : treeNodeInternalNode.node(str3);
    }

    public TreeNode node(String str) {
        getKey(str);
        String str2 = this._perkey;
        String str3 = this._subkey;
        if (str2.equals("sysrun")) {
            return UtilsApp.gsRuntime().node(str3);
        }
        if (str2.equals("sys_trans")) {
            return UtilsApp.gsTrans().node(str3);
        }
        if (str2.equals("sys_devs")) {
            return UtilsField.devices().node(str3);
        }
        if (str2.equals("swap")) {
            return UtilsApp.gsSwap().node(str3);
        }
        if (str2.equals("@lloc") && !get("tid").isEmpty()) {
            return UtilsApp.getState().node(get("tid")).node(str3);
        }
        if (str2.equals("lloc") && get("sys_dev").equals("1") && !get("tid").isEmpty()) {
            return UtilsApp.getState().node(get("tid")).node(str3);
        }
        TreeNode treeNodeInternalNode = internalNode(str2);
        return (treeNodeInternalNode == null || str3.isEmpty()) ? treeNodeInternalNode : treeNodeInternalNode.node(str3);
    }

    TreeNode nodeGet(String str, String str2, String str3) {
        TreeNode treeNodeNode = node(str, str2, str3);
        return treeNodeNode == null ? node(str + HttpUrl.PATH_SEGMENT_ENCODE_SET_URI) : treeNodeNode;
    }

    TreeNode node(String str, String str2, String str3) {
        getKey(str);
        String str4 = this._perkey;
        String str5 = this._subkey;
        if (!str5.isEmpty()) {
            TreeNode treeNodeInternalNode = internalNode(str4);
            if (treeNodeInternalNode != null) {
                return treeNodeInternalNode.node(str5, str2, str3);
            }
            return null;
        }
        return internalNode(str4);
    }

    void getKey(String str) {
        int iIndexOf = str.indexOf(46);
        if (iIndexOf >= 0) {
            this._perkey = str.substring(0, iIndexOf);
            this._subkey = str.substring(iIndexOf + 1);
        } else {
            this._perkey = str;
            this._subkey = "";
        }
    }

    void getKeyTail(String str) {
        int iIndexOf = str.indexOf(46);
        if (iIndexOf >= 0) {
            this._perkey = str.substring(0, iIndexOf);
            this._subkey = str + iIndexOf + 1;
        } else {
            this._perkey = str;
            this._subkey = "";
        }
    }

    public void replace(TreeNode treeNode2) {
        checkType(0);
        if (this._attrs != null) {
            this._attrs = null;
        }
        this._str = treeNode2._str;
        this._type = treeNode2._type;
        this._attrs = treeNode2._attrs;
        this._map = treeNode2._map;
        treeNode2._str = null;
        treeNode2._type = 0;
        treeNode2._attrs = null;
        treeNode2._map = new ConcurrentHashMap<>();
    }

    public boolean rename(String str, String str2) {
        TreeNode treeNode2;
        if (str.isEmpty() || str2.isEmpty() || (treeNode2 = this._map.get(str)) == null) {
            return false;
        }
        this._map.remove(str);
        this._map.put(str2, treeNode2);
        return true;
    }

    public void copy(TreeNode treeNode2) {
        if (treeNode2 == null || this == treeNode2) {
            return;
        }
        if ((treeNode2.type() & 1) > 0) {
            String str = treeNode2.get("");
            if (!str.isEmpty()) {
                internalSet(str);
            }
            for (String str2 : treeNode2.enumerator(-1)) {
                if (!str2.isEmpty() && str2.charAt(0) == '#') {
                    set(str2, treeNode2.get(str2));
                }
            }
            return;
        }
        for (String str3 : treeNode2.enumerator(-1)) {
            if (!str3.isEmpty()) {
                if (str3.charAt(0) == '#') {
                    set(str3, treeNode2.get(str3));
                } else if ((treeNode2.node(str3).type() & 1) > 0) {
                    set(str3, treeNode2.get(str3));
                } else {
                    node(str3).copy(treeNode2.node(str3));
                }
            }
        }
    }

    public String toJson() {
        int i = this._type;
        if (i != 17) {
            boolean z = true;
            if (i == 18) {
                String str = "[";
                for (String str2 : this._map.keySet()) {
                    if (z) {
                        z = false;
                    } else {
                        str = str + ",";
                    }
                    str = str + this._map.get(str2).toJsonArray();
                }
                return str + "]";
            }
            if (i != 33) {
                if (i == 34) {
                    String str3 = "{";
                    ConcurrentHashMap<String, String> concurrentHashMap = this._attrs;
                    if (concurrentHashMap != null) {
                        boolean z2 = true;
                        for (String str4 : concurrentHashMap.keySet()) {
                            if (z2) {
                                z2 = false;
                            } else {
                                str3 = str3 + ",";
                            }
                            str3 = (((((str3 + "\"") + str4) + "\"") + ":\"") + this._attrs.get(str4)) + "\"";
                        }
                    }
                    for (String str5 : this._map.keySet()) {
                        if (z) {
                            z = false;
                        } else {
                            str3 = str3 + ",";
                        }
                        if (!str5.isEmpty()) {
                            if (str5.indexOf(0) == 91) {
                                str3 = str3 + this._map.get(str5).toJson();
                            } else {
                                String str6 = (((str3 + "\"") + str5) + "\"") + ":";
                                if (this._map.get(str5).size() > 0) {
                                    str3 = str6 + this._map.get(str5).toJson();
                                } else {
                                    str3 = str6 + "{}";
                                }
                            }
                        } else {
                            str3 = str3 + "{}";
                        }
                    }
                    return str3 + i.d;
                }
                if (i != 65) {
                    if (i == 129) {
                        if (this._str.equals("true")) {
                            return "" + this._str;
                        }
                        if (this._str.equals("false")) {
                            return "" + this._str;
                        }
                        if (this._str.equals("null")) {
                            return "" + this._str;
                        }
                        StringBuilder sbAppend = new StringBuilder().append("\"");
                        String str7 = this._str;
                        return sbAppend.append(str7 != null ? str7 : "").toString() + "\"";
                    }
                    if (i != 257) {
                        return "";
                    }
                }
            }
        }
        return "" + this._str;
    }

    String toJsonArray() {
        int i = this._type;
        if (i != 17) {
            boolean z = true;
            if (i == 18) {
                String str = "[";
                for (String str2 : this._map.keySet()) {
                    if (z) {
                        z = false;
                    } else {
                        str = str + ",";
                    }
                    str = str + this._map.get(str2).toJsonArray();
                }
                return str + "]";
            }
            if (i != 33) {
                if (i == 34) {
                    String str3 = "{";
                    ConcurrentHashMap<String, String> concurrentHashMap = this._attrs;
                    if (concurrentHashMap != null) {
                        boolean z2 = true;
                        for (String str4 : concurrentHashMap.keySet()) {
                            if (z2) {
                                z2 = false;
                            } else {
                                str3 = str3 + ",";
                            }
                            str3 = (((((str3 + "\"") + str4) + "\"") + ":\"") + this._attrs.get(str4)) + "\"";
                        }
                    }
                    for (String str5 : this._map.keySet()) {
                        if (z) {
                            z = false;
                        } else {
                            str3 = str3 + ",";
                        }
                        if (!str5.isEmpty()) {
                            if (str5.indexOf(0) == 91) {
                                str3 = str3 + this._map.get(str5).toJson();
                            } else {
                                String str6 = (((str3 + "\"") + str5) + "\"") + ":";
                                if (this._map.get(str5).size() > 0) {
                                    str3 = str6 + this._map.get(str5).toJson();
                                } else {
                                    str3 = str6 + "{}";
                                }
                            }
                        } else {
                            str3 = str3 + "{}";
                        }
                    }
                    return str3 + i.d;
                }
                if (i != 65) {
                    if (i == 129) {
                        return (("\"") + this._str) + "\"";
                    }
                    if (i != 257) {
                        return "";
                    }
                }
            }
        }
        return "" + this._str;
    }

    public void toText(StringBuilder sb, String str) {
        int i = this._type;
        if (i != 17) {
            if (i != 18) {
                if (i != 33) {
                    if (i != 34) {
                        if (i != 65 && i != 129 && i != 257) {
                            return;
                        }
                    }
                }
            }
            for (String str2 : this._map.keySet()) {
                if (!str2.isEmpty()) {
                    if (str.isEmpty()) {
                        this._map.get(str2).toText(sb, str2);
                    } else {
                        this._map.get(str2).toText(sb, str + FileUtils.FILE_EXTENSION_SEPARATOR + str2);
                    }
                }
            }
            return;
        }
        sb.append(str + "\t" + this._str + "\n");
    }

    public String saveJson() {
        new JSONObject();
        int i = this._type;
        if (i != 17) {
            if (i != 18) {
                if (i != 33) {
                    if (i != 34) {
                        if (i != 65) {
                            if (i == 129) {
                                String str = this._str;
                                if (str == null) {
                                    str = "";
                                }
                                return "\"" + str.replace("\n", "\\n").replace("\r", "\\r").replace("\"", "\\\"").replace("/", "\\/").replace("\b", "\\b").replace("\f", "\\f").replace("\t", "\\t") + "\"";
                            }
                            if (i != 257) {
                                return "";
                            }
                        }
                    }
                }
            }
            String str2 = "{";
            ConcurrentHashMap<String, String> concurrentHashMap = this._attrs;
            boolean z = true;
            if (concurrentHashMap != null) {
                boolean z2 = true;
                for (String str3 : concurrentHashMap.keySet()) {
                    if (z2) {
                        z2 = false;
                    } else {
                        str2 = str2 + ",";
                    }
                    str2 = (((((str2 + "\"") + str3) + "\"") + ":\"") + this._attrs.get(str3)) + "\"";
                }
            }
            Iterator<String> it = this._map.keySet().iterator();
            while (it.hasNext()) {
                String next = it.next();
                if (z) {
                    z = false;
                } else {
                    str2 = str2 + ",";
                }
                if (!next.isEmpty()) {
                    if (next.indexOf(0) == 91) {
                        str2 = str2 + this._map.get(next).saveJson();
                    } else {
                        String str4 = (((str2 + "\"") + next) + "\"") + ":";
                        if (next.equals("html")) {
                            next = "html";
                        }
                        if (this._map.get(next).size() > 0) {
                            str2 = str4 + this._map.get(next).saveJson();
                        } else {
                            str2 = str4 + "{}";
                        }
                    }
                } else {
                    str2 = str2 + "{}";
                }
            }
            return str2 + i.d;
        }
        return "" + this._str;
    }
}
