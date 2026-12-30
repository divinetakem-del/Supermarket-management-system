package cm.isj.supergest.model;

/** Parent of every object stored in the database. An id of 0 means "not saved yet". */
public abstract class BaseEntity {

    private long id;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public boolean isNew() {
        return id == 0;
    }

    /** Two entities are equal when they have the same type and the same database id. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other != null && getClass() == other.getClass()
                && !isNew() && id == ((BaseEntity) other).id;
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
