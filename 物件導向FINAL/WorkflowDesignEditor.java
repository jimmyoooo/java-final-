import javax.swing.*;            // JFrame, JToggleButton, JMenuBar, JMenu, JMenuItem, UIManager, SwingUtilities
import java.awt.*;               // Color, Point, Rectangle, GridLayout, BorderLayout, Container, Insets
import java.awt.event.*;         // ActionListener 等
import java.util.List;           // List<BaseShape>
import java.util.ArrayList;      // new ArrayList<>()
import java.util.Map;            // Map<BasicShape, Point>
import java.util.HashMap;        // new HashMap<>()
import java.util.Collections;    // Collections.sort()

/**
 * WorkflowDesignEditor：Application 的入口點 (Entry Point)，
 * 也是唯一一支「繼承自 JFrame」的類別，負責：
 *  1. 在 main() 中建立 JFrame (自己)，
 *  2. 建立並注入 WorkflowModel、WorkflowView、WorkflowController，
 *  3. 提供一些對外的 getter (讓 CanvasPanel、Mode、Controller 可以呼叫)。
 */
public class WorkflowDesignEditor extends JFrame {
    // ------------------------------------------------------------
    // 1. 供其他類別呼叫的常數
    // ------------------------------------------------------------
    public static final int DEFAULT_RECT_WIDTH  = 100;
    public static final int DEFAULT_RECT_HEIGHT = 60;
    public static final int DEFAULT_OVAL_WIDTH  = 100;
    public static final int DEFAULT_OVAL_HEIGHT = 60;

    // ------------------------------------------------------------
    // 2. 模型、視圖、控制器 3 個核心元件
    // ------------------------------------------------------------
    private final WorkflowModel model;
    private final WorkflowView  view;
    private final WorkflowController controller;

    // ------------------------------------------------------------
    // 3. 目前的模式 (Mode)
    // ------------------------------------------------------------
    private Mode currentMode;

    public WorkflowDesignEditor() {
        super("Workflow Design Editor");

        // (1) 建立 Model
        model = new WorkflowModel();
        // (2) 建立 View (會把畫布、按鈕、選單等元件加入到 this Frame 裡)
        view  = new WorkflowView(this);
        // (3) 建立 Controller (註冊所有按鈕、選單 ; 並把 model, view, this 傳給它)
        controller = new WorkflowController(model, view, this);

        // Frame 設定
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * 由 Controller 呼叫，設定目前要使用的 Mode。
     */
    public void setCurrentMode(Mode mode) {
        this.currentMode = mode;
    }

    /**
     * 由 CanvasPanel 呼叫，取得目前的 Mode (Select, CreateObject, Link, ...)
     */
    public Mode getCurrentMode() {
        return currentMode;
    }

    /** 
     * 由 CanvasPanel 呼叫，重新繪製畫布時需要知道：目前有哪些 Link 要畫
     */
    public List<Link> getLinks() {
        return model.getLinks();
    }

    /**
     * CanvasPanel 需要取得要繪製的所有 Shape
     */
    public List<BaseShape> getShapes() {
        return model.getShapes();
    }

    /**
     * CanvasPanel 需要取得目前被選取的 Shape（畫藍色虛線框或 ports 時才會用到）
     */
    public List<BaseShape> getSelectedShapes() {
        return model.getSelectedShapes();
    }

    /**
     * CanvasPanel 在建立或更新完 link 時會呼叫 repaint，
     * 但 Controller 群組／取消群組也會呼叫 this.getCanvas().repaint()，直接更新畫面。
     */
    public CanvasPanel getCanvas() {
        return view.getCanvas();
    }

    /**
     * Controller 或 Mode 在需要排序深度時，可以呼叫此方法，底層會去 model 排序。
     */
    public void sortShapesByDepth() {
        model.sortShapesByDepth();
    }

    /**
     * Mode 在需要建立新 BasicShape 時，需呼叫此方法取得「下一個深度值」。
     */
    public int getAndDecrementNextDepth() {
        return model.getAndDecrementNextDepth();
    }

    /**
     * Mode 或 Controller 在滑鼠點擊要找最上層物件時，呼叫此方法。
     */
    public BaseShape findTopObjectAt(int x, int y) {
        return model.findTopObjectAt(x, y);
    }

    /**
     * Mode 在畫連結時，需找到最上層的 BasicShape，呼叫此方法。
     */
    public BasicShape findBasicShapeAt(int x, int y) {
        return model.findBasicShapeAt(x, y);
    }

    /**
     * Mode 在拖曳移動時，先呼叫 model.recordInitialPositions(...)，
     * 再呼叫 moveShape(...) 逐一更新座標。
     */
    public void recordInitialPositions(BaseShape shape, Map<BasicShape, Point> map) {
        model.recordInitialPositions(shape, map);
    }

    public void moveShape(BaseShape shape, int dx, int dy, Map<BasicShape, Point> initialPositions) {
        model.moveShape(shape, dx, dy, initialPositions);
    }

    /**
     * 切換工具列按鈕的視覺效果 (改背景色)，並根據 SelectMode 決定上方 Edit 選單是否可用。
     * 由 Controller 呼叫。
     */
    public void updateToolButtonStyles() {
        // 呼叫 view 取得所有按鈕並逐一變更外觀
        JToggleButton[] buttons = {
            view.getSelectButton(), view.getAssocButton(), view.getGenButton(),
            view.getCompButton(),   view.getRectButton(),  view.getOvalButton()
        };
        for (JToggleButton btn : buttons) {
            if (btn.isSelected()) {
                btn.setBackground(Color.BLACK);
                btn.setForeground(Color.BLACK);
            } else {
                btn.setBackground(null);
                btn.setForeground(null);
            }
        }
        // 同步更新功能選單是否可用
        updateMenuItems();
    }

    /**
     * 根據目前是否為 SelectMode，與是否有選取物件，來啟用/停用 Group、UnGroup、Label
     * 由多處(Controller 新增時, 或模式切換時)呼叫。
     */
    public void updateMenuItems() {
        boolean selectActive = (currentMode instanceof SelectMode);
        view.getGroupItem().setEnabled(selectActive);
        view.getUnGroupItem().setEnabled(selectActive);
        view.getLabelItem().setEnabled(selectActive);
    }

    /**
     * 由 Controller 呼叫，當需要「清除所有選取」時，就呼叫此方法。
     */
    public void clearSelection() {
        if (!model.getSelectedShapes().isEmpty()) {
            model.getSelectedShapes().clear();
            getCanvas().repaint();
        }
    }

    /**
     * main: 程式進入點。只要 new 一個 WorkflowDesignEditor 即可。
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception ex) {
            // 忽略 LookAndFeel 設定失敗
        }
        SwingUtilities.invokeLater(() -> new WorkflowDesignEditor());
    }
}
