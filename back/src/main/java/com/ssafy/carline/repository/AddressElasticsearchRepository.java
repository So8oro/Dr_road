package com.ssafy.carline.repository;

import com.ssafy.carline.entity.AddressDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface AddressElasticsearchRepository extends ElasticsearchRepository<AddressDocument, Long> {
    List<AddressDocument> findByProvinceContaining(String province);
    List<AddressDocument> findByCityContaining(String city);
    List<AddressDocument> findByDistrictContaining(String district);
}
