package org.ikigaidigital.application;

class InMemoryTransactionRunner implements TransactionRunner {
    private boolean active;

    @Override
    public void inTransaction(Runnable work) {
        active = true;
        try {
            work.run();
        } finally {
            active = false;
        }
    }

    void requireActive() {
        if (!active) {
            throw new IllegalStateException("No active transaction");
        }
    }
}
