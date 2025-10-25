package com.ebg.dao.impl;

import com.ebg.dao.ConsumptionReadingDAO;
import com.ebg.model.ConsumptionReading;
import com.ebg.util.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ConsumptionReadingDAOImpl implements ConsumptionReadingDAO {
    private final DataSource ds = DataSourceProvider.get();

    @Override
    public List<ConsumptionReading> findByCustomerAndRange(long customerId, LocalDate fromMonthInclusive, LocalDate toMonthExclusive) {
        String sql = "SELECT * FROM consumption_readings WHERE customer_id = ? AND reading_month >= ? AND reading_month < ? ORDER BY reading_month";
        List<ConsumptionReading> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.setDate(2, Date.valueOf(fromMonthInclusive));
            ps.setDate(3, Date.valueOf(toMonthExclusive));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public long insertMonthly(long customerId, LocalDate readingMonth, double kwh, Long touWindowId) {
        String sql = "INSERT INTO consumption_readings (customer_id, reading_month, kwh, tou_window_id) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE kwh = VALUES(kwh), tou_window_id = VALUES(tou_window_id)";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, customerId);
            ps.setDate(2, Date.valueOf(readingMonth));
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(kwh));
            if (touWindowId == null) ps.setNull(4, Types.BIGINT); else ps.setLong(4, touWindowId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return -1L; // updated existing
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private static ConsumptionReading map(ResultSet rs) throws SQLException {
        ConsumptionReading r = new ConsumptionReading();
        r.setId(rs.getLong("id"));
        r.setCustomerId(rs.getLong("customer_id"));
        r.setReadingMonth(rs.getDate("reading_month").toLocalDate());
        r.setKwh(rs.getBigDecimal("kwh").doubleValue());
        long tw = rs.getLong("tou_window_id");
        r.setTouWindowId(rs.wasNull() ? null : tw);
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toInstant());
        return r;
    }
}


