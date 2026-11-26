package com.carp2.maintenance;

import com.carp2.db.WorkWithDB;

import java.sql.SQLException;

public class MaintenanceRepo {
    private final WorkWithDB db;

    public MaintenanceRepo(WorkWithDB db) { this.db = db; }

    public long save(MaintenanceRecord r) throws SQLException {
        return db.executeReturningId(
                "INSERT INTO maintenance_records " +
                        "(vkID, regulation_id, departure_at, return_at, travel_out_hours, travel_back_hours, " +
                        " total_travel_hours, work_hours, created_at) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                r.vkId(), r.regulationId(), r.departureAt(), r.returnAt(),
                r.travelOutHours(), r.travelBackHours(), r.totalTravelHours(),
                r.workHours(), r.createdAt()
        );
    }
}