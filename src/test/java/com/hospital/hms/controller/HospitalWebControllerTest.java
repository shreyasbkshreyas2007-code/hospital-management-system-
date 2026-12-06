package com.hospital.hms.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HospitalWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rendersAllPrimaryViewsCleanly() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("patientCount", "doctorCount", "appointmentCount"));

        mockMvc.perform(get("/patients"))
                .andExpect(status().isOk())
                .andExpect(view().name("patients/list"));

        mockMvc.perform(get("/patients/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("patients/form"));

        mockMvc.perform(get("/doctors"))
                .andExpect(status().isOk())
                .andExpect(view().name("doctors/list"));

        mockMvc.perform(get("/appointments"))
                .andExpect(status().isOk())
                .andExpect(view().name("appointments/list"));

        mockMvc.perform(get("/appointments/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("appointments/form"));

        mockMvc.perform(get("/oop-demo"))
                .andExpect(status().isOk())
                .andExpect(view().name("oop-demo"));
    }

    @Test
    void registersPatientAndHandlesOopDemoPosts() throws Exception {
        mockMvc.perform(post("/patients")
                        .param("patientCode", "PAT-8801")
                        .param("fullName", "Riya Sen")
                        .param("dateOfBirth", LocalDate.of(1997, 3, 10).toString())
                        .param("gender", "FEMALE")
                        .param("phone", "+91-98111-77889")
                        .param("email", "riya.sen@example.org")
                        .param("address", "12 Riverwalk Road, Kolkata"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/patients"));

        mockMvc.perform(post("/oop-demo/resize")
                        .param("width", "400")
                        .param("height", "220"))
                .andExpect(status().isOk())
                .andExpect(view().name("oop-demo"))
                .andExpect(model().attributeExists("resizeSuccess"));

        mockMvc.perform(post("/oop-demo/status-parse")
                        .param("rawStatus", "INVALID"))
                .andExpect(status().isOk())
                .andExpect(view().name("oop-demo"))
                .andExpect(model().attributeExists("enumError"));
    }
}
