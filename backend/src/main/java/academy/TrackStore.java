package academy;

import java.util.*;
import java.time.*;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.*;

@Repository
class TrackStore {
    private final JdbcTemplate db;
    TrackStore(JdbcTemplate db) { this.db = db; }

    Map<String,Object> row(String sql, Object... params) {
        var rows=db.queryForList(sql,params);
        if (rows.isEmpty()) throw new Problem(404,"NOT_FOUND");
        return rows.get(0);
    }

    void check(boolean valid) { if(!valid) throw new Problem(400,"INVALID_INPUT"); }
    void blocked(String sql, Object... params) {
        if (!db.queryForList(sql,params).isEmpty()) throw new Problem(409,"DEPENDENT_RECORD");
    }

    @Transactional(propagation=Propagation.MANDATORY)
    void audit(Actor actor, String entity, long id, String action, int delta) {
        db.update("insert into events(actor_id,entity_type,entity_id,action,quantity_delta) values(?,?,?,?,?)",
                actor.id(),entity,id,action,delta);
    }

    @Transactional(propagation=Propagation.MANDATORY)
    Map<String,Object> lockOpen(long id) {
        var record=row("select * from requests where id=? for update",id);
        if(!"PENDING".equals(record.get("status"))) throw new Problem(409,"ALREADY_DECIDED");
        return record;
    }


    record Edit(String fullName, String email, long departmentId) {}
    record Change(String name) {}
    void allowRead(Actor actor,long id) {
        if (actor.role().equals("employee")) throw new Problem(403,"FORBIDDEN");
    }
    void edit(long id, Edit e) {
        check(e.fullName()!=null && e.fullName().strip().length()>=2 && e.email()!=null && e.email().contains("@"));
        check(!db.queryForList("select id from departments where id=?",e.departmentId()).isEmpty());
        db.update("update employees set full_name=?,email=?,department_id=? where id=?",
            e.fullName().strip(),e.email().strip().toLowerCase(Locale.ROOT),e.departmentId(),id);
    }
    void checkDeactivation(long id) {
        blocked("select id from requests where employee_id=? and status='PENDING'",id);
    }
    void change(long id,Map<String,Object> old,Change e) {
        check(e.name()!=null && e.name().strip().length()>=2);
        db.update("update resources set name=? where id=?",e.name().strip(),id);
    }
    @Transactional(propagation=Propagation.MANDATORY)
    void writeDecision(long id,Actor actor) {
        actor.require("manager");
        var request=lockOpen(id);
        int amount=((Number)request.get("quantity")).intValue();
        int count=db.update("update resources set available=available-? where id=? and available>=?",
            amount,request.get("resource_id"),amount);
        if (count!=1) throw new Problem(409,"INSUFFICIENT_STOCK");
        db.update("update requests set status='APPROVED',decided_by=?,decided_at=utc_timestamp(6) where id=?",actor.id(),id);
        audit(actor,"requests",id,"APPROVED",-amount);
    }
    void other(long id,Actor actor,String reason) {
        check(reason!=null && reason.strip().length()>=3 && reason.strip().length()<=200);
        lockOpen(id);
        db.update("update requests set status='REJECTED',decided_by=?,decided_at=utc_timestamp(6),reason=? where id=?",actor.id(),reason.strip(),id);
    }
}
