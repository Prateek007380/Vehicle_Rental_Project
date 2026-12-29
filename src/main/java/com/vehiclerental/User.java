package com.vehiclerental;

/**
 * Immutable account record representing a user in the rental system.
 *
 * @param id unique user identifier
 * @param name display name
 * @param email contact email address (must contain {@code @})
 * @param passwordHash non-blank password placeholder or hash
 * @param role assigned access role
 * @param active whether the account is currently active
 */
record User(UserId id, String name, String email, String passwordHash, Role role, boolean active) {
    User {
        Contracts.required(id, "User ID");
        Contracts.text(name, "Name");
        Contracts.text(email, "Email");
        if (!email.contains("@")) throw new IllegalArgumentException("Enter a valid email");
        Contracts.text(passwordHash, "Password placeholder");
        Contracts.required(role, "Role");
    }
}
