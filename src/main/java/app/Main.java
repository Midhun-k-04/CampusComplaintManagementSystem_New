package app;

import java.util.Scanner;
import model.Complaint;
import service.ComplaintService;
import validation.Validation;
import exception.InvalidComplaintException;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ComplaintService service = new ComplaintService();

        System.out.println("===== CAMPUS COMPLAINT MANAGEMENT SYSTEM (NEW) =====");

        System.out.print("Enter Student ID: ");
        String studentId = scanner.nextLine();

        System.out.print("Enter Student Name: ");
        String studentName = scanner.nextLine();

        System.out.print("Enter Category: ");
        String category = scanner.nextLine();

        System.out.print("Enter Description: ");
        String description = scanner.nextLine();

        System.out.print("Enter Location: ");
        String location = scanner.nextLine();

        // Validate complaint details
        if (Validation.validateComplaint(
                studentId,
                studentName,
                category,
                description,
                location)) {

            // Create complaint with auto-generated ID (0 signals automatic generation in DataRepository)
            Complaint complaint = new Complaint(
                    0,
                    studentId,
                    studentName,
                    category,
                    description,
                    location
            );

            try {
                // Add complaint (auto-assigns unique complaintId)
                service.addComplaint(complaint);
                int complaintId = complaint.getComplaintId();
                System.out.println("Generated Complaint ID: " + complaintId);

                // Search complaint
                System.out.println("\n===== SEARCH COMPLAINT =====");

                Complaint foundComplaint =
                        service.searchComplaint(complaintId);

                if (foundComplaint != null) {
                    System.out.println("Complaint Found:");
                    foundComplaint.displayComplaint();
                }

                // Update status
                System.out.println("\n===== UPDATE STATUS =====");

                boolean updated =
                        service.updateStatus(complaintId, "In Progress");

                if (updated) {
                    System.out.println("Complaint status updated successfully.");

                    System.out.println("\nUpdated Complaint:");
                    foundComplaint.displayComplaint();
                }
            } catch (InvalidComplaintException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        scanner.close();
    }
}
