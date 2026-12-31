package org.springframework.samples.petclinic.conf;

import java.net.InetSocketAddress;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.cassandra.autoconfigure.CassandraConnectionDetails;
import org.springframework.boot.cassandra.autoconfigure.CassandraProperties;
import org.springframework.boot.cassandra.autoconfigure.CqlSessionBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.CqlSessionBuilder;

/**
 * Customizes Spring Boot's auto-configured Cassandra {@link CqlSession}:
 * <ul>
 *   <li>In local/container environments, ensures the configured keyspace exists before the
 *       application session binds to it (working seamlessly with Docker Compose and Testcontainers
 *       {@code @ServiceConnection}).</li>
 *   <li>When {@code petclinic.astra.enable=true}, configures the DataStax Astra Secure Connect
 *       Bundle on the {@link CqlSessionBuilder}.</li>
 * </ul>
 */
@Configuration
public class CassandraConfig {

	private static final Logger LOGGER = LoggerFactory.getLogger(CassandraConfig.class);

	@Bean
	@ConditionalOnExpression("${petclinic.cassandra.create-keyspace:true} && !${petclinic.astra.enable:false}")
	CqlSessionBuilderCustomizer localKeyspaceCreator(
			CassandraConnectionDetails connectionDetails,
			CassandraProperties properties,
			@Value("${petclinic.cassandra.local-keyspace.cql:}") String customKeyspaceCql) {
		return sessionBuilder -> {
			String keyspaceName = properties.getKeyspaceName();
			if (!StringUtils.hasText(keyspaceName)) {
				return;
			}
			CqlSessionBuilder bootstrapBuilder = CqlSession.builder();
			for (CassandraConnectionDetails.Node node : connectionDetails.getContactPoints()) {
				bootstrapBuilder.addContactPoint(InetSocketAddress.createUnresolved(node.host(), node.port()));
			}
			if (StringUtils.hasText(connectionDetails.getLocalDatacenter())) {
				bootstrapBuilder.withLocalDatacenter(connectionDetails.getLocalDatacenter());
			}
			if (StringUtils.hasText(connectionDetails.getUsername()) && connectionDetails.getPassword() != null) {
				bootstrapBuilder.withAuthCredentials(connectionDetails.getUsername(), connectionDetails.getPassword());
			}
			String cql = StringUtils.hasText(customKeyspaceCql)
					? customKeyspaceCql
					: "CREATE KEYSPACE IF NOT EXISTS " + keyspaceName
							+ " WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1}";
			LOGGER.info("Ensuring Cassandra keyspace '{}' exists", keyspaceName);
			try (CqlSession bootstrapSession = bootstrapBuilder.build()) {
				bootstrapSession.execute(cql);
			}
		};
	}

	@Bean
	@ConditionalOnProperty(name = "petclinic.astra.enable", havingValue = "true")
	CqlSessionBuilderCustomizer astraSessionCustomizer(
			@Value("${petclinic.astra.secure-connect-bundle}") String bundlePath,
			@Value("${petclinic.astra.username}") String username,
			@Value("${petclinic.astra.password}") String password) {
		return sessionBuilder -> {
			LOGGER.info("Configuring Cassandra CqlSession for DataStax Astra DB");
			sessionBuilder
					.withCloudSecureConnectBundle(Path.of(bundlePath))
					.withAuthCredentials(username, password);
		};
	}

}
