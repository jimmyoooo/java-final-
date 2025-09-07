import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.awt.Point;
import java.awt.Rectangle;
/**
 * Select 模式：可點擊單一物件 (選取)、或拖曳劃框來多選；拖曳可以移動已選物件 (包括 composite 裡的子物件)。
 */
public class SelectMode implements Mode {
    private WorkflowDesignEditor editor;
    private boolean dragging = false;
    private int pressX, pressY;

    // 紀錄初始位置：Map<BasicShape, Point>
    private Map<BasicShape, Point> initialPositions = new HashMap<>();

    public SelectMode(WorkflowDesignEditor editor) {
        this.editor = editor;
    }

    @Override
    public void onMousePressed(int x, int y) {
        pressX = x;
        pressY = y;
        BaseShape hitObj = editor.findTopObjectAt(x, y);
        if (hitObj != null) {
            // 如果點到某個物件，且不在 selection 中，就把 selection 清掉並只選這個物件
            if (!editor.getSelectedShapes().contains(hitObj)) {
                editor.getSelectedShapes().clear();
                editor.getSelectedShapes().add(hitObj);
            }
            // 開始拖曳
            dragging = true;
            initialPositions.clear();
            for (BaseShape obj : editor.getSelectedShapes()) {
                editor.recordInitialPositions(obj, initialPositions);
            }
        } else {
            // 點到空白處，開始以矩形框選
            editor.getCanvas().selectionStart = new Point(x, y);
            editor.getCanvas().selectionEnd   = new Point(x, y);
            // 清空所有原本的 selection
            if (!editor.getSelectedShapes().isEmpty()) {
                editor.getSelectedShapes().clear();
            }
        }
        editor.getCanvas().repaint();
    }

    @Override
    public void onMouseDragged(int x, int y) {
        if (dragging) {
            int dx = x - pressX;
            int dy = y - pressY;
            // 移動所有選取物件
            for (BaseShape obj : new java.util.ArrayList<>(editor.getSelectedShapes())) {
                editor.moveShape(obj, dx, dy, initialPositions);
            }
        } else {
            // 更新框選矩形終點
            if (editor.getCanvas().selectionStart != null) {
                editor.getCanvas().selectionEnd = new Point(x, y);
            }
        }
        editor.getCanvas().repaint();
    }

    @Override
    public void onMouseReleased(int x, int y) {
        if (dragging) {
            dragging = false;
            initialPositions.clear();
        } else if (editor.getCanvas().selectionStart != null) {
            editor.getCanvas().selectionEnd = new Point(x, y);
            int rx = Math.min(editor.getCanvas().selectionStart.x, editor.getCanvas().selectionEnd.x);
            int ry = Math.min(editor.getCanvas().selectionStart.y, editor.getCanvas().selectionEnd.y);
            int rw = Math.abs(editor.getCanvas().selectionEnd.x - editor.getCanvas().selectionStart.x);
            int rh = Math.abs(editor.getCanvas().selectionEnd.y - editor.getCanvas().selectionStart.y);
            Rectangle selRect = new Rectangle(rx, ry, rw, rh);

            editor.getSelectedShapes().clear();
            for (BaseShape obj : editor.getShapes()) {
                if (obj instanceof BasicShape) {
                    BasicShape bs = (BasicShape) obj;
                    Rectangle objRect = new Rectangle(bs.getX(), bs.getY(), bs.getWidth(), bs.getHeight());
                    if (selRect.contains(objRect)) {
                        editor.getSelectedShapes().add(bs);
                    }
                } else if (obj instanceof CompositeShape) {
                    CompositeShape comp = (CompositeShape) obj;
                    Rectangle compRect = comp.getBounds();
                    if (selRect.contains(compRect)) {
                        editor.getSelectedShapes().add(comp);
                    }
                }
            }
            editor.getCanvas().selectionStart = null;
            editor.getCanvas().selectionEnd   = null;
        }
        editor.updateMenuItems();
        editor.getCanvas().repaint();
    }
}
