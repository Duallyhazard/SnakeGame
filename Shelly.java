/* The Shelly class represents a mexican woman with purple hair and a shotgun
that roams the game board. Try to avoid her. */

public class Shelly {
    private Cell shellyCell;

    public Cell getCell() {
        return shellyCell;
    }


    public void setCell(Cell newCell) {
        shellyCell = newCell;
    }

    public Shelly(Cell startPos) {
        shellyCell = startPos;
        shellyCell.setCellType(CellType.SHELLY);
    }

    /**
     * This moveShelly() method moves Shelly to a new Cell, which is called 
     * every second.
     * @param newCell
     */
    public void moveShelly(Cell newCell) {
        // movedTo cell becomes Shelly
        shellyCell.setCellType(CellType.EMPTY);
        newCell.setCellType(CellType.SHELLY);
        shellyCell = newCell;
    }






}
