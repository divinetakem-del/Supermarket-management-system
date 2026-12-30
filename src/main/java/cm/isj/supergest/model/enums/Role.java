package cm.isj.supergest.model.enums;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** The five user roles. Each role carries the set of permissions it is granted. */
public enum Role {
    ADMINISTRATOR("Administrator", EnumSet.allOf(Permission.class)),

    MANAGER("Manager", EnumSet.allOf(Permission.class)),

    CASHIER("Cashier", EnumSet.of(Permission.PRODUCT_VIEW)),

    STOREKEEPER("Storekeeper", EnumSet.of(
            Permission.PRODUCT_VIEW,
            Permission.SUPPLIER_VIEW,
            Permission.PURCHASE_ORDER_VIEW,
            Permission.GOODS_RECEIVE)),

    PURCHASING_OFFICER("Purchasing officer", EnumSet.of(
            Permission.PRODUCT_VIEW,
            Permission.SUPPLIER_VIEW,
            Permission.SUPPLIER_MANAGE,
            Permission.PURCHASE_ORDER_VIEW,
            Permission.PURCHASE_ORDER_CREATE,
            Permission.INVOICE_MANAGE,
            Permission.PURCHASE_REPORT_VIEW));

    private final String label;
    private final Set<Permission> permissions;

    Role(String label, Set<Permission> permissions) {
        this.label = label;
        this.permissions = Collections.unmodifiableSet(permissions);
    }

    public boolean can(Permission permission) {
        return permissions.contains(permission);
    }

    @Override
    public String toString() {
        return label;
    }
}
