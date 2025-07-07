package vn.f19.vlo.app.client.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class WebClientConfig {

    @Value("${app.services.otp-service.url}")
    private String otpServiceUrl;

    @Value("${app.services.score-service.url}")
    private String scoreServiceUrl;

    @Value("${app.services.ory-service.url}")
    private String oryServiceUrl;

    @Value("${app.services.ory-service-private.url}")
    private String oryPrivateServiceUrl;

    private HttpClient createHttpClient() {
        return HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                .responseTimeout(Duration.ofMillis(5000))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(5000, TimeUnit.MILLISECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(5000, TimeUnit.MILLISECONDS)));
    }

    @Bean
    @Primary
    public WebClient webClient() {
        return WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(createHttpClient()))
                .build();
    }

    @Bean("otpServiceClient")
    public WebClient otpServiceClient() {
        return WebClient.builder()
                .baseUrl(otpServiceUrl)
                .clientConnector(new ReactorClientHttpConnector(createHttpClient()))
                .build();
    }

    @Bean("scoreServiceClient")
    public WebClient scoreServiceClient() {
        return WebClient.builder()
                .baseUrl(scoreServiceUrl)
                .clientConnector(new ReactorClientHttpConnector(createHttpClient()))
                .build();
    }

    @Bean("oryServiceClient")
    public WebClient oryServiceClient() {
        return WebClient.builder()
                .baseUrl(oryServiceUrl)
                .clientConnector(new ReactorClientHttpConnector(createHttpClient()))
                .build();
    }

    @Bean("oryPrivateClient")
    public WebClient oryPrivateServiceClient() {
        return WebClient.builder()
                .baseUrl(oryPrivateServiceUrl)
                .clientConnector(new ReactorClientHttpConnector(createHttpClient()))
                .build();
    }
}