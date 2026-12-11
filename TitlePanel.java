import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

//タイトル画面のパネル
public class TitlePanel extends JPanel {
    public TitlePanel(Runnable OnStart, Runnable OnExit) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        JLabel titleLabel = new JLabel("ミニゲームトライアスロン");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        gbc.gridy = 0;
        add(titleLabel, gbc);

        JButton startButton = new JButton("start");
        //左クリックを厳密に守るためにMouseListenerを使用（らしい、ここムズイ）
        //ボタンの仕様変更に応じ、適宜更新する
        startButton.addMouseListener(new MouseAdapter() {
            @Override 
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    OnStart.run();
                }
            }
        });
        gbc.gridy = 1;
        add(startButton, gbc);

        JButton exitButton = new JButton("exit");
        exitButton.addMouseListener(new MouseAdapter() {
            @Override 
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    OnExit.run();
                }
            }
        });
        gbc.gridy = 2;
        add(exitButton, gbc);
    }
}
