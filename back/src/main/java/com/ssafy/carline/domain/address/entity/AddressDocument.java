package com.ssafy.carline.domain.address.entity;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "region-index")
public class AddressDocument {
    @org.springframework.data.annotation.Id
    private String id;

    @Field(type = FieldType.Text)
    private String fullAddress;

    @Field(type = FieldType.Keyword)
    private String unitLevel;

    @Field(type = FieldType.Text)
    private String unitName;
}

