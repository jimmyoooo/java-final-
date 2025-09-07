import java.awt.*;

/**
 * 所有形狀的基底抽象類別：包含深度、父容器、是否包含某點、繪製方法，以及 port 相關方法。
 */
public abstract class BaseShape {
    protected int depth;
    protected CompositeShape parent = null;

    // 是否包含 (px,py)
    public abstract boolean contains(int px, int py);

    // 繪製自己 (注意要帶 Graphics2D)
    public abstract void draw(Graphics2D g2);

    // port 數量
    public abstract int getPortCount();

    // 第 index 號 port 的座標
    public abstract Point getPortPosition(int index);

    // 取得/設定深度
    public int getDepth() {
        return depth;
    }
    public void setDepth(int d) {
        this.depth = d;
    }

    // 取得/設定父容器
    public CompositeShape getParent() {
        return parent;
    }
    public void setParent(CompositeShape p) {
        this.parent = p;
    }
}
