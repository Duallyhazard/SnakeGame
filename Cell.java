enum CellType {
    EMPTY, APPLE, SNAKE, WALL, SHELLY;
}

public class Cell {
    private CellType cellType;
    private final int x;
    private final int y;

    public Cell (CellType c, int x, int y) {
        cellType = c;
        this.x = x;
        this.y = y;
    }

    public CellType getCellType() {
        return cellType;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    

    public void setCellType(CellType newType) {
        cellType = newType;
    }

    



}
