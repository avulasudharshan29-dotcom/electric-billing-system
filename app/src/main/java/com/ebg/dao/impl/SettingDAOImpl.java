package com.ebg.dao.impl;

import com.ebg.dao.SettingDAO;
import com.ebg.model.Setting;
import com.ebg.util.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Optional;

public class SettingDAOImpl implements SettingDAO {
    private final DataSource ds = DataSourceProvider.get();

    @Override
    public Optional<Setting> findByName(String name) {
        String sql = "SELECT * FROM settings WHERE name = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    private static Setting map(ResultSet rs) throws SQLException {
        Setting s = new Setting();
        s.setId(rs.getLong("id"));
        s.setName(rs.getString("name"));
        s.setValue(rs.getString("value"));
        s.setDescription(rs.getString("description"));
        Timestamp ts = rs.getTimestamp("updated_at");
        if (ts != null) s.setUpdatedAt(ts.toInstant());
        return s;
    }
}


