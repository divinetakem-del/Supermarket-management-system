package cm.isj.supergest.dao;

import cm.isj.supergest.model.Supplier;
import cm.isj.supergest.model.SupplierProduct;
import cm.isj.supergest.util.Page;

import java.util.List;
import java.util.Optional;

public interface SupplierDao extends CrudDao<Supplier> {

    Optional<Supplier> findByName(String name);

    Page<Supplier> search(String keyword, Boolean active, int page, int size);

    List<Supplier> findAllActive();

    boolean hasOpenOrders(long supplierId);

    List<SupplierProduct> findProducts(long supplierId);

    /** Creates the link, or changes the price when the link already exists. */
    void saveProductLink(long supplierId, long productId, long supplyPrice);

    void removeProductLink(long supplierId, long productId);
}
