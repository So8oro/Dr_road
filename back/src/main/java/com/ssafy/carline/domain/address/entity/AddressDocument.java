package com.ssafy.carline.domain.address.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@EqualsAndHashCode(of = {"id"})
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(indexName = "region-index")
public class AddressDocument {
    @Id
    private Long id;

    @Field(type = FieldType.Keyword)
    private String province;

    @Field(type = FieldType.Keyword)
    private String city;

    @Field(type = FieldType.Keyword)
    private String district;
}

