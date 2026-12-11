import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

//リザルト画面のパネル
public class ResultPanel extends JPanel {
    private JLabel headerLabel;
    private JLabel totalScoreLabel;

    public ResultPanel(Runnable OnExit) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        headerLabel = new JLabel("リザルト");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        gbc.gridy = 0;
        add(headerLabel, gbc);

        totalScoreLabel = new JLabel("総スコア: 0");
        totalScoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        gbc.gridy = 1;
        add(totalScoreLabel, gbc);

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

    public void setResult(int score, boolean isAllCleared) {
        if (isAllCleared) {
            headerLabel.setText("ALL STAGE CLEAR!");
            headerLabel.setForeground(new Color(0, 150, 0));
        } else {
            headerLabel.setText("GAME OVER...");
            headerLabel.setForeground(Color.RED);
        }
        totalScoreLabel.setText("総スコア: " + score);
    }
}
