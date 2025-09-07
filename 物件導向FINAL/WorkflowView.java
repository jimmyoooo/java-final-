import java.awt.*;
import javax.swing.*;

/**
 * WorkflowView：負責建立 UI（Frame 內容），包含
 * 左側工具按鈕、上方 Edit 功能選單，以及中央的 CanvasPanel。
 */
public class WorkflowView {
    // 工具按鈕 (左側)
    private final JToggleButton selectButton;
    private final JToggleButton assocButton;
    private final JToggleButton genButton;
    private final JToggleButton compButton;
    private final JToggleButton rectButton;
    private final JToggleButton ovalButton;

    // 上方 Edit 選單
    private final JMenuItem groupItem;
    private final JMenuItem ungroupItem;
    private final JMenuItem labelItem;

    // 中央畫布
    private final CanvasPanel canvas;

    /**
     * 建構子：傳入外部的 WorkflowDesignEditor（Frame）實例，並在其中建立元件。
     */
    public WorkflowView(WorkflowDesignEditor editor) {
        // 1. 左側工具列按鈕
        selectButton = new JToggleButton("Select");
        assocButton  = new JToggleButton("Assoc");
        genButton    = new JToggleButton("General");
        compButton   = new JToggleButton("Compose");
        rectButton   = new JToggleButton("Rect");
        ovalButton   = new JToggleButton("Oval");

        ButtonGroup toolGroup = new ButtonGroup();
        toolGroup.add(selectButton);
        toolGroup.add(assocButton);
        toolGroup.add(genButton);
        toolGroup.add(compButton);
        toolGroup.add(rectButton);
        toolGroup.add(ovalButton);
        selectButton.setSelected(true);

        JPanel toolPanel = new JPanel(new GridLayout(6, 1));
        toolPanel.add(selectButton);
        toolPanel.add(assocButton);
        toolPanel.add(genButton);
        toolPanel.add(compButton);
        toolPanel.add(rectButton);
        toolPanel.add(ovalButton);

        // 2. 上方 Edit 功能選單
        groupItem   = new JMenuItem("Group");
        ungroupItem = new JMenuItem("UnGroup");
        labelItem   = new JMenuItem("Label Style...");
        JMenu editMenu = new JMenu("Edit");
        editMenu.add(groupItem);
        editMenu.add(ungroupItem);
        editMenu.add(labelItem);

        JMenuBar menuBar = new JMenuBar();
        menuBar.add(editMenu);
        editor.setJMenuBar(menuBar);

        // 3. 中央 CanvasPanel
        canvas = new CanvasPanel(editor);
        canvas.setBackground(Color.WHITE);

        // 4. 把 左側工具列 與 中央畫布 加到 editor 的 ContentPane
        Container cp = editor.getContentPane();
        cp.setLayout(new BorderLayout());
        cp.add(toolPanel, BorderLayout.WEST);
        cp.add(canvas, BorderLayout.CENTER);
    }

    // 以下提供 getter，好讓 Controller 可以註冊事件 or 操作 UI

    public JToggleButton getSelectButton() {
        return selectButton;
    }
    public JToggleButton getAssocButton() {
        return assocButton;
    }
    public JToggleButton getGenButton() {
        return genButton;
    }
    public JToggleButton getCompButton() {
        return compButton;
    }
    public JToggleButton getRectButton() {
        return rectButton;
    }
    public JToggleButton getOvalButton() {
        return ovalButton;
    }

    public JMenuItem getGroupItem() {
        return groupItem;
    }
    public JMenuItem getUnGroupItem() {
        return ungroupItem;
    }
    public JMenuItem getLabelItem() {
        return labelItem;
    }

    public CanvasPanel getCanvas() {
        return canvas;
    }
}
