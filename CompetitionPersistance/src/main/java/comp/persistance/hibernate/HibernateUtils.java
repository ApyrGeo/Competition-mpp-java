package comp.persistance.hibernate;

import org.hibernate.SessionFactory;

public class HibernateUtils {

    private static SessionFactory sessionFactory;

    public static SessionFactory getSessionFactory() {
        if ((sessionFactory == null) || (sessionFactory.isClosed()))
            sessionFactory = createNewSessionFactory();
        return sessionFactory;
    }
    private static SessionFactory createNewSessionFactory() {
        sessionFactory = new org.hibernate.cfg.Configuration()
                .addAnnotatedClass(comp.model.hibernate.User.class)
                .addAnnotatedClass(comp.model.hibernate.Kid.class)
                .buildSessionFactory();
        return sessionFactory;
    }
    public static void closeSessionFactory() {
        if (sessionFactory != null)
            sessionFactory.close();
    }
}
