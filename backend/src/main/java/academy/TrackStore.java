package academy;

import java.util.*;
import java.util.regex.Pattern;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.*;

/** Supplied helpers for the RD workflow. Learner rules stay in your own service code. */
@Repository
class TrackStore {
    private final JdbcTemplate db;
    TrackStore(JdbcTemplate db) { this.db = db; }
    static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    Map<String,Object> row(String sql, Object... params) {
        var rows=db.queryForList(sql,params);
        if (rows.isEmpty()) throw new Problem(404,"NOT_FOUND");
        return rows.get(0);
    }

    void check(boolean valid) { if(!valid) throw new Problem(400,"INVALID_INPUT"); }
    void blocked(String sql, Object... params) {
        if (!db.queryForList(sql,params).isEmpty()) throw new Problem(409,"DEPENDENT_RECORD");
    }
    static String name(String value, String field) {
        String v = value == null ? "" : value.strip();
        if (v.length() < 2 || v.length() > 100) throw Problem.field(field, "2 to 100 characters");
        return v;
    }

    @Transactional(propagation=Propagation.MANDATORY)
    void audit(Actor actor, String entity, long id, String action, int delta) {
        db.update("insert into events(actor_id,entity_type,entity_id,action,quantity_delta) values(?,?,?,?,?)",
                actor.id(),entity,id,action,delta);
    }

    /** Locks one request row and refuses anything that is no longer PENDING. Call it first in a decision. */
    @Transactional(propagation=Propagation.MANDATORY)
    Map<String,Object> lockOpen(long id) {
        var record=row("select * from requests where id=? for update",id);
        if(!"PENDING".equals(record.get("status"))) throw new Problem(409,"ALREADY_DECIDED");
        return record;
    }

    record Edit(String fullName, String email, Long departmentId) {}
    record Change(String name) {}
    void allowRead(Actor actor,long id) {
        if (actor.role().equals("employee")) throw new Problem(403,"FORBIDDEN");
    }
    void edit(long id, Edit e) {
        String fullName = name(e.fullName(), "fullName");
        String email = e.email() == null ? "" : e.email().strip().toLowerCase(Locale.ROOT);
        if (email.length() > 160 || !EMAIL.matcher(email).matches()) throw Problem.field("email", "valid email");
        if (e.departmentId() == null || db.queryForList("select id from departments where id=?",e.departmentId()).isEmpty())
            throw Problem.field("departmentId", "existing department");
        db.update("update employees set full_name=?,email=?,department_id=? where id=?",
            fullName,email,e.departmentId(),id);
    }
    void checkDeactivation(long id) {
        blocked("select id from requests where employee_id=? and status='PENDING'",id);
    }
    void change(long id,Map<String,Object> old,Change e) {
        db.update("update resources set name=? where id=?",name(e.name(),"name"),id);
    }

    /** Locks the resource row and returns its current available units. Use it to check stock before approving. */
    @Transactional(propagation=Propagation.MANDATORY)
    int lockStock(long resourceId) {
        return ((Number) row("select available from resources where id=? for update",resourceId).get("available")).intValue();
    }

    /**
     * Supplied stock writer • Deducts the request's units, marks it APPROVED and records one event.
     * It checks nothing: pass the row returned by lockOpen, after your role, eligibility and stock checks,
     * inside the same transaction.
     */
    @Transactional(propagation=Propagation.MANDATORY)
    void writeDecision(Map<String,Object> lockedRequest, Actor actor) {
        long id=((Number)lockedRequest.get("id")).longValue();
        int amount=((Number)lockedRequest.get("quantity")).intValue();
        db.update("update resources set available=available-? where id=?",amount,lockedRequest.get("resource_id"));
        db.update("update requests set status='APPROVED',decided_by=?,decided_at=utc_timestamp(6) where id=?",actor.id(),id);
        Faults.check("decision");
        audit(actor,"requests",id,"APPROVED",-amount);
    }

    /** Supplied decline action. */
    void other(long id,Actor actor,String reason) {
        String r = reason == null ? "" : reason.strip();
        if (r.length() < 3 || r.length() > 200) throw Problem.field("reason", "3 to 200 characters");
        lockOpen(id);
        db.update("update requests set status='REJECTED',decided_by=?,decided_at=utc_timestamp(6),reason=? where id=?",actor.id(),r,id);
    }
}
