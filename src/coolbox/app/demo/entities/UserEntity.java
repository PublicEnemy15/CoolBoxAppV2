package coolbox.app.demo.entities;

import java.sql.Timestamp;

public record UserEntity(
    int userId,
    String username,
    String email,
    String password,
    String role,
    boolean active,
    Timestamp created
) {}
