package vn.f19.vlo.fw.web.rest.health;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.DescribeClusterResult;
import org.apache.kafka.clients.admin.KafkaAdminClient;
import org.apache.kafka.common.KafkaFuture;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
public class KafkaHealthIndicator implements HealthIndicator {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Override
    public Health health() {
        try {
            Properties props = new Properties();
            props.put("bootstrap.servers", bootstrapServers);
            props.put("client.id", "kafka-health-check");
            try (AdminClient adminClient = KafkaAdminClient.create(props)) {
                DescribeClusterResult result = adminClient.describeCluster();
                KafkaFuture<String> clusterId = result.clusterId();
                clusterId.get(); // block and check
                return Health.up().build();
            }
        } catch (Exception e) {
            return Health.down(e).withDetail("kafka", "Not reachable").build();
        }
    }
}