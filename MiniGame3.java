import javax.swing.*;
import java.awt.*;

//ミニゲーム3の実装テスト（右クリックのテスト）
public class MiniGame3 extends AbstractMiniGame {
    public MiniGame3(GameSessionModel sessionModel) {
        super(sessionModel);
        JLabel title = new JLabel("ミニゲーム3 （右クリックのテスト）", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.CENTER);
    }

    @Override 
    public int getTimeLimitSeconds() {
        return 30;
    }

    @Override
    public void onGameStart() {
        refreshScoreDisplay();
    }

    @Override
    protected void onRightClick(int x, int y) {
        //右クリック時の処理（今回はコンソールに出力するだけ）
        System.out.println("Game3: 右クリック（" + x + ", " + y + "）");
    }
}
