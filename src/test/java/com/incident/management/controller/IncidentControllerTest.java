package com.incident.management.controller;

import com.incident.management.entity.Incident;
import com.incident.management.enums.Status;
import com.incident.management.exception.IncidentNotFoundException;
import com.incident.management.model.IncidentRequest;
import com.incident.management.repository.IncidentRepository;
import com.incident.management.service.IncidentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IncidentController.class)
@AutoConfigureMockMvc
@ImportAutoConfiguration(
        exclude = {
                DataSourceAutoConfiguration.class,
                HibernateJpaAutoConfiguration.class
        }
)
public class IncidentControllerTest {
    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    IncidentService service;

    @MockitoBean
    IncidentRepository repository;

    @BeforeEach
    void setUp() {
        when(repository.save(any(Incident.class))).thenAnswer(inv -> inv.getArgument(0));
        Incident stub = new Incident();
        stub.setId(UUID.randomUUID());
        when(service.create(any())).thenReturn(stub);
    }

    @Test
    void blankTitleReturns400() throws Exception{
        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"", "description":"500 errors on checkout","priority":"HIGH"}
                                """)
            ).andExpect(status().isBadRequest());

        verify(service, never()).create(any());
    }

    @Test
    void validIncidentReturns201() throws Exception{
        mockMvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {"title":"Payment failure", "description":"500 errors on checkout","priority":"HIGH"}
                                """)
        ).andExpect(status().isCreated());

        verify(service, atLeastOnce()).create(any());
    }

    @Test
    void priorityUrgentReturns400() throws Exception{
        mockMvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                            {"title":"Payment failure", "description":"500 errors on checkout","priority":"URGENT"}
                        """
                )
        ).andExpect(status().isBadRequest());

        verify(service, never()).create(any());
    }

    @Test
    void successfulGet200() throws Exception{
        Incident stub = new Incident();
        stub.setId(UUID.randomUUID());
        when(service.get(any())).thenReturn(stub);
        mockMvc.perform(get("/api/incidents/cc4ebb0c-17e6-450f-95b3-014c9c13a747")
        ).andExpect(status().isOk());
        verify(service,atLeastOnce()).get(any());
    }

    @Test
    void wrongIdGet404() throws Exception{
        when(service.get(any())).thenThrow(IncidentNotFoundException.class);
        mockMvc.perform(get("/api/incidents/aad333b3-de62-4516-a973-8bcc63b7e9d7")
        ).andExpect(status().isNotFound());
        verify(service,atLeastOnce()).get(any());
    }

    @Test
    void invalidId400() throws Exception{
        mockMvc.perform(get("/api/incidents/abc")
        ).andExpect(status().isBadRequest());
        verify(service,never()).get(any());
    }
}
