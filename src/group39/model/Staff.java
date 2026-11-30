package group39.model;

import java.time.LocalDate;

/** Common superclass for all staff accounts. */
public abstract class Staff extends User {
    protected Staff(String id, String username, String password, String fullName,
                    String phone, String email, AccountStatus status, LocalDate createdDate) {
        super(id, username, password, fullName, phone, email, status, createdDate);
    }
}
