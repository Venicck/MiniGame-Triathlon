import javax.swing.*;
import java.awt.*;

//ミニゲーム1の実装テスト（左クリックのテスト）
//→クリア条件を達成した瞬間に次ゲームへ遷移する仕組みのテストに更新
public class BurgerGame extends AbstractMiniGame {
    private int clickCount = 0;
    private JLabel infoLabel;
    public BurgerGame(GameSessionModel sessionModel) {
        super(sessionModel);
        infoLabel = new JLabel("左クリックを5回するとクリア！ （制限時間15秒）", SwingConstants.CENTER);
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(infoLabel, BorderLayout.CENTER);
    }

    @Override
    public int getTimeLimitSeconds() {
        return 15; //このゲーム独自の制限時間
    }

    @Override
    public void onGameStart() {
        clickCount = 0;
        refreshScoreDisplay();
        infoLabel.setText("あと5回クリックでクリア！");
    }

    @Override
    protected void onLeftClick(int x, int y) {
        clickCount++;
        sessionModel.addScore(100);
        refreshScoreDisplay();

        int remaining = 5 - clickCount;
        if (remaining > 0) {
            infoLabel.setText("あと" + remaining + "回クリックでクリア！");
        } else {
            //クリア条件達成！時間切れを待たに次のゲームへ遷移させる（PROCEEDを渡すこと）
            finishGame(GameResult.PROCEED);
        }

        //デバッグ用
        System.out.println("Game1: 左クリック（" + x + ", " + y + "）");
    }
}
