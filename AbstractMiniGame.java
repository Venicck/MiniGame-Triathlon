import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

//ミニゲームの親クラス（入力の受け皿および共通UIとして機能）
//各ミニゲームはこのクラスを継承して作ればよい
public abstract class AbstractMiniGame extends JPanel {
    protected GameSessionModel sessionModel;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private Consumer<GameResult> onFinishCallback;

    public AbstractMiniGame(GameSessionModel sessionModel) {
        this.sessionModel = sessionModel;
        setLayout(new BorderLayout());

        //上部に共通のステータスバー（残り時間・現在の総スコア）を表示
        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 5));
        scoreLabel = new JLabel("総スコア" + sessionModel.getTotalScore());
        timerLabel = new JLabel("残り時間: --秒");
        header.add(scoreLabel);
        header.add(timerLabel);
        add(header, BorderLayout.NORTH);

        //マウスイベントの登録（必要なものだけ子クラスでオーバーライド）
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    onLeftClick(e.getX(), e.getY());
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    onRightClick(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                onMouseMove(e.getX(), e.getY());
            }
        };
        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    //Controllerから終了時のコールバックを受け取る
    public void setOnFinishCallback(Consumer<GameResult> callback) {
        this.onFinishCallback = callback;
    }

    //子クラスが制限時間超過以外の終了条件を満たしたときに呼び出すメソッド
    protected void finishGame(GameResult result) {
        if (onFinishCallback != null) {
            onFinishCallback.accept(result);
        }
    }

    //残り時間の表示更新（Controllerから毎秒呼ばれる）
    public void updateTimerDisplay(int remainingSeconds) {
        timerLabel.setText("残り時間: " + remainingSeconds + "秒");
    }

    //スコア表示の更新
    protected void refreshScoreDisplay() {
        scoreLabel.setText("総スコア" + sessionModel.getTotalScore());
    }

    //子クラスで必ず実装するルール定義
    public abstract int getTimeLimitSeconds();  //そのゲームの制限時間
    public abstract void onGameStart();  //ゲーム開始時の初期化処理
    public void onGameEnd() {}  //終了時の後片付け（タイマー停止など）

    /*
    ・制限時間が0になったときにControllerから呼ばれる
    ・デフォルトは「時間切れでも次のゲームへ進む（PROCEED）」
    ・スコアノルマ等を課すゲームはオーバーライドして判定する 
    */
    public GameResult onTimeUp() {
        return GameResult.PROCEED;
    }

    //子クラスが必要なものだけオーバーライドする入力フック
    protected void onLeftClick(int x, int y) {}
    protected void onRightClick(int x, int y) {}
    protected void onMouseMove(int x, int y) {}
}
