package com.revpay.dao.impl;

import com.revpay.dao.IMoneyRequestDao;
import com.revpay.enums.RequestStatus;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.MoneyRequest;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO implementation for MoneyRequest entity.
 */
public class MoneyRequestDaoImpl implements IMoneyRequestDao {

    private static final String INSERT_SQL = """
            INSERT INTO money_requests (request_id, sender_id, receiver_id, amount, status, note)
            VALUES (money_requests_seq.NEXTVAL, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_ID = """
            SELECT request_id, sender_id, receiver_id, amount, status, note, created_at
            FROM money_requests WHERE request_id = ?
            """;

    private static final String SELECT_BY_USER_ID = """
            SELECT request_id, sender_id, receiver_id, amount, status, note, created_at
            FROM money_requests WHERE sender_id = ? OR receiver_id = ?
            ORDER BY created_at DESC
            """;

    private static final String UPDATE_STATUS = """
            UPDATE money_requests SET status = ?, updated_at = SYSTIMESTAMP WHERE request_id = ?
            """;

    private static final String DELETE_SQL = "DELETE FROM money_requests WHERE request_id = ?";

    @Override
    public void save(MoneyRequest request) {
        LoggerUtil.logDaoOperation("MoneyRequestDao", "save", "Saving money request from: " + request.getFromUserId());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] { "REQUEST_ID" })) {

            ps.setLong(1, request.getFromUserId());
            ps.setLong(2, request.getToUserId());
            ps.setBigDecimal(3, request.getAmount());
            ps.setString(4, request.getStatus().name());
            ps.setString(5, request.getNote());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        request.setRequestId(rs.getLong(1));
                    }
                }
            }
            LoggerUtil.logMoneyRequest(request.getRequestId(), request.getFromUserId(), request.getToUserId(),
                    request.getAmount().toString(), request.getStatus().name());
        } catch (SQLException e) {
            LoggerUtil.logDaoError("MoneyRequestDao", "save", e);
            throw new DatabaseOperationException("Failed to save money request", e);
        }
    }

    @Override
    public MoneyRequest findById(Long requestId) {
        LoggerUtil.logDaoOperation("MoneyRequestDao", "findById", "Finding request ID: " + requestId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setLong(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToMoneyRequest(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("MoneyRequestDao", "findById", e);
            throw new DatabaseOperationException("Failed to find money request: " + requestId, e);
        }
        return null;
    }

    @Override
    public List<MoneyRequest> findByUserId(Long userId) {
        LoggerUtil.logDaoOperation("MoneyRequestDao", "findByUserId", "Finding requests for user: " + userId);
        List<MoneyRequest> list = new ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_USER_ID)) {

            ps.setLong(1, userId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToMoneyRequest(rs));
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("MoneyRequestDao", "findByUserId", e);
            throw new DatabaseOperationException("Failed to find money requests for user: " + userId, e);
        }
        return list;
    }

    @Override
    public void updateStatus(Long requestId, String status) {
        LoggerUtil.logDaoOperation("MoneyRequestDao", "updateStatus",
                "Updating status: " + requestId + " to " + status);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_STATUS)) {

            ps.setString(1, status);
            ps.setLong(2, requestId);
            ps.executeUpdate();
            LoggerUtil.info("Money request status updated: requestId={}, status={}", requestId, status);
        } catch (SQLException e) {
            LoggerUtil.logDaoError("MoneyRequestDao", "updateStatus", e);
            throw new DatabaseOperationException("Failed to update status for money request: " + requestId, e);
        }
    }

    @Override
    public void deleteById(Long requestId) {
        LoggerUtil.logDaoOperation("MoneyRequestDao", "deleteById", "Deleting request: " + requestId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setLong(1, requestId);
            ps.executeUpdate();
            LoggerUtil.info("Money request deleted: requestId={}", requestId);
        } catch (SQLException e) {
            LoggerUtil.logDaoError("MoneyRequestDao", "deleteById", e);
            throw new DatabaseOperationException("Failed to delete money request: " + requestId, e);
        }
    }

    private MoneyRequest mapRowToMoneyRequest(ResultSet rs) throws SQLException {
        MoneyRequest mr = new MoneyRequest();
        mr.setRequestId(rs.getLong("request_id"));
        mr.setFromUserId(rs.getLong("sender_id"));
        mr.setToUserId(rs.getLong("receiver_id"));
        mr.setAmount(rs.getBigDecimal("amount"));
        mr.setStatus(RequestStatus.valueOf(rs.getString("status")));
        mr.setNote(rs.getString("note"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            mr.setCreatedAt(createdAt.toLocalDateTime());

        return mr;
    }
}
