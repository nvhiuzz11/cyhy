package tellh.recyclertreeview;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import tellh.recyclertreeview.LayoutItemType;

/* loaded from: classes2.dex */
public class TreeNodeData<T extends LayoutItemType> implements Cloneable {
    private static final int UNDEFINE = -1;
    private T content;
    private boolean isExpand;
    private boolean isLocked;
    private TreeNodeData parent;
    private int height = -1;
    private List<TreeNodeData> childList = new ArrayList();

    public TreeNodeData(T t) {
        this.content = t;
    }

    public int getHeight() {
        if (isRoot()) {
            this.height = 0;
        } else if (this.height == -1) {
            this.height = this.parent.getHeight() + 1;
        }
        return this.height;
    }

    public boolean isRoot() {
        return this.parent == null;
    }

    public boolean isLeaf() {
        List<TreeNodeData> list = this.childList;
        return list == null || list.isEmpty();
    }

    public void setContent(T t) {
        this.content = t;
    }

    public T getContent() {
        return this.content;
    }

    public List<TreeNodeData> getChildList() {
        return this.childList;
    }

    public void setChildList(List<TreeNodeData> list) {
        this.childList.clear();
        Iterator<TreeNodeData> it = list.iterator();
        while (it.hasNext()) {
            addChild(it.next());
        }
    }

    public TreeNodeData addChild(TreeNodeData treeNodeData) {
        if (this.childList == null) {
            this.childList = new ArrayList();
        }
        this.childList.add(treeNodeData);
        treeNodeData.parent = this;
        return this;
    }

    public boolean toggle() {
        boolean z = !this.isExpand;
        this.isExpand = z;
        return z;
    }

    public void collapse() {
        if (this.isExpand) {
            this.isExpand = false;
        }
    }

    public void collapseAll() {
        List<TreeNodeData> list = this.childList;
        if (list == null || list.isEmpty()) {
            return;
        }
        Iterator<TreeNodeData> it = this.childList.iterator();
        while (it.hasNext()) {
            it.next().collapseAll();
        }
    }

    public void expand() {
        if (this.isExpand) {
            return;
        }
        this.isExpand = true;
    }

    public void expandAll() {
        expand();
        List<TreeNodeData> list = this.childList;
        if (list == null || list.isEmpty()) {
            return;
        }
        Iterator<TreeNodeData> it = this.childList.iterator();
        while (it.hasNext()) {
            it.next().expandAll();
        }
    }

    public boolean isExpand() {
        return this.isExpand;
    }

    public void setParent(TreeNodeData treeNodeData) {
        this.parent = treeNodeData;
    }

    public TreeNodeData getParent() {
        return this.parent;
    }

    public TreeNodeData<T> lock() {
        this.isLocked = true;
        return this;
    }

    public TreeNodeData<T> unlock() {
        this.isLocked = false;
        return this;
    }

    public boolean isLocked() {
        return this.isLocked;
    }

    public String toString() {
        StringBuilder sbAppend = new StringBuilder().append("TreeNode{content=").append(this.content).append(", parent=");
        TreeNodeData treeNodeData = this.parent;
        StringBuilder sbAppend2 = sbAppend.append(treeNodeData == null ? "null" : treeNodeData.getContent().toString()).append(", childList=");
        List<TreeNodeData> list = this.childList;
        return sbAppend2.append(list != null ? list.toString() : "null").append(", isExpand=").append(this.isExpand).append('}').toString();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public TreeNodeData<T> clone() throws CloneNotSupportedException {
        TreeNodeData<T> treeNodeData = new TreeNodeData<>(this.content);
        treeNodeData.isExpand = this.isExpand;
        return treeNodeData;
    }
}
