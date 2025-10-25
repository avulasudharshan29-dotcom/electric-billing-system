package com.ebg.dao.impl;

import com.ebg.dao.TariffSlabDAO;
import com.ebg.model.TariffSlab;
import com.ebg.util.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TariffSlabDAOImpl implements TariffSlabDAO {
    private final DataSource ds = DataSourceProvider.get();

    @Override
    public List<TariffSlab> findByPlanId(long planId) {
        String sql = "SELECT * FROM tariff_slabs WHERE tariff_plan_id = ? ORDER BY sort_order";
        List<TariffSlab> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, planId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public long create(TariffSlab s) {
        String sql = "INSERT INTO tariff_slabs (tariff_plan_id, min_kwh, max_kwh, rate_per_kwh, sort_order) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, s.getTariffPlanId());
            ps.setBigDecimal(2, java.math.BigDecimal.valueOf(s.getMinKwh()));
            if (s.getMaxKwh() == null) ps.setNull(3, Types.DECIMAL); else ps.setBigDecimal(3, java.math.BigDecimal.valueOf(s.getMaxKwh())) ;
            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(s.getRatePerKwh()));
            ps.setInt(5, s.getSortOrder());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) { long id = keys.getLong(1); s.setId(id); return id; } }
            return -1L;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean update(TariffSlab s) {
        String sql = "UPDATE tariff_slabs SET min_kwh=?, max_kwh=?, rate_per_kwh=?, sort_order=? WHERE id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, java.math.BigDecimal.valueOf(s.getMinKwh()));
            if (s.getMaxKwh() == null) ps.setNull(2, Types.DECIMAL); else ps.setBigDecimal(2, java.math.BigDecimal.valueOf(s.getMaxKwh())) ;
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(s.getRatePerKwh()));
            ps.setInt(4, s.getSortOrder());
            ps.setLong(5, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public boolean delete(long id) {
        String sql = "DELETE FROM tariff_slabs WHERE id=?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private static TariffSlab map(ResultSet rs) throws SQLException {
        TariffSlab s = new TariffSlab();
        s.setId(rs.getLong("id"));
        s.setTariffPlanId(rs.getLong("tariff_plan_id"));
        s.setMinKwh(rs.getBigDecimal("min_kwh").doubleValue());
        java.math.BigDecimal max = rs.getBigDecimal("max_kwh");
        s.setMaxKwh(max == null ? null : max.doubleValue());
        s.setRatePerKwh(rs.getBigDecimal("rate_per_kwh").doubleValue());
        s.setSortOrder(rs.getInt("sort_order"));
        return s;
    }
}


