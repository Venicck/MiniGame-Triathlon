import javax.swing.*;
import java.awt.*;

//画面切り替えを担うクラス
//全体Viewとして機能する
public class MainFrame extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel container = new JPanel(cardLayout);

    public MainFrame() {
        setTitle("ミニゲームトライアスロン");
        setSize(640, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); //画面中央に表示
        add(container);
    }

    public void addScreen(String name, JPanel panel) {
        container.add(panel, name);
    }

    public void showScreen(String name) {
        cardLayout.show(container, name);
    }
}
