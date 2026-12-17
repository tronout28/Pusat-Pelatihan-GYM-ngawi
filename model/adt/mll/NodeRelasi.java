package model.adt.mll;

/**
 * Node penghubung relasi many-to-many antara NodeParent dan NodeChild pada ADT MLL.
 *
 * @param <P> tipe data parent
 * @param <C> tipe data child
 */
public class NodeRelasi<P, C> {
    private NodeParent<P, C> parent;
    private NodeChild<C> child;
    private NodeRelasi<P, C> next;

    public NodeRelasi(NodeParent<P, C> parent, NodeChild<C> child) {
        this.parent = parent;
        this.child = child;
        this.next = null;
    }

    public NodeParent<P, C> getParent() {
        return parent;
    }

    public void setParent(NodeParent<P, C> parent) {
        this.parent = parent;
    }

    public NodeChild<C> getChild() {
        return child;
    }

    public void setChild(NodeChild<C> child) {
        this.child = child;
    }

    public NodeRelasi<P, C> getNext() {
        return next;
    }

    public void setNext(NodeRelasi<P, C> next) {
        this.next = next;
    }
}
