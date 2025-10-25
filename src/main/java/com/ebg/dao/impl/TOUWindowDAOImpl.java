package com.ebg.dao.impl;

import com.ebg.dao.TOUWindowDAO;
import com.ebg.model.TOUWindow;
import com.ebg.util.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TOUWindowDAOImpl implements TOUWindowDAO {
    private final DataSource ds = DataSourceProvider.get();

    @Override
    public List<TOUWindow> findByPlanId(long planId) {
        String sql = "SELECT * FROM tou_windows WHERE tariff_plan_id = ?";
        List<TOUWindow> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public long create(TOUWindow w) {
        String sql = "INSERT INTO tou_windows (tariff_plan_id, name, start_time, end_time, rate_multiplier) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, w.getTariffPlanId());
            ps.setString(2, w.getName());
            ps.setTime(3, java.sql.Time.valueOf(w.getStartTime()));
            ps.setTime(4, java.sql.Time.valueOf(w.getEndTime()));
            ps.setBigDecimal(5, java.math.BigDecimal.valueOf(w.getRateMultiplier()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) { long id = keys.getLong(1); w.setId(id); return id; } }
            return -1L;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean update(TOUWindow w) {
        String sql = "UPDATE tou_windows SET name=?, start_time=?, end_time=?, rate_multiplier=? WHERE id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, w.getName());
            ps.setTime(2, java.sql.Time.valueOf(w.getStartTime()));
            ps.setTime(3, java.sql.Time.valueOf(w.getEndTime()));
            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(w.getRateMultiplier()));
            ps.setLong(5, w.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM tou_windows WHERE id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private static TOUWindow map(ResultSet rs) throws SQLException {
        TOUWindow w = new TOUWindow();
        w.setId(rs.getLong("id"));
        w.setTariffPlanId(rs.getLong("tariff_plan_id"));
        w.setName(rs.getString("name"));
        w.setStartTime(rs.getTime("start_time").toLocalTime());
        w.setEndTime(rs.getTime("end_time").toLocalTime());
        w.setRateMultiplier(rs.getBigDecimal("rate_multiplier").doubleValue());
        return w;
    }
}


