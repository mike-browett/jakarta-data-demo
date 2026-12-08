package com.aixpertsoft.jakartadata.core.events;

import com.aixpertsoft.jakartadata.core.events.EntityListeners.Kind;

import jakarta.annotation.Priority;
import jakarta.annotation.Resource;
import jakarta.enterprise.concurrent.ManagedExecutorService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.Startup;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.spi.Bean;
import jakarta.enterprise.inject.spi.BeanManager;
import jakarta.inject.Inject;
import jakarta.interceptor.Interceptor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.function.Consumer;

/**
 * At start-up, before the application's own start-up observers (the demo data writes entities): registers the
 * listeners of the deployment, both ways.
 * <ul>
 * <li>the methods annotated {@link Validate}, {@link OnCreated}, {@link OnModified}, {@link OnDeleted} of the
 *     deployment's container beans: they run on the bean (its contextual reference: injection and interceptors such as
 *     {@code @Transactional} work);
 * <li>every container bean that is a {@link ListenerRegistree}.
 * </ul>
 * Asynchronous handlers run in the container's default managed executor.
 */
@ApplicationScoped
public class EntityListenerStartup {

    @Inject
    @Any
    Instance<ListenerRegistree> registrees;

    @Inject
    BeanManager beans;

    @Resource
    ManagedExecutorService executor;

    void start(@Observes @Priority(Interceptor.Priority.LIBRARY_BEFORE) Startup startup) {
        EntityListeners listeners = EntityListeners.get();
        listeners.executor(executor);
        ClassLoader deployment = EntityListeners.class.getClassLoader();
        for (Bean<?> bean : beans.getBeans(Object.class, Any.Literal.INSTANCE)) {
            if (bean.getBeanClass().getClassLoader() == deployment) registerAnnotated(listeners, bean);
        }
        for (ListenerRegistree registree : registrees) {
            registree.register(listeners);
        }
    }

    private void registerAnnotated(EntityListeners listeners, Bean<?> bean) {
        for (Method method : bean.getBeanClass().getDeclaredMethods()) {
            Validate validate = method.getAnnotation(Validate.class);
            OnCreated created = method.getAnnotation(OnCreated.class);
            OnModified modified = method.getAnnotation(OnModified.class);
            OnDeleted deleted = method.getAnnotation(OnDeleted.class);
            if (validate == null && created == null && modified == null && deleted == null) continue;
            String name = bean.getBeanClass().getSimpleName() + "." + method.getName();
            Consumer<Object> action = invoker(bean, method, name);
            if (validate != null) {
                expect(method, name, Validation.class);
                listeners.add(name, validate.value(), Kind.VALIDATE, Phase.IN_TRANSACTION, validate.priority(), action);
            }
            if (created != null) {
                expect(method, name, created.phase() == Phase.IN_TRANSACTION ? EntityCreated.class : List.class);
                listeners.add(name, created.value(), Kind.CREATED, created.phase(), created.priority(), action);
            }
            if (modified != null) {
                expect(method, name, modified.phase() == Phase.IN_TRANSACTION ? EntityModified.class : List.class);
                listeners.add(name, modified.value(), Kind.MODIFIED, modified.phase(), modified.priority(), action);
            }
            if (deleted != null) {
                expect(method, name, deleted.phase() == Phase.IN_TRANSACTION ? EntityDeleted.class : List.class);
                listeners.add(name, deleted.value(), Kind.DELETED, deleted.phase(), deleted.priority(), action);
            }
        }
    }

    /** Calls the method on the bean's contextual reference (a static method: on nothing). */
    private Consumer<Object> invoker(Bean<?> bean, Method method, String name) {
        if (Modifier.isPrivate(method.getModifiers())) {
            throw new IllegalStateException("Entity listener " + name + " is private: the container cannot call it");
        }
        Object target = Modifier.isStatic(method.getModifiers()) ? null
                : beans.getReference(bean, bean.getBeanClass(), beans.createCreationalContext(bean));
        method.setAccessible(true);
        return argument -> {
            try {
                method.invoke(target, argument);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException r) throw r;
                if (e.getCause() instanceof Error err) throw err;
                throw new IllegalStateException(e.getCause());
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        };
    }

    private static void expect(Method method, String name, Class<?> parameter) {
        if (method.getParameterCount() != 1 || method.getParameterTypes()[0] != parameter) {
            throw new IllegalStateException("Entity listener " + name + " takes one " + parameter.getSimpleName());
        }
    }
}
