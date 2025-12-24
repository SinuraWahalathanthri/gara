package lk.jiat.gara;

import lk.jiat.gara.config.AppConfig;
import lk.jiat.gara.listener.ContextPathListener;
import lk.jiat.gara.provider.MailServiceProvider;
import lk.jiat.gara.util.HibernateUtil;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.glassfish.jersey.servlet.ServletContainer;

import java.io.File;

public class Main {

    private static final int SERVER_PORT = 8080;
    private static final String CONTEXT_PATH = "/gara";

    public static void main(String[] args) {
        try {
            HibernateUtil.getSessionFactory();
            Tomcat tomcat = new Tomcat();
            tomcat.setPort(SERVER_PORT);
            tomcat.getConnector();

            Context context = tomcat.addWebapp(CONTEXT_PATH, new File("src/main/webapp").getAbsolutePath());
            Tomcat.addServlet(context, "JerseyServlet", new ServletContainer(new AppConfig()));
            context.addServletMappingDecoded("/api/*", "JerseyServlet");

            context.addApplicationListener(ContextPathListener.class.getName());
            tomcat.start();

            printBanner();
            System.out.println("\u001B[32m✔ Server started successfully!\u001B[0m");
            System.out.println("\u001B[36m🌐 Running at: \u001B[4mhttp://localhost:" + SERVER_PORT + CONTEXT_PATH + "\u001B[0m");
            System.out.println("\u001B[90mPress CTRL+C to stop the server.\u001B[0m\n");

            tomcat.getServer().await();

        } catch (LifecycleException e) {
            System.err.println("\u001B[31m✖ Failed to start Tomcat Embedded Server:\u001B[0m " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private static void printBanner() {
        String banner = """

                \u001B[35m##########################################################
                #                                                        #
                #      ███████╗███╗   ███╗ █████╗ ██████╗ ████████╗      #
                #      ██╔════╝████╗ ████║██╔══██╗██╔══██╗╚══██╔══╝      #
                #      █████╗  ██╔████╔██║███████║██████╔╝   ██║         #
                #      ██╔══╝  ██║╚██╔╝██║██╔══██║██╔══██╗   ██║         #
                #      ███████╗██║ ╚═╝ ██║██║  ██║██║  ██║   ██║         #
                #      ╚══════╝╚═╝     ╚═╝╚═╝  ╚═╝╚═╝  ╚═╝   ╚═╝         #
                #                                                        #
                #            GARA JEWELRY CONSOLE INITIALIZED            #
                ##########################################################\u001B[0m
                """;
        System.out.println(banner);
    }
}
