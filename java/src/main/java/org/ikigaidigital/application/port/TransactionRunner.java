package org.ikigaidigital.application.port;

public interface TransactionRunner {
    /** Commits what the work did if it returns normally, rolls it back if it throws. */
    void inTransaction(Runnable work);

    /** For reads that must agree with each other: all of them see the data as of one moment. */
    void inReadOnlyTransaction(Runnable work);
}
