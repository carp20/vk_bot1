package com.carp2.maintenance;

import com.carp2.db.WorkWithDB;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RegulationRepo {
    private final WorkWithDB db;

    public RegulationRepo(WorkWithDB db) { this.db = db; }

    public List<Regulation> findAll() throws SQLException {
        List<Map<String, Object>> rows = db.queryAll(
                "SELECT id, code, title, standard_hours FROM regulations ORDER BY id");
        List<Regulation> out = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            out.add(new Regulation(
                    ((Number) r.get("id")).longValue(),
                    (String) r.get("code"),
                    (String) r.get("title"),
                    ((Number) r.get("standard_hours")).doubleValue()
            ));
        }
        return out;
    }

    public Regulation findById(long id) throws SQLException {
        List<Map<String, Object>> rows = db.queryAll(
                "SELECT id, code, title, standard_hours FROM regulations WHERE id = ?", id);
        if (rows.isEmpty()) return null;
        Map<String, Object> r = rows.get(0);
        return new Regulation(
                ((Number) r.get("id")).longValue(),
                (String) r.get("code"),
                (String) r.get("title"),
                ((Number) r.get("standard_hours")).doubleValue()
        );
    }
}