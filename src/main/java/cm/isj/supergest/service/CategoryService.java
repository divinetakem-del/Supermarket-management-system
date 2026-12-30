package cm.isj.supergest.service;

import cm.isj.supergest.dao.CategoryDao;
import cm.isj.supergest.dao.TransactionManager;
import cm.isj.supergest.exception.BusinessRuleException;
import cm.isj.supergest.exception.DuplicateException;
import cm.isj.supergest.exception.NotFoundException;
import cm.isj.supergest.model.Category;
import cm.isj.supergest.model.enums.Permission;
import cm.isj.supergest.security.SessionManager;
import cm.isj.supergest.util.Validator;

import java.util.List;

public class CategoryService {

    private final CategoryDao categoryDao;
    private final TransactionManager transactions;
    private final SessionManager session;

    public CategoryService(CategoryDao categoryDao, TransactionManager transactions, SessionManager session) {
        this.categoryDao = categoryDao;
        this.transactions = transactions;
        this.session = session;
    }

    public List<Category> findAll() {
        session.require(Permission.PRODUCT_VIEW);
        return categoryDao.findAll();
    }

    /** Creates a category (id 0) or updates an existing one. There are only two levels. */
    public void save(Category category) {
        session.require(Permission.PRODUCT_MANAGE);
        new Validator().required(category.getName(), "name", "Name", 80).throwIfInvalid();
        transactions.runInTransaction(() -> {
            checkParent(category);
            categoryDao.findByName(category.getName())
                    .filter(existing -> existing.getId() != category.getId())
                    .ifPresent(existing -> {
                        throw new DuplicateException("A category named " + category.getName() + " already exists.");
                    });
            if (category.isNew()) {
                categoryDao.insert(category);
            } else {
                categoryDao.update(category);
            }
        });
    }

    public void setActive(long categoryId, boolean active) {
        session.require(Permission.PRODUCT_MANAGE);
        if (!active && categoryDao.hasActiveContent(categoryId)) {
            throw new BusinessRuleException(
                    "This category still contains active products or sub-categories.");
        }
        categoryDao.setActive(categoryId, active);
    }

    private void checkParent(Category category) {
        if (category.isMainCategory()) {
            return;
        }
        Category parent = categoryDao.findById(category.getParent().getId())
                .orElseThrow(() -> new NotFoundException("The main category does not exist."));
        if (parent.getId() == category.getId()) {
            throw new BusinessRuleException("A category cannot be its own parent.");
        }
        if (!parent.isMainCategory()) {
            throw new BusinessRuleException("A sub-category must be placed under a main category.");
        }
        if (!category.isNew() && categoryDao.hasSubCategories(category.getId())) {
            throw new BusinessRuleException(
                    "This category has its own sub-categories, so it must stay a main category.");
        }
    }
}
