import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;
import java.awt.event.FocusListener;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;



//ミニゲームの親クラス（入力の受け皿および共通UIとして機能）
//各ミニゲームはこのクラスを継承して作ればよい
public abstract class AbstractMiniGame extends JPanel implements KeyListener, FocusListener {
    // 座標クラス
    public class Vector2 {
        public int x;
        public int y;

        public Vector2(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public Vector2() {
            this(0, 0);
        }

        public Vector2 set(int x, int y) {
            this.x = x;
            this.y = y;
            return this;
        }

        public Vector2 add(int dx, int dy) {
            this.x += dx;
            this.y += dy;
            return this;
        }

        public Vector2 sub(int dx, int dy) {
            this.x -= dx;
            this.y -= dy;
            return this;
        }

        public Vector2 scale(int s) {
            this.x = (int)((double)this.x * s);
            this.y = (int)((double)this.y * s);
            return this;
        }

        public Vector2 scale(double s) {
            this.x = (int)((double)this.x * s);
            this.y = (int)((double)this.y * s);
            return this;
        }

        public double length() {
            return Math.hypot((double)x, (double)y);
        }

        public Vector2 normalize() {
            double len = length();
            if (len != 0) {
                this.x = (int)((double)this.x / len);
                this.y = (int)((double)this.y / len);
            }
            return this;
        }
        public double distance(Vector2 other) {
            return Math.hypot((double)(x - other.x), (double)(y - other.y));
        }

        public Vector2 copy() {
            return new Vector2(this.x, this.y);
        }

        @Override
        public String toString() {
            return String.format("(%.2f, %.2f)", x, y);
        }
    }

    protected GameSessionModel sessionModel;
    private JLabel timerLabel;
    private JLabel scoreLabel;
    private Consumer<GameResult> onFinishCallback;
    private boolean isPaused;

    // キーボード用
    record KeyAction(Runnable onDown, Runnable onHold, Runnable onUp) {};
    private Map<Integer, KeyAction> keyMappings; // keyCode -> KeyAction
    private Set<Integer> pressingKeys;
    private Timer frameTimer;

    /* キーバインド用のメソッド */
    protected void addKeyMapping(int keyCode, int eventType, Runnable action) { // eventType: 0 = 押したとき、 1 = 長押し、 2 = 離したとき
        KeyAction existingAction = keyMappings.get(keyCode);
        if (existingAction == null) {
            existingAction = new KeyAction(null, null, null);
        }
        switch (eventType) {
            case 0: // 単押し
                existingAction = new KeyAction(action, existingAction.onHold, existingAction.onUp);
                break;
            case 1: // 長押し
                existingAction = new KeyAction(existingAction.onDown, action, existingAction.onUp);
                break;
            case 2: // 離したとき
                existingAction = new KeyAction(existingAction.onDown, existingAction.onHold, action);
                break;
            default:
                throw new IllegalArgumentException("Unknown key event type: " + eventType);
        }
        keyMappings.remove(keyCode);
        keyMappings.put(keyCode, existingAction); // 削除してから新しいマッピングを追加
    }

    protected void removeKeyMapping(int keyCode) {
        KeyAction action = keyMappings.remove(keyCode);
        if (pressingKeys.remove(keyCode) && action != null && action.onUp() != null) {
            action.onUp().run();
        }
    }

    /* キー入力イベントの処理 */
    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (!pressingKeys.add(k)) {
            return;
        }
        KeyAction action = keyMappings.get(k);
        if (action != null && action.onDown() != null) {
            action.onDown().run();
        }
    }
    @Override
    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        boolean wasPressed = pressingKeys.remove(k);
        KeyAction action = keyMappings.get(k);
        if (wasPressed && action != null && action.onUp() != null) {
            action.onUp().run();
        }
    }
    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void focusGained(FocusEvent e) {}

    @Override
    public void focusLost(FocusEvent e) {
        Set<Integer> releasedKeys = new HashSet<>(pressingKeys);
        pressingKeys.clear();
        for (Integer key : releasedKeys) {
            KeyAction action = keyMappings.get(key);
            if (action != null && action.onUp() != null) {
                action.onUp().run();
            }
        }
    }

    // 長押し用処理
    public void onFrameUpdate(java.awt.event.ActionEvent e) {
        for (Integer k : pressingKeys) {
            KeyAction action = keyMappings.get(k);
            if (action != null && action.onHold() != null) {
                action.onHold().run();
            }
        }
    }

    // テスト用関数


    public AbstractMiniGame(GameSessionModel sessionModel) {
        this.sessionModel = sessionModel;
        this.keyMappings = new HashMap<>();
        this.pressingKeys = new HashSet<>();
        setFocusable(true);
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
        addKeyListener(this);
        addFocusListener(this);

        frameTimer = new Timer(16, e -> onFrameUpdate(e)); // 約60FPSで更新
        frameTimer.start();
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

    public void TogglePause() { // ポーズ画面の表示切り替え
        isPaused = !isPaused;
        if (isPaused) {
            // ポーズ画面を表示する処理
        } else {
            // ポーズ画面を閉じる処理
            // ここでは特に何もしない（ダイアログが閉じられるだけ）
        }
    }

    //子クラスが必要なものだけオーバーライドする入力フック
    protected void onLeftClick(int x, int y) {}
    protected void onRightClick(int x, int y) {}
    protected void onMouseMove(int x, int y) {}
}
