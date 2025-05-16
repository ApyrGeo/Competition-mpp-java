package comp.persistance.hibernate;

import comp.model.hibernate.Kid;
import comp.persistance.DB.ChallengeDBRepository;
import comp.persistance.KidRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class KidHRepository implements KidRepository {
    private static final Logger logger= LogManager.getLogger(KidHRepository.class);

    @Override
    public void add(Kid entity) {
        logger.traceEntry("Adding kid with name {} and CNP {}", entity.getName(), entity.getCNP());
        HibernateUtils.getSessionFactory().inTransaction(session -> session.persist(entity));
    }

    @Override
    public void update(Kid entity) {
        logger.traceEntry("Updating kid with name {} and CNP {}", entity.getName(), entity.getCNP());
        HibernateUtils.getSessionFactory().inTransaction(session -> session.merge(entity));
    }

    @Override
    public void remove(Kid entity) {
        logger.traceEntry("Removing kid with name {} and CNP {}", entity.getName(), entity.getCNP());
        HibernateUtils.getSessionFactory().inTransaction(session -> session.remove(entity));
    }

    @Override
    public Kid getOne(Integer integer) {
        logger.traceEntry("Getting kid with id {}", integer);
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createSelectionQuery("from Kid where id=:idK ", Kid.class)
                    .setParameter("idK", integer)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public Iterable<Kid> getAll(){
        logger.traceEntry("Getting all kids");
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Kid ", Kid.class).getResultList();
        }
    }


    @Override
    public Kid findKidByName(String name) {
        logger.traceEntry("Finding kid with name {}", name);
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Kid where name=?1", Kid.class)
                    .setParameter(1, name)
                    .getSingleResultOrNull();
        }
    }

    @Override
    public Kid findKidByNameAndCNP(String name, String CNP) {
        logger.traceEntry("Finding kid with name {} and CNP {}", name, CNP);
        try (var session = HibernateUtils.getSessionFactory().openSession()) {
            return session.createQuery("from Kid where name=?1 and CNP=?2", Kid.class)
                    .setParameter(1, name)
                    .setParameter(2, CNP)
                    .getSingleResultOrNull();
        }
    }
}
