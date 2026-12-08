package com.aixpertsoft.hogwarts.rules;

import com.aixpertsoft.hogwarts.dao.WizardDao;
import com.aixpertsoft.hogwarts.entity.Wizard;
import com.aixpertsoft.jakartadata.core.events.Committed;
import com.aixpertsoft.jakartadata.core.events.OnCreated;
import com.aixpertsoft.jakartadata.core.events.Phase;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * A "welcome mail" to every new wizard (a log line here), once the creation has committed, in another thread:
 * registered by an annotation. The handler gets the keys of the wizards the transaction created, all at once, and
 * reads them again in a transaction of its own.
 */
@ApplicationScoped
public class WelcomeMail {

    private static final System.Logger LOG = System.getLogger(WelcomeMail.class.getName());

    @Inject
    WizardDao wizards;

    @OnCreated(value = Wizard.class, phase = Phase.AFTER_COMMIT_ASYNC)
    @Transactional
    void send(List<Committed<Wizard>> created) {
        String to = created.stream()
                .limit(3)
                .map(c -> wizards.byId(c.id()).map(w -> w.getName() + " (" + houseOf(w) + ")").orElse(c.id() + " (gone)"))
                .collect(Collectors.joining(", "));
        LOG.log(System.Logger.Level.INFO, "Welcome mail to {0} new wizard(s): {1}{2} (thread {3})", created.size(), to,
                created.size() > 3 ? ", ..." : "", Thread.currentThread().getName());
    }

    /** Lazy: loaded here, in the handler's transaction. */
    private static String houseOf(Wizard w) {
        return w.getHouse() == null ? "no house" : w.getHouse().getName();
    }
}
