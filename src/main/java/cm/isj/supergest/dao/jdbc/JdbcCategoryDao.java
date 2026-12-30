package cm.isj.supergest.dao.jdbc;

import cm.isj.supergest.dao.CategoryDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.model.Category;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcCategoryDao extends JdbcDao implements CategoryDao {

    // The table is joined to itself to obtain the name of the parent category.
    private static final String SELECT = """
            SELECT c.id, c.name, c.active, c.parent_id, p.name AS parent_name
            FROM category c
            LEFT JOIN category p ON p.id = c.parent_id
            """;

    public JdbcCategoryDao(TransactionManager transactions) {
        super(transactions);
    }

    @Override
    public List<Category> findAll() {
        return queryList(SELECT + " ORDER BY COALESCE(p.name, c.name), c.parent_id IS NOT NULL, c.name",
                JdbcCategoryDao::map);
    }

    @Override
    public Optional<Category> findById(long id) {
        return queryOne(SELECT + " WHERE c.id = ?", JdbcCategoryDao::map, id);
    }

    @Override
    public Optional<Category> findByName(String name) {
        return queryOne(SELECT + " WHERE c.name = ?", JdbcCategoryDao::map, name);
    }

    @Override
    public void insert(Category category) {
        category.setId(insertAndGetId("INSERT INTO category (name, parent_id, active) VALUES (?, ?, ?)",
                category.getName(), parentId(category), category.isActive()));
    }

    @Override
    public void update(Category category) {
        update("UPDATE category SET name = ?, parent_id = ? WHERE id = ?",
                category.getName(), parentId(category), category.getId());
    }

    @Override
    public void setActive(long id, boolean active) {
        update("UPDATE category SET active = ? WHERE id = ?", active, id);
    }

    @Override
    public boolean hasActiveContent(long categoryId) {
        return queryNumber("""
                SELECT (SELECT COUNT(*) FROM product WHERE category_id = ? AND active)
                     + (SELECT COUNT(*) FROM category WHERE parent_id = ? AND active)
                """, categoryId, categoryId) > 0;
    }

    @Override
    public boolean hasSubCategories(long categoryId) {
        return queryNumber("SELECT COUNT(*) FROM category WHERE parent_id = ?", categoryId) > 0;
    }

    private static Long parentId(Category category) {
        return category.isMainCategory() ? null : category.getParent().getId();
    }

    private static Category map(ResultSet row) throws SQLException {
        Category category = new Category();
        category.setId(row.getLong("id"));
        category.setName(row.getString("name"));
        category.setActive(row.getBoolean("active"));
        if (row.getString("parent_name") != null) {
            Category parent = new Category();
            parent.setId(row.getLong("parent_id"));
            parent.setName(row.getString("parent_name"));
            category.setParent(parent);
        }
        return category;
    }
}
