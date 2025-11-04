import javax.swing.*;

public class App {
    public static void main(String[] args) throws Exception {
        int boardwidth = 600;
        int boardheight = 600;

        JFrame frame = new JFrame("SNAKE");
        frame.setIconImage(null);
        //frame.setIconImages("SNAKE\\Game_Logo.jpg");
        frame.setVisible(true);
        frame.setSize(boardwidth, boardheight);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        Snake_game game = new Snake_game(boardwidth, boardheight);
        frame.add(game);
        frame.pack();

    
        game.requestFocus();
    }
}
