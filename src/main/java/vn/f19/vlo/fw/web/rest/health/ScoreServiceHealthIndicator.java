package vn.f19.vlo.fw.web.rest.health;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Component
public class ScoreServiceHealthIndicator implements HealthIndicator {

    private final WebClient webClient;

    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);

    public ScoreServiceHealthIndicator(@Qualifier("scoreServiceClient") WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Health health() {
        try {
            String response = webClient
                    .get()
                    .uri("/actuator/health")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(REQUEST_TIMEOUT)
                    .block();

            return Health.up()
                    .build();
        } catch (Exception ex) {
            return Health.down()
                    .withException(ex)
                    .build();
        }
    }
}