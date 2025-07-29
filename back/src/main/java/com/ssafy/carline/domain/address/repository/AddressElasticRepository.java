package com.ssafy.carline.domain.address.repository;

import com.ssafy.carline.domain.address.entity.AddressDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface AddressElasticRepository extends ElasticsearchRepository<AddressDocument, String> {
    List<AddressDocument> findByName(String name);
}
