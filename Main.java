import javax.swing.*;
import java.awt.*;

class MultiController implements actionListener {
  private ScoreObservable so;
  private GamePanel gp;
  public MultiController(ScoreObservable so, GamePanel gp) {
    this.so = so;
    this.gp = gp;
  }
  public void actionPerformed(ActionEvent e) {
    int score = so.getScore();
    score += 10;
    so.setScore(score);
    gp.repaintScore(score);
  }

}

class ScoreObservable extends Observable {
  private int score;
  public void setScore(int score) {
    this.score = score;
    setChanged();
    notifyObservers(score);
  }
  public int getScore() {
    return score;
  }
}

class LabelObserver implements Observer {
  private JLabel label;
  public LabelObserver(JLabel label) {
    this.label = label;
  }
  public void update(Observable o, Object arg) {
    if (o instanceof ScoreObservable) {
      int score = ((ScoreObservable)o).getScore();
      label.setText("このゲームのスコア: " + score);
    }
  }
}

class GamePanel extends JPanel {
  private ScoreObservable so;
  public void paintComponent(Graphics g) {
    super.paintComponent(g);
    g.setColor(Color.BLUE);
    g.fillRect(0, 0, getWidth(), getHeight());
  }
  public void repaintScore(int score) {
    so.setScore(score);
  }
}

class Main extends JFrame {
  public int total_score;
    public Main(){
      this.setSize(800,800);
      this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      
      // JLabel l = new JLabel("JLabel", JLabel.CENTER);
      // JLabel l = new JLabel("<html><span style='font-size:36pt; color:blue; " 
      //    +"background-color:yellow;'>JLabel</span></html>",JLabel.CENTER);
      JLabel l = new JLabel("<html><img src='file:pct_hotels01.jpg' width=210 height=158></html>",JLabel.CENTER);
      JLabel lr = new JLabel("<html><span style='font-size:36pt; color:black; background-color:white;'>浜<br>見<br>寮</span></html>",JLabel.CENTER);
      JLabel ll = new JLabel("<html><span style='font-size:36pt; color:#17288b; background-color:white;'>電<br>通<br>大</span></html>",JLabel.CENTER);
      JLabel lt = new JLabel("<html><span style='font-size:28pt; color:red; background-color:white; '><i>内部生は1泊849円！？</i></span></html>",JLabel.CENTER);
      JButton b = new JButton("宿泊予約に進む");
      // JLabel lb = new JLabel("<html><span style='font-size:10pt; color:black; background-color:white; '>※通信環境は自前で用意することを推奨します。</span></html>",JLabel.CENTER);
      this.add(lt, BorderLayout.NORTH);
      this.add(l, BorderLayout.CENTER);
      this.add(lr, BorderLayout.EAST);
      this.add(ll, BorderLayout.WEST);
      this.add(b,BorderLayout.AFTER_LAST_LINE);
      // this.add(lb, BorderLayout.AFTER_LAST_LINE);
      this.setVisible(true);
    }

    public static void main(String argv[]) {
      new Main();
   }
}

