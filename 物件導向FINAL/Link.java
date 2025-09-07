import java.awt.*;

/**
 * 連結物件：連接兩個 BasicShape，並依據不同 LinkType 畫不同箭頭樣式。
 */
public class Link {
    private BasicShape shape1;
    private BasicShape shape2;
    private int port1, port2;
    private LinkType type;

    public Link(BasicShape s1, int p1, BasicShape s2, int p2, LinkType type) {
        this.shape1 = s1;
        this.port1  = p1;
        this.shape2 = s2;
        this.port2  = p2;
        this.type   = type;
    }

    public void draw(Graphics2D g2) {
        Point pt1 = shape1.getPortPosition(port1);
        Point pt2 = shape2.getPortPosition(port2);

        // 先畫連線
        g2.setColor(Color.BLACK);
        g2.drawLine(pt1.x, pt1.y, pt2.x, pt2.y);

        // 箭頭參數
        double dx = pt1.x - pt2.x;
        double dy = pt1.y - pt2.y;
        double length = Math.sqrt(dx*dx + dy*dy);
        if (length == 0) return;
        double ux = dx / length;
        double uy = dy / length;
        int arrowLen   = 12;
        int arrowWidth = 8;

        if (type == LinkType.ASSOCIATION) {
            // V 型箭頭
            double baseX = pt2.x + ux * arrowLen;
            double baseY = pt2.y + uy * arrowLen;
            double perpX = -uy * (arrowWidth / 2.0);
            double perpY =  ux * (arrowWidth / 2.0);
            int x1 = (int) Math.round(baseX + perpX);
            int y1 = (int) Math.round(baseY + perpY);
            int x2 = (int) Math.round(baseX - perpX);
            int y2 = (int) Math.round(baseY - perpY);
            g2.drawLine(pt2.x, pt2.y, x1, y1);
            g2.drawLine(pt2.x, pt2.y, x2, y2);

        } else if (type == LinkType.GENERALIZATION) {
            // 空心三角形
            double baseX = pt2.x + ux * arrowLen;
            double baseY = pt2.y + uy * arrowLen;
            double perpX = -uy * (arrowWidth / 2.0);
            double perpY =  ux * (arrowWidth / 2.0);
            int x1 = (int) Math.round(baseX + perpX);
            int y1 = (int) Math.round(baseY + perpY);
            int x2 = (int) Math.round(baseX - perpX);
            int y2 = (int) Math.round(baseY - perpY);
            int[] xs = { x1, x2, pt2.x };
            int[] ys = { y1, y2, pt2.y };
            g2.setColor(Color.WHITE);
            g2.fillPolygon(xs, ys, 3);
            g2.setColor(Color.BLACK);
            g2.drawPolygon(xs, ys, 3);

        } else if (type == LinkType.COMPOSITION) {
            // 實心菱形
            double baseX = pt2.x + ux * arrowLen;
            double baseY = pt2.y + uy * arrowLen;
            double halfX = pt2.x + ux * (arrowLen / 2.0);
            double halfY = pt2.y + uy * (arrowLen / 2.0);
            double perpX = -uy * (arrowWidth / 2.0);
            double perpY =  ux * (arrowWidth / 2.0);
            int x1 = (int) Math.round(halfX + perpX);
            int y1 = (int) Math.round(halfY + perpY);
            int x2 = (int) Math.round(halfX - perpX);
            int y2 = (int) Math.round(halfY - perpY);
            int x3 = (int) Math.round(baseX);
            int y3 = (int) Math.round(baseY);
            int[] xs = { pt2.x, x1, x3, x2 };
            int[] ys = { pt2.y, y1, y3, y2 };
            g2.setColor(Color.BLACK);
            g2.fillPolygon(xs, ys, 4);
        }
    }
}
