import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * CompositeShape：由多個 BaseShape（通常是 BasicShape 或再疊的 CompositeShape）組成的
 * 容器。可遞迴地包含子節點。本身沒有 ports。繪製時會先畫所有子節點，再根據是否被選取
 * 來決定是否畫虛線框。
 */
public class CompositeShape extends BaseShape {
    private WorkflowDesignEditor editor;     // 參考外部的編輯器，用來取得 selectedShapes
    private List<BaseShape> children = new ArrayList<>();

    /**
     * 建構子必須傳入 WorkflowDesignEditor 實例，才能在 draw() 中判斷自己是否被選取。
     * 深度 (depth) 則由呼叫方（例如 groupSelected()）再自行設定。
     */
    public CompositeShape(WorkflowDesignEditor editor) {
        this.editor = editor;
    }

    @Override
    public boolean contains(int px, int py) {
        // 只要有任何一個子節點包含該點，就表示 composite 也包含
        for (BaseShape child : children) {
            if (child.contains(px, py)) return true;
        }
        return false;
    }

    @Override
    public void draw(Graphics2D g2) {
        // 1. 先依照子節點深度排序（數字越小代表越「靠上層」）
        Collections.sort(children, (o1, o2) -> Integer.compare(o1.getDepth(), o2.getDepth()));

        // 2. 逐一繪製所有子節點
        for (BaseShape child : children) {
            child.draw(g2);
        }

        // 3. 如果整個 composite 被選取，則畫虛線框住所有子節點
        if (editor.getSelectedShapes().contains(this)) {
            Rectangle bounds = getBounds();
            Stroke oldStroke = g2.getStroke();
            float[] dashPattern = { 3.0f };
            g2.setStroke(new BasicStroke(
                1.0f, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER, 1.0f, dashPattern, 0.0f
            ));
            g2.setColor(Color.BLUE);
            g2.drawRect(bounds.x, bounds.y, bounds.width, bounds.height);
            g2.setStroke(oldStroke);
        }
    }

    @Override
    public int getPortCount() {
        // CompositeShape 本身沒有 ports
        return 0;
    }

    @Override
    public Point getPortPosition(int index) {
        return new Point(0, 0);
    }

    /**
     * 新增子節點 (可以是 BasicShape 或再疊的 CompositeShape)
     */
    public void addChild(BaseShape child) {
        children.add(child);
    }

    /**
     * 取得所有子節點列表
     */
    public List<BaseShape> getChildren() {
        return children;
    }

    /**
     * 清空所有子節點
     */
    public void clearChildren() {
        children.clear();
    }

    /**
     * 計算 bounding rectangle：覆蓋所有子 BasicShape 範圍，以及遞迴計算內部 CompositeShape 範圍
     */
    public Rectangle getBounds() {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;

        for (BaseShape child : children) {
            if (child instanceof BasicShape) {
                BasicShape bs = (BasicShape) child;
                minX = Math.min(minX, bs.getX());
                minY = Math.min(minY, bs.getY());
                maxX = Math.max(maxX, bs.getX() + bs.getWidth());
                maxY = Math.max(maxY, bs.getY() + bs.getHeight());
            } else if (child instanceof CompositeShape) {
                Rectangle r = ((CompositeShape) child).getBounds();
                minX = Math.min(minX, r.x);
                minY = Math.min(minY, r.y);
                maxX = Math.max(maxX, r.x + r.width);
                maxY = Math.max(maxY, r.y + r.height);
            }
        }

        // 如果根本沒有任何子節點，就回傳空矩形
        if (minX == Integer.MAX_VALUE) {
            return new Rectangle(0, 0, 0, 0);
        }
        return new Rectangle(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * 遞迴找最上層的 BasicShape（供 WorkflowDesignEditor.findBasicShapeAt() 使用）
     */
    public BasicShape findTopBasicAt(int px, int py) {
        BasicShape topBasic = null;
        int topDepth = Integer.MAX_VALUE;

        for (BaseShape child : children) {
            if (child instanceof BasicShape) {
                BasicShape bs = (BasicShape) child;
                if (bs.contains(px, py) && bs.getDepth() < topDepth) {
                    topDepth = bs.getDepth();
                    topBasic = bs;
                }
            } else if (child instanceof CompositeShape) {
                CompositeShape compChild = (CompositeShape) child;
                if (compChild.contains(px, py)) {
                    BasicShape inner = compChild.findTopBasicAt(px, py);
                    if (inner != null && inner.getDepth() < topDepth) {
                        topDepth = inner.getDepth();
                        topBasic = inner;
                    }
                }
            }
        }
        return topBasic;
    }
}
