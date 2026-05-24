import java.awt.*;
import javax.swing.*;
import java.awt.event.*;


public class GamePanel extends JPanel implements ActionListener, KeyListener{
    public static final int CELL_PIXEL_SIZE = 20;
    public static final int COLS = 30;
    public static final int ROWS = 30;

    private Cell[][] gameBoard;
    private Cell foodCell;
    private Snake snake;

    Timer timer;

    private int dx = 1;
    private int dy = 0;
    private int nextDx = 1;
    private int nextDy = 0;

    private boolean running = false;
    private int score = 0;


    public GamePanel() {
        setPreferredSize(new Dimension(CELL_PIXEL_SIZE * COLS, CELL_PIXEL_SIZE * ROWS));
        setBackground(Color.DARK_GRAY);
        setFocusable(true);
        addKeyListener(this);


        initGame();
        running = true;
        // tick speed
        timer = new Timer(100, this);
        timer.start();


    }

    private void initGame() {
        // create empty board
        gameBoard = new Cell[ROWS][COLS];

        for (int i = 0; i < gameBoard.length; i ++) {
            for (int j = 0; j < gameBoard[0].length; j ++) {
                gameBoard[i][j] = new Cell(CellType.EMPTY, i, j);


            }
        }

        // create food
        foodCell = gameBoard[6][7];
        foodCell.setCellType(CellType.APPLE);

        // create snake
        Cell snakeStartCell = gameBoard[ROWS/2][COLS/2];
        snake = new Snake(snakeStartCell);

        // create walls
        for (int i = 0; i < COLS; i ++) {
            gameBoard[i][0].setCellType(CellType.WALL);
            gameBoard[i][ROWS - 1].setCellType(CellType.WALL);
        }

        for (int j = 0; j < ROWS; j ++) {
            gameBoard[0][j].setCellType(CellType.WALL);
            gameBoard[COLS - 1][j].setCellType(CellType.WALL);
        }
    }

    private void spawnFood() {
        int x, y;
        do {
            x = (int)(Math.random() * 30);
            y = (int)(Math.random() * 30);
        } while (gameBoard[x][y].getCellType() != CellType.EMPTY);

        gameBoard[x][y].setCellType(CellType.APPLE);
        foodCell = gameBoard[x][y];
    }

    @Override
    public void actionPerformed (ActionEvent a) {
        if (running == false) return;

        dx = nextDx;
        dy = nextDy;

        int newHeadX = snake.getSnakeHead().getX() + dx;
        int newHeadY = snake.getSnakeHead().getY() + dy;
        
        if (checkForCollision(newHeadX, newHeadY)) {
            // move is unsafe - death
            running = false;
            repaint();
            return;
        }

        // move is safe!

        boolean ate = gameBoard[newHeadX][newHeadY].getCellType() == CellType.APPLE;
        if (ate) {
            score ++;
            snake.moveSnake(gameBoard[newHeadX][newHeadY], ate);
            spawnFood();
        } else {
            snake.moveSnake(gameBoard[newHeadX][newHeadY], ate);
        }
        
        repaint();
        
    }

    public boolean checkForCollision(int nx, int ny) {
        if (gameBoard[nx][ny].getCellType() == CellType.WALL ||
    gameBoard[nx][ny].getCellType() == CellType.SNAKE) {
            return true;
        }
        return false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'keyTyped'");
    }

    @Override
    public void keyPressed(KeyEvent e) {
       switch (e.getKeyCode()) {
        case (KeyEvent.VK_UP):
            if (dy != 1) {
                // negative x = up
                nextDy = -1;
                nextDx = 0;
            }  
            break;
        case (KeyEvent.VK_DOWN):
            if (dy != -1) {
                // positive y is down
                nextDy = 1;
                nextDx = 0;
            }
            break;
        case (KeyEvent.VK_RIGHT):
            if (dx != -1) {
                nextDy = 0;
                nextDx = 1;
            }
            break;
        case (KeyEvent.VK_LEFT):
            if (dx != 1) {
                nextDy = 0;
                nextDx = -1;
            }
            break;
        case (KeyEvent.VK_R):
            if (!running) {
                score = 0;
                dx = 1;
                dy = 0;
                nextDx = 1;
                nextDy = 0;
                initGame();
                running = true;
                repaint();
            }
            break;
       } 
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'keyReleased'");
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                drawCell(gameBoard[i][j], g);
            }
        }

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.ITALIC, 14));
        g.drawString("Score: " + score, 8, 18);

        if (!running) drawGameOver(g);
    }

    void drawCell(Cell cell, Graphics g) {
        int rectX = cell.getX() * CELL_PIXEL_SIZE;
        int rectY = cell.getY() * CELL_PIXEL_SIZE;

        switch (cell.getCellType()) {
            case CellType.SNAKE:
                if (cell == snake.getSnakeHead()) {
                    g.setColor(Color.BLUE);
                    g.fillRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                } else {
                    g.setColor(Color.CYAN);
                    g.fillRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                }
                break;
            case CellType.WALL:
                g.setColor(Color.ORANGE);
                g.fillRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                break;
            case CellType.APPLE:
                g.setColor(Color.RED);
                g.fillRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                break;
            case CellType.EMPTY:
                g.setColor(Color.GRAY);
                g.drawRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                break;
        }
    }

    void drawGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.RED);
        g.setFont(new Font("Algerian", Font.ITALIC, 40));
        String loseMsg = "JONATHAN GD WINS";
        
        FontMetrics fm = g.getFontMetrics();
        // draw lose text in middle
        g.drawString(loseMsg, (getWidth() - fm.stringWidth(loseMsg))/2, getHeight() / 2 - 10);
        

        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.PLAIN, 16));
        String scoreRestart = "Score: " + score + ". Press R to restart.";
        fm = g.getFontMetrics();
        g.drawString(scoreRestart, (getWidth() - fm.stringWidth(scoreRestart))/2, getHeight() / 2 + 30);
    }



}
