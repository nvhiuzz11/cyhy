package com.hyll.Utils;

import java.util.Iterator;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

/* loaded from: classes2.dex */
public class TreeJson {
    public static boolean parse(TreeNode treeNode, String str) throws JSONException {
        if (str != null && !str.isEmpty()) {
            try {
                Object objNextValue = new JSONTokener(str).nextValue();
                if (objNextValue instanceof JSONObject) {
                    return parser(treeNode, (JSONObject) objNextValue);
                }
                if (objNextValue instanceof JSONArray) {
                    return parser(treeNode, (JSONArray) objNextValue);
                }
            } catch (ClassCastException e) {
                e.printStackTrace();
            } catch (JSONException e2) {
                e2.printStackTrace();
            }
        }
        return false;
    }

    protected static boolean parser(TreeNode treeNode, JSONObject jSONObject) {
        Iterator<String> itKeys = jSONObject.keys();
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject(next);
            if (jSONObjectOptJSONObject != null) {
                if (!parser(treeNode.node(next), jSONObjectOptJSONObject)) {
                    return false;
                }
            } else {
                JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray(next);
                if (jSONArrayOptJSONArray != null) {
                    if (!parser(treeNode.node(next), jSONArrayOptJSONArray)) {
                        return false;
                    }
                } else {
                    treeNode.set(next, jSONObject.optString(next));
                }
            }
        }
        return true;
    }

    protected static boolean parser(TreeNode treeNode, JSONArray jSONArray) {
        for (int i = 0; i < jSONArray.length(); i++) {
            String str = String.format("[%04X]", Integer.valueOf(i));
            if (jSONArray.optJSONObject(i) != null) {
                parser(treeNode.node(str), jSONArray.optJSONObject(i));
            } else if (jSONArray.optJSONArray(i) != null) {
                parser(treeNode.node(str), jSONArray.optJSONArray(i));
            } else if (jSONArray.optString(i) != null) {
                treeNode.set(str, jSONArray.optString(i));
            }
        }
        return true;
    }
}
