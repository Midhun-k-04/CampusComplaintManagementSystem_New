package service;

import model.Student;
import repository.DataRepository;
import util.PasswordUtil;
import validation.Validation;

/**
 * Service managing student registration and authentication.
 */
public class StudentService {

    private final DataRepository repository;

    public StudentService() {
        this.repository = DataRepository.getInstance();
    }

    public Student register(String studentId, String studentName, String email,
                            String password, String confirmPassword) throws IllegalArgumentException {

        // 1. Empty field checks
        if (studentId == null || studentId.trim().isEmpty()
                || studentName == null || studentName.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()
                || confirmPassword == null || confirmPassword.isEmpty()) {
            throw new IllegalArgumentException("All fields are required.");
        }

        // 2. Student ID format check
        String normalizedId = studentId.trim().toUpperCase();
        if (!Validation.validateStudentIdFormat(normalizedId)) {
            throw new IllegalArgumentException("Invalid Student ID format. Example format: 26MCAB59");
        }

        // 3. Name check
        if (!Validation.validateStudentName(studentName)) {
            throw new IllegalArgumentException("Student Name must contain only letters and spaces.");
        }

        // 4. Email check
        String normalizedEmail = email.trim().toLowerCase();
        if (!Validation.validateEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Invalid email address format.");
        }

        // 5. Password length check
        if (!Validation.validatePassword(password)) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }

        // 6. Password match check
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        // 7. Duplicate Student ID check
        if (repository.isStudentIdRegistered(normalizedId)) {
            throw new IllegalArgumentException("Student ID " + normalizedId + " is already registered.");
        }

        // 8. Duplicate Email check
        if (repository.isEmailRegistered(normalizedEmail)) {
            throw new IllegalArgumentException("Email address " + normalizedEmail + " is already registered.");
        }

        // 9. Hash password & persist
        String passwordHash = PasswordUtil.hashPassword(password);
        Student student = new Student(normalizedId, studentName.trim(), normalizedEmail, passwordHash);

        boolean saved = repository.saveStudent(student);
        if (!saved) {
            throw new IllegalArgumentException("Unable to save student account. Please try again.");
        }

        return student;
    }

    public Student authenticate(String studentId, String password) throws IllegalArgumentException {
        if (studentId == null || studentId.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Student ID and password are required.");
        }

        String normalizedId = studentId.trim().toUpperCase();
        Student student = repository.getStudent(normalizedId);
        if (student == null) {
            throw new IllegalArgumentException("Invalid Student ID or Password.");
        }

        if (!PasswordUtil.verifyPassword(password, student.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid Student ID or Password.");
        }

        return student;
    }
}

