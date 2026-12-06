package com.hospital.hms.service;

import com.hospital.hms.dto.WrapperDemoResult;
import com.hospital.hms.model.ClinicNoticePanel;
import com.hospital.hms.model.Person;

import java.util.List;

public interface OopDemoService {

    List<Person> getPolymorphicDirectory();

    ClinicNoticePanel getCurrentPanel();

    ClinicNoticePanel resizePanel(String widthInput, String heightInput);

    WrapperDemoResult calculateAgeAndConsultationFee(String birthYearInput, String baseFeeInput);

    String verifyEnumStatusParsing(String rawStatus);
}
