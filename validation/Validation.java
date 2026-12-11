package validation;

public class Validation {

    // Student ID Non-empty Validation (Preserved from Phase 1)
    public static boolean validateStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            System.out.println("Student ID cannot be empty.");
            return false;
        }
        return true;
    }

    // Student ID University Pattern Validation (e.g. 26MCAB59)
    public static boolean validateStudentIdFormat(String studentId) {
        if (!validateStudentId(studentId)) {
            return false;
        }
        return studentId.trim().toUpperCase().matches("^[0-9]{2}[A-Z0-9]{4,10}$");
    }

    // Student Name Validation (Preserved from Phase 1)
    public static boolean validateStudentName(String studentName) {
        if (studentName == null || studentName.trim().isEmpty()) {
            System.out.println("Student name cannot be empty.");
            return false;
        }
        return studentName.trim().matches("^[a-zA-Z ]+$");
    }

    // Email Address Validation
    public static boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    // Password Validation (at least 8 chars)
    public static boolean validatePassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        return true;
    }

    // Category Validation (Preserved from Phase 1)
    public static boolean validateCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            System.out.println("Category cannot be empty.");
            return false;
        }
        return true;
    }

    // Description Validation (Preserved from Phase 1 - min 10 chars)
    public static boolean validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            System.out.println("Description cannot be empty.");
            return false;
        }

        if (description.trim().length() < 10) {
            System.out.println("Description should contain at least 10 characters.");
            return false;
        }

        return true;
    }

    // Location Validation (Preserved from Phase 1)
    public static boolean validateLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            System.out.println("Location cannot be empty.");
            return false;
        }
        return true;
    }

    // Validate all complaint details (Preserved from Phase 1)
    public static boolean validateComplaint(String studentId,
                                            String studentName,
                                            String category,
                                            String description,
                                            String location) {

        return validateStudentId(studentId)
                && validateStudentName(studentName)
                && validateCategory(category)
                && validateDescription(description)
                && validateLocation(location);
    }
}

