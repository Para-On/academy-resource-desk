package academy;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** Checks the supplied (not learner) routes against the contract. Runs in CI with LAB_MYSQL=1. */
@EnabledIfEnvironmentVariable(named = "LAB_MYSQL", matches = "1")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SuppliedPathsTest {
    @LocalServerPort int port;
    @Autowired JdbcTemplate db;
    LabData lab;
    Fixtures fx;

    @BeforeEach void reset() { lab = new LabData(db); fx = new Fixtures(lab); lab.reset(); }

    @Test void supplyDeclineLeavesStockAndRejectsRepeat() throws Exception {
        long id = fx.pendingRequest("acacia", 11, 101, 2);
        var manager = new LabClient(port).as("acacia", 21);
        assertEquals(400, manager.post("/requests/" + id + "/reject", "{\"reason\":\" x \"}").status());
        var ok = manager.post("/requests/" + id + "/reject", "{\"reason\":\"No budget\"}");
        assertEquals(200, ok.status());
        assertTrue(ok.body().contains("\"status\":\"REJECTED\""), ok.body());
        assertEquals(3, fx.available("acacia", 101));
        assertEquals(409, manager.post("/requests/" + id + "/reject", "{\"reason\":\"No budget\"}").status());
    }

    @Test void roleIsCheckedBeforeTheBody() throws Exception {
        long id = fx.pendingRequest("acacia", 11, 101, 1);
        var employee = new LabClient(port).as("acacia", 11);
        assertEquals(403, employee.post("/requests/" + id + "/reject", "{not json").status());
    }

    @Test void editUsesTheContractEnvelope() throws Exception {
        var admin = new LabClient(port).as("acacia", 31);
        var tooLong = admin.put("/employees/12", "{\"fullName\":\"" + "B".repeat(101)
                + "\",\"email\":\"ben@example.test\",\"departmentId\":2}");
        assertEquals(400, tooLong.status());
        assertTrue(tooLong.body().contains("\"fullName\""), tooLong.body());
        assertEquals(400, admin.put("/employees/12", "{\"fullName\":\"Ben Lim\",\"email\":\"x@\",\"departmentId\":2}").status());
        var duplicate = admin.put("/employees/12", "{\"fullName\":\"Ben Lim\",\"email\":\" ANA@example.test \",\"departmentId\":2}");
        assertEquals(409, duplicate.status());
        assertTrue(duplicate.body().contains("DUPLICATE_EMAIL"), duplicate.body());
        var renamed = admin.put("/employees/12", "{\"fullName\":\" Ben Lim \",\"email\":\"ben@example.test\",\"departmentId\":2}");
        assertTrue(renamed.body().contains("\"fullName\":\"Ben Lim\""), renamed.body());
    }

    @Test void listsLookupsAndMissingRoutes() throws Exception {
        var employee = new LabClient(port).as("acacia", 11);
        var page = employee.get("/resources?size=1&page=1");
        assertEquals(200, page.status());
        assertTrue(page.body().contains("\"total\":3") && page.body().contains("\"size\":1"), page.body());
        assertEquals(400, employee.get("/resources?size=0").status());
        assertTrue(employee.get("/departments").body().contains("Operations"));
        assertEquals(404, employee.get("/resources/199").status());
        assertTrue(employee.get("/nope").body().contains("\"code\":\"NOT_FOUND\""));
    }
}
