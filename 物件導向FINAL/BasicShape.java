import java.awt.*;

/**
 * 基本形狀：包含一個本體 (矩形或橢圓)、背景色，還有「標籤」的相關欄位：標籤名稱、形狀、顏色、字型大小。
 */
public class BasicShape extends BaseShape {
    private WorkflowDesignEditor editor;  // 取得下一個深度
    private ShapeType shapeType;
    private int x, y, width, height;
    private Color backgroundColor;

    // Label 欄位
    private String labelName;
    private ShapeType labelShape;
    private Color labelColor;
    private int labelFontSize;

    public BasicShape(WorkflowDesignEditor editor, int x, int y, ShapeType type) {
        this.editor = editor;
        this.shapeType = type;
        this.x = x;
        this.y = y;
        if (type == ShapeType.RECT) {
            this.width  = WorkflowDesignEditor.DEFAULT_RECT_WIDTH;
            this.height = WorkflowDesignEditor.DEFAULT_RECT_HEIGHT;
        } else {
            this.width  = WorkflowDesignEditor.DEFAULT_OVAL_WIDTH;
            this.height = WorkflowDesignEditor.DEFAULT_OVAL_HEIGHT;
        }
        this.backgroundColor = Color.LIGHT_GRAY;

        // 初始化 Label
        this.labelName = "";
        this.labelShape = ShapeType.RECT;
        this.labelColor = Color.WHITE;
        this.labelFontSize = 12;

        // 設定深度並遞減
        this.depth = editor.getAndDecrementNextDepth();
    }

    @Override
    public boolean contains(int px, int py) {
        if (shapeType == ShapeType.RECT) {
            return (px >= x && px <= x + width && py >= y && py <= y + height);
        } else {
            double centerX = x + width / 2.0;
            double centerY = y + height / 2.0;
            if (width == 0 || height == 0) return false;
            double dx = (px - centerX) / (width / 2.0);
            double dy = (py - centerY) / (height / 2.0);
            return (dx * dx + dy * dy) <= 1.0;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        // 1. 畫本體
        g2.setColor(backgroundColor);
        if (shapeType == ShapeType.RECT) {
            g2.fillRect(x, y, width, height);
            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, width, height);
        } else {
            g2.fillOval(x, y, width, height);
            g2.setColor(Color.BLACK);
            g2.drawOval(x, y, width, height);
        }

        // 2. 如果有 labelName，就在中間畫 Label 形狀 & 文字
        if (labelName != null && !labelName.isEmpty()) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, labelFontSize));
            FontMetrics fm = g2.getFontMetrics();
            int textWidth  = fm.stringWidth(labelName);
            int textHeight = fm.getHeight();
            int margin = 5;
            int labelW = textWidth  + margin * 2;
            int labelH = textHeight + margin * 2;

            int centerX = x + width / 2;
            int centerY = y + height / 2;
            int labelX = centerX - labelW / 2;
            int labelY = centerY - labelH / 2;

            g2.setColor(labelColor);
            if (labelShape == ShapeType.RECT) {
                g2.fillRect(labelX, labelY, labelW, labelH);
                g2.setColor(Color.BLACK);
                g2.drawRect(labelX, labelY, labelW, labelH);
            } else {
                g2.fillOval(labelX, labelY, labelW, labelH);
                g2.setColor(Color.BLACK);
                g2.drawOval(labelX, labelY, labelW, labelH);
            }

            int textPosX = centerX - textWidth / 2;
            int textPosY = centerY - textHeight / 2 + fm.getAscent();
            g2.setColor(Color.BLACK);
            g2.drawString(labelName, textPosX, textPosY);
        }

        // 3. 如果被選到，就畫 ports 及虛線藍框
        boolean isSelected = editor.getSelectedShapes().contains(this);
        if (isSelected) {
            g2.setColor(Color.BLACK);
            int portSize = 6;
            for (int i = 0; i < getPortCount(); i++) {
                Point p = getPortPosition(i);
                int px = p.x - portSize/2;
                int py = p.y - portSize/2;
                g2.fillRect(px, py, portSize, portSize);
            }
            Stroke oldStroke = g2.getStroke();
            float[] dashPattern = { 3.0f };
            g2.setStroke(new BasicStroke(
                1.0f, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER, 1.0f, dashPattern, 0.0f
            ));
            g2.setColor(Color.BLUE);
            if (shapeType == ShapeType.RECT) {
                g2.drawRect(x, y, width, height);
            } else {
                g2.drawOval(x, y, width, height);
            }
            g2.setStroke(oldStroke);
        }
    }

    @Override
    public int getPortCount() {
        return (shapeType == ShapeType.RECT) ? 8 : 4;
    }

    @Override
    public Point getPortPosition(int index) {
        if (shapeType == ShapeType.RECT) {
            switch (index) {
                case 0: return new Point(x + width/2, y);              // top middle
                case 1: return new Point(x + width/2, y + height);     // bottom middle
                case 2: return new Point(x, y + height/2);             // left middle
                case 3: return new Point(x + width, y + height/2);     // right middle
                case 4: return new Point(x, y);                        // top-left
                case 5: return new Point(x + width, y);                // top-right
                case 6: return new Point(x, y + height);               // bottom-left
                case 7: return new Point(x + width, y + height);       // bottom-right
            }
        } else {
            switch (index) {
                case 0: return new Point(x + width/2, y);              // top
                case 1: return new Point(x + width/2, y + height);     // bottom
                case 2: return new Point(x, y + height/2);             // left
                case 3: return new Point(x + width, y + height/2);     // right
            }
        }
        return new Point(x, y);
    }

    // Getter / Setter for X, Y, Width, Height
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    // Label 欄位的 Getter / Setter
    public String getLabelName() { return labelName; }
    public void setLabelName(String name) { this.labelName = name; }
    public ShapeType getLabelShape() { return labelShape; }
    public void setLabelShape(ShapeType shape) { this.labelShape = shape; }
    public Color getLabelColor() { return labelColor; }
    public void setLabelColor(Color c) { this.labelColor = c; }
    public int getLabelFontSize() { return labelFontSize; }
    public void setLabelFontSize(int size) { this.labelFontSize = size; }
}
