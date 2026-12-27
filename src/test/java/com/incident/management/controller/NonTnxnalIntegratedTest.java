package com.incident.management.controller;

import com.incident.management.entity.Incident;
import com.incident.management.enums.Priority;
import com.incident.management.enums.Status;
import com.incident.management.exception.InvalidStatusTransitionException;
import com.incident.management.model.EditIncidentRequest;
import com.incident.management.model.UpdateStatusRequest;
import com.incident.management.repository.IncidentRepository;
import com.incident.management.service.IncidentService;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatExceptionOfType;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Testcontainers
public class NonTnxnalIntegratedTest {
    @Container
    @ServiceConnection   // points Spring at this database
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    IncidentService service;
    @Autowired
    IncidentRepository repository;
    @Autowired
    private EntityManager entityManager;

    @Test
    public void concurrentUpdateOnStaleVersionShouldFail() {
        // Arrange: seed a row
        Incident incident = new Incident();
        incident.setAssignee("Ram");
        incident.setTitle("Payment failure");
        incident.setDescription("testing");
        incident.setStatus(Status.OPEN);
        incident.setUpdatedAt(Instant.now());
        incident.setCreatedAt(Instant.now());
        incident.setCreatedBy("system");
        incident.setPriority(Priority.HIGH);
        incident = repository.saveAndFlush(incident);
        UUID id = incident.getId();

        // Two "engineers" each load their own copy
        Incident engineerA = repository.findById(id).orElseThrow();
        entityManager.clear();                       // ← forces a fresh instance
        Incident engineerB = repository.findById(id).orElseThrow();

        // Engineer A saves first
        engineerA.setStatus(Status.CLOSED);
        repository.saveAndFlush(engineerA);          // version 0 → 1 in DB

        // Engineer B tries to save with the stale version
        engineerB.setStatus(Status.RESOLVED);
        assertThatExceptionOfType(ObjectOptimisticLockingFailureException.class)
                .isThrownBy(() -> repository.saveAndFlush(engineerB));

        // First save survived
        entityManager.clear();
        Incident inDb = repository.findById(id).orElseThrow();
        assertEquals(Status.CLOSED, inDb.getStatus());
    }
    @Test
    public void oldVersionTest(){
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
        Incident response2 = service.editIncident(response.getId(), req);

        entityManager.clear();

        req.setTitle("New title");
        assertThatThrownBy(()->service.editIncident(response.getId(), req)).isInstanceOf(ObjectOptimisticLockingFailureException.class);
        assertThat(response2.getTitle()).isEqualTo("Payment failure");
    }
}
