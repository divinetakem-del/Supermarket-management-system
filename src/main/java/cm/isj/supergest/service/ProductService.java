package cm.isj.supergest.service;

import cm.isj.supergest.dao.CategoryDao;
import cm.isj.supergest.dao.ProductDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.exception.BusinessRuleException;
import cm.isj.supergest.exception.DuplicateException;
import cm.isj.supergest.exception.NotFoundException;
import cm.isj.supergest.model.Category;
import cm.isj.supergest.model.Product;
import cm.isj.supergest.model.User;
import cm.isj.supergest.model.enums.Permission;
import cm.isj.supergest.security.SessionManager;
import cm.isj.supergest.util.Formats;
import cm.isj.supergest.util.Page;
import cm.isj.supergest.util.Validator;

import java.math.BigDecimal;
import java.util.Optional;

public class ProductService {

    private static final BigDecimal MAX_RATE = BigDecimal.valueOf(100);
    private static final long MAX_PRICE = 100_000_000;

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final TransactionManager transactions;
    private final SessionManager session;
    private final AuditService audit;

    public ProductService(ProductDao productDao, CategoryDao categoryDao, TransactionManager transactions,
                          SessionManager session, AuditService audit) {
        this.productDao = productDao;
        this.categoryDao = categoryDao;
        this.transactions = transactions;
        this.session = session;
        this.audit = audit;
    }

    public Page<Product> search(String keyword, Long categoryId, Boolean active, int page, int size) {
        session.require(Permission.PRODUCT_VIEW);
        return productDao.search(keyword, categoryId, active, page, size);
    }

    /** Creates a product (id 0) or updates an existing one. */
    public void save(Product product) {
        User user = session.require(Permission.PRODUCT_MANAGE);
        validate(product);
        transactions.runInTransaction(() -> {
            checkCategory(product);
            checkUnique(productDao.findByCode(product.getCode()), product, "code " + product.getCode());
            if (product.getBarcode() != null) {
                checkUnique(productDao.findByBarcode(product.getBarcode()), product,
                        "barcode " + product.getBarcode());
            }
            if (product.isNew()) {
                productDao.insert(product);
                audit.record(user.getId(), "PRODUCT_CREATED", product.toString());
            } else {
                Product before = find(product.getId());
                productDao.update(product);
                recordPriceChange(user, before, product);
            }
        });
    }

    public void setActive(long productId, boolean active) {
        User user = session.require(Permission.PRODUCT_MANAGE);
        transactions.runInTransaction(() -> {
            Product product = find(productId);
            if (!active && productDao.hasOpenOrders(productId)) {
                throw new BusinessRuleException(product.getName()
                        + " is in a purchase order that is not finished. Receive or cancel it first.");
            }
            productDao.setActive(productId, active);
            audit.record(user.getId(), active ? "PRODUCT_ACTIVATED" : "PRODUCT_DEACTIVATED", product.toString());
        });
    }

    private Product find(long id) {
        return productDao.findById(id).orElseThrow(() -> new NotFoundException("This product does not exist."));
    }

    private static void validate(Product product) {
        BigDecimal vat = product.getVatRate();
        new Validator()
                .required(product.getCode(), "code", "Code", 30)
                .optional(product.getBarcode(), "barcode", "Barcode", 30)
                .required(product.getName(), "name", "Name", 120)
                .check(product.getCategory() != null, "category", "Category is required.")
                .check(product.getUnit() != null, "unit", "Unit is required.")
                .check(product.getPurchasePrice() > 0, "purchasePrice",
                        "Purchase price must be greater than zero.")
                .check(product.getSellingPrice() >= product.getPurchasePrice(), "sellingPrice",
                        "Selling price cannot be lower than the purchase price.")
                .check(product.getSellingPrice() <= MAX_PRICE, "sellingPrice",
                        "Selling price must not exceed " + Formats.money(MAX_PRICE) + ".")
                .check(vat != null && vat.signum() >= 0 && vat.compareTo(MAX_RATE) <= 0 && vat.scale() <= 2,
                        "vatRate", "VAT rate must be between 0 and 100, with at most 2 decimals.")
                .check(product.getReorderLevel() >= 0, "reorderLevel", "Reorder level cannot be negative.")
                .throwIfInvalid();
    }

    private void checkCategory(Product product) {
        Category category = categoryDao.findById(product.getCategory().getId())
                .orElseThrow(() -> new NotFoundException("This category does not exist."));
        if (!category.isActive()) {
            throw new BusinessRuleException("The category " + category + " is not active.");
        }
    }

    private static void checkUnique(Optional<Product> existing, Product product, String description) {
        if (existing.isPresent() && existing.get().getId() != product.getId()) {
            throw new DuplicateException("The " + description + " is already used by "
                    + existing.get().getName() + ".");
        }
    }

    private void recordPriceChange(User user, Product before, Product after) {
        if (before.getSellingPrice() != after.getSellingPrice()
                || before.getPurchasePrice() != after.getPurchasePrice()) {
            audit.record(user.getId(), "PRICE_CHANGED", after
                    + ": purchase " + Formats.number(before.getPurchasePrice())
                    + " -> " + Formats.number(after.getPurchasePrice())
                    + ", selling " + Formats.number(before.getSellingPrice())
                    + " -> " + Formats.number(after.getSellingPrice()));
        }
    }
}
