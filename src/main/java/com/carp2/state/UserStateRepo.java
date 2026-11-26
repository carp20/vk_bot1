package com.carp2.state;

import com.carp2.db.WorkWithDB;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.sql.SQLException;
import java.util.Map;

public class UserStateRepo {

    /** Через сколько секунд неактивности состояние сбрасывается в IDLE. */
    public static final long TTL_SECONDS = 10 * 60;

    private final WorkWithDB db;
    private final ObjectMapper mapper = new ObjectMapper();

    public UserStateRepo(WorkWithDB db) {
        this.db = db;
    }

    public UserState get(long vkId) throws SQLException {
        String stepId = db.queryString(
                "SELECT step_id FROM user_states WHERE vkID = ?", "step_id", vkId);
        if (stepId == null) return UserState.idle();

        Long updatedAt = db.queryLong(
                "SELECT updated_at FROM user_states WHERE vkID = ?", "updated_at", vkId);
        long now = System.currentTimeMillis() / 1000;
        if (updatedAt != null && now - updatedAt > TTL_SECONDS) {
            clear(vkId);
            return UserState.idle();
        }

        String rawCtx = db.queryString(
                "SELECT context FROM user_states WHERE vkID = ?", "context", vkId);

        Map<String, Object> ctxMap = Map.of();
        if (rawCtx != null && !rawCtx.isBlank()) {
            try { ctxMap = mapper.readValue(rawCtx, Map.class); }
            catch (Exception ignored) { }
        }
        return new UserState(stepId, new UserContext(ctxMap));
    }

    public void set(long vkId, UserState state) throws SQLException {
        String json;
        try { json = mapper.writeValueAsString(state.context().asMap()); }
        catch (Exception e) { json = "{}"; }

        db.execute(
                "INSERT INTO user_states (vkID, step_id, context, updated_at) VALUES (?, ?, ?, ?) " +
                        "ON CONFLICT(vkID) DO UPDATE SET step_id = excluded.step_id, " +
                        "context = excluded.context, updated_at = excluded.updated_at",
                vkId, state.stepId(), json, System.currentTimeMillis() / 1000
        );
    }

    public void clear(long vkId) throws SQLException {
        db.execute("DELETE FROM user_states WHERE vkID = ?", vkId);
    }
}