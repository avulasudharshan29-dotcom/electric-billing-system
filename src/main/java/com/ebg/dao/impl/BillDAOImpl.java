package com.ebg.dao.impl;

import com.ebg.dao.BillDAO;
import com.ebg.model.Bill;
import com.ebg.util.DataSourceProvider;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BillDAOImpl implements BillDAO {
    private final DataSource dataSource;

    public BillDAOImpl() {
        this.dataSource = DataSourceProvider.get();
    }

    @Override
    public Optional<Bill> findById(long id) {
        String sql = "SELECT * FROM bills WHERE id = ?";
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override
    public Optional<Bill> findByCustomerAndMonth(long customerId, LocalDate billingMonth) {
        String sql = "SELECT * FROM bills WHERE customer_id = ? AND billing_month = ?";
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.setDate(2, Date.valueOf(billingMonth));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return Optional.empty();
    }

    @Override
    public List<Bill> findByCustomer(long customerId, int limit, int offset) {
        String sql = "SELECT * FROM bills WHERE customer_id = ? ORDER BY billing_month DESC LIMIT ? OFFSET ?";
        List<Bill> list = new ArrayList<>();
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    @Override
    public long saveBill(Bill b) {
        String sql = "INSERT INTO bills (customer_id, billing_month, issue_date, due_date, tariff_plan_id, total_kwh, amount_due, co2_kg, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, b.getCustomerId());
            ps.setDate(2, Date.valueOf(b.getBillingMonth()));
            ps.setDate(3, Date.valueOf(b.getIssueDate()));
            ps.setDate(4, Date.valueOf(b.getDueDate()));
            ps.setLong(5, b.getTariffPlanId());
            ps.setBigDecimal(6, java.math.BigDecimal.valueOf(b.getTotalKwh()));
            ps.setBigDecimal(7, java.math.BigDecimal.valueOf(b.getAmountDue()));
            if (b.getCo2Kg() == null) ps.setNull(8, Types.DECIMAL); else ps.setBigDecimal(8, java.math.BigDecimal.valueOf(b.getCo2Kg()));
            ps.setString(9, b.getStatus().name());
            int updated = ps.executeUpdate();
            if (updated == 0) throw new SQLException("Insert bill failed");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long id = keys.getLong(1);
                    b.setId(id);
                    return id;
                }
            }
            throw new SQLException("No generated id for bill");
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private static Bill map(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setId(rs.getLong("id"));
        b.setCustomerId(rs.getLong("customer_id"));
        b.setBillingMonth(rs.getDate("billing_month").toLocalDate());
        b.setIssueDate(rs.getDate("issue_date").toLocalDate());
        b.setDueDate(rs.getDate("due_date").toLocalDate());
        b.setTariffPlanId(rs.getLong("tariff_plan_id"));
        b.setTotalKwh(rs.getBigDecimal("total_kwh").doubleValue());
        b.setAmountDue(rs.getBigDecimal("amount_due").doubleValue());
        java.math.BigDecimal co2 = rs.getBigDecimal("co2_kg");
        b.setCo2Kg(co2 == null ? null : co2.doubleValue());
        b.setStatus(Bill.Status.valueOf(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) b.setCreatedAt(ts.toInstant());
        return b;
    }
}


