package com.bundle.recommendation.dto;

import lombok.Data;

@Data
public class AssociationRuleDTO {
    private Long productAId;
    private String productAName;
    private Long productBId;
    private String productBName;
    private Double support;
    private Double confidence;
    private Double lift;
    private Integer coOccurrenceCount;
}
