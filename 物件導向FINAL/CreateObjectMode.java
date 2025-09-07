/**
 * CreateObject 模式：在 Canvas 點一次就建立一個新的 BasicShape (Rect 或 Oval)。
 */
public class CreateObjectMode implements Mode {
    private WorkflowDesignEditor editor;
    private ShapeType shapeType;

    public CreateObjectMode(WorkflowDesignEditor editor, ShapeType type) {
        this.editor    = editor;
        this.shapeType = type;
    }

    @Override
    public void onMousePressed(int x, int y) {
        BasicShape newShape = new BasicShape(editor, x, y, shapeType);
        editor.getShapes().add(newShape);
        editor.sortShapesByDepth();
        editor.getCanvas().repaint();
    }

    @Override
    public void onMouseDragged(int x, int y) {
        // 建立模式不需要處理拖曳
    }

    @Override
    public void onMouseReleased(int x, int y) {
        // 建立模式不需要處理放開
    }
}
