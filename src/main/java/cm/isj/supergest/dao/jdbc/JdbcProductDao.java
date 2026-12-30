package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.ProductDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.model.Category;
import cm.isj.supergest.model.Product;
import cm.isj.supergest.model.enums.UnitOfMeasure;
import cm.isj.supergest.util.Page;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcProductDao extends JdbcDao implements ProductDao {

    private static final String FROM = """
             FROM product p
             JOIN category c ON c.id = p.category_id
             LEFT JOIN category pc ON pc.id = c.parent_id
            """;

    private static final String SELECT = """
            SELECT p.id, p.code, p.barcode, p.name, p.unit, p.purchase_price, p.selling_price,
                   p.vat_rate, p.reorder_level, p.expiry_tracked, p.active,
                   c.id AS category_id, c.name AS category_name,
                   pc.id AS parent_id, pc.name AS parent_name
            """ + FROM;

    public JdbcProductDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public Optional<Product> findById(long id) {
        return queryOne(SELECT + " WHERE p.id = ?", JdbcProductDao::map, id);
    }

    @Override
    public Optional<Product> findByCode(String code) {
        return queryOne(SELECT + " WHERE p.code = ?", JdbcProductDao::map, code);
    }

    @Override
    public Optional<Product> findByBarcode(String barcode) {
        return queryOne(SELECT + " WHERE p.barcode = ?", JdbcProductDao::map, barcode);
    }

    @Override
    public Page<Product> search(String keyword, Long categoryId, Boolean active, int page, int size) {
        SearchFilter filter = new SearchFilter();
        if (keyword != null) {
            String text = like(keyword);
            filter.and("(p.name LIKE ? OR p.code LIKE ? OR p.barcode LIKE ?)", text, text, text);
        }
        if (categoryId != null) {
            filter.and("(c.id = ? OR c.parent_id = ?)", categoryId, categoryId);
        }
        if (active != null) {
            filter.and("p.active = ?", active);
        }
        long total = queryNumber("SELECT COUNT(*)" + FROM + filter.where(), filter.parameters());
        List<Product> items = queryList(
                SELECT + filter.where() + " ORDER BY p.name, p.id LIMIT ? OFFSET ?",
                JdbcProductDao::map, filter.parametersWithPage(page, size));
        return new Page<>(items, page, size, total);
    }

    @Override
    public void insert(Product product) {
        product.setId(insertAndGetId("""
                        INSERT INTO product (code, barcode, name, category_id, unit, purchase_price,
                                             selling_price, vat_rate, reorder_level, expiry_tracked, active)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                product.getCode(), product.getBarcode(), product.getName(), product.getCategory().getId(),
                product.getUnit(), product.getPurchasePrice(), product.getSellingPrice(),
                product.getVatRate(), product.getReorderLevel(), product.isExpiryTracked(),
                product.isActive()));
    }

    @Override
    public void update(Product product) {
        update("""
                        UPDATE product
                        SET code = ?, barcode = ?, name = ?, category_id = ?, unit = ?, purchase_price = ?,
                            selling_price = ?, vat_rate = ?, reorder_level = ?, expiry_tracked = ?
                        WHERE id = ?
                        """,
                product.getCode(), product.getBarcode(), product.getName(), product.getCategory().getId(),
                product.getUnit(), product.getPurchasePrice(), product.getSellingPrice(),
                product.getVatRate(), product.getReorderLevel(), product.isExpiryTracked(),
                product.getId());
    }

    @Override
    public void setActive(long id, boolean active) {
        update("UPDATE product SET active = ? WHERE id = ?", active, id);
    }

    @Override
    public boolean hasOpenOrders(long productId) {
        return queryNumber("""
                SELECT COUNT(*)
                FROM purchase_order_line l
                JOIN purchase_order o ON o.id = l.purchase_order_id
                WHERE l.product_id = ? AND o.status IN ('DRAFT', 'SENT', 'PARTIALLY_RECEIVED')
                """, productId) > 0;
    }

    private static Product map(ResultSet row) throws SQLException {
        Category category = new Category();
        category.setId(row.getLong("category_id"));
        category.setName(row.getString("category_name"));
        if (row.getString("parent_name") != null) {
            Category parent = new Category();
            parent.setId(row.getLong("parent_id"));
            parent.setName(row.getString("parent_name"));
            category.setParent(parent);
        }
        Product product = new Product();
        product.setId(row.getLong("id"));
        product.setCode(row.getString("code"));
        product.setBarcode(row.getString("barcode"));
        product.setName(row.getString("name"));
        product.setCategory(category);
        product.setUnit(UnitOfMeasure.valueOf(row.getString("unit")));
        product.setPurchasePrice(row.getLong("purchase_price"));
        product.setSellingPrice(row.getLong("selling_price"));
        product.setVatRate(row.getBigDecimal("vat_rate"));
        product.setReorderLevel(row.getInt("reorder_level"));
        product.setExpiryTracked(row.getBoolean("expiry_tracked"));
        product.setActive(row.getBoolean("active"));
        return product;
    }
}
