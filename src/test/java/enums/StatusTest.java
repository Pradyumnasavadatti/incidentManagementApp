package enums;

import com.incident.management.enums.Status;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class StatusTest {
    @Test
    void moveStatusTest(){
        assertTrue(Status.OPEN.canMoveTo(Status.CLOSED));
        assertTrue(Status.OPEN.canMoveTo(Status.RESOLVED));
        assertFalse(Status.OPEN.canMoveTo(Status.OPEN));
        assertTrue(Status.CLOSED.canMoveTo(Status.OPEN));
        assertFalse(Status.CLOSED.canMoveTo(Status.RESOLVED));
        assertFalse(Status.CLOSED.canMoveTo(Status.CLOSED));
        assertTrue(Status.RESOLVED.canMoveTo(Status.OPEN));
        assertFalse(Status.RESOLVED.canMoveTo(Status.RESOLVED));
        assertFalse(Status.RESOLVED.canMoveTo(Status.CLOSED));
    }
}
