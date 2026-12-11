//スコアの引継ぎ・進行状態の保持を担うクラス
//全体Modelとして機能する
public class GameSessionModel {
    private int totalScore = 0;

    public int getTotalScore() {
        return totalScore;
    }

    public void addScore(int score) {
        totalScore += score;
    }

    public void reset() {
        this.totalScore = 0;
    }
}
