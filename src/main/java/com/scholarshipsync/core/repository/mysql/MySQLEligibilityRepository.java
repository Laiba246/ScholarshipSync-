package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.common.exception.DatabaseException;
import com.scholarshipsync.core.model.domain.EligibilityCriteria;
import com.scholarshipsync.core.repository.interfaces.EligibilityRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
public class MySQLEligibilityRepository extends JdbcRepositorySupport implements EligibilityRepository {
    @Override
    public EligibilityCriteria findByScholarshipId(String scholarshipId) {
        String sql = "SELECT criteria_id,is_defined,min_cgpa,max_family_income FROM eligibility_criteria WHERE scholarship_id=?";
        try (Connection c = openConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, scholarshipId);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return new EligibilityCriteria();
                long criteriaId = r.getLong("criteria_id");
                boolean defined = r.getBoolean("is_defined");
                double minCgpa = r.getDouble("min_cgpa");
                double maxIncome = r.getDouble("max_family_income");
                List<String> docs = new ArrayList<>();
                try (PreparedStatement d = c.prepareStatement("SELECT document_type FROM eligibility_required_documents WHERE criteria_id=?")) {
                    d.setLong(1, criteriaId);
                    try (ResultSet dr = d.executeQuery()) { while (dr.next()) docs.add(dr.getString(1)); }
                }
                EligibilityCriteria criteria = new EligibilityCriteria();
                if (defined) criteria.set(minCgpa, maxIncome, docs);
                return criteria;
            }
        } catch (SQLException e) { throw new DatabaseException("Could not retrieve eligibility criteria.", e); }
    }

    @Override
    public void save(String scholarshipId, EligibilityCriteria criteria) {
        String upsert = "INSERT INTO eligibility_criteria(scholarship_id,is_defined,min_cgpa,max_family_income) VALUES(?,?,?,?) "
                + "ON DUPLICATE KEY UPDATE is_defined=VALUES(is_defined),min_cgpa=VALUES(min_cgpa),max_family_income=VALUES(max_family_income)";
        try (Connection c = openConnection()) {
            c.setAutoCommit(false);
            try {
                long id;
                try (PreparedStatement p = c.prepareStatement(upsert, Statement.RETURN_GENERATED_KEYS)) {
                    p.setString(1, scholarshipId); p.setBoolean(2, criteria.isDefined());
                    p.setDouble(3, criteria.getMinCgpa());
                    if (criteria.getMaxIncome() <= 0) p.setNull(4, Types.DECIMAL); else p.setDouble(4, criteria.getMaxIncome());
                    p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement("SELECT criteria_id FROM eligibility_criteria WHERE scholarship_id=?")) {
                    p.setString(1, scholarshipId); try (ResultSet r = p.executeQuery()) { r.next(); id = r.getLong(1); }
                }
                try (PreparedStatement p = c.prepareStatement("DELETE FROM eligibility_required_documents WHERE criteria_id=?")) { p.setLong(1, id); p.executeUpdate(); }
                try (PreparedStatement p = c.prepareStatement("INSERT INTO eligibility_required_documents(criteria_id,document_type) VALUES(?,?)")) {
                    for (String doc : criteria.getDocuments()) { p.setLong(1, id); p.setString(2, doc); p.addBatch(); }
                    p.executeBatch();
                }
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        } catch (SQLException e) { throw new DatabaseException("Could not save eligibility criteria.", e); }
    }
}
