package com.aixpertsoft.jakartadata.core.events;

/** When a handler of entity events runs. */
public enum Phase {

    /**
     * Right after the write, in the transaction and the writing thread, with the entity: an exception goes up to the
     * DAO's caller and rolls the transaction back.
     */
    IN_TRANSACTION,

    /**
     * After the commit, in the committing thread, once per transaction with all its changes ({@link Committed}); never
     * after a rollback. An exception is logged: the change is committed already.
     */
    AFTER_COMMIT,

    /** As {@link #AFTER_COMMIT}, in the container's managed executor (another thread). */
    AFTER_COMMIT_ASYNC
}
