// This SnakeGame class initializes the JFrame and adds a new GamePanel object to it.
import javax.swing.*;

public class SnakeGame {
    public static void main(String[] args) {

        // jframe stuff
        JFrame frame = new JFrame("snek");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        
        GamePanel gamePanel = new GamePanel();
        frame.add(gamePanel);
        frame.pack();
        
        //frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
