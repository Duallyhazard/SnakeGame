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

    public void moveShelly(Cell newCell) {
        // movedTo cell becomes Shelly
        shellyCell.setCellType(CellType.EMPTY);
        newCell.setCellType(CellType.SHELLY);
        shellyCell = newCell;
    }






}
