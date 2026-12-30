package cm.isj.supergest.model;

/** A main category (no parent) or a sub-category (with a parent). */
public class Category extends BaseEntity {

    private String name;
    private Category parent;
    private boolean active = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getParent() {
        return parent;
    }

    public void setParent(Category parent) {
        this.parent = parent;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isMainCategory() {
        return parent == null;
    }

    @Override
    public String toString() {
        return parent == null ? name : parent.getName() + " > " + name;
    }
}
