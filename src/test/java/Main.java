import lk.jiat.gara.bootstrap.StatusSeeder;
import lk.jiat.gara.util.HibernateUtil;

public class Main {
    public static void main(String[] args) {
        HibernateUtil.getSessionFactory(); // initializes Hibernate
//        StatusSeeder.seed();               // seeds status table
//        System.out.println("🚀 Application initialized");

    }
}
