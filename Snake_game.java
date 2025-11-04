import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;
import java.util.ArrayList;


public class Snake_game extends JPanel implements ActionListener , KeyListener {

    private class Tile {
    
        int x;
        int y;

        Tile(int x, int y){
            this.x = x;
            this.y = y;
        }
    }

    int boardwidth;
    int boardheight;
    int TileSize = 25;


    //snake
    Tile snakeHead;
    ArrayList<Tile> snakeBody;

    //food
    Tile food;
    Random random;

    //game logic
    Timer gameloop;
    int valocityX;
    int valocityY;
    boolean ganeOver = false;

    Snake_game(int boardwidth, int boardheight){
        this.boardwidth = boardwidth;
        this.boardheight = boardheight;
        setPreferredSize(new Dimension(this.boardwidth, this.boardheight));
        setBackground(Color.BLACK);

        addKeyListener(this);
        setFocusable(true);

        snakeHead = new Tile(5, 5);
        snakeBody = new ArrayList<Tile>();

        food = new Tile(10, 10);
        random = new Random();
        placeFood();

        valocityX = 0;
        valocityY = 0;

        gameloop = new Timer(100,this);
        gameloop.start();
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g){

       /* for (int i = 0; i < boardheight / TileSize; i++){
            g.drawLine(i * TileSize, 0, i * TileSize, boardheight);
            g.drawLine(0, i * TileSize, boardwidth, i * TileSize);
        }*/ 

        //food 
        g.setColor (Color.red);
        g.fillOval (food.x * TileSize, food.y * TileSize, TileSize, TileSize);

        //snake Head
        g.setColor (Color.GREEN);
        g.fillOval (snakeHead.x * TileSize, snakeHead.y * TileSize, TileSize, TileSize);

        //snake Body
        for (int i = 0; i < snakeBody.size(); i++){
            Tile snakePart = snakeBody.get(i);
            g.fillOval (snakePart.x * TileSize, snakePart.y * TileSize, TileSize, TileSize);
        }

        //Score
        g.setColor (Color.WHITE);
        g.setFont (new Font("Arial", Font.PLAIN, 20));
        g.drawString ("Score: " + snakeBody.size(), 10, 20);

        //game over and play again butten
        if (ganeOver){
            g.setColor (Color.RED);
            g.setFont (new Font("Arial", Font.BOLD, 50));
            g.drawString ("Game Over!", boardwidth / 2 - 150, boardheight / 2);
            // final score
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 30));
            String scoreText = "Final Score: " + snakeBody.size();
            FontMetrics fm = g.getFontMetrics();
            int scoreW = fm.stringWidth(scoreText);
            g.drawString(scoreText, boardwidth / 2 - scoreW / 2, boardheight / 2 + 40);

            // play again button: add a one-time mouse listener to handle clicks and restart the game
            int playBtnW = 200;
            int playBtnH = 60;
            int playBtnX = boardwidth / 2 - playBtnW / 2;
            int playBtnY = boardheight / 2 + 60;
            if (getClientProperty("playBtnListener") == null) {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent me) {
                        int mx = me.getX();
                        int my = me.getY();
                        if (mx >= playBtnX && mx <= playBtnX + playBtnW && my >= playBtnY && my <= playBtnY + playBtnH) {
                            // reset game state
                            snakeHead = new Tile(5, 5);
                            snakeBody.clear();
                            placeFood();
                            valocityX = 0;
                            valocityY = 0;
                            ganeOver = false;
                            if (!gameloop.isRunning()) {
                                gameloop.start();
                            }
                            requestFocusInWindow();
                            repaint();
                        }
                    }
                });
                putClientProperty("playBtnListener", Boolean.TRUE);
            }
            int btnW = 200;
            int btnH = 60;
            int btnX = boardwidth / 2 - btnW / 2;
            int btnY = boardheight / 2 + 60;
            g.setColor(new Color(0, 150, 0));
            g.fillRoundRect(btnX, btnY, btnW, btnH, 20, 20);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 28));
            String btnText = "Play Again";
            fm = g.getFontMetrics();
            int btnTextW = fm.stringWidth(btnText);
            int btnTextH = fm.getAscent();
            g.drawString(btnText, btnX + (btnW - btnTextW) / 2, btnY + (btnH + btnTextH) / 2 - 6);
        }

        // Highest Score - persist using java.util.prefs and intercept System.setProperty for "highScore"
        final java.util.Properties originalProps = System.getProperties();
        java.util.Properties proxyProps = new java.util.Properties() {
            @Override
            public synchronized Object setProperty(String key, String value) {
            Object res = super.setProperty(key, value);
            if ("highScore".equals(key)) {
                try {
                java.util.prefs.Preferences.userNodeForPackage(Snake_game.class)
                    .putInt("highScore", Integer.parseInt(value));
                } catch (Exception ex) {
                // ignore parse/store errors
                }
            }
            return res;
            }
        };
        proxyProps.putAll(originalProps);
        System.setProperties(proxyProps);

        // initialize System property from persisted value if not already set
        int persisted = java.util.prefs.Preferences.userNodeForPackage(Snake_game.class).getInt("highScore", 0);
        if (System.getProperty("highScore") == null) {
            System.setProperty("highScore", Integer.toString(persisted));
        }
        int highScore = Integer.parseInt(System.getProperty("highScore", "0"));
        if (snakeBody.size() > highScore) {
            highScore = snakeBody.size();
            System.setProperty("highScore", Integer.toString(highScore));
        }
        g.setColor (Color.YELLOW);
        g.setFont (new Font("Arial", Font.PLAIN, 20));
        g.drawString ("High Score: " + highScore, boardwidth - 150, 20);
        
        

        


    }
    
    public void placeFood(){
        int x = random.nextInt(boardwidth / TileSize);  //  600/25 = 24
        int y = random.nextInt(boardheight / TileSize);
        food = new Tile(x, y);
    }

    public boolean collision(Tile tile1 , Tile tile2){
        return tile1.x == tile2.x && tile1.y == tile2.y;
    }


    public void move(){

        //snake Body
        if (collision(snakeHead, food)){
            snakeBody.add(new Tile(food.x, food.y));
            placeFood();
        }

        //snake Head
        snakeHead.x += valocityX;
        snakeHead.y += valocityY;

        //eat food
        snakeBody.add(0, new Tile(snakeHead.x, snakeHead.y));
        if (snakeBody.size() > 1){
            snakeBody.remove(snakeBody.size() - 1);
        }

        //game over conditions
        if (snakeHead.x < 0 || snakeHead.x >= boardwidth / TileSize || snakeHead.y < 0 || snakeHead.y >= boardheight / TileSize){
            ganeOver = true;
            gameloop.stop();
        }
        for (int i = 1; i < snakeBody.size(); i++){
            if (collision(snakeHead, snakeBody.get(i))){
                ganeOver = true;
                gameloop.stop();
            }
        }
    }


    @Override
    public void actionPerformed(ActionEvent e){
        move();
        repaint();
        if (ganeOver){
            gameloop.stop();
            System.out.println("Game Over!");
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_UP && valocityY != 1){
            valocityX = 0;
            valocityY = -1;
        }
        else if (e.getKeyCode() == KeyEvent.VK_DOWN && valocityY != -1){
            valocityX = 0;
            valocityY = 1;
        }
        else if (e.getKeyCode() == KeyEvent.VK_LEFT && valocityX != 1){
            valocityX = -1;
            valocityY = 0;
        }
        else if (e.getKeyCode() == KeyEvent.VK_RIGHT && valocityX != -1){
            valocityX = 1;
            valocityY = 0;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}
