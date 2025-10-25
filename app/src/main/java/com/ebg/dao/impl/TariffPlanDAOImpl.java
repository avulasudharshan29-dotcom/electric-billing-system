package com.ebg.dao.impl;

import com.ebg.dao.TariffPlanDAO;
import com.ebg.model.TariffPlan;
import com.ebg.util.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TariffPlanDAOImpl implements TariffPlanDAO {
    private final DataSource ds = DataSourceProvider.get();

    @Override
    public Optional<TariffPlan> findById(long id) {
        String sql = "SELECT * FROM tariff_plans WHERE id = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return Optional.of(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override
    public Optional<TariffPlan> findByName(String name) {
        String sql = "SELECT * FROM tariff_plans WHERE name = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return Optional.of(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override
    public List<TariffPlan> findAll(int limit, int offset) {
        String sql = "SELECT * FROM tariff_plans ORDER BY id LIMIT ? OFFSET ?";
        List<TariffPlan> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit); ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public long create(TariffPlan p) {
        String sql = "INSERT INTO tariff_plans (name, description, currency, fixed_charge, effective_from, effective_to, is_tou) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setString(3, p.getCurrency());
            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(p.getFixedCharge()));
            ps.setDate(5, java.sql.Date.valueOf(p.getEffectiveFrom()));
            if (p.getEffectiveTo() == null) ps.setNull(6, Types.DATE); else ps.setDate(6, java.sql.Date.valueOf(p.getEffectiveTo()));
            ps.setBoolean(7, p.isTou());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) { long id = keys.getLong(1); p.setId(id); return id; } }
            return -1L;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean update(TariffPlan p) {
        String sql = "UPDATE tariff_plans SET name=?, description=?, currency=?, fixed_charge=?, effective_from=?, effective_to=?, is_tou=? WHERE id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setString(3, p.getCurrency());
            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(p.getFixedCharge()));
            ps.setDate(5, java.sql.Date.valueOf(p.getEffectiveFrom()));
            if (p.getEffectiveTo() == null) ps.setNull(6, Types.DATE); else ps.setDate(6, java.sql.Date.valueOf(p.getEffectiveTo()));
            ps.setBoolean(7, p.isTou());
            ps.setLong(8, p.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM tariff_plans WHERE id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private static TariffPlan map(ResultSet rs) throws SQLException {
        TariffPlan p = new TariffPlan();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setCurrency(rs.getString("currency"));
        p.setFixedCharge(rs.getBigDecimal("fixed_charge").doubleValue());
        p.setEffectiveFrom(rs.getDate("effective_from").toLocalDate());
        Date to = rs.getDate("effective_to");
        p.setEffectiveTo(to == null ? null : to.toLocalDate());
        p.setTou(rs.getBoolean("is_tou"));
        return p;
    }
}


