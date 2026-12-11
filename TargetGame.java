
import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class TargetGame extends AbstractMiniGame {

    // ゲームの設定
    private static final int TARGET_COUNT = 30;
    private static final int TARGET_STAGE_SCORE = TARGET_COUNT * 100;

    // 的の情報
    private int targetX, targetY;
    private int targetSize = 60;

    // ゲームの状態
    private int stageScore = 0;
    private int hitCount = 0;

    private JLabel infoLabel;
    private Random random = new Random();

    public TargetGame(GameSessionModel sessionModel) {
        super(sessionModel);

        infoLabel = new JLabel("", SwingConstants.CENTER);
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 16));

        // 説明を画面上部に表示
        add(infoLabel, BorderLayout.SOUTH);
    }

    @Override
    public int getTimeLimitSeconds() {
        return 30; // このゲームの制限時間は30秒
    }

    // ゲーム開始時の処理
    @Override
    public void onGameStart() {
        stageScore = 0;
        hitCount = 0;
        targetSize = 60;

        createTarget();

        refreshScoreDisplay();
        updateInfoText();

        repaint();
    }

    // 的をランダムな位置に生成
    private void createTarget() {

        // パネルのサイズを取得
        int width = getWidth();
        int height = getHeight();

        // 的のサイズ未決定時の初期値
        if (width <= 0) width = 800;
        if (height <= 0) height = 600;

        // 的が画面内に収まるようにする
        int maxX = Math.max(1, width - targetSize);
        int maxY = Math.max(1, height - targetSize - 50);

        targetX = random.nextInt(maxX);
        targetY = 50 + random.nextInt(maxY);
    }

    // 画面描画
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 的の描画
        g.setColor(Color.RED);
        g.fillOval(targetX, targetY, targetSize, targetSize);

        // 的の中心部分
        g.setColor(Color.WHITE);
        g.fillOval(
            targetX + targetSize / 3,
            targetY + targetSize / 3,
            targetSize / 3,
            targetSize / 3
        );
    }

    // 左クリック時の処理
    @Override
    protected void onLeftClick(int x, int y) {

        // 的の中心座標
        int centerX = targetX + targetSize / 2;
        int centerY = targetY + targetSize / 2;

        // クリック位置と的の中心との距離
        double distance = Math.sqrt(
            Math.pow(x - centerX, 2) +
            Math.pow(y - centerY, 2)
        );

        // 命中判定
        if (distance <= targetSize / 2) {

            hitCount++;
            int earnedScore;
            earnedScore = 100 + (60 - targetSize)*10;
            stageScore += earnedScore;

            // 全体のスコアにも加算
            sessionModel.addScore(earnedScore);

            // 10個ごとに的を小さくする
            if (hitCount % 10 == 0 && hitCount <= 50) {
                targetSize -= 10;
            }

            // 次の的を生成
            createTarget();

            refreshScoreDisplay();
            updateInfoText();

            repaint();
        }
    }

    // スコアと命中数の表示
    private void updateInfoText() {
        infoLabel.setText(String.format(
            "的を%d個当てろ！ 現在: %d / %d 個  スコア: %d 点",
            TARGET_COUNT, hitCount, TARGET_COUNT, stageScore
        ));
    }

    // 時間切れになった瞬間の判定
    @Override
    public GameResult onTimeUp() {

        if (hitCount >= TARGET_COUNT) {
            return GameResult.PROCEED;
        } else {
            return GameResult.GAME_OVER;
        }
    }

    // マウス移動時の処理
    @Override
    protected void onMouseMove(int x, int y) {
        // 必要に応じてカーソル位置の表示などを追加できる
    }
}

