package com.test.task.useraggregatingservice.configuration.db;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "application.db")
public class DataSourcesProperties {
    private List<DataSourceConfig> dataSources;

    @Data
    public static class DataSourceConfig {
        private String name;
        private String url;
        private String user;
        private String password;
        private String table;
        private MappingUserFields mapping;

        @Data
        public static class MappingUserFields {
            private String id;
            private String username;
            private String name;
            private String surname;
        }
    }
}