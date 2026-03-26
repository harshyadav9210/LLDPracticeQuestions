package com.example.LLD.FlipkartLLD.BugBounty;

class User {
    private final String name;
    private final String email;
    private final String role;

    User(String encoded) {
        // Parse "name=user1,email=user1@fk.com,role=admin"
        String parsedName = "";
        String parsedEmail = "";
        String parsedRole = "";
        for (String part : encoded.split(",")) {
            String[] kv = part.split("=", 2);
            switch (kv[0]) {
                case "name"  -> parsedName = kv[1];
                case "email" -> parsedEmail = kv[1];
                case "role"  -> parsedRole = kv[1];
            }
        }
        this.name = parsedName;
        this.email = parsedEmail;
        this.role = parsedRole;
    }

    String getName()  { return name; }
    String getEmail() { return email; }
    String getRole()  { return role; }

    boolean isAdmin() { return "admin".equals(role); }
}

