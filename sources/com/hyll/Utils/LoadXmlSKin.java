package com.hyll.Utils;

import android.content.res.Resources;
import android.util.Log;
import com.hyll.export.UtilsVar;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Iterator;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

/* loaded from: classes2.dex */
public class LoadXmlSKin extends LoadXml {
    @Override // com.hyll.Utils.LoadXml
    public int loadFile(String str, TreeNode treeNode) {
        DocumentBuilderFactory documentBuilderFactoryNewInstance = DocumentBuilderFactory.newInstance();
        try {
            loadChild(documentBuilderFactoryNewInstance.newDocumentBuilder().parse(new FileInputStream(str)).getDocumentElement(), treeNode);
            Log.i("lzhLoadXml", str);
            return 0;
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
    }

    public int loadLangText(String str, TreeNode treeNode) throws IOException {
        int iIndexOf;
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(str)));
            while (bufferedReader.ready()) {
                String line = bufferedReader.readLine();
                if (!line.isEmpty() && line.charAt(0) != '#' && (iIndexOf = line.indexOf(9)) > 0) {
                    treeNode.set(line.substring(0, iIndexOf), line.substring(iIndexOf + 1).trim());
                }
            }
            Log.i("lzhLoadLang", str);
            return 0;
        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Override // com.hyll.Utils.LoadXml
    public int loadFiles(TreeNode treeNode, TreeNode treeNode2) {
        Iterator<String> it = treeNode.enumerator(-1).iterator();
        while (it.hasNext()) {
            String str = treeNode.get(it.next());
            if (!str.isEmpty()) {
                loadFile(UtilsFile.getPath(UtilsVar.cfgVer()) + str, treeNode2);
            }
        }
        return 0;
    }

    @Override // com.hyll.Utils.LoadXml
    public int loadLangFiles(TreeNode treeNode, TreeNode treeNode2) throws Resources.NotFoundException, IOException {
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
                    loadLangText(UtilsFile.getPath(UtilsVar.cfgVer()) + str, treeNode2);
                } else {
                    loadFile(UtilsFile.getPath(UtilsVar.cfgVer()) + str, treeNode2);
                }
            }
        }
        return 0;
    }
}
