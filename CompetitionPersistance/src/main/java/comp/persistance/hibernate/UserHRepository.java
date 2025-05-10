package comp.persistance.hibernate;

import comp.model.hibernate.User;
import comp.persistance.UserRepository;

public class UserHRepository implements UserRepository {
    @Override
    public User findByUsernameAndPassword(String username, String password) {
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from User where username=?1 and password=?2", User.class)
                    .setParameter(1, username)
                    .setParameter(2, password)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public void add(User entity) {
        HibernateUtils.getSessionFactory().inTransaction(session -> session.persist(entity));
    }

    @Override
    public void update(User entity) {
        HibernateUtils.getSessionFactory().inTransaction(session -> session.merge(entity));
    }

    @Override
    public void remove(User entity) {
        HibernateUtils.getSessionFactory().inTransaction(session -> session.remove(entity));
    }

    @Override
    public User getOne(Integer integer) {
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createSelectionQuery("from User where id=?1", User.class)
                    .setParameter(1, integer)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public Iterable<User> getAll() {
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from User ", User.class).getResultList();
        }
    }
}
