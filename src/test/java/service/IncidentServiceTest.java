package service;

import com.incident.management.entity.Incident;
import com.incident.management.enums.Priority;
import com.incident.management.enums.Status;
import com.incident.management.exception.IncidentNotFoundException;
import com.incident.management.model.IncidentRequest;
import com.incident.management.repository.IncidentRepository;
import com.incident.management.service.IncidentService;
import org.aspectj.weaver.loadtime.Options;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    IncidentRepository repository;

    @InjectMocks
    IncidentService service;

    @Test
    void shouldSetDefaultsOnCreate() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        IncidentRequest request = new IncidentRequest();
        request.setTitle("Payment failure");
        request.setDescription("Payment failure");
        request.setPriority(Priority.LOW);
        service.create(request);

        ArgumentCaptor<Incident> captor = ArgumentCaptor.forClass(Incident.class);
        verify(repository).save(captor.capture());

        Incident saved = captor.getValue();
        assertEquals(Status.OPEN, saved.getStatus());
        assertEquals("system", saved.getCreatedBy());
        assertNotNull(saved.getCreatedAt());
    }

    @Test
    void invalidIdSearch(){
        when(repository.findById(any())).thenReturn(Optional.empty());

        UUID id = UUID.randomUUID();

        assertThrows(
                IncidentNotFoundException.class,
                ()-> service.get(id)
        );
    }
}
