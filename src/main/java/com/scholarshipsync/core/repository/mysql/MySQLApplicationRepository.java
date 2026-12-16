
package com.scholarshipsync.core.repository.mysql;

import com.scholarshipsync.core.repository.interfaces.ApplicationRepository;
import com.scholarshipsync.core.model.domain.Application;
import com.scholarshipsync.core.model.domain.SubmittedDocument;
import com.scholarshipsync.core.model.enums.ApplicationStatus;
import com.scholarshipsync.common.exception.DatabaseException;

import java.sql.*;
import java.util.*;

public class MySQLApplicationRepository extends JdbcRepositorySupport
        implements ApplicationRepository {

    private static final String BASE_QUERY =
            "SELECT a.*, u.full_name, u.email, s.academic_program, sch.title " +
            "FROM applications a " +
            "JOIN users u ON u.user_id = a.student_id " +
            "JOIN students s ON s.user_id = a.student_id " +
            "JOIN scholarships sch ON sch.scholarship_id = a.scholarship_id ";

    @Override
    public String generateNextId() {
        String q = "SELECT COALESCE(MAX(CAST(SUBSTRING(application_id, 5) " +
                "AS UNSIGNED)), 1000) + 1 AS next_id " +
                "FROM applications " +
                "WHERE application_id REGEXP '^APP-[0-9]+$'";

        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(q);
             ResultSet r = p.executeQuery()) {

            if (r.next()) {
                return "APP-" + r.getLong("next_id");
            }

            throw new SQLException("Could not generate application ID.");

        } catch (SQLException e) {
            throw new DatabaseException("Could not generate application ID.", e);
        }
    }

    @Override
    public List<Application> findAll() {
        return queryAll(BASE_QUERY + "ORDER BY a.submitted_date DESC");
    }

    @Override
    public Application findById(String id) {
        return query(BASE_QUERY + "WHERE a.application_id = ?", id)
                .stream().findFirst().orElse(null);
    }

    @Override
    public List<Application> findByStudentId(String id) {
        return query(BASE_QUERY +
                "WHERE a.student_id = ? ORDER BY a.submitted_date DESC", id);
    }

    @Override
    public List<Application> findByStatuses(ApplicationStatus... statuses) {
        if (statuses == null || statuses.length == 0) {
            return Collections.emptyList();
        }

        StringJoiner marks = new StringJoiner(",");

        for (ApplicationStatus status : statuses) {
            if (status == null) {
                throw new IllegalArgumentException(
                        "Application status cannot be null.");
            }
            marks.add("?");
        }

        String q = BASE_QUERY + "WHERE a.status IN (" + marks +
                ") ORDER BY a.submitted_date DESC";

        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(q)) {

            int index = 1;

            for (ApplicationStatus status : statuses) {
                p.setString(index++, status.name());
            }

            try (ResultSet r = p.executeQuery()) {
                List<Application> result = new ArrayList<>();

                while (r.next()) {
                    Application application = map(r);
                    loadDocuments(c, application);
                    result.add(application);
                }

                return result;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve applications.", e);
        }
    }

    private List<Application> queryAll(String q) {
        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(q);
             ResultSet r = p.executeQuery()) {

            List<Application> result = new ArrayList<>();

            while (r.next()) {
                Application application = map(r);
                loadDocuments(c, application);
                result.add(application);
            }

            return result;

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve applications.", e);
        }
    }

    private List<Application> query(String q, String id) {
        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(q)) {

            p.setString(1, id);

            try (ResultSet r = p.executeQuery()) {
                List<Application> result = new ArrayList<>();

                while (r.next()) {
                    Application application = map(r);
                    loadDocuments(c, application);
                    result.add(application);
                }

                return result;
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not retrieve application.", e);
        }
    }

    // Retrieve all documents belonging to an application
    private void loadDocuments(Connection c, Application application)
            throws SQLException {

        String q = "SELECT document_type, file_name, storage_path, " +
                "verification_status FROM submitted_documents " +
                "WHERE application_id = ?";

        try (PreparedStatement p = c.prepareStatement(q)) {

            p.setString(1, application.getId());

            try (ResultSet r = p.executeQuery()) {

                while (r.next()) {

                    SubmittedDocument document = new SubmittedDocument(
                            r.getString("document_type"),
                            r.getString("file_name"),
                            r.getString("storage_path"),
                            r.getString("verification_status")
                    );

                    application.getDocuments().add(document);
                }
            }
        }
    }

    private Application map(ResultSet r) throws SQLException {
        Application a = new Application();

        a.setId(r.getString("application_id"));
        a.setStudentId(r.getString("student_id"));
        a.setStudentName(r.getString("full_name"));
        a.setStudentEmail(r.getString("email"));
        a.setProgram(r.getString("academic_program"));
        a.setScholarshipId(r.getString("scholarship_id"));
        a.setScholarshipTitle(r.getString("title"));
        a.setContact(r.getString("contact_number"));
        a.setStatement(r.getString("personal_statement"));
        a.setCgpa(r.getDouble("cgpa_at_application"));
        a.setFamilyIncome(r.getDouble("family_income_at_application"));

        java.sql.Date submittedDate = r.getDate("submitted_date");

        if (submittedDate != null) {
            a.setSubmittedDate(submittedDate.toLocalDate());
        }

        a.setStatus(ApplicationStatus.valueOf(r.getString("status")));
        a.setRemarks(r.getString("remarks"));

        return a;
    }

    @Override
    public void save(Application a) {

        String applicationQuery = "INSERT INTO applications " +
                "(application_id, student_id, scholarship_id, contact_number, " +
                "personal_statement, cgpa_at_application, " +
                "family_income_at_application, submitted_date, status, remarks) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String documentQuery = "INSERT INTO submitted_documents " +
                "(application_id, document_type, file_name, storage_path, " +
                "verification_status) VALUES (?, ?, ?, ?, ?)";

        try (Connection c = openConnection()) {

            c.setAutoCommit(false);

            try {

                try (PreparedStatement p = c.prepareStatement(applicationQuery)) {

                    p.setString(1, a.getId());
                    p.setString(2, a.getStudentId());
                    p.setString(3, a.getScholarshipId());
                    p.setString(4, a.getContact());
                    p.setString(5, a.getStatement());
                    p.setDouble(6, a.getCgpa());
                    p.setDouble(7, a.getFamilyIncome());
                    p.setDate(8, java.sql.Date.valueOf(a.getSubmittedDate()));
                    p.setString(9, a.getStatus().name());
                    p.setString(10, a.getRemarks());

                    p.executeUpdate();
                }

                if (a.getDocuments() != null) {

                    try (PreparedStatement p = c.prepareStatement(documentQuery)) {

                        for (SubmittedDocument document : a.getDocuments()) {

                            p.setString(1, a.getId());
                            p.setString(2, document.getType());
                            p.setString(3, document.getFileName());
                            p.setString(4, document.getStoragePath());
                            p.setString(5, document.getStatus());

                            p.addBatch();
                        }

                        p.executeBatch();
                    }
                }

                c.commit();

            } catch (SQLException e) {
                c.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not save application and its documents.", e);
        }
    }

    @Override
    public void updateStatus(String id, ApplicationStatus status, String remarks) {
        String q = "UPDATE applications SET status = ?, " +
                "remarks = COALESCE(?, remarks) WHERE application_id = ?";

        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(q)) {

            p.setString(1, status.name());
            p.setString(2, remarks);
            p.setString(3, id);

            p.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Could not update application status.", e);
        }
    }

    private boolean exists(String q, String id) {
        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(q)) {

            p.setString(1, id);

            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not check application records.", e);
        }
    }

    @Override
    public boolean hasApprovedScholarship(String id) {
        return exists(
                "SELECT 1 FROM approved_scholarships WHERE student_id = ? LIMIT 1",
                id);
    }

    @Override
    public boolean existsForStudentAndScholarship(
            String student, String scholarship) {

        String q = "SELECT 1 FROM applications " +
                "WHERE student_id = ? AND scholarship_id = ? LIMIT 1";

        try (Connection c = openConnection();
             PreparedStatement p = c.prepareStatement(q)) {

            p.setString(1, student);
            p.setString(2, scholarship);

            try (ResultSet r = p.executeQuery()) {
                return r.next();
            }

        } catch (SQLException e) {
            throw new DatabaseException("Could not check duplicate application.", e);
        }
    }
@Override
public void updateDocumentStatus(String applicationId,
                                 String documentType,
                                 String fileName,
                                 String status) {

    String q = "UPDATE submitted_documents " +
            "SET verification_status = ? " +
            "WHERE application_id = ? " +
            "AND document_type = ? " +
            "AND file_name = ?";

    try (Connection c = openConnection();
         PreparedStatement p = c.prepareStatement(q)) {

        p.setString(1, status);
        p.setString(2, applicationId);
        p.setString(3, documentType);
        p.setString(4, fileName);

        int updated = p.executeUpdate();

        if (updated == 0) {
            throw new SQLException("Document record was not found.");
        }

    } catch (SQLException e) {
        throw new DatabaseException(
                "Could not update document verification status.", e);
    }
}
    @Override
    public boolean hasApplicationsForScholarship(String id) {
        return exists(
                "SELECT 1 FROM applications WHERE scholarship_id = ? LIMIT 1",
                id);
    }
}
