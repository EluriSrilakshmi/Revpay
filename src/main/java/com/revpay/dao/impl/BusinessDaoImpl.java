package com.revpay.dao.impl;

import com.revpay.dao.IBusinessDao;
import com.revpay.exception.DatabaseOperationException;
import com.revpay.model.Business;
import com.revpay.util.DBUtil;
import com.revpay.util.LoggerUtil;

import java.sql.*;

/**
 * DAO implementation for Business entity.
 */
public class BusinessDaoImpl implements IBusinessDao {

    private static final String INSERT_SQL = """
            INSERT INTO businesses (business_id, user_id, business_name, business_type, tax_id, address, is_verified)
            VALUES (businesses_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_ID = """
            SELECT business_id, user_id, business_name, business_type, tax_id, address, is_verified, created_at, updated_at
            FROM businesses WHERE business_id = ?
            """;

    private static final String SELECT_BY_USER_ID = """
            SELECT business_id, user_id, business_name, business_type, tax_id, address, is_verified, created_at, updated_at
            FROM businesses WHERE user_id = ?
            """;

    private static final String UPDATE_SQL = """
            UPDATE businesses SET business_name = ?, business_type = ?, tax_id = ?, address = ?, is_verified = ?, updated_at = SYSTIMESTAMP
            WHERE business_id = ?
            """;

    private static final String DELETE_SQL = "DELETE FROM businesses WHERE business_id = ?";

    private static final String SELECT_ALL = """
            SELECT business_id, user_id, business_name, business_type, tax_id, address, is_verified, created_at, updated_at
            FROM businesses
            """;

    @Override
    public void save(Business business) {
        LoggerUtil.logDaoOperation("BusinessDao", "save", "Saving business: " + business.getBusinessName());

        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(INSERT_SQL, new String[] { "BUSINESS_ID" })) {

            ps.setLong(1, business.getUserId());
            ps.setString(2, business.getBusinessName());
            ps.setString(3, business.getBusinessType());
            ps.setString(4, business.getTaxId());
            ps.setString(5, business.getAddress());
            ps.setInt(6, business.isVerified() ? 1 : 0);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        business.setBusinessId(rs.getLong(1));
                    }
                }
            }
            LoggerUtil.info("Business saved: businessId={}, name={}", business.getBusinessId(),
                    business.getBusinessName());
        } catch (SQLException e) {
            LoggerUtil.logDaoError("BusinessDao", "save", e);
            throw new DatabaseOperationException("Failed to save business: " + business.getBusinessName(), e);
        }
    }

    @Override
    public Business findById(Long businessId) {
        LoggerUtil.logDaoOperation("BusinessDao", "findById", "Finding business ID: " + businessId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setLong(1, businessId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBusiness(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("BusinessDao", "findById", e);
            throw new DatabaseOperationException("Failed to find business ID: " + businessId, e);
        }
        return null;
    }

    @Override
    public Business findByUserId(Long userId) {
        LoggerUtil.logDaoOperation("BusinessDao", "findByUserId", "Finding business for user ID: " + userId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_BY_USER_ID)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToBusiness(rs);
                }
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("BusinessDao", "findByUserId", e);
            throw new DatabaseOperationException("Failed to find business for user ID: " + userId, e);
        }
        return null;
    }

    @Override
    public void update(Business business) {
        LoggerUtil.logDaoOperation("BusinessDao", "update", "Updating business: " + business.getBusinessId());
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, business.getBusinessName());
            ps.setString(2, business.getBusinessType());
            ps.setString(3, business.getTaxId());
            ps.setString(4, business.getAddress());
            ps.setInt(5, business.isVerified() ? 1 : 0);
            ps.setLong(6, business.getBusinessId());

            ps.executeUpdate();
            LoggerUtil.info("Business updated: businessId={}", business.getBusinessId());
        } catch (SQLException e) {
            LoggerUtil.logDaoError("BusinessDao", "update", e);
            throw new DatabaseOperationException("Failed to update business: " + business.getBusinessId(), e);
        }
    }

    @Override
    public void deleteById(Long businessId) {
        LoggerUtil.logDaoOperation("BusinessDao", "deleteById", "Deleting business ID: " + businessId);
        try (Connection con = DBUtil.getConnection();
                PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setLong(1, businessId);
            ps.executeUpdate();
            LoggerUtil.info("Business deleted: businessId={}", businessId);
        } catch (SQLException e) {
            LoggerUtil.logDaoError("BusinessDao", "deleteById", e);
            throw new DatabaseOperationException("Failed to delete business: " + businessId, e);
        }
    }

    @Override
    public boolean isVerified(Long businessId) {
        Business b = findById(businessId);
        return b != null && b.isVerified();
    }

    @Override
    public java.util.List<Business> findAll() {
        LoggerUtil.logDaoOperation("BusinessDao", "findAll", "Fetching all businesses");
        java.util.List<Business> businesses = new java.util.ArrayList<>();
        try (Connection con = DBUtil.getConnection();
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(SELECT_ALL)) {

            while (rs.next()) {
                businesses.add(mapRowToBusiness(rs));
            }
        } catch (SQLException e) {
            LoggerUtil.logDaoError("BusinessDao", "findAll", e);
            throw new DatabaseOperationException("Failed to fetch all businesses", e);
        }
        return businesses;
    }

    private Business mapRowToBusiness(ResultSet rs) throws SQLException {
        Business b = new Business();
        b.setBusinessId(rs.getLong("business_id"));
        b.setUserId(rs.getLong("user_id"));
        b.setBusinessName(rs.getString("business_name"));
        b.setBusinessType(rs.getString("business_type"));
        b.setTaxId(rs.getString("tax_id"));
        b.setAddress(rs.getString("address"));
        b.setVerified(rs.getInt("is_verified") == 1);

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            b.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null)
            b.setUpdatedAt(updatedAt.toLocalDateTime());

        return b;
    }
}
