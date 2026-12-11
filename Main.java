import javax.swing.SwingUtilities;

//エントリーポイント（起動クラス）
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameSessionModel model = new GameSessionModel();
            MainFrame frame = new MainFrame();
            new GameFlowModel(model, frame);
            frame.setVisible(true);
        });
    }
}