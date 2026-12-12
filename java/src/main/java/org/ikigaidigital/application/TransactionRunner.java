package org.ikigaidigital.application;

public interface TransactionRunner {
    /** Commits what the work did if it returns normally, rolls it back if it throws. */
    void inTransaction(Runnable work);
}
