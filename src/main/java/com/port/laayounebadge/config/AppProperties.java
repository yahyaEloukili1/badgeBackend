package com.port.laayounebadge.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Upload upload = new Upload();

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private int expirationDays;
    }

    @Getter
    @Setter
    public static class Upload {
        private String photoDir;
        private String qrcodeDir;
    }
}
