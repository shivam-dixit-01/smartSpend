package com.smartspend.dao;

import com.smartspend.model.Transaction;
import com.smartspend.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for user-scoped income and expense transactions.
 * Every query enforces user_id ownership using PreparedStatement.
 */
public class TransactionDAO {

    private static final String SQL_INSERT =
        "INSERT INTO transactions (user_id, type, amount, category, description, transaction_date) " +
        "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_FIND_BY_ID_AND_USER =
        "SELECT id, user_id, type, amount, category, description, transaction_date, created_at " +
        "FROM transactions WHERE id = ? AND user_id = ? LIMIT 1";

    private static final String SQL_UPDATE_BY_ID_AND_USER =
        "UPDATE transactions SET type = ?, amount = ?, category = ?, description = ?, transaction_date = ? " +
        "WHERE id = ? AND user_id = ?";

    private static final String SQL_DELETE_BY_ID_AND_USER =
        "DELETE FROM transactions WHERE id = ? AND user_id = ?";

    private static final String SQL_TOTAL_BY_TYPE =
        "SELECT COALESCE(SUM(amount), 0) AS total FROM transactions WHERE user_id = ? AND type = ?";

    private static final String SQL_RECENT =
        "SELECT id, user_id, type, amount, category, description, transaction_date, created_at " +
        "FROM transactions WHERE user_id = ? ORDER BY transaction_date DESC, id DESC LIMIT ?";

    private static final String SQL_BY_TYPE =
        "SELECT id, user_id, type, amount, category, description, transaction_date, created_at " +
        "FROM transactions WHERE user_id = ? AND type = ? ORDER BY transaction_date DESC, id DESC LIMIT ?";

    private static final String SQL_CATEGORY_TOTALS =
        "SELECT category, COALESCE(SUM(amount), 0) AS total " +
        "FROM transactions WHERE user_id = ? AND type = ? " +
        "GROUP BY category ORDER BY total DESC";

    private static final String SQL_MONTHLY_EXPENSES =
        "SELECT DATE_FORMAT(transaction_date, '%b %Y') AS month_label, " +
        "YEAR(transaction_date) AS yr, MONTH(transaction_date) AS mo, " +
        "COALESCE(SUM(amount), 0) AS total " +
        "FROM transactions WHERE user_id = ? AND type = 'EXPENSE' " +
        "GROUP BY yr, mo, month_label ORDER BY yr ASC, mo ASC LIMIT 12";

    private static final String SQL_TOTAL_BY_TYPE_AND_RANGE =
        "SELECT COALESCE(SUM(amount), 0) AS total FROM transactions " +
        "WHERE user_id = ? AND type = ? AND transaction_date >= ? AND transaction_date <= ?";

    private static final String SQL_CATEGORY_TOTALS_BY_RANGE =
        "SELECT category, COALESCE(SUM(amount), 0) AS total " +
        "FROM transactions WHERE user_id = ? AND type = ? AND transaction_date >= ? AND transaction_date <= ? " +
        "GROUP BY category ORDER BY total DESC";

    private static final String SQL_MONTHLY_TREND_BY_RANGE =
        "SELECT DATE_FORMAT(transaction_date, '%Y-%m') AS ym, type, COALESCE(SUM(amount), 0) AS total " +
        "FROM transactions WHERE user_id = ? AND transaction_date >= ? AND transaction_date <= ? " +
        "GROUP BY ym, type ORDER BY ym ASC";

    public boolean addTransaction(Transaction tx) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            stmt.setInt(1, tx.getUserId());
            stmt.setString(2, tx.getType());
            stmt.setBigDecimal(3, tx.getAmount());
            stmt.setString(4, tx.getCategory());
            stmt.setString(5, tx.getDescription());
            stmt.setDate(6, tx.getTransactionDate());

            return stmt.executeUpdate() == 1;
        }
    }

    public Transaction findByIdAndUser(int id, int userId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID_AND_USER)) {

            stmt.setInt(1, id);
            stmt.setInt(2, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return mapRow(rs);
            }
        }
    }

    public boolean updateByIdAndUser(Transaction tx) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_BY_ID_AND_USER)) {

            stmt.setString(1, tx.getType());
            stmt.setBigDecimal(2, tx.getAmount());
            stmt.setString(3, tx.getCategory());
            stmt.setString(4, tx.getDescription());
            stmt.setDate(5, tx.getTransactionDate());
            stmt.setInt(6, tx.getId());
            stmt.setInt(7, tx.getUserId());

            return stmt.executeUpdate() == 1;
        }
    }

    public boolean deleteByIdAndUser(int id, int userId) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_DELETE_BY_ID_AND_USER)) {

            stmt.setInt(1, id);
            stmt.setInt(2, userId);

            return stmt.executeUpdate() == 1;
        }
    }

    public List<Transaction> listFilteredByUser(int userId, String search, String category,
                                                String type, Date fromDate, Date toDate) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT id, user_id, type, amount, category, description, transaction_date, created_at " +
            "FROM transactions WHERE user_id = ?"
        );
        List<Object> params = new ArrayList<>();
        params.add(userId);

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (LOWER(category) LIKE ? OR LOWER(COALESCE(description, '')) LIKE ?)");
            String pattern = "%" + search.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (category != null && !category.trim().isEmpty() && !"All".equalsIgnoreCase(category)) {
            sql.append(" AND category = ?");
            params.add(category.trim());
        }
        if (type != null && ("INCOME".equalsIgnoreCase(type) || "EXPENSE".equalsIgnoreCase(type))) {
            sql.append(" AND type = ?");
            params.add(type.toUpperCase());
        }
        if (fromDate != null) {
            sql.append(" AND transaction_date >= ?");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append(" AND transaction_date <= ?");
            params.add(toDate);
        }

        sql.append(" ORDER BY transaction_date DESC, id DESC");

        List<Transaction> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer) {
                    stmt.setInt(i + 1, (Integer) param);
                } else if (param instanceof Date) {
                    stmt.setDate(i + 1, (Date) param);
                } else {
                    stmt.setString(i + 1, String.valueOf(param));
                }
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public List<Transaction> listRecentByUser(int userId, int limit) throws SQLException {
        List<Transaction> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_RECENT)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public List<Transaction> listByUserAndType(int userId, String type, int limit) throws SQLException {
        List<Transaction> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_BY_TYPE)) {

            stmt.setInt(1, userId);
            stmt.setString(2, type);
            stmt.setInt(3, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    public BigDecimal getTotalByUserAndType(int userId, String type) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_TOTAL_BY_TYPE)) {

            stmt.setInt(1, userId);
            stmt.setString(2, type);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal("total");
                    return total != null ? total : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    public Map<String, BigDecimal> getCategoryTotalsByUser(int userId, String type) throws SQLException {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_CATEGORY_TOTALS)) {

            stmt.setInt(1, userId);
            stmt.setString(2, type);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    totals.put(rs.getString("category"), rs.getBigDecimal("total"));
                }
            }
        }
        return totals;
    }

    public Map<String, BigDecimal> getMonthlyExpensesByUser(int userId) throws SQLException {
        Map<String, BigDecimal> monthly = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_MONTHLY_EXPENSES)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    monthly.put(rs.getString("month_label"), rs.getBigDecimal("total"));
                }
            }
        }
        return monthly;
    }

    public BigDecimal getTotalByUserTypeAndRange(int userId, String type, Date startDate, Date endDate)
            throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_TOTAL_BY_TYPE_AND_RANGE)) {

            stmt.setInt(1, userId);
            stmt.setString(2, type);
            stmt.setDate(3, startDate);
            stmt.setDate(4, endDate);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    BigDecimal total = rs.getBigDecimal("total");
                    return total != null ? total : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    public Map<String, BigDecimal> getCategoryTotalsByUserAndRange(int userId, String type, Date startDate, Date endDate)
            throws SQLException {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_CATEGORY_TOTALS_BY_RANGE)) {

            stmt.setInt(1, userId);
            stmt.setString(2, type);
            stmt.setDate(3, startDate);
            stmt.setDate(4, endDate);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    totals.put(rs.getString("category"), rs.getBigDecimal("total"));
                }
            }
        }
        return totals;
    }

    /**
     * Returns a nested map: "YYYY-MM" -> {"INCOME": BigDecimal, "EXPENSE": BigDecimal}.
     */
    public Map<String, Map<String, BigDecimal>> getMonthlyTrendByUser(int userId, Date startDate, Date endDate)
            throws SQLException {
        Map<String, Map<String, BigDecimal>> trend = new LinkedHashMap<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_MONTHLY_TREND_BY_RANGE)) {

            stmt.setInt(1, userId);
            stmt.setDate(2, startDate);
            stmt.setDate(3, endDate);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String ym = rs.getString("ym");
                    String type = rs.getString("type");
                    BigDecimal total = rs.getBigDecimal("total");
                    trend.computeIfAbsent(ym, k -> new LinkedHashMap<>()).put(type, total);
                }
            }
        }
        return trend;
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        return new Transaction(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("type"),
            rs.getBigDecimal("amount"),
            rs.getString("category"),
            rs.getString("description"),
            rs.getDate("transaction_date"),
            rs.getTimestamp("created_at")
        );
    }
}
