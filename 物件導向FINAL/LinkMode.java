/**
 * Link 模式：在 BasicShape 的連接 port 上按下並拖曳到另一個 BasicShape、放開滑鼠時建立 Link。
 */
import java.awt.Point;


public class LinkMode implements Mode {
    private WorkflowDesignEditor editor;
    private LinkType linkType;
    private BasicShape startShape = null;
    private int startPort = -1;
    private boolean dragging = false;

    public LinkMode(WorkflowDesignEditor editor, LinkType type) {
        this.editor   = editor;
        this.linkType = type;
    }

    @Override
    public void onMousePressed(int x, int y) {
        BasicShape bs = editor.findBasicShapeAt(x, y);
        if (bs != null) {
            startShape = bs;
            startPort  = findNearestPort(bs, x, y);
            dragging   = true;
            // 初始化臨時連結線
            editor.getCanvas().tempLineStart = startShape.getPortPosition(startPort);
            editor.getCanvas().tempLineEnd   = new Point(x, y);
        } else {
            startShape = null;
            dragging   = false;
        }
    }

    @Override
    public void onMouseDragged(int x, int y) {
        if (dragging && startShape != null) {
            editor.getCanvas().tempLineEnd = new Point(x, y);
            editor.getCanvas().repaint();
        }
    }

    @Override
    public void onMouseReleased(int x, int y) {
        if (startShape != null && dragging) {
            BasicShape endShape = editor.findBasicShapeAt(x, y);
            if (endShape != null && endShape != startShape) {
                int endPort = findNearestPort(endShape, x, y);
                Link newLink = new Link(startShape, startPort, endShape, endPort, linkType);
                editor.getLinks().add(newLink);
            }
        }
        // 重置臨時線
        editor.getCanvas().tempLineStart = null;
        editor.getCanvas().tempLineEnd   = null;
        startShape = null;
        startPort  = -1;
        dragging   = false;
        editor.getCanvas().repaint();
    }

    // 根據滑鼠座標從 shape 的所有 ports 中找最近的 index
    private int findNearestPort(BasicShape shape, int px, int py) {
        int nearestIndex = 0;
        double minDist = Double.MAX_VALUE;
        for (int i = 0; i < shape.getPortCount(); i++) {
            Point p = shape.getPortPosition(i);
            double dx = p.x - px;
            double dy = p.y - py;
            double dist = dx*dx + dy*dy;
            if (dist < minDist) {
                minDist = dist;
                nearestIndex = i;
            }
        }
        return nearestIndex;
    }
}
