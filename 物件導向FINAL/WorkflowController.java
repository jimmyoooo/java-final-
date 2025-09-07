import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * WorkflowController：負責註冊 UI 事件 (按鈕點擊、選單點擊等)，並執行對模型 (WorkflowModel) 的操作。
 */
public class WorkflowController {
    private final WorkflowModel model;
    private final WorkflowView view;
    private final WorkflowDesignEditor editor;

    // 各種模式 (Mode) 實例
    private final Mode selectMode;
    private final Mode rectMode;
    private final Mode ovalMode;
    private final Mode assocMode;
    private final Mode genMode;
    private final Mode compMode;

    public WorkflowController(WorkflowModel model, WorkflowView view, WorkflowDesignEditor editor) {
        this.model = model;
        this.view  = view;
        this.editor = editor;

        // 1. 建立各種 Mode 實例
        selectMode = new SelectMode(editor);
        rectMode   = new CreateObjectMode(editor, ShapeType.RECT);
        ovalMode   = new CreateObjectMode(editor, ShapeType.OVAL);
        assocMode  = new LinkMode(editor, LinkType.ASSOCIATION);
        genMode    = new LinkMode(editor, LinkType.GENERALIZATION);
        compMode   = new LinkMode(editor, LinkType.COMPOSITION);

        // 2. 預設為 selectMode
        editor.setCurrentMode(selectMode);

        // 3. 註冊工具列按鈕的監聽器 (切換模式並更新外觀、清除選取)
        view.getSelectButton().addActionListener(e -> {
            editor.setCurrentMode(selectMode);
            editor.updateToolButtonStyles();
            editor.getCanvas().repaint();
        });
        view.getAssocButton().addActionListener(e -> {
            editor.setCurrentMode(assocMode);
            editor.updateToolButtonStyles();
            editor.clearSelection();
        });
        view.getGenButton().addActionListener(e -> {
            editor.setCurrentMode(genMode);
            editor.updateToolButtonStyles();
            editor.clearSelection();
        });
        view.getCompButton().addActionListener(e -> {
            editor.setCurrentMode(compMode);
            editor.updateToolButtonStyles();
            editor.clearSelection();
        });
        view.getRectButton().addActionListener(e -> {
            editor.setCurrentMode(rectMode);
            editor.updateToolButtonStyles();
            editor.clearSelection();
        });
        view.getOvalButton().addActionListener(e -> {
            editor.setCurrentMode(ovalMode);
            editor.updateToolButtonStyles();
            editor.clearSelection();
        });

        // 4. 註冊功能選單項目的監聽器 (Group / UnGroup / Label)
        view.getGroupItem().addActionListener(e -> {
            if (canGroup()) groupSelected();
        });
        view.getUnGroupItem().addActionListener(e -> {
            if (canUnGroup()) ungroupSelected();
        });
        view.getLabelItem().addActionListener(e -> {
            if (canEditLabel()) customizeLabel();
        });

        // 5. 初始時同步一次功能選單是否可用
        editor.updateMenuItems();
    }

    /** 判斷是否可以 Group (必須在 SelectMode 且至少選到兩個 shape) */
    private boolean canGroup() {
        if (!(editor.getCurrentMode() instanceof SelectMode)) return false;
        return (model.getSelectedShapes().size() >= 2);
    }

    /**
     * 將目前被選到的所有 BaseShape（不論 BasicShape or CompositeShape）
     * 合併成一個新的 CompositeShape，並更新模型與畫布。
     */
    private void groupSelected() {
        if (!canGroup()) return;

        // 複製一份選取清單，避免在迴圈中直接修改 selectedShapes 導致例外
        List<BaseShape> toGroup = new ArrayList<>(model.getSelectedShapes());

        // 計算最小 depth
        int compositeDepth = Integer.MAX_VALUE;
        for (BaseShape s : toGroup) {
            compositeDepth = Math.min(compositeDepth, s.getDepth());
        }

        // 建立 CompositeShape (並傳入 editor)，再設定它的深度
        CompositeShape composite = new CompositeShape(editor);
        composite.setDepth(compositeDepth);

        // 把每個要合併的物件從 model.shapes 中移除，然後加到 composite.children
        for (BaseShape s : toGroup) {
            if (!model.getShapes().contains(s)) continue;  // 若不在就略過
            model.getShapes().remove(s);
            s.setParent(composite);
            composite.addChild(s);
        }

        // 把整個 composite 加回最頂層的 model.shapes
        model.getShapes().add(composite);

        // 更新選取清單：只選 composite 本身
        model.getSelectedShapes().clear();
        model.getSelectedShapes().add(composite);

        // 重排深度並重畫
        model.sortShapesByDepth();
        editor.getCanvas().repaint();
    }

    /** 判斷是否可以 UnGroup (目前選到的 shape 只有 1 個，且是 CompositeShape) */
    private boolean canUnGroup() {
        if (!(editor.getCurrentMode() instanceof SelectMode)) return false;
        return (model.getSelectedShapes().size() == 1 && model.getSelectedShapes().get(0) instanceof CompositeShape);
    }

    /**
     * 把選到的 CompositeShape 解構為原本的子物件回到最頂層
     */
    private void ungroupSelected() {
        if (!canUnGroup()) return;
        BaseShape obj = model.getSelectedShapes().get(0);
        if (!(obj instanceof CompositeShape)) return;

        CompositeShape comp = (CompositeShape) obj;
        // 從 model.shapes 移除 composite 本身
        model.getShapes().remove(comp);

        // 取出所有子節點，並把它們放回最頂層
        List<BaseShape> oldChildren = new ArrayList<>(comp.getChildren());
        for (BaseShape child : oldChildren) {
            child.setParent(null);
            model.getShapes().add(child);
        }
        // 清空 composite 裡的 children
        comp.clearChildren();

        // 選取原本的子物件
        model.getSelectedShapes().clear();
        model.getSelectedShapes().addAll(oldChildren);

        // 重排深度並重畫
        model.sortShapesByDepth();
        editor.getCanvas().repaint();
    }

    /** 判斷是否可以編輯 Label (選到 1 個 BasicShape) */
    private boolean canEditLabel() {
        if (!(editor.getCurrentMode() instanceof SelectMode)) return false;
        return (model.getSelectedShapes().size() == 1 && model.getSelectedShapes().get(0) instanceof BasicShape);
    }

    /**
     * 彈出對話窗，自訂所選的 BasicShape 的標籤內容、形狀、顏色與字型大小。
     */
    private void customizeLabel() {
        if (!canEditLabel()) return;
        BasicShape shape = (BasicShape) model.getSelectedShapes().get(0);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.EAST;

        // Label Name
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        JTextField nameField = new JTextField(shape.getLabelName(), 10);
        panel.add(nameField, gbc);

        // Label Shape (Rect / Oval)
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Shape:"), gbc);
        gbc.gridx = 1;
        String[] shapeOptions = { "Rectangle", "Oval" };
        JComboBox<String> shapeCombo = new JComboBox<>(shapeOptions);
        shapeCombo.setSelectedItem(
            shape.getLabelShape() == ShapeType.RECT ? "Rectangle" : "Oval"
        );
        panel.add(shapeCombo, gbc);

        // Label Color
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Color:"), gbc);
        gbc.gridx = 1;
        String[] colorNames = { "White", "Gray", "Yellow", "Green", "Blue", "Red" };
        Color[] colors = {
            Color.WHITE, Color.LIGHT_GRAY, Color.YELLOW, Color.GREEN,
            Color.BLUE, Color.RED
        };
        JComboBox<String> colorCombo = new JComboBox<>(colorNames);
        int colorIndex = 0;
        for (int i = 0; i < colors.length; i++) {
            if (shape.getLabelColor().equals(colors[i])) {
                colorIndex = i;
                break;
            }
        }
        colorCombo.setSelectedIndex(colorIndex);
        panel.add(colorCombo, gbc);

        // Font Size
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Font Size:"), gbc);
        gbc.gridx = 1;
        Integer[] fontSizes = { 12, 14, 16, 18, 24, 32 };
        JComboBox<Integer> fontCombo = new JComboBox<>(fontSizes);
        fontCombo.setSelectedItem(shape.getLabelFontSize());
        panel.add(fontCombo, gbc);

        int result = JOptionPane.showConfirmDialog(
            editor,
            panel,
            "Custom Label Style",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        if (result == JOptionPane.OK_OPTION) {
            shape.setLabelName(nameField.getText());
            String shapeChoice = (String) shapeCombo.getSelectedItem();
            shape.setLabelShape(
                shapeChoice.equals("Rectangle") ? ShapeType.RECT : ShapeType.OVAL
            );
            shape.setLabelColor(colors[colorCombo.getSelectedIndex()]);
            shape.setLabelFontSize((Integer) fontCombo.getSelectedItem());
            editor.getCanvas().repaint();
        }
    }
}
