/* This GamePanel class represents the actual implementation and logic behind the game, as
well as drawing all the components using Java Swing.
 */

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;


public class GamePanel extends JPanel implements KeyListener{
    // constants for the size of the board
    public static final int CELL_PIXEL_SIZE = 20;
    public static final int COLS = 30;
    public static final int ROWS = 30;

    private Cell[][] gameBoard;
    private Snake snake;
    private Shelly shelly;

    // two timers for snake tick speed and shelly move speed
    Timer timer;
    Timer shellyTimer;

    // snake movement
    private int dx = 1;
    private int dy = 0;
    private int nextDx = 1;
    private int nextDy = 0;

    private boolean running = false;
    private int score = 0;
    private boolean isShelly = false;


    // constructor
    public GamePanel() {
        // parameters for drawing the Component
        setPreferredSize(new Dimension(CELL_PIXEL_SIZE * COLS, CELL_PIXEL_SIZE * ROWS));
        setBackground(Color.DARK_GRAY);
        setFocusable(true);
        // adds the key listener for user input
        addKeyListener(this);


        initGame();
        running = true;
        // tick speed for snake
        timer = new Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tickSnake();
            }
        });
        timer.start();

        // shelly move speed
        shellyTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tickShelly();
            }
        });
        shellyTimer.start();

    }
    /**
     * This initGame() initializes all components of the game board, including the board,
     * snake, walls, apple, and Shelly.
     */
    private void initGame() {
        // create empty board
        gameBoard = new Cell[ROWS][COLS];
        for (int i = 0; i < gameBoard.length; i ++) {
            for (int j = 0; j < gameBoard[0].length; j ++) {
                gameBoard[i][j] = new Cell(CellType.EMPTY, i, j);
            }
        }

        // create food
        gameBoard[6][7].setCellType(CellType.APPLE);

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

        // create hypercharged Shelly
        int x, y;
        do {
            x = (int)(Math.random() * ROWS);
            y = (int)(Math.random() * COLS);
        } while (gameBoard[x][y].getCellType() != CellType.EMPTY);
        shelly = new Shelly(gameBoard[x][y]);
    }
    /**
     * This spawnFood() method randomly turns an empty cell into an apple cell.
     * Should be run after the snake eats the already existing apple.
     */
    private void spawnFood() {
        int x, y;
        // random cell; make sure it is an empty cell
        do {
            x = (int)(Math.random() * ROWS);
            y = (int)(Math.random() * COLS);
        } while (gameBoard[x][y].getCellType() != CellType.EMPTY);

        gameBoard[x][y].setCellType(CellType.APPLE);
    }

    /**
     * This tickSnake() method moves the snake based on the user input,
     * then checks for collisions and for consumption of apples.
     */
    public void tickSnake() {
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
        // increase score and spawn food if ate food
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
    /**
     * This tickShelly() method moves Shelly randomly in one of the 4 cardinal
     * directions into an empty cell.
     */
    public void tickShelly() {
        if (running == false) return;
        // rand 0, 1, 2, 3
        int movement = (int)(Math.random() * 4);
        int newY, newX;
        switch (movement) {
            // up
            case 0: 
                newY = shelly.getCell().getY() - 1;
                // same x, new y

                if (newY >= 0 && gameBoard[shelly.getCell().getX()][newY].getCellType() ==
            CellType.EMPTY)
                    shelly.moveShelly(gameBoard[shelly.getCell().getX()][newY]);
                break;
            // down
            case 1:
                newY = shelly.getCell().getY() + 1;
                // same x, new y
                if (newY < COLS && gameBoard[shelly.getCell().getX()][newY].getCellType() ==
            CellType.EMPTY)
                    shelly.moveShelly(gameBoard[shelly.getCell().getX()][newY]);
                break;
            // left
            case 2:
                newX = shelly.getCell().getX() - 1;
                // new x, same y
                if (newX >= 0 && gameBoard[newX][shelly.getCell().getY()].getCellType() ==
            CellType.EMPTY)
                    shelly.moveShelly(gameBoard[newX][shelly.getCell().getY()]);
                break;
            // right
            case 3:
                newX = shelly.getCell().getX() + 1;
                // new x, same y
                if (newX < ROWS && gameBoard[newX][shelly.getCell().getY()].getCellType() ==
            CellType.EMPTY)
                    shelly.moveShelly(gameBoard[newX][shelly.getCell().getY()]);
                break;
        }  


    }
    /**
     * This helper checkForCollision() method checks the Cell the snake
     * wants to move to and returns true if the snake dies.
     * Also notes if the Snake ran into Shelly.
     * @param nx
     * @param ny
     * @return
     */
    private boolean checkForCollision(int nx, int ny) {
        CellType collidedType = gameBoard[nx][ny].getCellType();
        if (collidedType == CellType.SHELLY) {
            isShelly = true;
            return true;
        }
        else if (collidedType == CellType.WALL || collidedType == CellType.SNAKE) {
            return true;
        }
        else return false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
    
    /**
     * This keyPressed() method changes the queued direction of Snake movement based
     * on the user input. It also resets the game if the user presses R on the death screen.
     */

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
                isShelly = false;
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
    }

    /**
     * This paintComponent() method is called whenever repaint() is called, and it repaints 
     * the entire game board to the current state. It also calls the game over repaint functions.
     */
    @Override
    protected void paintComponent(Graphics g) {
        // clear background 
        super.paintComponent(g);
        // draw all cells
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                drawCell(gameBoard[i][j], g);
            }
        }

        g.setColor(Color.WHITE);
        Font scoreFont = new Font("Times New Roman", Font.BOLD, 18);
        g.setFont(scoreFont);
        g.drawString("Score: " + score, 8, 18);

        if (!running) {
            if (isShelly) drawShellyDeath(g);
            else drawGameOver(g);
        }
    }
    /**
     * This drawCell() method draws an individual cell depending on the cell type.
     * @param cell
     * @param g
     */
    void drawCell(Cell cell, Graphics g) {
        int rectX = cell.getX() * CELL_PIXEL_SIZE;
        int rectY = cell.getY() * CELL_PIXEL_SIZE;
        // set color, then fill/draw rect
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
                g.setColor(Color.BLACK);
                g.fillRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                break;
            case CellType.APPLE:
                g.setColor(Color.RED);
                g.fillRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                break;
            case CellType.EMPTY:
                g.setColor(Color.LIGHT_GRAY);
                // only border
                g.drawRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                break;
            case CellType.SHELLY:
                g.setColor(Color.MAGENTA);
                g.fillRect(rectX, rectY, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);
                break;
        }
    }
    /**
     * Draws the Game Over screen (score, press R to restart)
     * @param g
     */
    void drawGameOver(Graphics g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, CELL_PIXEL_SIZE*COLS, CELL_PIXEL_SIZE * ROWS);

        g.setColor(Color.RED);
        g.setFont(new Font("Algerian", Font.ITALIC, 40));
        String loseMsg;
        if (isShelly)
            loseMsg = "FANTÁSTICO!!!!!!";
        else loseMsg = "JOHNATHAN GD WINS";
        
        FontMetrics fm = g.getFontMetrics();
        // draw lose text in middle
        g.drawString(loseMsg, (getWidth() - fm.stringWidth(loseMsg))/2, getHeight() / 2 - 10);
        

        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.PLAIN, 16));
        String scoreRestart = "Score: " + score + ". Press R to restart.";
        fm = g.getFontMetrics();
        g.drawString(scoreRestart, (getWidth() - fm.stringWidth(scoreRestart))/2, getHeight() / 2 + 30);
    }

    /**
     * Draws the shotgun blast from shelly super, then draws the game over screen.
     * @param g
     */
    void drawShellyDeath(Graphics g) {
        String direction;
        int shelX = shelly.getCell().getX();
        int shelY = shelly.getCell().getY();
        // direction determination
        if (gameBoard[shelX][shelY - 1] == snake.getSnakeHead()) direction = "Up";
        else if (gameBoard[shelX][shelY + 1] == snake.getSnakeHead()) direction = "Down";
        else if (gameBoard[shelX - 1][shelY] == snake.getSnakeHead()) direction = "Left";
        else direction = "Right";

        ArrayList<Cell> blastedCubicles = findBlastedCubicles(shelly.getCell().getX(), shelly.getCell().getY(), direction);
        for (Cell c: blastedCubicles) {
            g.setColor(Color.YELLOW);
            g.fillRect(c.getX()*CELL_PIXEL_SIZE, c.getY()*CELL_PIXEL_SIZE, CELL_PIXEL_SIZE, CELL_PIXEL_SIZE);

            
        }
        drawGameOver(g);
    }
    /**
     * Adds cells to an arraylist of cells as long as the cell is within bounds.
     * @param blasted
     * @param x
     * @param y
     */
    private void addIfWithinBounds(ArrayList<Cell> blasted, int x, int y) {
        if (x >= 0 && x < ROWS && y >= 0 && y < COLS) {
            blasted.add(gameBoard[x][y]);
        }
    }
    
    /**
     * Given location of shelly and the direction from which the snake approached her, 
     * finds blocks that are blasted by Shelly's shotgun and within bounds.
     * @param shellyX
     * @param shellyY
     * @param direction
     * @return
     */
    private ArrayList<Cell> findBlastedCubicles(int shellyX, int shellyY, String direction) {
        ArrayList<Cell> blasted = new ArrayList<Cell>();
        switch (direction) {
            case "Up":
                addIfWithinBounds(blasted, shellyX, shellyY -1);

                addIfWithinBounds(blasted, shellyX, shellyY -2);
                addIfWithinBounds(blasted, shellyX + 1, shellyY -2);
                addIfWithinBounds(blasted, shellyX - 1, shellyY -2);

                addIfWithinBounds(blasted, shellyX + 2, shellyY -3);
                addIfWithinBounds(blasted, shellyX + 1, shellyY -3);
                addIfWithinBounds(blasted, shellyX, shellyY -3);
                addIfWithinBounds(blasted, shellyX - 1, shellyY -3);
                addIfWithinBounds(blasted, shellyX - 2, shellyY -3);
                break;
            case "Down":
                addIfWithinBounds(blasted, shellyX, shellyY + 1);

                addIfWithinBounds(blasted, shellyX, shellyY +2);
                addIfWithinBounds(blasted, shellyX + 1, shellyY +2);
                addIfWithinBounds(blasted, shellyX - 1, shellyY +2);

                addIfWithinBounds(blasted, shellyX + 2, shellyY +3);
                addIfWithinBounds(blasted, shellyX + 1, shellyY +3);
                addIfWithinBounds(blasted, shellyX, shellyY +3);
                addIfWithinBounds(blasted, shellyX - 1, shellyY +3);
                addIfWithinBounds(blasted, shellyX - 2, shellyY +3);
                break;

            case "Left":
                addIfWithinBounds(blasted, shellyX -1, shellyY);

                addIfWithinBounds(blasted, shellyX -2, shellyY +1);
                addIfWithinBounds(blasted, shellyX -2 , shellyY );
                addIfWithinBounds(blasted, shellyX -2, shellyY -1);

                addIfWithinBounds(blasted, shellyX -3, shellyY +2);
                addIfWithinBounds(blasted, shellyX -3, shellyY +1);
                addIfWithinBounds(blasted, shellyX -3, shellyY );
                addIfWithinBounds(blasted, shellyX -3, shellyY -1);
                addIfWithinBounds(blasted, shellyX -3, shellyY -2);
                break;
            case "Right":
                addIfWithinBounds(blasted, shellyX +1, shellyY);

                addIfWithinBounds(blasted, shellyX +2, shellyY +1);
                addIfWithinBounds(blasted, shellyX +2 , shellyY );
                addIfWithinBounds(blasted, shellyX +2, shellyY -1);

                addIfWithinBounds(blasted, shellyX +3, shellyY +2);
                addIfWithinBounds(blasted, shellyX +3, shellyY +1);
                addIfWithinBounds(blasted, shellyX +3, shellyY );
                addIfWithinBounds(blasted, shellyX +3, shellyY -1);
                addIfWithinBounds(blasted, shellyX +3, shellyY -2);
                break;
        }

        return blasted;



    }



}
