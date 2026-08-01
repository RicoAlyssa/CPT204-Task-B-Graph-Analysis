package model;

public enum Community {
    A(8),
    B(12),
    C(15);

    private final int selectionSize;

    Community(int selectionSize) {
        this.selectionSize = selectionSize;
    }

    public int getSelectionSize() {
        return selectionSize;
    }
}
