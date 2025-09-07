import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * WorkflowModel：負責儲存並管理所有的 BaseShape 與 Link，以及目前被選取的 BaseShape 清單與深度計數。
 */
public class WorkflowModel {
    // 深度計數從 99 開始遞減
    private int nextDepth = 99;

    // 所有形狀 (BasicShape 與 CompositeShape)
    private final List<BaseShape> shapes = new ArrayList<>();
    // 所有連結 (Link)
    private final List<Link> links = new ArrayList<>();
    // 目前被選取的形狀清單
    private final List<BaseShape> selectedShapes = new ArrayList<>();

    /** 取得所有 Shape */
    public List<BaseShape> getShapes() {
        return shapes;
    }

    /** 取得所有 Link */
    public List<Link> getLinks() {
        return links;
    }

    /** 取得目前被選取的形狀 */
    public List<BaseShape> getSelectedShapes() {
        return selectedShapes;
    }

    /** 取得下一個深度值，並遞減 */
    public int getAndDecrementNextDepth() {
        int d = nextDepth;
        if (nextDepth > 0) nextDepth--;
        return d;
    }

    /** 依據 depth (數字越小越畫在最上層) 排序 shapes */
    public void sortShapesByDepth() {
        Collections.sort(shapes, (o1, o2) -> Integer.compare(o1.getDepth(), o2.getDepth()));
    }

    /**
     * 找到所有 shapes 中，最上層（depth 最小）且包含 (x,y) 的 BaseShape。
     */
    public BaseShape findTopObjectAt(int x, int y) {
        BaseShape found = null;
        int topDepth = Integer.MAX_VALUE;
        for (BaseShape shape : shapes) {
            if (shape.contains(x, y) && shape.getDepth() < topDepth) {
                topDepth = shape.getDepth();
                found = shape;
            }
        }
        return found;
    }

    /**
     * 找到最上層的 BasicShape (即使它包在 CompositeShape 裡)， 
     * 主要供 LinkMode 在按下端點時辨識哪個 BasicShape。
     */
    public BasicShape findBasicShapeAt(int x, int y) {
        BasicShape found = null;
        int topDepth = Integer.MAX_VALUE;
        for (BaseShape shape : shapes) {
            if (shape instanceof BasicShape) {
                BasicShape bs = (BasicShape) shape;
                if (bs.contains(x, y) && bs.getDepth() < topDepth) {
                    topDepth = bs.getDepth();
                    found = bs;
                }
            } else if (shape instanceof CompositeShape) {
                CompositeShape comp = (CompositeShape) shape;
                if (comp.contains(x, y)) {
                    BasicShape inner = comp.findTopBasicAt(x, y);
                    if (inner != null && inner.getDepth() < topDepth) {
                        topDepth = inner.getDepth();
                        found = inner;
                    }
                }
            }
        }
        return found;
    }

    /**
     * 遞迴地記錄所有 BasicShape 的初始位置 (Map<BasicShape, Point>)，供移動時計算位移使用。
     */
    public void recordInitialPositions(BaseShape shape, Map<BasicShape, Point> map) {
        if (shape instanceof BasicShape) {
            BasicShape bs = (BasicShape) shape;
            map.put(bs, new Point(bs.getX(), bs.getY()));
        } else if (shape instanceof CompositeShape) {
            CompositeShape comp = (CompositeShape) shape;
            for (BaseShape child : comp.getChildren()) {
                recordInitialPositions(child, map);
            }
        }
    }

    /**
     * 遞迴地移動 BasicShape (若是 CompositeShape 就往下遞迴)，
     * 以 dx, dy 更新座標 (根據最初的 initialPositions)。
     */
    public void moveShape(BaseShape shape, int dx, int dy, Map<BasicShape, Point> initialPositions) {
        if (shape instanceof BasicShape) {
            BasicShape bs = (BasicShape) shape;
            Point initPos = initialPositions.get(bs);
            if (initPos != null) {
                bs.setX(initPos.x + dx);
                bs.setY(initPos.y + dy);
            }
        } else if (shape instanceof CompositeShape) {
            CompositeShape comp = (CompositeShape) shape;
            for (BaseShape child : comp.getChildren()) {
                moveShape(child, dx, dy, initialPositions);
            }
        }
    }
}
