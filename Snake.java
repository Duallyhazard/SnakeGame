import java.util.LinkedList;
public class Snake {
    private LinkedList<Cell> snakeList = new LinkedList<Cell>();
    private Cell snakeHead;

    public Cell getSnakeHead() {
        return snakeHead;
    }

    public void setSnakehead(Cell newHead) {
        snakeHead = newHead;
    }

    public Snake(Cell startPos) {
        snakeHead = startPos;
        snakeList.add(snakeHead);
        snakeHead.setCellType(CellType.SNAKE);
    }

    public boolean checkForCollision(Cell movedToCell) {
        for (Cell c: snakeList) {
            if (c == movedToCell) {
                return true;
            }
        }
        return false;
        
    }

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
