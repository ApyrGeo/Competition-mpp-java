package comp.persistance.hibernate;

import comp.model.hibernate.User;
import comp.persistance.DB.ChallengeDBRepository;
import comp.persistance.UserRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserHRepository implements UserRepository {
    private static final Logger logger= LogManager.getLogger(UserHRepository.class);


    @Override
    public User findByUsernameAndPassword(String username, String password) {
        logger.traceEntry("Finding user with username {} and password {}", username, password);
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from User where username=?1 and password=?2", User.class)
                    .setParameter(1, username)
                    .setParameter(2, password)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public void add(User entity) {
        logger.traceEntry("Adding user with username {} and password {}", entity.getUsername(), entity.getPassword());
        HibernateUtils.getSessionFactory().inTransaction(session -> session.persist(entity));
    }

    @Override
    public void update(User entity) {
        logger.traceEntry("Updating user with username {} and password {}", entity.getUsername(), entity.getPassword());
        HibernateUtils.getSessionFactory().inTransaction(session -> session.merge(entity));
    }

    @Override
    public void remove(User entity) {
        logger.traceEntry("Removing user with username {} and password {}", entity.getUsername(), entity.getPassword());
        HibernateUtils.getSessionFactory().inTransaction(session -> session.remove(entity));
    }

    @Override
    public User getOne(Integer integer) {
        logger.traceEntry("Getting user with id {}", integer);
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createSelectionQuery("from User where id=?1", User.class)
                    .setParameter(1, integer)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public Iterable<User> getAll() {
        logger.traceEntry("Getting all users");
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from User ", User.class).getResultList();
        }
    }
}
