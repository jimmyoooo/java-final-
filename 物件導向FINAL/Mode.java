/**
 * Mode 介面：定義滑鼠事件的 API，包含按下、拖曳、放開。
 */
public interface Mode {
    void onMousePressed(int x, int y);
    void onMouseDragged(int x, int y);
    void onMouseReleased(int x, int y);
}
