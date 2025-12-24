package lk.jiat.gara.bootstrap;

import lk.jiat.gara.entity.Status;
import lk.jiat.gara.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class StatusSeeder {

    public static void seed() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        try {
            for (Status.Type type : Status.Type.values()) {

                Status existing = session
                        .createNamedQuery("Status.findByValue", Status.class)
                        .setParameter("value", type.name())
                        .getSingleResultOrNull();

                if (existing == null) {
                    Status status = new Status();
                    status.setValue(type.name());
                    session.persist(status);
                }
            }

            tx.commit();
            System.out.println("✅ Status table seeded successfully");

        } catch (Exception e) {
            tx.rollback();
            e.printStackTrace();
        } finally {
            session.close();
        }
    }
}
