package org.ikigaidigital.application;

import org.ikigaidigital.application.port.TransactionRunner;

class InMemoryTransactionRunner implements TransactionRunner {
    private boolean active;
    private boolean readOnly;

    @Override
    public void inTransaction(Runnable work) {
        run(false, work);
    }

    @Override
    public void inReadOnlyTransaction(Runnable work) {
        run(true, work);
    }

    private void run(boolean onlyReads, Runnable work) {
        active = true;
        readOnly = onlyReads;
        try {
            work.run();
        } finally {
            active = false;
        }
    }

    void requireReadOnly() {
        require(true);
    }

    void requireReadWrite() {
        require(false);
    }

    private void require(boolean onlyReads) {
        if (!active || readOnly != onlyReads) {
            throw new IllegalStateException(onlyReads ? "Not in a read-only transaction" : "Not in a transaction");
        }
    }
}
