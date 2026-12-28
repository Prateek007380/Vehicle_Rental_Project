package com.vehiclerental;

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
