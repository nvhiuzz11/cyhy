package com.hyll.Utils;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import com.amap.api.maps.AMap;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Iterator;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.json.JSONException;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public class LoadXmlAssets extends LoadXml {
    public int loadLangText(String str, TreeNode treeNode) throws JSONException, IOException {
        int iIndexOf;
        TreeNode treeNode2 = new TreeNode();
        String str2 = "cfgcache." + Distribute.getDistribute() + Distribute.getAppVersion() + FileUtils.FILE_EXTENSION_SEPARATOR + str;
        String value = DbUtil.getDatabase().getValue(str2);
        boolean zContains = Distribute.getAppVersion().contains("debug");
        if (value.isEmpty() || zContains) {
            try {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(MyApplication.getInstance().getAssets().open(str, 3)));
                while (bufferedReader.ready()) {
                    String line = bufferedReader.readLine();
                    if (!line.isEmpty() && line.charAt(0) != '#' && (iIndexOf = line.indexOf(9)) > 0) {
                        treeNode2.set(line.substring(0, iIndexOf), line.substring(iIndexOf + 1).trim());
                    }
                }
                Log.i("lzhLoadLang load", str2);
                value = treeNode2.saveJson();
                DbUtil.getDatabase().setValue(str2, value);
            } catch (IOException e) {
                e.printStackTrace();
                return 1;
            }
        } else {
            Log.i("lzhLoadLang cache", str2);
        }
        if (!value.isEmpty()) {
            TreeJson.parse(treeNode, value);
        }
        return 0;
    }

    @Override // com.hyll.Utils.LoadXml
    public int loadFiles(TreeNode treeNode, TreeNode treeNode2) {
        Iterator<String> it = treeNode.enumerator(-1).iterator();
        while (it.hasNext()) {
            String str = treeNode.get(it.next());
            if (!str.isEmpty()) {
                loadFile(str, treeNode2);
            }
        }
        return 0;
    }

    @Override // com.hyll.Utils.LoadXml
    public int loadFile(String str, TreeNode treeNode) {
        return loadFile(MyApplication.getInstance(), str, treeNode);
    }

    private int loadFile(Context context, String str, TreeNode treeNode) throws JSONException, IOException {
        TreeNode treeNode2 = new TreeNode();
        String str2 = "cfgcache." + Distribute.getDistribute() + Distribute.getAppVersion() + FileUtils.FILE_EXTENSION_SEPARATOR + str;
        String value = DbUtil.getDatabase().getValue(str2);
        boolean zContains = Distribute.getAppVersion().contains("debug");
        if (value.isEmpty() || zContains) {
            try {
                loadChild(DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(context.getAssets().open(str, 3)).getDocumentElement(), treeNode2);
                Log.i("lzhXml load", str2);
                value = treeNode2.saveJson();
                DbUtil.getDatabase().setValue(str2, value);
                if (str2.equals("cfgcache.nokey1.0.01debug.lang/lang/string_vn.xml")) {
                    StringBuilder sb = new StringBuilder();
                    treeNode2.toText(sb, "");
                    Log.i("lzhXml load", sb.toString());
                }
            } catch (IOException e) {
                e.printStackTrace();
                return -1;
            } catch (ParserConfigurationException e2) {
                e2.printStackTrace();
                return -1;
            } catch (SAXException e3) {
                e3.printStackTrace();
                return -1;
            }
        } else {
            Log.i("lzhXml cache", str2);
        }
        if (value.isEmpty()) {
            return 0;
        }
        treeNode.erase("form_actions");
        treeNode.erase("langs");
        treeNode.erase("ver");
        treeNode.erase("title");
        TreeJson.parse(treeNode, value);
        initUpdateFile(treeNode);
        return 0;
    }

    @Override // com.hyll.Utils.LoadXml
    public int loadLangFiles(TreeNode treeNode, TreeNode treeNode2) throws JSONException, Resources.NotFoundException, IOException {
        String str;
        String language = Distribute.getLanguage();
        Iterator<String> it = treeNode.enumerator(-1).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            if (treeNodeNode.has(language)) {
                str = treeNodeNode.get(language);
            } else if (treeNodeNode.has("def")) {
                str = treeNodeNode.get("def");
            } else {
                str = treeNodeNode.get("default");
            }
            if (!str.isEmpty()) {
                if (str.contains(".lang")) {
                    if (loadLangText(str, treeNode2) > 0) {
                        loadLangText(str.replace(language, AMap.ENGLISH), treeNode2);
                    }
                } else {
                    loadFile(str, treeNode2);
                }
            }
        }
        return 0;
    }
}
