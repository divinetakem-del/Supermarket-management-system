package cm.isj.supergest.model;

/** A place that holds stock (warehouse, storeroom, shelf). Managed by Module 3. */
public class Location extends BaseEntity {

    private final String name;

    public Location(long id, String name) {
        setId(id);
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
