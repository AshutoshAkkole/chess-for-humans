package com.chessforhumans.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.chessforhumans.api.config.KafkaTopicsConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Set;
import org.apache.kafka.clients.admin.AdminClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaAdmin;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class ApplicationIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    KafkaAdmin kafkaAdmin;

    @Test
    void healthIsUpWithDatabaseAndRedis() throws Exception {
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/actuator/health")).build(),
                HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("\"status\":\"UP\"").contains("\"db\"").contains("\"redis\"");
    }

    @Test
    void flywayCreatedTheImportSchema() {
        List<String> tables = jdbc.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'", String.class);

        assertThat(tables).contains("player_account", "game", "import_job", "flyway_schema_history");
    }

    @Test
    void sameProviderGameCannotBeStoredTwice() {
        String insert = """
                INSERT INTO game (provider, provider_game_id, white_username, black_username, result, pgn, played_at)
                VALUES ('LICHESS', 'dupcheck1', 'alice', 'bob', '1-0', '1. e4 e5 *', now())
                """;
        jdbc.update(insert);

        assertThatThrownBy(() -> jdbc.update(insert)).isInstanceOf(DataIntegrityViolationException.class);
        assertThat(jdbc.update(insert + " ON CONFLICT (provider, provider_game_id) DO NOTHING")).isZero();
    }

    @Test
    void jobTopicsAndDeadLetterTopicsExist() throws Exception {
        try (AdminClient admin = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            Set<String> topics = admin.listTopics().names().get();

            assertThat(topics).contains(
                    KafkaTopicsConfig.GAME_IMPORT_REQUESTED,
                    KafkaTopicsConfig.GAME_IMPORT_REQUESTED + KafkaTopicsConfig.DLT_SUFFIX,
                    KafkaTopicsConfig.GAME_ANALYSIS_REQUESTED,
                    KafkaTopicsConfig.GAME_ANALYSIS_REQUESTED + KafkaTopicsConfig.DLT_SUFFIX);
        }
    }
}
