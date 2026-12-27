package com.incident.management.controller;

import com.incident.management.entity.Incident;
import com.incident.management.enums.Priority;
import com.incident.management.enums.Status;
import com.incident.management.exception.InvalidStatusTransitionException;
import com.incident.management.model.*;
import com.incident.management.repository.IncidentRepository;
import com.incident.management.service.IncidentService;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatExceptionOfType;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@Testcontainers
@Transactional   // undoes each test's data
class IncidentIntegrationTest {
    @Container
    @ServiceConnection   // points Spring at this database
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    IncidentService service;
    @Autowired
    IncidentRepository repository;

    private void saveIncident(String title, Status status, String assignee, Instant updatedAt){
        Incident incident = new Incident();
        incident.setAssignee(assignee);
        incident.setTitle(title);
        incident.setDescription("testing");
        incident.setStatus(status);
        incident.setUpdatedAt(updatedAt);
        incident.setCreatedAt(Instant.now());
        incident.setCreatedBy("system");
        incident.setPriority(Priority.LOW);

        repository.saveAndFlush(incident);
    }

    public void createIncidents(){
        saveIncident("Cant login",Status.OPEN, "Ram", Instant.now());
        saveIncident("Cant logout",Status.CLOSED, "Ram", Instant.now());
        saveIncident("Cant logout",Status.CLOSED, "Sham", Instant.now());
        saveIncident("Cant login",Status.OPEN, "Sham", Instant.now());
        saveIncident("Payment API down",Status.RESOLVED, "Shree", Instant.now());
    }

    @ParameterizedTest
    @EnumSource(Status.class)
    public void createIncidentsTest(Status status){
        saveIncident("Cant login",status, "Ram", Instant.now());
        FilterOptions opts = new FilterOptions(0,5,status,null,null,null,null);
        PageResponse<IncidentSummary> incident = service.getFilteredIncidents(opts);
        Status savedStatus = incident.content().getFirst().status();
        assertThat(savedStatus).isEqualTo(status);
    }

    @Test
    public void filterOpenIncidents()throws Exception{
        createIncidents();
        FilterOptions opts = new FilterOptions(0,5,Status.OPEN,null,null,null,null);
        PageResponse<IncidentSummary> incidents = service.getFilteredIncidents(opts);
        List<Status> statuses = incidents.content().stream().map(IncidentSummary::status).toList();
        assertThat(statuses).containsOnly(Status.OPEN);
    }

    @Test
    public void filterByAssigneeAndStatus()throws Exception{
        createIncidents();
        FilterOptions opts = new FilterOptions(0,20,Status.OPEN,null,"Ram",null,null);
        PageResponse<IncidentSummary> incidents = service.getFilteredIncidents(opts);
        assertThat(incidents.totalItems()).isEqualTo(1);
        assertThat(incidents.content().getFirst().assignee()).isEqualTo("Ram");
       assertThat(incidents.content().getFirst().status()).isEqualTo(Status.OPEN);
    }

    @Test
    public void filterByTitle()throws Exception{
        createIncidents();
        FilterOptions opts = new FilterOptions(0,20,null,null,null,null,"payment");
        PageResponse<IncidentSummary> incidents = service.getFilteredIncidents(opts);
        assertThat(incidents.totalItems()).isEqualTo(1);
        assertThat(incidents.content().getFirst().title()).isEqualTo("Payment API down");
    }

    @Test
    public void paginationTest() {
        Instant time = Instant.now();
        saveIncident("Cant login",Status.OPEN, "Ram", time);
        saveIncident("Cant login",Status.OPEN, "Gopal", time);
        saveIncident("Cant login",Status.OPEN, "Shubhash", time);
        saveIncident("Cant login",Status.OPEN, "Goutami", time);
        saveIncident("Cant login",Status.OPEN, "Kareena", time);

        List<UUID> allIds = new ArrayList<>();
        int page = 0;
        PageResponse<IncidentSummary> result;
        do {
            FilterOptions options = new FilterOptions(page,2,null,null,null,null,null);
            result = service.getFilteredIncidents(options);
            result.content().forEach(r -> allIds.add(r.id()));
            page++;
        } while (page < result.totalPages());

        assertThat(allIds).hasSize(5);
        assertThat(allIds).doesNotHaveDuplicates();
    }

    @Test
    public void changeStatusResolvedToClosed(){
        Incident incident = new Incident();
        incident.setAssignee("Ram");
        incident.setTitle("Payment failure");
        incident.setDescription("testing");
        incident.setStatus(Status.RESOLVED);
        incident.setUpdatedAt(Instant.now());
        incident.setCreatedAt(Instant.now());
        incident.setCreatedBy("system");
        incident.setPriority(Priority.HIGH);

        Incident response = repository.saveAndFlush(incident);

        UpdateStatusRequest req = new UpdateStatusRequest(Status.CLOSED);
        assertThatExceptionOfType(InvalidStatusTransitionException.class)
                .isThrownBy(()->service.updateStatus(response.getId(),req));

        assertThat(response.getStatus()).isEqualTo(Status.RESOLVED);
    }

    @Test
    public void changeTitleTest(){
        Incident incident = new Incident();
        incident.setAssignee("Ram");
        incident.setTitle("Payment failure");
        incident.setDescription("testing");
        incident.setStatus(Status.RESOLVED);
        incident.setUpdatedAt(Instant.now());
        incident.setCreatedAt(Instant.now());
        incident.setCreatedBy("system");
        incident.setPriority(Priority.HIGH);

        Incident response = repository.saveAndFlush(incident);

        String originalTitle = incident.getTitle();

        EditIncidentRequest req = new EditIncidentRequest();
        req.setVersion(0L);
        req.setTitle("System failure");
        Incident editedIncident = service.editIncident(response.getId(), req);

        assertThat(editedIncident.getTitle()).isNotEqualTo(originalTitle);
        assertThat(editedIncident.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(editedIncident.getAssignee()).isEqualTo("Ram");
    }

    @Test
    public void changeAssigneeTest(){
        Incident incident = new Incident();
        incident.setAssignee("Ram");
        incident.setTitle("Payment failure");
        incident.setDescription("testing");
        incident.setStatus(Status.RESOLVED);
        incident.setUpdatedAt(Instant.now());
        incident.setCreatedAt(Instant.now());
        incident.setCreatedBy("system");
        incident.setPriority(Priority.HIGH);

        Incident response = repository.saveAndFlush(incident);

        EditIncidentRequest req = new EditIncidentRequest();
        req.setVersion(0L);
        req.setAssignee("");
        service.editIncident(response.getId(), req);

        assertThat(incident.getAssignee()).isNull();
    }
}

