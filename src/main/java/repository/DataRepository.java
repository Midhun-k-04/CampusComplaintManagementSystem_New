package repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import model.Complaint;
import model.Student;
import util.PasswordUtil;

/**
 * Thread-safe persistent data repository for CampusCare New.
 * Handles storage and retrieval of Students and Complaints.
 * Persists data to disk to survive Tomcat restarts under an isolated campuscare_new_data store.
 */
public class DataRepository {

    private static volatile DataRepository instance;

    private final Map<String, Student> students = new ConcurrentHashMap<>();
    private final Map<Integer, Complaint> complaints = new ConcurrentHashMap<>();
    private final AtomicInteger nextComplaintId = new AtomicInteger(101);

    private File dataDirectory;
    private File studentsFile;
    private File complaintsFile;

    private DataRepository() {
        resolveDataDirectory();
        loadDataFromDisk();
        ensureSeedData();
    }

    public static DataRepository getInstance() {
        if (instance == null) {
            synchronized (DataRepository.class) {
                if (instance == null) {
                    instance = new DataRepository();
                }
            }
        }
        return instance;
    }

    /**
     * Resolves a writeable persistence directory on the host environment.
     * Uses campuscare_new_data to keep data completely isolated from the original CampusCare project.
     */
    private void resolveDataDirectory() {
        List<File> candidates = new ArrayList<>();

        // 1. Tomcat temp directory
        String catalinaBase = System.getProperty("catalina.base");
        if (catalinaBase != null && !catalinaBase.trim().isEmpty()) {
            candidates.add(new File(catalinaBase, "temp" + File.separator + "campuscare_new_data"));
        }

        // 2. System java.io.tmpdir
        String tmpDir = System.getProperty("java.io.tmpdir");
        if (tmpDir != null && !tmpDir.trim().isEmpty()) {
            candidates.add(new File(tmpDir, "campuscare_new_data"));
        }

        // 3. User home directory
        String userHome = System.getProperty("user.home");
        if (userHome != null && !userHome.trim().isEmpty()) {
            candidates.add(new File(userHome, ".campuscare_new_data"));
        }

        // 4. Current application working directory
        candidates.add(new File("campuscare_new_data"));

        for (File candidate : candidates) {
            try {
                if (!candidate.exists()) {
                    candidate.mkdirs();
                }
                File probe = new File(candidate, ".probe_" + System.currentTimeMillis());
                if (probe.createNewFile()) {
                    probe.delete();
                    this.dataDirectory = candidate;
                    System.out.println("[CampusCare New DataRepository] Using storage directory: " + candidate.getAbsolutePath());
                    break;
                }
            } catch (Exception ignored) {
                // Try next candidate
            }
        }

        if (this.dataDirectory == null) {
            this.dataDirectory = new File(".");
        }

        this.studentsFile = new File(this.dataDirectory, "students.dat");
        this.complaintsFile = new File(this.dataDirectory, "complaints.dat");
    }

    /**
     * Loads existing student and complaint records from disk.
     */
    @SuppressWarnings("unchecked")
    private synchronized void loadDataFromDisk() {
        if (studentsFile != null && studentsFile.exists() && studentsFile.length() > 0) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(studentsFile))) {
                Object obj = ois.readObject();
                if (obj instanceof Map) {
                    Map<String, Student> loaded = (Map<String, Student>) obj;
                    students.putAll(loaded);
                    System.out.println("[CampusCare New DataRepository] Loaded " + students.size() + " student(s) from disk.");
                }
            } catch (Exception e) {
                System.err.println("[CampusCare New DataRepository] Warning: Could not read students.dat: " + e.getMessage());
            }
        }

        if (complaintsFile != null && complaintsFile.exists() && complaintsFile.length() > 0) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(complaintsFile))) {
                Object obj = ois.readObject();
                if (obj instanceof Map) {
                    Map<Integer, Complaint> loaded = (Map<Integer, Complaint>) obj;
                    complaints.putAll(loaded);
                    System.out.println("[CampusCare New DataRepository] Loaded " + complaints.size() + " complaint(s) from disk.");

                    // Update nextComplaintId sequence
                    int maxId = 100;
                    for (Integer id : complaints.keySet()) {
                        if (id != null && id > maxId) {
                            maxId = id;
                        }
                    }
                    nextComplaintId.set(maxId + 1);
                }
            } catch (Exception e) {
                System.err.println("[CampusCare New DataRepository] Warning: Could not read complaints.dat: " + e.getMessage());
            }
        }
    }

    /**
     * Seeds initial default testing accounts and tickets if repository is empty.
     */
    private synchronized void ensureSeedData() {
        boolean changed = false;

        // Default Phase 4 test credentials verified in practical report
        String defaultStudentId = "26MCAB59";
        if (!students.containsKey(defaultStudentId)) {
            Student demoStudent = new Student(
                    defaultStudentId,
                    "Midhun K",
                    "midhun@kjit.ac.in",
                    PasswordUtil.hashPassword("Midhun@123")
            );
            students.put(defaultStudentId, demoStudent);
            changed = true;
            System.out.println("[CampusCare New DataRepository] Initialized default demo student: " + defaultStudentId);
        }

        // Default test complaints (101 to 104) matching project documentation
        if (!complaints.containsKey(101)) {
            Complaint demoComplaint = new Complaint(
                    101,
                    defaultStudentId,
                    "Midhun K",
                    "Computer Lab",
                    "Class screen is not working properly.",
                    "I MCA B",
                    "Pending"
            );
            complaints.put(101, demoComplaint);
            changed = true;
            System.out.println("[CampusCare New DataRepository] Initialized default demo complaint: 101");
        }

        if (!complaints.containsKey(102)) {
            Complaint demoComplaint2 = new Complaint(
                    102,
                    defaultStudentId,
                    "Midhun K",
                    "Computer Lab",
                    "Laboratory system unavailable during lab practicals.",
                    "Block A",
                    "In Progress"
            );
            complaints.put(102, demoComplaint2);
            changed = true;
            System.out.println("[CampusCare New DataRepository] Initialized default demo complaint: 102");
        }

        if (!complaints.containsKey(103)) {
            Complaint demoComplaint3 = new Complaint(
                    103,
                    defaultStudentId,
                    "Midhun K",
                    "Classroom",
                    "Classroom lighting issue in lecture hall.",
                    "Room 204",
                    "Resolved"
            );
            complaints.put(103, demoComplaint3);
            changed = true;
            System.out.println("[CampusCare New DataRepository] Initialized default demo complaint: 103");
        }

        if (!complaints.containsKey(104)) {
            Complaint demoComplaint4 = new Complaint(
                    104,
                    defaultStudentId,
                    "Midhun K",
                    "Library",
                    "Library network connectivity drops intermittently.",
                    "Central Library",
                    "In Progress"
            );
            complaints.put(104, demoComplaint4);
            changed = true;
            System.out.println("[CampusCare New DataRepository] Initialized default demo complaint: 104");
        }

        // Recalculate nextComplaintId sequence to guarantee unique sequential ID starting at least 105
        int maxId = 100;
        for (Integer id : complaints.keySet()) {
            if (id != null && id > maxId) {
                maxId = id;
            }
        }
        nextComplaintId.set(maxId + 1);

        if (changed) {
            persistToDisk();
        }
    }

    /**
     * Writes current state atomically to disk files.
     */
    public synchronized void persistToDisk() {
        if (dataDirectory == null) {
            return;
        }

        // Save students
        try {
            File tmpStudents = new File(dataDirectory, "students.tmp");
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tmpStudents))) {
                oos.writeObject(new HashMap<>(students));
            }
            Files.move(tmpStudents.toPath(), studentsFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("[CampusCare New DataRepository] Error persisting students to disk: " + e.getMessage());
        }

        // Save complaints
        try {
            File tmpComplaints = new File(dataDirectory, "complaints.tmp");
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tmpComplaints))) {
                oos.writeObject(new HashMap<>(complaints));
            }
            Files.move(tmpComplaints.toPath(), complaintsFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            System.err.println("[CampusCare New DataRepository] Error persisting complaints to disk: " + e.getMessage());
        }
    }

    // =========================================================================
    // STUDENT OPERATIONS
    // =========================================================================

    public boolean isStudentIdRegistered(String studentId) {
        if (studentId == null) return false;
        return students.containsKey(studentId.trim().toUpperCase());
    }

    public boolean isEmailRegistered(String email) {
        if (email == null) return false;
        String normalized = email.trim().toLowerCase();
        for (Student s : students.values()) {
            if (normalized.equalsIgnoreCase(s.getEmail())) {
                return true;
            }
        }
        return false;
    }

    public Student getStudent(String studentId) {
        if (studentId == null) return null;
        return students.get(studentId.trim().toUpperCase());
    }

    public synchronized boolean saveStudent(Student student) {
        if (student == null || student.getStudentId() == null || student.getStudentId().trim().isEmpty()) {
            return false;
        }
        String id = student.getStudentId().trim().toUpperCase();
        if (students.containsKey(id)) {
            return false; // Duplicate
        }
        students.put(id, student);
        persistToDisk();
        return true;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    // =========================================================================
    // COMPLAINT OPERATIONS
    // =========================================================================

    public Complaint getComplaint(int complaintId) {
        return complaints.get(complaintId);
    }

    public synchronized boolean saveComplaint(Complaint complaint) {
        if (complaint == null) {
            return false;
        }
        int id = complaint.getComplaintId();
        if (id <= 0) {
            int maxId = 100;
            for (Integer existingId : complaints.keySet()) {
                if (existingId != null && existingId > maxId) {
                    maxId = existingId;
                }
            }
            int generatedId = Math.max(nextComplaintId.get(), maxId + 1);
            nextComplaintId.set(generatedId + 1);
            complaint.setComplaintId(generatedId);
            id = generatedId;
        } else {
            if (complaints.containsKey(id)) {
                return false; // Duplicate ID
            }
            if (id >= nextComplaintId.get()) {
                nextComplaintId.set(id + 1);
            }
        }
        complaints.put(id, complaint);
        persistToDisk();
        return true;
    }

    public synchronized boolean updateComplaintStatus(int complaintId, String newStatus) {
        Complaint complaint = complaints.get(complaintId);
        if (complaint == null) {
            return false;
        }
        if (newStatus == null || newStatus.trim().isEmpty()) {
            return false;
        }
        complaint.setStatus(newStatus.trim());
        persistToDisk();
        return true;
    }

    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>(complaints.values());
        list.sort(Comparator.comparingInt(Complaint::getComplaintId));
        return list;
    }

    public List<Complaint> getComplaintsByStudent(String studentId) {
        if (studentId == null) return Collections.emptyList();
        String id = studentId.trim().toUpperCase();
        List<Complaint> list = new ArrayList<>();
        for (Complaint c : complaints.values()) {
            if (id.equalsIgnoreCase(c.getStudentId())) {
                list.add(c);
            }
        }
        list.sort((a, b) -> Integer.compare(b.getComplaintId(), a.getComplaintId()));
        return list;
    }

    public int getNextComplaintId() {
        return nextComplaintId.get();
    }

    public int getTotalComplaintsCount() {
        return complaints.size();
    }

    public int getPendingComplaintsCount() {
        int count = 0;
        for (Complaint c : complaints.values()) {
            if ("Pending".equalsIgnoreCase(c.getStatus())) count++;
        }
        return count;
    }

    public int getInProgressComplaintsCount() {
        int count = 0;
        for (Complaint c : complaints.values()) {
            if ("In Progress".equalsIgnoreCase(c.getStatus())) count++;
        }
        return count;
    }

    public int getResolvedComplaintsCount() {
        int count = 0;
        for (Complaint c : complaints.values()) {
            if ("Resolved".equalsIgnoreCase(c.getStatus())) count++;
        }
        return count;
    }

    public Map<String, Integer> getCategoryDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("Computer Lab", 0);
        map.put("Classroom", 0);
        map.put("Library", 0);
        map.put("Hostel", 0);
        map.put("Transport", 0);
        map.put("Other", 0);

        for (Complaint c : complaints.values()) {
            String cat = c.getCategory();
            if (cat == null || cat.trim().isEmpty()) {
                cat = "Other";
            }
            if (map.containsKey(cat)) {
                map.put(cat, map.get(cat) + 1);
            } else {
                map.put("Other", map.getOrDefault("Other", 0) + 1);
            }
        }
        return map;
    }
}
