package academy;

/** Supplied fixture builders for RD tests. Each returns the new row's id. Call LabData.reset() first. */
final class Fixtures {
    private final LabData lab;
    Fixtures(LabData lab) { this.lab = lab; }

    /** A PENDING request, inserted directly so workflow tests do not depend on your submit code. */
    long pendingRequest(String company, long employeeId, long resourceId, int quantity) {
        return lab.in(company, () -> {
            lab.db.update("insert into requests(employee_id,resource_id,quantity,purpose) values(?,?,?,?)",
                    employeeId, resourceId, quantity, "Fixture request");
            return lab.db.queryForObject("select max(id) from requests", Long.class);
        });
    }

    int available(String company, long resourceId) {
        return lab.count(company, "select available from resources where id=?", resourceId);
    }

    String status(String company, long requestId) {
        return lab.in(company, () -> lab.db.queryForObject("select status from requests where id=?", String.class, requestId));
    }
}
