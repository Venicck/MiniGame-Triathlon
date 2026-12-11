import javax.swing.*;
import java.awt.*;

//ミニゲーム2の実装テスト（マウスカーソルのテスト）
//→ゲームオーバーした時に直接リザルト画面へ遷移する仕組みのテストに更新
//スコアアタックゲームの最低条件の付与の参考にするとよい
public class MiniGame2 extends AbstractMiniGame {
    private static final int TARGET_STAGE_SCORE = 500;  //このステージのノルマ
    private int stageScore = 0;  //このミニゲーム内で稼いだスコア
    private JLabel infoLabel;

    public MiniGame2(GameSessionModel sessionModel) {
        super(sessionModel);
        infoLabel = new JLabel("", SwingConstants.CENTER);
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(infoLabel, BorderLayout.CENTER);
    }

    @Override 
    public int getTimeLimitSeconds() {
        return 10; //10秒想定（あくまでテスト用）
    }

    @Override
    public void onGameStart() {
        stageScore = 0;
        refreshScoreDisplay();
        updateInfoText();
    }

    @Override
    protected void onLeftClick(int x, int y) {
        stageScore += 100;
        sessionModel.addScore(100);
        refreshScoreDisplay();
        updateInfoText();
    }

    private void updateInfoText() {
        infoLabel.setText(String.format(
            "制限時間内に %d 点以上稼げ！（現在: %d 点", TARGET_STAGE_SCORE, stageScore
        ));
    }

    //時間切れになった瞬間の判定
    @Override
    public GameResult onTimeUp() {
        if (stageScore >= TARGET_STAGE_SCORE) {
            return GameResult.PROCEED;  //ノルマ達成！次のゲームへ
        } else {
            return GameResult.GAME_OVER;  //ノルマ未達…強制リザルトへ
        }
    }

    @Override
    protected void onMouseMove(int x, int y) {
        //マウス移動時の処理（デバッグ用）
        System.out.println("Game2: マウス移動（" + x + ", " + y + "）");
    }
}
