package cm.isj.supergest.dao;

public interface SequenceDao {

    /**
     * Gives the next number of a document, for example PO-2026-0001.
     * Must run inside a transaction: the counter stays locked until commit, so two
     * users can never obtain the same number and a rollback leaves no gap.
     */
    String next(String prefix, int year);
}
