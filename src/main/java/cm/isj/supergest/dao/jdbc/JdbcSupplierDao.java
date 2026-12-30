package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.SupplierDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.model.Product;
import cm.isj.supergest.model.Supplier;
import cm.isj.supergest.model.SupplierProduct;
import cm.isj.supergest.util.Page;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcSupplierDao extends JdbcDao implements SupplierDao {

    private static final String SELECT = """
            SELECT s.id, s.name, s.contact_person, s.phone, s.email, s.address,
                   s.payment_terms_days, s.active
            FROM supplier s
            """;

    public JdbcSupplierDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public Optional<Supplier> findById(long id) {
        return queryOne(SELECT + " WHERE s.id = ?", JdbcSupplierDao::map, id);
    }

    @Override
    public Optional<Supplier> findByName(String name) {
        return queryOne(SELECT + " WHERE s.name = ?", JdbcSupplierDao::map, name);
    }

    @Override
    public List<Supplier> findAllActive() {
        return queryList(SELECT + " WHERE s.active ORDER BY s.name", JdbcSupplierDao::map);
    }

    @Override
    public Page<Supplier> search(String keyword, Boolean active, int page, int size) {
        SearchFilter filter = new SearchFilter();
        if (keyword != null) {
            String text = like(keyword);
            filter.and("(s.name LIKE ? OR s.contact_person LIKE ? OR s.phone LIKE ?)", text, text, text);
        }
        if (active != null) {
            filter.and("s.active = ?", active);
        }
        long total = queryNumber("SELECT COUNT(*) FROM supplier s" + filter.where(), filter.parameters());
        List<Supplier> items = queryList(SELECT + filter.where() + " ORDER BY s.name, s.id LIMIT ? OFFSET ?",
                JdbcSupplierDao::map, filter.parametersWithPage(page, size));
        return new Page<>(items, page, size, total);
    }

    @Override
    public void insert(Supplier supplier) {
        supplier.setId(insertAndGetId("""
                        INSERT INTO supplier (name, contact_person, phone, email, address,
                                              payment_terms_days, active)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """,
                supplier.getName(), supplier.getContactPerson(), supplier.getPhone(), supplier.getEmail(),
                supplier.getAddress(), supplier.getPaymentTermsDays(), supplier.isActive()));
    }

    @Override
    public void update(Supplier supplier) {
        update("""
                        UPDATE supplier
                        SET name = ?, contact_person = ?, phone = ?, email = ?, address = ?,
                            payment_terms_days = ?
                        WHERE id = ?
                        """,
                supplier.getName(), supplier.getContactPerson(), supplier.getPhone(), supplier.getEmail(),
                supplier.getAddress(), supplier.getPaymentTermsDays(), supplier.getId());
    }

    @Override
    public void setActive(long id, boolean active) {
        update("UPDATE supplier SET active = ? WHERE id = ?", active, id);
    }

    @Override
    public boolean hasOpenOrders(long supplierId) {
        return queryNumber("""
                SELECT COUNT(*) FROM purchase_order
                WHERE supplier_id = ? AND status IN ('DRAFT', 'SENT', 'PARTIALLY_RECEIVED')
                """, supplierId) > 0;
    }

    @Override
    public List<SupplierProduct> findProducts(long supplierId) {
        return queryList("""
                SELECT p.id, p.code, p.name, p.vat_rate, p.active, sp.supply_price
                FROM supplier_product sp
                JOIN product p ON p.id = sp.product_id
                WHERE sp.supplier_id = ?
                ORDER BY p.name
                """, row -> {
            Product product = new Product();
            product.setId(row.getLong("id"));
            product.setCode(row.getString("code"));
            product.setName(row.getString("name"));
            product.setVatRate(row.getBigDecimal("vat_rate"));
            product.setActive(row.getBoolean("active"));
            return new SupplierProduct(product, row.getLong("supply_price"));
        }, supplierId);
    }

    @Override
    public void saveProductLink(long supplierId, long productId, long supplyPrice) {
        update("""
                INSERT INTO supplier_product (supplier_id, product_id, supply_price) VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE supply_price = ?
                """, supplierId, productId, supplyPrice, supplyPrice);
    }

    @Override
    public void removeProductLink(long supplierId, long productId) {
        update("DELETE FROM supplier_product WHERE supplier_id = ? AND product_id = ?", supplierId, productId);
    }

    private static Supplier map(ResultSet row) throws SQLException {
        Supplier supplier = new Supplier();
        supplier.setId(row.getLong("id"));
        supplier.setName(row.getString("name"));
        supplier.setContactPerson(row.getString("contact_person"));
        supplier.setPhone(row.getString("phone"));
        supplier.setEmail(row.getString("email"));
        supplier.setAddress(row.getString("address"));
        supplier.setPaymentTermsDays(row.getInt("payment_terms_days"));
        supplier.setActive(row.getBoolean("active"));
        return supplier;
    }
}
