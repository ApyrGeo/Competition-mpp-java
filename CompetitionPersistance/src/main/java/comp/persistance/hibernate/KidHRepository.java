package comp.persistance.hibernate;

import comp.model.hibernate.Kid;
import comp.persistance.KidRepository;


public class KidHRepository implements KidRepository {
    @Override
    public void add(Kid entity) {
        HibernateUtils.getSessionFactory().inTransaction(session -> session.persist(entity));
    }

    @Override
    public void update(Kid entity) {
        HibernateUtils.getSessionFactory().inTransaction(session -> session.merge(entity));
    }

    @Override
    public void remove(Kid entity) {
        HibernateUtils.getSessionFactory().inTransaction(session -> session.remove(entity));
    }

    @Override
    public Kid getOne(Integer integer) {
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createSelectionQuery("from Kid where id=:idK ", Kid.class)
                    .setParameter("idK", integer)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public Iterable<Kid> getAll(){
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Kid ", Kid.class).getResultList();
        }
    }


    @Override
    public Kid findKidByName(String name) {
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Kid where name=?1", Kid.class)
                    .setParameter(1, name)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public Kid findKidByNameAndCNP(String name, String CNP) {
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Kid where name=?1 and CNP=?2", Kid.class)
                    .setParameter(1, name)
                    .setParameter(2, CNP)
                    .getSingleResultOrNull();
        }
    }
}
