import model.Complaint;
import model.Student;
import repository.DataRepository;
import service.ComplaintService;
import service.StudentService;
import util.PasswordUtil;
import validation.Validation;

import java.util.List;

public class CampusCareTest {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("CAMPUSCARE NEW AUTOMATED TEST SUITE EXECUTION");
        System.out.println("==================================================");

        try {
            // 1. PasswordUtil test
            System.out.print("[TEST 1] PasswordUtil SHA-256 Hashing... ");
            String hash1 = PasswordUtil.hashPassword("Midhun@123");
            assert hash1 != null && hash1.length() == 64;
            assert PasswordUtil.verifyPassword("Midhun@123", hash1);
            assert !PasswordUtil.verifyPassword("WrongPassword", hash1);
            System.out.println("PASSED");

            // 2. Validation test
            System.out.print("[TEST 2] Validation Rules... ");
            assert Validation.validateStudentIdFormat("26MCAB59");
            assert Validation.validateStudentIdFormat("26MCAB60");
            assert !Validation.validateStudentIdFormat("INVALID_ID");
            assert Validation.validateStudentName("Midhun K");
            assert Validation.validateStudentName("Aravind S");
            assert !Validation.validateStudentName("123Midhun");
            assert Validation.validateEmail("midhun@kjit.ac.in");
            assert !Validation.validateEmail("bad-email");
            assert Validation.validatePassword("Midhun@123");
            assert !Validation.validatePassword("short");
            assert Validation.validateCategory("Computer Lab");
            assert !Validation.validateCategory("");
            assert Validation.validateDescription("This is a valid long description for complaint.");
            assert !Validation.validateDescription("short");
            assert Validation.validateLocation("Block A Room 101");
            assert !Validation.validateLocation("");
            System.out.println("PASSED");

            // 3. DataRepository Default Seeds
            System.out.print("[TEST 3] DataRepository Seed Account & Seed Complaints... ");
            DataRepository repo = DataRepository.getInstance();
            Student defaultStudent = repo.getStudent("26MCAB59");
            assert defaultStudent != null;
            assert defaultStudent.getStudentName().equals("Midhun K");
            Complaint defaultComplaint = repo.getComplaint(101);
            assert defaultComplaint != null;
            assert defaultComplaint.getStudentId().equals("26MCAB59");
            System.out.println("PASSED");

            // 4. Student Registration
            System.out.print("[TEST 4] StudentService Register New Student... ");
            StudentService studentService = new StudentService();
            if (!repo.isStudentIdRegistered("26MCAB60")) {
                Student newStudent = studentService.register(
                        "26MCAB60",
                        "Aravind S",
                        "aravind@kjit.ac.in",
                        "Aravind@123",
                        "Aravind@123"
                );
                assert newStudent != null;
                assert newStudent.getStudentId().equals("26MCAB60");
            }
            System.out.println("PASSED");

            // 5. Duplicate Registration Rejection
            System.out.print("[TEST 5] Duplicate Registration Rejection... ");
            boolean duplicateBlocked = false;
            try {
                studentService.register(
                        "26MCAB60",
                        "Aravind S Duplicate",
                        "aravind.dup@kjit.ac.in",
                        "Aravind@123",
                        "Aravind@123"
                );
            } catch (IllegalArgumentException e) {
                duplicateBlocked = true;
            }
            assert duplicateBlocked;
            System.out.println("PASSED");

            // 6. Student Authentication
            System.out.print("[TEST 6] StudentService Authentication... ");
            Student authStudent = studentService.authenticate("26MCAB60", "Aravind@123");
            assert authStudent != null;
            assert authStudent.getStudentName().equals("Aravind S");

            boolean badPassBlocked = false;
            try {
                studentService.authenticate("26MCAB60", "WrongPass@999");
            } catch (IllegalArgumentException e) {
                badPassBlocked = true;
            }
            assert badPassBlocked;
            System.out.println("PASSED");

            // 7. Complaint Registration WITHOUT Manual ID (Auto-Generated ID)
            System.out.print("[TEST 7] Complaint Registration without Manual ID... ");
            ComplaintService complaintService = new ComplaintService();
            Complaint autoComplaint = new Complaint(
                    0, // No manual ID entered by student
                    "26MCAB60",
                    "Aravind S",
                    "Library",
                    "New reference books for Semester 1 are not available in the rack.",
                    "Central Library 2nd Floor",
                    "Pending"
            );
            complaintService.addComplaint(autoComplaint);
            int assignedId = autoComplaint.getComplaintId();
            assert assignedId > 0;
            System.out.println("PASSED (Auto-assigned unique Complaint ID: #" + assignedId + ")");

            // 8. Search and View Complaint
            System.out.print("[TEST 8] Complaint Search by ID... ");
            Complaint searched = complaintService.searchComplaint(assignedId);
            assert searched != null;
            assert searched.getComplaintId() == assignedId;
            assert searched.getStudentId().equals("26MCAB60");
            assert searched.getCategory().equals("Library");
            assert searched.getStatus().equals("Pending");
            System.out.println("PASSED");

            // 9. Admin Status Lifecycle Updates (Pending -> In Progress -> Resolved)
            System.out.print("[TEST 9] Admin Status Lifecycle Updates... ");
            boolean updatedProg = complaintService.updateStatus(assignedId, "In Progress");
            assert updatedProg;
            assert complaintService.searchComplaint(assignedId).getStatus().equals("In Progress");

            boolean updatedRes = complaintService.updateStatus(assignedId, "Resolved");
            assert updatedRes;
            assert complaintService.searchComplaint(assignedId).getStatus().equals("Resolved");
            System.out.println("PASSED");

            // 10. Student's My Complaints Isolation
            System.out.print("[TEST 10] Student My Complaints Retrieval... ");
            List<Complaint> myComplaints = repo.getComplaintsByStudent("26MCAB60");
            assert myComplaints != null && !myComplaints.isEmpty();
            boolean foundAssigned = false;
            for (Complaint c : myComplaints) {
                if (c.getComplaintId() == assignedId) {
                    foundAssigned = true;
                    break;
                }
            }
            assert foundAssigned;
            System.out.println("PASSED (Found " + myComplaints.size() + " complaint(s) for 26MCAB60)");

            // 11. Statistics verification
            System.out.print("[TEST 11] Repository Statistics Counters... ");
            assert repo.getTotalComplaintsCount() >= 5;
            System.out.println("PASSED (Total: " + repo.getTotalComplaintsCount()
                    + ", Pending: " + repo.getPendingComplaintsCount()
                    + ", In Progress: " + repo.getInProgressComplaintsCount()
                    + ", Resolved: " + repo.getResolvedComplaintsCount() + ")");

            System.out.println("==================================================");
            System.out.println("ALL 11 UNIT & INTEGRATION TESTS PASSED!");
            System.out.println("==================================================");

        } catch (Throwable t) {
            System.err.println("TEST FAILURE: " + t.getMessage());
            t.printStackTrace();
            System.exit(1);
        }
    }
}
