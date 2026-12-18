package academy;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Prepared race, rollback and role checks for POST /api/requests/{id}/approve.
 * They fail on the starter by design. Remove each @Disabled when its ticket says so, run them, and explain the result.
 */
@EnabledIfEnvironmentVariable(named = "LAB_MYSQL", matches = "1")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DecisionChecksTest {
    @LocalServerPort int port;
    @Autowired JdbcTemplate db;
    LabData lab;
    Fixtures fx;

    @BeforeEach void reset() { lab = new LabData(db); fx = new Fixtures(lab); lab.reset(); }
    @AfterEach void disarm() { Faults.disarm(); }

    @Disabled("T20: remove after your approve action works")
    @Test void twoManagersApproveAtOnceAndStockIsDeductedOnce() throws Exception {
        long ana = fx.pendingRequest("acacia", 11, 101, 2);
        long ben = fx.pendingRequest("acacia", 12, 101, 2);
        var first = new LabClient(port).as("acacia", 21);
        var second = new LabClient(port).as("acacia", 21);
        var replies = TwoClients.race(() -> first.post("/requests/" + ana + "/approve", null),
                () -> second.post("/requests/" + ben + "/approve", null));
        var codes = new TreeSet<Integer>();
        replies.forEach(r -> codes.add(r.status()));
        assertEquals(Set.of(200, 409), codes, replies.toString());
        assertTrue(replies.stream().anyMatch(r -> r.body().contains("INSUFFICIENT_STOCK")), replies.toString());
        assertEquals(1, fx.available("acacia", 101));
        assertEquals(1, lab.count("acacia", "select count(*) from events where action='APPROVED'"));
        assertEquals(8, fx.available("bamboo", 101));
    }

    @Disabled("T20: remove after your approve action works")
    @Test void aFailureBeforeCommitChangesNothing() throws Exception {
        long id = fx.pendingRequest("acacia", 11, 101, 2);
        Faults.arm("decision");
        var reply = new LabClient(port).as("acacia", 21).post("/requests/" + id + "/approve", null);
        assertEquals(500, reply.status(), reply.body());
        assertEquals(3, fx.available("acacia", 101));
        assertEquals("PENDING", fx.status("acacia", id));
        assertEquals(0, lab.count("acacia", "select count(*) from events"));
    }

    @Disabled("T23: remove after you add the server role check")
    @ParameterizedTest(name = "actor {0} cannot approve")
    @ValueSource(ints = {11, 12, 31, 41})
    void onlyTheManagerApproves(int actor) throws Exception {
        long id = fx.pendingRequest("acacia", 11, 101, 2);
        assertEquals(403, new LabClient(port).as("acacia", actor).post("/requests/" + id + "/approve", null).status());
        assertEquals(401, new LabClient(port).post("/requests/" + id + "/approve", null).status());
        assertEquals("PENDING", fx.status("acacia", id));
        assertEquals(3, fx.available("acacia", 101));
        assertEquals(0, lab.count("acacia", "select count(*) from events"));
    }
}
