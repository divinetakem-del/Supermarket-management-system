package cm.isj.supergest.model.enums;

public enum UnitOfMeasure {
    PIECE("Piece"),
    KILOGRAM("Kilogram"),
    LITRE("Litre"),
    PACK("Pack"),
    CARTON("Carton");

    private final String label;

    UnitOfMeasure(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
