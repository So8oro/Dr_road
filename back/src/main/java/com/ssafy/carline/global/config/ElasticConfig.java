package com.ssafy.carline.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;

@Configuration
@EnableElasticsearchRepositories(basePackages = "com.ssafy.carline.domain.address.repository")
public class ElasticConfig {
}
