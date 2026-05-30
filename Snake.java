/* The Snake class represents the Snake that the user controls, with each 
segment of the snake representing a node in a LinkedList of Cells.
*/

import java.util.LinkedList;

public class Snake {
    private LinkedList<Cell> snakeList = new LinkedList<Cell>();
    private Cell snakeHead;

    // constructor
    public Snake(Cell startPos) {
        snakeHead = startPos;
        snakeList.add(snakeHead);
        snakeHead.setCellType(CellType.SNAKE);
    }

    public Cell getSnakeHead() {
        return snakeHead;
    }

    public void setSnakehead(Cell newHead) {
        snakeHead = newHead;
    }

    /**
     * This moveSnake() method moves the head of the snake to a new cell, then 
     * moves the rest of the snake based on whether the snake consumed an apple
     * or not. The rest of the snake remains in place if an apple is eaten.
     * @param newCell
     * @param growing
     */
    public void moveSnake(Cell newCell, boolean growing) {
        // movedTo cell becomes a snake, add to snake
        newCell.setCellType(CellType.SNAKE);
        snakeHead = newCell;
        snakeList.addFirst(newCell);

        // if not growing, keep snake the same length
        if (!growing) {
            Cell removedCell = snakeList.removeLast();
            removedCell.setCellType(CellType.EMPTY);
        }

    }






}
