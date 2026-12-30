package cm.isj.supergest.service;

import cm.isj.supergest.dao.ProductDao;
import cm.isj.supergest.dao.SupplierDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.exception.BusinessRuleException;
import cm.isj.supergest.exception.DuplicateException;
import cm.isj.supergest.exception.NotFoundException;
import cm.isj.supergest.model.Product;
import cm.isj.supergest.model.Supplier;
import cm.isj.supergest.model.SupplierProduct;
import cm.isj.supergest.model.enums.Permission;
import cm.isj.supergest.security.SessionManager;
import cm.isj.supergest.util.Formats;
import cm.isj.supergest.util.Page;
import cm.isj.supergest.util.Validator;

import java.util.List;

public class SupplierService {

    private static final long MAX_PRICE = 100_000_000;

    private final SupplierDao supplierDao;
    private final ProductDao productDao;
    private final TransactionManager transactions;
    private final SessionManager session;

    public SupplierService(SupplierDao supplierDao, ProductDao productDao,
                           TransactionManager transactions, SessionManager session) {
        this.supplierDao = supplierDao;
        this.productDao = productDao;
        this.transactions = transactions;
        this.session = session;
    }

    public Page<Supplier> search(String keyword, Boolean active, int page, int size) {
        session.require(Permission.SUPPLIER_VIEW);
        return supplierDao.search(keyword, active, page, size);
    }

    public List<Supplier> findAllActive() {
        session.require(Permission.SUPPLIER_VIEW);
        return supplierDao.findAllActive();
    }

    public void save(Supplier supplier) {
        session.require(Permission.SUPPLIER_MANAGE);
        new Validator()
                .required(supplier.getName(), "name", "Name", 120)
                .optional(supplier.getContactPerson(), "contactPerson", "Contact person", 100)
                .required(supplier.getPhone(), "phone", "Phone", 20)
                .phone(supplier.getPhone(), "phone")
                .optional(supplier.getEmail(), "email", "Email", 120)
                .email(supplier.getEmail(), "email")
                .optional(supplier.getAddress(), "address", "Address", 200)
                .check(supplier.getPaymentTermsDays() >= 0 && supplier.getPaymentTermsDays() <= 180,
                        "paymentTerms", "Payment terms must be between 0 and 180 days.")
                .throwIfInvalid();
        transactions.runInTransaction(() -> {
            supplierDao.findByName(supplier.getName())
                    .filter(existing -> existing.getId() != supplier.getId())
                    .ifPresent(existing -> {
                        throw new DuplicateException("A supplier named " + supplier.getName() + " already exists.");
                    });
            if (supplier.isNew()) {
                supplierDao.insert(supplier);
            } else {
                supplierDao.update(supplier);
            }
        });
    }

    public void setActive(long supplierId, boolean active) {
        session.require(Permission.SUPPLIER_MANAGE);
        if (!active && supplierDao.hasOpenOrders(supplierId)) {
            throw new BusinessRuleException(
                    "This supplier has purchase orders that are not finished. Receive or cancel them first.");
        }
        supplierDao.setActive(supplierId, active);
    }

    public List<SupplierProduct> findProducts(long supplierId) {
        session.require(Permission.SUPPLIER_VIEW);
        return supplierDao.findProducts(supplierId);
    }

    /** Links a product to the supplier, or changes its supply price. */
    public void saveProductLink(long supplierId, long productId, long supplyPrice) {
        session.require(Permission.SUPPLIER_MANAGE);
        new Validator()
                .check(supplyPrice > 0 && supplyPrice <= MAX_PRICE, "supplyPrice",
                        "Supply price must be between 1 and " + Formats.money(MAX_PRICE) + ".")
                .throwIfInvalid();
        Product product = productDao.findById(productId)
                .orElseThrow(() -> new NotFoundException("This product does not exist."));
        if (!product.isActive()) {
            throw new BusinessRuleException(product.getName() + " is not active.");
        }
        supplierDao.saveProductLink(supplierId, productId, supplyPrice);
    }

    public void removeProductLink(long supplierId, long productId) {
        session.require(Permission.SUPPLIER_MANAGE);
        supplierDao.removeProductLink(supplierId, productId);
    }
}
