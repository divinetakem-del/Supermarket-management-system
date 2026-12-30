package cm.isj.supergest.dao;

import cm.isj.supergest.model.Product;
import cm.isj.supergest.util.Page;

import java.util.Optional;

public interface ProductDao extends CrudDao<Product> {

    Optional<Product> findByCode(String code);

    Optional<Product> findByBarcode(String barcode);

    /** Null filters are ignored. A main category also returns the products of its sub-categories. */
    Page<Product> search(String keyword, Long categoryId, Boolean active, int page, int size);

    boolean hasOpenOrders(long productId);
}
