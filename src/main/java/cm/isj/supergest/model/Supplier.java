package cm.isj.supergest.model;

/** A company that sells goods to the store. */
public class Supplier extends Party {

    private String contactPerson;
    private int paymentTermsDays = 30;

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public int getPaymentTermsDays() {
        return paymentTermsDays;
    }

    public void setPaymentTermsDays(int paymentTermsDays) {
        this.paymentTermsDays = paymentTermsDays;
    }

    @Override
    public String getPartyType() {
        return "Supplier";
    }
}
