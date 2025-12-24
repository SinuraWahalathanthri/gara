package lk.jiat.gara.config;

import org.glassfish.jersey.server.ResourceConfig;

public class AppConfig extends ResourceConfig {
    public AppConfig() {
        packages("lk.jiat.gara.controller");
        packages("lk.jiat.gara.middleware");
        register(org.glassfish.jersey.media.multipart.MultiPartFeature.class);
    }
}
