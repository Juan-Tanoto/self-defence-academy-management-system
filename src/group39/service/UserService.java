package group39.service;

import group39.model.AccountStatus;
import group39.model.Administrator;
import group39.model.Role;
import group39.model.User;
import group39.model.Student;
import group39.model.Staff;
import group39.model.Instructor;
import group39.model.FacilitiesOfficer;
import group39.model.AttendanceOfficer;
import group39.model.Discipline;
import group39.util.DateUtil;
import group39.util.FileHandler;
import group39.util.IdGenerator;
import group39.util.Validator;
import java.util.ArrayList;
import java.util.List;

/** Stateless service for users.txt. Every operation reads the current file state. */
public class UserService {
    // All user roles are stored in the same text file.
    public static final String FILE = "users.txt";
    // The column order must match User.fromFileLine().
    public static final String HEADER = "userId|username|password|fullName|role|phone|email|discipline|status|createdDate";

    public UserService() {
        // Create users.txt with its header if missing.
        FileHandler.ensureFile(FILE, HEADER);
    }

    // ================ LOGIN AND USER SEARCH ================
    // Check username, password and ACTIVE status. Return null if login fails.
    public User authenticate(String username, String password) {
        if (username == null || password == null) return null;
        // Ignore surrounding spaces in the username.
        String target = username.trim();
        for (User user : readUsers()) {
            // Username is case-insensitive; password is case-sensitive.
            if (user.getUsername().equalsIgnoreCase(target)
                    && user.getPassword().equals(password)
                    && user.getStatus() == AccountStatus.ACTIVE) {
                return user;
            }
        }
        return null;
    }

    // Find a user by ID, including inactive accounts.
    public User findById(String userId) {
        if (userId == null) return null;
        String target = userId.trim();
        for (User user : readUsers()) {
            if (user.getUserId().equalsIgnoreCase(target)) return user;
        }
        return null;
    }

    // Return all users of the requested role, including inactive accounts.
    public List<User> findByRole(Role role) {
        // Collect matching users in a new list.
        List<User> result = new ArrayList<>();
        if (role == null) return result;
        for (User user : readUsers()) {
            if (user.getRole() == role) result.add(user);
        }
        return result;
    }

    // ================ ADMINISTRATOR CRUD (Manager) ================
    /** Creates an ACTIVE administrator. Username uniqueness is global across all roles. */
    public Administrator addAdministrator(String username, String password, String fullName,
                                          String phone, String email) {
        // Validate and clean the input before saving.
        String cleanUsername = validateUsername(username);
        String cleanPassword = validatePassword(password, false);
        String cleanName = validateName(fullName);
        String cleanPhone = validatePhone(phone);
        String cleanEmail = validateEmail(email);
        List<String> lines = FileHandler.readLines(FILE);
        // Reject duplicate usernames, even for inactive accounts.
        ensureUniqueUsername(lines, cleanUsername, null);

        // Generate the next administrator ID.
        String id = IdGenerator.next(FILE, "ADM");
        // Create an ACTIVE account with today’s creation date.
        Administrator administrator = new Administrator(id, cleanUsername, cleanPassword,
                cleanName, cleanPhone, cleanEmail, AccountStatus.ACTIVE, DateUtil.today());
        // Convert the object to text and append it to users.txt.
        FileHandler.appendLine(FILE, administrator.toFileLine());
        return administrator;
    }

    /** Updates an administrator; a blank password means keep the current password. */
    public Administrator updateAdministrator(String administratorId, String username,
                                             String password, String fullName,
                                             String phone, String email) {
        String id = Validator.requireText("Administrator ID", administratorId, 1, 20);
        // Validate and clean the input before saving.
        String cleanUsername = validateUsername(username);
        String cleanName = validateName(fullName);
        String cleanPhone = validatePhone(phone);
        String cleanEmail = validateEmail(email);
        // Blank password means keep the existing password.
        String cleanPassword = (password == null || password.trim().isEmpty())
                ? null : validatePassword(password, false);

        List<String> lines = FileHandler.readLines(FILE);
        // Ignore the account being updated when checking duplicates.
        ensureUniqueUsername(lines, cleanUsername, id);
        // Build a replacement list containing all records.
        List<String> updated = new ArrayList<>();
        Administrator result = null;
        // Go through each record in the file.
        for (String line : lines) {
            // Split the record into columns; -1 keeps trailing empty values.
            String[] columns = line.split("\\|", -1);
            if (columns.length > 0 && columns[0].equalsIgnoreCase(id)) {
                // Convert the matching text record into a User object.
                User parsed = User.fromFileLine(line);
                // Reject accounts of the wrong role.
                if (!(parsed instanceof Administrator)) {
                    throw new IllegalArgumentException("Administrator was not found.");
                }
                Administrator current = (Administrator) parsed;
                // Update editable fields using setters (encapsulation).
                current.setUsername(cleanUsername);
                current.setFullName(cleanName);
                current.setPhone(cleanPhone);
                current.setEmail(cleanEmail);
                // Change the password only when a new one was supplied.
                if (cleanPassword != null) current.setPassword(cleanPassword);
                // Remember the updated object to return to the caller.
                result = current;
                updated.add(current.toFileLine());
            } else {
                // Keep unrelated records unchanged.
                updated.add(line);
            }
        }
        if (result == null) throw new IllegalArgumentException("Administrator was not found.");
        // Rewrite users.txt with the header and all updated records.
        FileHandler.writeAll(FILE, HEADER, updated);
        return result;
    }
    
/** Soft-deletes an administrator by changing ACTIVE to INACTIVE. */
    public void deactivateAdministrator(String administratorId) {
        String id = Validator.requireText("Administrator ID", administratorId, 1, 20);
        List<String> lines = FileHandler.readLines(FILE);
        // Build a replacement list containing all records.
        List<String> updated = new ArrayList<>();
        // Track whether the requested account exists.
        boolean found = false;
        // Go through each record in the file.
        for (String line : lines) {
            // Split the record into columns; -1 keeps trailing empty values.
            String[] columns = line.split("\\|", -1);
            if (columns.length > 0 && columns[0].equalsIgnoreCase(id)) {
                // Convert the matching text record into a User object.
                User parsed = User.fromFileLine(line);
                // Reject accounts of the wrong role.
                if (!(parsed instanceof Administrator)) {
                    throw new IllegalArgumentException("Administrator was not found.");
                }
                Administrator administrator = (Administrator) parsed;
                if (administrator.getStatus() == AccountStatus.INACTIVE) {
                    throw new IllegalArgumentException("Administrator is already inactive.");
                }
                // Soft delete: keep the ID and history, but block login.
                administrator.setStatus(AccountStatus.INACTIVE);
                updated.add(administrator.toFileLine());
                found = true;
            } else {
                // Keep unrelated records unchanged.
                updated.add(line);
            }
        }
        if (!found) throw new IllegalArgumentException("Administrator was not found.");
        // Rewrite users.txt with the header and all updated records.
        FileHandler.writeAll(FILE, HEADER, updated);
    }
    
    // ================ STUDENT CRUD (Administrator) ================
    // Create a new student account with an STU ID.
    public Student addStudent(String username,
            String password, String fullName,
            String phone, String email) {

        // 1. Validate input
        String cleanUsername = validateUsername(username);
        String cleanPassword = validatePassword(password, false);
        String cleanName = validateName(fullName);
        String cleanPhone = validatePhone(phone);
        String cleanEmail = validateEmail(email);

        // 2. Check duplicate username
        List<String> lines = FileHandler.readLines(FILE);
        // Reject duplicate usernames, even for inactive accounts.
        ensureUniqueUsername(lines, cleanUsername, null);

        // 3. Generate student ID
        String id = IdGenerator.next(FILE, "STU");

        // 4. Create student object
        Student student = new Student(
            id, cleanUsername, cleanPassword,
            cleanName, cleanPhone, cleanEmail,
            AccountStatus.ACTIVE, DateUtil.today()
        );

        // 5. Save to text file
        FileHandler.appendLine(FILE, student.toFileLine());

        return student;
    }

    // Update student details; leave password unchanged if blank.
    public Student updateStudent(String studentId, String username,
            String password, String fullName,
            String phone, String email) {

        String id = Validator.requireText("Student ID", studentId, 1, 20);

        // Validate and clean the input before saving.
        String cleanUsername = validateUsername(username);
        String cleanName = validateName(fullName);
        String cleanPhone = validatePhone(phone);
        String cleanEmail = validateEmail(email);

        // Blank password means keep the existing password.
        String cleanPassword = (password == null || password.trim().isEmpty())
                ? null : validatePassword(password, false);

        List<String> lines = FileHandler.readLines(FILE);
        // Ignore the account being updated when checking duplicates.
        ensureUniqueUsername(lines, cleanUsername, id);

        // Build a replacement list containing all records.
        List<String> updated = new ArrayList<>();
        Student result = null;

        // Go through each record in the file.
        for (String line : lines) {
            // Split the record into columns; -1 keeps trailing empty values.
            String[] columns = line.split("\\|", -1);

            if (columns.length > 0 && columns[0].equalsIgnoreCase(id)) {
                // Convert the matching text record into a User object.
                User parsed = User.fromFileLine(line);

                // Reject accounts of the wrong role.
                if (!(parsed instanceof Student)) {
                    throw new IllegalArgumentException("Student was not found.");
                }

                Student current = (Student) parsed;

                // Update editable fields using setters (encapsulation).
                current.setUsername(cleanUsername);
                current.setFullName(cleanName);
                current.setPhone(cleanPhone);
                current.setEmail(cleanEmail);

                // Change the password only when a new one was supplied.
                if (cleanPassword != null) {
                    current.setPassword(cleanPassword);
                }

                // Remember the updated object to return to the caller.
                result = current;
                updated.add(current.toFileLine());

            } else {
                // Keep unrelated records unchanged.
                updated.add(line);
            }
        }

        if (result == null) {
            throw new IllegalArgumentException("Student was not found.");
        }

        // Rewrite users.txt with the header and all updated records.
        FileHandler.writeAll(FILE, HEADER, updated);

        return result;
    }
   
    // Soft-delete a student without removing their record.
    public void deactivateStudent(String studentId) {

        String id = Validator.requireText("Student ID", studentId, 1, 20);

        List<String> lines = FileHandler.readLines(FILE);
        // Build a replacement list containing all records.
        List<String> updated = new ArrayList<>();

        // Track whether the requested account exists.
        boolean found = false;

        // Go through each record in the file.
        for (String line : lines) {
            // Split the record into columns; -1 keeps trailing empty values.
            String[] columns = line.split("\\|", -1);

            if (columns[0].equalsIgnoreCase(id)) {
                // Convert the matching text record into a User object.
                User parsed = User.fromFileLine(line);

                // Reject accounts of the wrong role.
                if (!(parsed instanceof Student)) {
                    throw new IllegalArgumentException("Student was not found.");
                }

                Student student = (Student) parsed;

                if (student.getStatus() == AccountStatus.INACTIVE) {
                    throw new IllegalArgumentException("Student is already inactive.");
                }

                // Soft delete: keep the ID and history, but block login.
                student.setStatus(AccountStatus.INACTIVE);

                updated.add(student.toFileLine());

                found = true;

            } else {
                // Keep unrelated records unchanged.
                updated.add(line);
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Student was not found.");
        }

        // Rewrite users.txt with the header and all updated records.
        FileHandler.writeAll(FILE, HEADER, updated);
    }

    // ================ STAFF CRUD (Administrator) ================
    // Create one of the three allowed staff roles.
    public Staff addStaff(Role role, String username,
            String password, String fullName,
            String phone, String email, Discipline discipline) {

        // Validate and clean the input before saving.
        String cleanUsername = validateUsername(username);
        String cleanPassword = validatePassword(password, false);
        String cleanName = validateName(fullName);
        String cleanPhone = validatePhone(phone);
        String cleanEmail = validateEmail(email);

        List<String> lines = FileHandler.readLines(FILE);
        // Reject duplicate usernames, even for inactive accounts.
        ensureUniqueUsername(lines, cleanUsername, null);

        // A Staff reference can hold any of the allowed staff subclasses.
        Staff staff;

        // Create the matching subclass with its role-specific ID prefix.
        if (role == Role.INSTRUCTOR) {

            // Instructors must have a discipline.
            if (discipline == null) {
                throw new IllegalArgumentException(
                        "Discipline is required.");
            }

            staff = new Instructor(
                    IdGenerator.next(FILE, "INS"),
                    cleanUsername, cleanPassword,
                    cleanName, cleanPhone, cleanEmail,
                    AccountStatus.ACTIVE, DateUtil.today(),
                    discipline);

        } else if (role == Role.FACILITIES_OFFICER) {

            staff = new FacilitiesOfficer(
                    IdGenerator.next(FILE, "FAC"),
                    cleanUsername, cleanPassword,
                    cleanName, cleanPhone, cleanEmail,
                    AccountStatus.ACTIVE, DateUtil.today());

        } else if (role == Role.ATTENDANCE_OFFICER) {

            staff = new AttendanceOfficer(
                    IdGenerator.next(FILE, "ATT"),
                    cleanUsername, cleanPassword,
                    cleanName, cleanPhone, cleanEmail,
                    AccountStatus.ACTIVE, DateUtil.today());

        } else {
            throw new IllegalArgumentException(
                    "Invalid staff role.");
        }

        // Convert the object to text and append it to users.txt.
        FileHandler.appendLine(FILE, staff.toFileLine());

        return staff;
    }

    // Update staff details without changing the role or ID.
    public Staff updateStaff(String staffId, String username,
        String password, String fullName,
        String phone, String email, Discipline discipline) {

        String id = Validator.requireText("Staff ID", staffId, 1, 20);

        // Validate and clean the input before saving.
        String cleanUsername = validateUsername(username);
        String cleanName = validateName(fullName);
        String cleanPhone = validatePhone(phone);
        String cleanEmail = validateEmail(email);

        // Blank password means keep the existing password.
        String cleanPassword = (password == null || password.trim().isEmpty())
                ? null : validatePassword(password, false);

        List<String> lines = FileHandler.readLines(FILE);
        // Ignore the account being updated when checking duplicates.
        ensureUniqueUsername(lines, cleanUsername, id);

        // Build a replacement list containing all records.
        List<String> updated = new ArrayList<>();
        Staff result = null;

        // Go through each record in the file.
        for (String line : lines) {
            // Split the record into columns; -1 keeps trailing empty values.
            String[] columns = line.split("\\|", -1);

            if (columns[0].equalsIgnoreCase(id)) {

                // Load the account and check that its role is allowed.
                Staff current = requireManageableStaff(
                        User.fromFileLine(line));

                // Update editable fields using setters (encapsulation).
                current.setUsername(cleanUsername);
                current.setFullName(cleanName);
                current.setPhone(cleanPhone);
                current.setEmail(cleanEmail);

                // Change the password only when a new one was supplied.
                if (cleanPassword != null) {
                    current.setPassword(cleanPassword);
                }

                // Only instructors have a discipline field.
                if (current instanceof Instructor) {

                    // Instructors must have a discipline.
                    if (discipline == null) {
                        throw new IllegalArgumentException(
                                "Discipline is required.");
                    }

                    // Cast Staff to Instructor to access its discipline setter.
                    ((Instructor) current).setDiscipline(discipline);
                }

                // Remember the updated object to return to the caller.
                result = current;
                updated.add(current.toFileLine());

            } else {
                // Keep unrelated records unchanged.
                updated.add(line);
            }
        }

        if (result == null) {
            throw new IllegalArgumentException("Staff was not found.");
        }

        // Rewrite users.txt with the header and all updated records.
        FileHandler.writeAll(FILE, HEADER, updated);

        return result;
    }

    // Load file records as User objects; skip and log invalid records.
    private List<User> readUsers() {
        List<User> users = new ArrayList<>();
        for (String line : FileHandler.readLines(FILE)) {
            try {
                users.add(User.fromFileLine(line));
            } catch (IllegalArgumentException ex) {
                System.err.println("Skipping invalid users.txt record: " + ex.getMessage());
            }
        }
        return users;
    }

    // Soft-delete a staff account, preserving its record.
    public void deactivateStaff(String staffId) {

        String id = Validator.requireText("Staff ID", staffId, 1, 20);

        List<String> lines = FileHandler.readLines(FILE);
        // Build a replacement list containing all records.
        List<String> updated = new ArrayList<>();

        // Track whether the requested account exists.
        boolean found = false;

        // Go through each record in the file.
        for (String line : lines) {
            // Split the record into columns; -1 keeps trailing empty values.
            String[] columns = line.split("\\|", -1);

            if (columns[0].equalsIgnoreCase(id)) {

                // Load the account and check that its role is allowed.
                Staff staff = requireManageableStaff(
                        User.fromFileLine(line));

                if (staff.getStatus() == AccountStatus.INACTIVE) {
                    throw new IllegalArgumentException(
                            "Staff is already inactive.");
                }

                // Soft delete: keep the ID and history, but block login.
                staff.setStatus(AccountStatus.INACTIVE);

                updated.add(staff.toFileLine());

                found = true;

            } else {
                // Keep unrelated records unchanged.
                updated.add(line);
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Staff was not found.");
        }

        // Rewrite users.txt with the header and all updated records.
        FileHandler.writeAll(FILE, HEADER, updated);
    }

    // Allow only instructors, facilities officers and attendance officers.
    private Staff requireManageableStaff(User user) {

        if (user instanceof Instructor
                || user instanceof FacilitiesOfficer
                || user instanceof AttendanceOfficer) {

            return (Staff) user;
        }

        throw new IllegalArgumentException(
                "Staff was not found or role is not allowed.");
    }
    
    // ================ USERNAME AND INPUT VALIDATION ================
    // Check username uniqueness across all roles, excluding the account being edited.
    private void ensureUniqueUsername(List<String> lines, String username, String excludedId) {
        // Go through each record in the file.
        for (String line : lines) {
            // Split the record into columns; -1 keeps trailing empty values.
            String[] columns = line.split("\\|", -1);
            // Do not count the account being edited as a duplicate.
            boolean isExcludedRecord = excludedId != null && columns.length > 0
                    && columns[0].equalsIgnoreCase(excludedId);
            if (columns.length > 1 && columns[1].equalsIgnoreCase(username) && !isExcludedRecord) {
                throw new IllegalArgumentException("Username is already in use.");
            }
        }
    }

    // Username: 4–20 letters, numbers or underscores.
    private String validateUsername(String value) {
        String clean = Validator.requireText("Username", value, 4, 20);
        if (!Validator.isValidUsername(clean)) {
            throw new IllegalArgumentException("Username must contain 4-20 letters, numbers, or underscores.");
        }
        return clean;
    }

    // Password: 6–50 characters; allow blank only when optional.
    private String validatePassword(String value, boolean optional) {
        if (optional && (value == null || value.trim().isEmpty())) return "";
        String clean = Validator.requireText("Password", value, 6, 50);
        if (!Validator.isValidPassword(clean)) {
            throw new IllegalArgumentException("Password must be at least 6 characters and must not contain the | character.");
        }
        return clean;
    }

    // Full name: 2–50 characters, with permitted name punctuation.
    private String validateName(String value) {
        String clean = Validator.requireText("Full Name", value, 2, 50);
        if (!Validator.isValidPersonName(clean)) {
            throw new IllegalArgumentException("Full Name may contain letters, spaces, periods, apostrophes, and hyphens only.");
        }
        return clean;
    }

    // Phone: 9–12 digits.
    private String validatePhone(String value) {
        String clean = Validator.requireText("Phone", value, 9, 12);
        if (!Validator.isValidPhone(clean)) {
            throw new IllegalArgumentException("Phone must contain 9-12 digits.");
        }
        return clean;
    }

    // Email: check length and format.
    private String validateEmail(String value) {
        String clean = Validator.requireText("Email", value, 5, 254);
        if (!Validator.isValidEmail(clean)) {
            throw new IllegalArgumentException("Email format is invalid.");
        }
        return clean;
    }
}
