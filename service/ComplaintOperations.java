package service;

import java.util.List;
import model.Complaint;
import exception.InvalidComplaintException;

/**
 * Operational contract interface defining complaint management operations.
 */
public interface ComplaintOperations {

    void addComplaint(Complaint complaint) throws InvalidComplaintException;

    Complaint searchComplaint(int complaintId);

    default Complaint searchComplaint(int complaintId, String studentId) {
        Complaint c = searchComplaint(complaintId);
        if (c != null && studentId != null && !studentId.trim().isEmpty()) {
            return c.getStudentId().equalsIgnoreCase(studentId.trim()) ? c : null;
        }
        return c;
    }

    boolean updateStatus(int complaintId, String status) throws InvalidComplaintException;

    List<Complaint> getAllComplaints();
}

