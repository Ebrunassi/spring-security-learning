package study.com.configuration;

import io.getunleash.DefaultUnleash;
import io.getunleash.Unleash;
import io.getunleash.UnleashContextProvider;
import io.getunleash.util.UnleashConfig;
import io.getunleash.util.UnleashProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
@ConfigurationProperties(prefix = "io.getunleash")
class UnleashProps {
    private String appName;
    private String instanceId;
    private String environment;
    private String apiUrl;
    private String apiToken;

    public String getAppName() {
        return appName;
    }

    public String getInstanceId() {
        return instanceId;
    }

    public String getEnvironment() {
        return environment;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public String getApiToken() {
        return apiToken;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public void setInstanceId(String instanceId) {
        this.instanceId = instanceId;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public void setApiToken(String apiToken) {
        this.apiToken = apiToken;
    }
}

@Configuration
public class UnleashConfigSetup {

    /**
     * Prod token: *:production.bf5b4b46e7c0ae0705f6410ed41ed489a9e8abe789fe416d1cd3b995
     * @return
     */
    @Bean
    Unleash setup(UnleashProps p) {
        UnleashConfig config = UnleashConfig.builder()
                .appName(p.getAppName())
                .instanceId(p.getInstanceId())
                .environment(p.getEnvironment())
                .unleashAPI(p.getApiUrl())     // include /api
                .apiKey(p.getApiToken())       // Backend token
                .synchronousFetchOnInitialisation(true)
                .build();
                /*
                .appName("coupon-service")
                .instanceId("coupon-service")
                .unleashAPI("http://localhost:4242/api/")
                .apiKey("default:development.unleash-insecure-api-token")
                .synchronousFetchOnInitialisation(true)
                .build();
                 */

        Unleash unleash = new DefaultUnleash(config);
        return unleash;
    }
}
