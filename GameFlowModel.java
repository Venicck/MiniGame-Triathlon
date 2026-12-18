import javax.swing.*;
import java.util.List;

//画面遷移とタイマー制御を担うクラス
//全体モデルとして機能する
public class GameFlowModel {
    //削除
    //private static final int GAME_DURATION_SECONDS = 30; //1ゲームあたりの制限時間

    private GameSessionModel sessionModel;
    private MainFrame mainFrame;
    private ResultPanel resultPanel;
    private List<AbstractMiniGame> miniGames;

    private int currentGameIndex = 0;
    private int remainingSeconds = 0; // = GAME_DURATION_SECONDS; ゲーム別管理にしたので削除
    private Timer countdownTimer;

    public GameFlowModel(GameSessionModel sessionModel, MainFrame mainFrame) {
        this.sessionModel = sessionModel;
        this.mainFrame = mainFrame;

        //1. 画面の生成と登録
        TitlePanel titlePanel = new TitlePanel(this::startGameSequence, this::exitApplication);
        resultPanel = new ResultPanel(this::exitApplication);

        miniGames = List.of(
            new MiniGame1(sessionModel),
            new MiniGame2(sessionModel),
            new MiniGame3(sessionModel)
        );

        mainFrame.addScreen("TITLE", titlePanel);
        for (int i = 0; i < miniGames.size(); i++) {
            AbstractMiniGame game = miniGames.get(i);
            //結果（GameResult）を受け取るコールバックを登録
            game.setOnFinishCallback(this::handleGameFinish);
            mainFrame.addScreen("GAME_" + i, game);
        }
        mainFrame.addScreen("RESULT", resultPanel);

        //2. 1秒ごとにカウントダウンするSwing Timerの設定
        countdownTimer = new Timer(1000, e -> onTimerTick());

        mainFrame.showScreen("TITLE");
    }

    private void startGameSequence() {
        sessionModel.reset();
        currentGameIndex = 0;
        startCurrentMiniGame();
    }

    private void startCurrentMiniGame() {
        AbstractMiniGame currentGame = miniGames.get(currentGameIndex);
        //ゲームごとに設定された制限時間を取得
        remainingSeconds = currentGame.getTimeLimitSeconds(); //GAME_DURATION_SECONDS; 各ゲームから制限時間を取得するため削除
        currentGame.updateTimerDisplay(remainingSeconds);
        currentGame.onGameStart();

        mainFrame.showScreen("GAME_" + currentGameIndex);
        SwingUtilities.invokeLater(currentGame::requestFocusInWindow);
        countdownTimer.start();
    }

    private void onTimerTick() {
        remainingSeconds--;
        AbstractMiniGame currentGame = miniGames.get(currentGameIndex);
        currentGame.updateTimerDisplay(remainingSeconds);

        //制限時間切れによる終了
        if (remainingSeconds <= 0) {
            //時間切れ時の合否判定を各ミニゲームに譲渡
            GameResult result = currentGame.onTimeUp();
            handleGameFinish(result);
        }
    }

    //時間切れ・クリア達成・ゲームオーバーの全てから呼ばれる共通の遷移処理
    private void handleGameFinish(GameResult result) {
        countdownTimer.stop();
        //現在のゲームの後片付けを実行
        miniGames.get(currentGameIndex).onGameEnd();

        // ゲームオーバーなら残りのゲームをスキップして即リザルトへ
        if (result == GameResult.GAME_OVER) {
            showResult(false);
            return;
        }

        //PROCEEDなら次のゲームへ
        currentGameIndex++;
        if (currentGameIndex < miniGames.size()) {
            startCurrentMiniGame();
        } else {
            showResult(true); //全ステージ突破
        }
    }

    private void showResult(boolean isAllCleared) {
        //全クリとゲームオーバーに応じてリザルト表示の変更が可能
        resultPanel.setResult(sessionModel.getTotalScore(), isAllCleared);
        mainFrame.showScreen("RESULT");
    }

    private void exitApplication() {
        countdownTimer.stop();
        mainFrame.dispose(); //フレームを閉じる
        System.exit(0);
    }
}
