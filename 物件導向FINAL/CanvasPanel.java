import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Canvas 區域，負責接收滑鼠事件，並將事件轉給目前的 Mode 處理。
 * 同時覆寫 paintComponent() 來依序繪製所有連結、形狀，以及選取矩形或臨時連結線。
 */
public class CanvasPanel extends JPanel {
    private WorkflowDesignEditor editor;

    // 這四個屬性必須是 public，讓各個 Mode（例如 SelectMode、LinkMode）能夠直接讀寫
    public Point selectionStart = null;
    public Point selectionEnd   = null;
    public Point tempLineStart  = null;
    public Point tempLineEnd    = null;

    /**
     * 建構子：必須傳入對應的 WorkflowDesignEditor 實例，
     * 以便在 paintComponent() 裡呼叫 editor.getLinks()、editor.getShapes() 等方法。
     */
    public CanvasPanel(WorkflowDesignEditor editor) {
        this.editor = editor;
        setBackground(Color.WHITE);

        // 監聽滑鼠按下 / 放開
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // 跳轉到目前所選中的 Mode 去處理 onMousePressed
                editor.getCurrentMode().onMousePressed(e.getX(), e.getY());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                // 跳轉到目前所選中的 Mode 去處理 onMouseReleased
                editor.getCurrentMode().onMouseReleased(e.getX(), e.getY());
            }
        });

        // 監聽滑鼠拖曳
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                // 跳轉到目前所選中的 Mode 去處理 onMouseDragged
                editor.getCurrentMode().onMouseDragged(e.getX(), e.getY());
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // 1. 啟用抗鋸齒
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // 2. 先繪製所有連結 (Links)
        //    Link 類別的 draw(g2) 會根據所連兩個 BasicShape 之位置畫線與箭頭
        for (Link link : editor.getLinks()) {
            link.draw(g2);
        }

        // 3. 再繪製所有形狀 (Shapes)
        //    先呼叫 editor.sortShapesByDepth() 排序，確保深度由後到前 (depth 小的排前)
        editor.sortShapesByDepth();
        for (BaseShape shape : editor.getShapes()) {
            shape.draw(g2);
        }

        // 4. 若目前有「臨時連結線」，就把它畫到最上層
        //    例如 LinkMode 在拖曳期間會設定 tempLineStart / tempLineEnd
        if (tempLineStart != null && tempLineEnd != null) {
            g2.setColor(Color.BLACK);
            g2.drawLine(
                tempLineStart.x, tempLineStart.y,
                tempLineEnd.x,   tempLineEnd.y
            );
        }

        // 5. 若目前有「選取矩形」，就畫半透明填滿與藍色邊框
        //    例如 SelectMode 在拖曳框選期間會設定 selectionStart / selectionEnd
        if (selectionStart != null && selectionEnd != null) {
            int x = Math.min(selectionStart.x, selectionEnd.x);
            int y = Math.min(selectionStart.y, selectionEnd.y);
            int w = Math.abs(selectionEnd.x - selectionStart.x);
            int h = Math.abs(selectionEnd.y - selectionStart.y);

            // 半透明填滿 (藍色，alpha=50)
            g2.setColor(new Color(0, 0, 255, 50));
            g2.fillRect(x, y, w, h);

            // 同步畫藍色實線邊框
            g2.setColor(Color.BLUE);
            g2.drawRect(x, y, w, h);
        }
    }
}
