package service;

import java.util.List;
import model.Complaint;
import exception.InvalidComplaintException;
import repository.DataRepository;

/**
 * Service implementation managing complaints and integrating with the persistent data repository.
 */
public class ComplaintService implements ComplaintOperations {

    private final DataRepository repository;

    public ComplaintService() {
        this.repository = DataRepository.getInstance();
    }

    @Override
    public void addComplaint(Complaint complaint) throws InvalidComplaintException {
        if (complaint == null) {
            throw new InvalidComplaintException("Complaint cannot be empty.");
        }
        if (complaint.getDescription() == null || complaint.getDescription().trim().length() < 10) {
            throw new InvalidComplaintException("Complaint description must contain at least 10 characters.");
        }

        boolean saved = repository.saveComplaint(complaint);
        if (!saved) {
            throw new InvalidComplaintException("Complaint ID " + complaint.getComplaintId() + " already exists.");
        }
        System.out.println("Complaint added successfully.");
    }

    @Override
    public Complaint searchComplaint(int complaintId) {
        return repository.getComplaint(complaintId);
    }

    @Override
    public Complaint searchComplaint(int complaintId, String studentId) {
        Complaint complaint = searchComplaint(complaintId);
        if (complaint != null && studentId != null && !studentId.trim().isEmpty()) {
            if (complaint.getStudentId().equalsIgnoreCase(studentId.trim())) {
                return complaint;
            }
            return null;
        }
        return complaint;
    }

    @Override
    public boolean updateStatus(int complaintId, String status) throws InvalidComplaintException {
        if (status == null || status.trim().isEmpty()) {
            throw new InvalidComplaintException("Status cannot be empty.");
        }
        Complaint complaint = searchComplaint(complaintId);
        if (complaint == null) {
            return false;
        }

        return repository.updateComplaintStatus(complaintId, status);
    }

    @Override
    public List<Complaint> getAllComplaints() {
        return repository.getAllComplaints();
    }
}

