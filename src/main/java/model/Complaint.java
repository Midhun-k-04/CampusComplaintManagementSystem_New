package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entity representing an individual campus grievance ticket.
 */
public class Complaint implements Serializable {

    private static final long serialVersionUID = 1L;

    private int complaintId;
    private String studentId;
    private String studentName;
    private String category;
    private String description;
    private String location;
    private String status;
    private String createdAt;
    private String updatedAt;

    public Complaint() {
        this.status = "Pending";
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.updatedAt = this.createdAt;
    }

    // Constructor preserved from Phase 1
    public Complaint(int complaintId, String studentId, String studentName,
                     String category, String description, String location) {
        this.complaintId = complaintId;
        this.studentId = studentId != null ? studentId.trim().toUpperCase() : "";
        this.studentName = studentName != null ? studentName.trim() : "";
        this.category = category != null ? category.trim() : "";
        this.description = description != null ? description.trim() : "";
        this.location = location != null ? location.trim() : "";
        this.status = "Pending";
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.updatedAt = this.createdAt;
    }

    // Full constructor including status
    public Complaint(int complaintId, String studentId, String studentName,
                     String category, String description, String location, String status) {
        this.complaintId = complaintId;
        this.studentId = studentId != null ? studentId.trim().toUpperCase() : "";
        this.studentName = studentName != null ? studentName.trim() : "";
        this.category = category != null ? category.trim() : "";
        this.description = description != null ? description.trim() : "";
        this.location = location != null ? location.trim() : "";
        this.status = (status != null && !status.trim().isEmpty()) ? status.trim() : "Pending";
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.updatedAt = this.createdAt;
    }

    // Getters
    public int getComplaintId() {
        return complaintId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    // Setters
    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId != null ? studentId.trim().toUpperCase() : "";
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName != null ? studentName.trim() : "";
    }

    public void setCategory(String category) {
        this.category = category != null ? category.trim() : "";
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : "";
    }

    public void setLocation(String location) {
        this.location = location != null ? location.trim() : "";
    }

    public void setStatus(String status) {
        if (status != null && !status.trim().isEmpty()) {
            this.status = status.trim();
            this.updatedAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Display Complaint Details (Preserved from Phase 1/2)
    public void displayComplaint() {
        System.out.println("\n===== Complaint Details =====");
        System.out.println("Complaint ID : " + complaintId);
        System.out.println("Student ID   : " + studentId);
        System.out.println("Student Name : " + studentName);
        System.out.println("Category     : " + category);
        System.out.println("Description  : " + description);
        System.out.println("Location     : " + location);
        System.out.println("Status       : " + status);
    }

    @Override
    public String toString() {
        return "Complaint{" +
                "complaintId=" + complaintId +
                ", studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                ", category='" + category + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}

