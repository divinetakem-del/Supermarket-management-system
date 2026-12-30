package cm.isj.supergest.dao;

import cm.isj.supergest.model.DeliveryRow;
import cm.isj.supergest.model.GoodsReceipt;

import java.util.List;

public interface GoodsReceiptDao {

    void insert(GoodsReceipt receipt);

    List<DeliveryRow> findDeliveries(long orderId);
}
