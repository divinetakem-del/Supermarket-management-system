package cm.isj.supergest.dao;

import cm.isj.supergest.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryDao extends CrudDao<Category> {

    List<Category> findAll();

    Optional<Category> findByName(String name);

    boolean hasActiveContent(long categoryId);

    boolean hasSubCategories(long categoryId);
}
