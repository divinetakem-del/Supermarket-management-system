package cm.isj.supergest.model;

/**
 * A person or company the store does business with. Supplier extends it;
 * the Customer class of Module 4 can extend it as well.
 */
public abstract class Party extends BaseEntity {

    private String name;
    private String phone;
    private String email;
    private String address;
    private boolean active = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /** Short description of the kind of party, given by each subclass. */
    public abstract String getPartyType();

    @Override
    public String toString() {
        return name;
    }
}
