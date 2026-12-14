package com.chessforhumans.api.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * Job topics. KafkaAdmin creates them at startup (the broker has auto-create turned off),
 * so a missing or unreachable broker shows up immediately instead of on the first import.
 * Each work topic has a dead-letter topic for poison messages.
 */
@Configuration
public class KafkaTopicsConfig {

    public static final String GAME_IMPORT_REQUESTED = "game-import.requested";
    public static final String GAME_ANALYSIS_REQUESTED = "game-analysis.requested";
    public static final String DLT_SUFFIX = ".dlt";

    private static final int PARTITIONS = 3;

    @Bean
    NewTopic gameImportRequested() {
        return TopicBuilder.name(GAME_IMPORT_REQUESTED).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    NewTopic gameImportRequestedDlt() {
        return TopicBuilder.name(GAME_IMPORT_REQUESTED + DLT_SUFFIX).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic gameAnalysisRequested() {
        return TopicBuilder.name(GAME_ANALYSIS_REQUESTED).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    NewTopic gameAnalysisRequestedDlt() {
        return TopicBuilder.name(GAME_ANALYSIS_REQUESTED + DLT_SUFFIX).partitions(1).replicas(1).build();
    }
}
