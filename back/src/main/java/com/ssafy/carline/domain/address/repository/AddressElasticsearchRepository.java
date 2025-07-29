package com.ssafy.carline.domain.address.repository;

import com.ssafy.carline.domain.address.entity.AddressDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface AddressElasticsearchRepository extends ElasticsearchRepository<AddressDocument, String> {
    List<AddressDocument> findByProvinceContaining(String province);
    List<AddressDocument> findByCityContaining(String city);
    List<AddressDocument> findByDistrictContaining(String district);
}
