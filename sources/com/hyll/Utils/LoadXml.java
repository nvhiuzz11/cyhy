package com.hyll.Utils;

import android.content.res.Resources;
import android.util.Log;
import com.alipay.sdk.m.p0.b;
import java.util.Iterator;
import java.util.TreeMap;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/* loaded from: classes2.dex */
public class LoadXml {
    String _load_ver;
    LoadXml _loader;
    String _skin;
    String _skin_clr;

    public int loadFile(String str, TreeNode treeNode) {
        return 0;
    }

    public int loadFiles(TreeNode treeNode, TreeNode treeNode2) {
        return 0;
    }

    public int loadLangFiles(TreeNode treeNode, TreeNode treeNode2) {
        return 0;
    }

    public void setSkin(String str) {
        this._skin = str;
    }

    public void checkloader() {
        this._loader = new LoadXmlAssets();
    }

    public static int saveFile(TreeNode treeNode) {
        String str = "cfgcache." + Distribute.getDistribute() + Distribute.getAppVersion() + FileUtils.FILE_EXTENSION_SEPARATOR + treeNode.get("file");
        Log.i("lzhXml save", str);
        DbUtil.getDatabase().setValue(str, treeNode.saveJson());
        return 0;
    }

    public static int initUpdateFile(TreeNode treeNode) {
        if (!treeNode.get("ver").isEmpty()) {
            TreeNode treeNodeNode = treeNode.node("langs");
            Iterator<String> it = treeNodeNode.enumerator(-1).iterator();
            while (it.hasNext()) {
                TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
                if (!treeNodeNode2.get("key").isEmpty() && !treeNodeNode2.get("val").isEmpty()) {
                    Lang.set(treeNodeNode2.get("key"), treeNodeNode2.get("val"));
                }
            }
            TreeNode treeNodeNode3 = treeNode.node("form_actions");
            TreeNode treeNodeNode4 = treeNodeNode3.node("replace");
            Iterator<String> it2 = treeNodeNode4.enumerator(-1).iterator();
            while (it2.hasNext()) {
                String str = treeNodeNode4.get(it2.next());
                if (!str.isEmpty()) {
                    UtilsApp.gsAppCfg().erase(str);
                }
            }
            UtilsApp.gsAppCfg().copy(treeNodeNode3.node("actions"));
        }
        treeNode.erase("form_actions");
        treeNode.erase("langs");
        treeNode.erase("ver");
        treeNode.erase("title");
        return 0;
    }

    public int loadflst(TreeNode treeNode) {
        checkloader();
        return this._loader.loadFile("lang/filelist.xml", treeNode) + this._loader.loadFile(Distribute.distribute() + "/xml/filelist.xml", treeNode);
    }

    public int loadflink(TreeNode treeNode) {
        checkloader();
        return this._loader.loadFile("lang/filelink.xml", treeNode) + this._loader.loadFile(Distribute.distribute() + "/xml/filelink.xml", treeNode);
    }

    public int loadact(TreeNode treeNode) {
        checkloader();
        return this._loader.loadFiles(UtilsApp.gsFileList.node("filelist.action"), treeNode);
    }

    public int loadapp(TreeNode treeNode) {
        checkloader();
        return this._loader.loadFiles(UtilsApp.gsFileList.node("filelist.app"), treeNode);
    }

    public int loadlang(TreeNode treeNode) {
        checkloader();
        return this._loader.loadLangFiles(UtilsApp.gsFileList.node("filelist.language"), treeNode);
    }

    public int loadwnd(TreeNode treeNode) {
        checkloader();
        return this._loader.loadLangFiles(UtilsApp.gsFileList.node("filelist.widget"), treeNode);
    }

    public int loadble(TreeNode treeNode) {
        checkloader();
        return this._loader.loadFile("lang/ble.xml", treeNode) == 0 ? 0 : -1;
    }

    public boolean loadWidget(TreeNode treeNode, String str) throws Resources.NotFoundException {
        checkloader();
        String fileLink = getFileLink(str);
        return (fileLink == null || fileLink.isEmpty() || this._loader.loadFile(new StringBuilder().append(fileLink).append(".xml").toString(), treeNode) != 0) ? false : true;
    }

    public String getFileLink(String str) throws Resources.NotFoundException {
        String language = Lang.get("lang.sys.language.code");
        if (language.isEmpty() || language.equals("00")) {
            language = Distribute.getLanguage();
        }
        TreeNode treeNodeNode = UtilsApp.gsFileLink.node("filelink.file");
        if (!treeNodeNode.has(str)) {
            return "";
        }
        TreeNode treeNodeNode2 = treeNodeNode.node(str);
        String devRole = UtilsField.getDevRole(null);
        if (devRole.isEmpty()) {
            devRole = UtilsField.getDevType(null);
        }
        if (!devRole.equals("UN001") && devRole.length() >= 5) {
            if (treeNodeNode2.has(devRole + "_rpl")) {
                return treeNodeNode2.get(devRole + "_rpl");
            }
            if (treeNodeNode2.has(devRole)) {
                return treeNodeNode2.get(devRole);
            }
            String strSubstring = devRole.substring(0, 4);
            if (treeNodeNode2.has(strSubstring + "_rpl")) {
                return treeNodeNode2.get(strSubstring + "_rpl");
            }
            if (treeNodeNode2.has(strSubstring)) {
                return treeNodeNode2.get(strSubstring);
            }
            String strSubstring2 = devRole.substring(0, 3);
            if (treeNodeNode2.has(strSubstring2 + "_rpl")) {
                return treeNodeNode2.get(strSubstring2 + "_rpl");
            }
            if (treeNodeNode2.has(strSubstring2)) {
                return treeNodeNode2.get(strSubstring2);
            }
            String strSubstring3 = devRole.substring(0, 2);
            if (treeNodeNode2.has(strSubstring3 + "_rpl")) {
                return treeNodeNode2.get(strSubstring3 + "_rpl");
            }
            if (treeNodeNode2.has(strSubstring3)) {
                return treeNodeNode2.get(strSubstring3);
            }
        }
        String str2 = "file_" + language + "_rpl";
        if (treeNodeNode2.has(str2)) {
            return treeNodeNode2.get(str2);
        }
        String str3 = language + "_rpl";
        if (treeNodeNode2.has(str3)) {
            return treeNodeNode2.get(str3);
        }
        String str4 = "file_" + language;
        if (treeNodeNode2.has(str4)) {
            return treeNodeNode2.get(str4);
        }
        if (treeNodeNode2.has(language)) {
            return treeNodeNode2.get(language);
        }
        if (treeNodeNode2.has("file_rpl")) {
            return treeNodeNode2.get("file_rpl");
        }
        return treeNodeNode2.has("file") ? treeNodeNode2.get("file") : "";
    }

    void loadChild(Element element, TreeNode treeNode) {
        TreeMap treeMap = new TreeMap();
        NodeList childNodes = element.getChildNodes();
        for (int i = 0; i < childNodes.getLength(); i++) {
            Node nodeItem = childNodes.item(i);
            if (nodeItem.getNodeType() == 1) {
                Element element2 = (Element) nodeItem;
                String attribute = element2.getAttribute("replace");
                if ("item".equals(element2.getNodeName())) {
                    String attribute2 = element2.getAttribute("key");
                    String attribute3 = element2.getAttribute(b.d);
                    if (!attribute2.isEmpty() && !attribute3.isEmpty()) {
                        treeNode.set(attribute2, attribute3);
                    }
                } else if ("node".equals(element2.getNodeName())) {
                    String attribute4 = element2.getAttribute("subfix");
                    if (!attribute4.isEmpty()) {
                        if (attribute.equals("1")) {
                            treeNode.node(attribute4).clear();
                        }
                        loadChild(element2, treeNode.node(attribute4));
                    }
                } else if ("array".equals(element2.getNodeName())) {
                    String attribute5 = element2.getAttribute("subfix");
                    if (!attribute5.isEmpty()) {
                        if (treeMap.get(attribute5) == null) {
                            treeMap.put(attribute5, 0);
                        }
                        loadChild(element2, treeNode.node(String.format("%s.[%04X]", attribute5, treeMap.get(attribute5))));
                        treeMap.put(attribute5, Integer.valueOf(((Integer) treeMap.get(attribute5)).intValue() + 1));
                    }
                } else {
                    loadChild(element2, treeNode);
                }
            }
        }
    }
}
