package com.carp2.user;

import com.carp2.db.WorkWithDB;

import java.sql.SQLException;

public class UserRepo {
    private final WorkWithDB db;

    public UserRepo(WorkWithDB db) {
        this.db = db;
    }

    public void upsert(long vkId, String name) throws SQLException {
        db.execute(
                "INSERT INTO users (vkID, name) VALUES (?, ?) " +
                        "ON CONFLICT(vkID) DO UPDATE SET name = excluded.name",
                vkId, name
        );
    }

    public String getName(long vkId) throws SQLException {
        return db.queryString("SELECT name FROM users WHERE vkID = ?", "name", vkId);
    }
}