package com.hospital.hms.dto;

/**
 * Result object for the Wrapper Classes &amp; Autoboxing/Unboxing OOP demonstration.
 */
public class WrapperDemoResult {

    private final Integer birthYear;
    private final Integer calculatedAge;
    private final Double baseFee;
    private final Double finalFee;
    private final String categoryLabel;

    public WrapperDemoResult(Integer birthYear,
                                 Integer calculatedAge,
                                 Double baseFee,
                                 Double finalFee,
                                 String categoryLabel) {
        this.birthYear = birthYear;
        this.calculatedAge = calculatedAge;
        this.baseFee = baseFee;
        this.finalFee = finalFee;
        this.categoryLabel = categoryLabel;
    }

    public Integer getBirthYear() {
        return birthYear;
    }

    public Integer getCalculatedAge() {
        return calculatedAge;
    }

    public Double getBaseFee() {
        return baseFee;
    }

    public Double getFinalFee() {
        return finalFee;
    }

    public String getCategoryLabel() {
        return categoryLabel;
    }
}
