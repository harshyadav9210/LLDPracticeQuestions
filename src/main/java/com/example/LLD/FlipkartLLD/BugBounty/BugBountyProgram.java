package com.example.LLD.FlipkartLLD.BugBounty;

import java.util.*;

class BugBountyProgram {
    private final Map<String, User> users = new HashMap<>();
    private final Map<String, BugReport> reports = new LinkedHashMap<>();    // preserves insertion order

    // Valid status transitions: fromStatus → Set of allowed toStatuses
    private static final Map<String, Set<String>> VALID_TRANSITIONS = Map.of(
            "Open",         Set.of("ReportReview"),
            "ReportReview", Set.of("Rejected", "Acknowledged"),
            "Rejected",     Set.of("Closed"),
            "Acknowledged", Set.of("BountyReview"),
            "BountyReview", Set.of("BountyPaid"),
            "BountyPaid",   Set.of("Closed")
    );

    BugBountyProgram(List<String> preloadedUsers) {
        for (String encoded : preloadedUsers) {
            User user = new User(encoded);
            users.put(user.getName(), user);
        }
    }

    // --------- CREATE BUG REPORT ---------

    String createBugReport(String title, String createdByUser, List<String> fields) {
        if (!users.containsKey(createdByUser)) return "ERROR_INVALID_USER";
        if (title == null || title.isEmpty() || reports.containsKey(title)) return "ERROR_DUPLICATE_TITLE";

        // Parse fields
        Map<String, String> fieldMap = parseKeyValues(fields);

        String description = fieldMap.get("description");
        String severity = fieldMap.get("severity");
        String reporterEmail = fieldMap.get("reporterEmail");

        // All three are required and non-empty
        if (description == null || description.isEmpty()
                || severity == null || severity.isEmpty()
                || reporterEmail == null || reporterEmail.isEmpty()) {
            return "ERROR_MISSING_REQUIRED_FIELDS";
        }

        BugReport report = new BugReport(title, description, severity, reporterEmail);
        reports.put(title, report);
        return "OK";
    }

    // --------- UPDATE BUG REPORT ---------

    String updateBugReport(String title, String updatedByUser, List<String> updates) {
        if (!users.containsKey(updatedByUser)) return "ERROR_INVALID_USER";
        BugReport report = reports.get(title);
        if (report == null) return "ERROR_NOT_FOUND";

        Map<String, String> updateMap = parseKeyValues(updates);

        // Validate assignedUser if present
        if (updateMap.containsKey("assignedUser")) {
            String assignee = updateMap.get("assignedUser");
            if (!users.containsKey(assignee)) return "ERROR_INVALID_USER_FOR_ASSIGNMENT";
        }

        // Validate status transition if present
        if (updateMap.containsKey("status")) {
            String newStatus = updateMap.get("status");

            // Only assigned user can change status
            if (!updatedByUser.equals(report.getAssignedUser())) return "ERROR_FORBIDDEN";

            // Check valid transition
            Set<String> allowed = VALID_TRANSITIONS.getOrDefault(report.getStatus(), Set.of());
            if (!allowed.contains(newStatus)) return "ERROR_INVALID_TRANSITION";
        }

        // All validations passed — apply updates
        if (updateMap.containsKey("description"))   report.setDescription(updateMap.get("description"));
        if (updateMap.containsKey("severity"))       report.setSeverity(updateMap.get("severity"));
        if (updateMap.containsKey("bountyAmount"))   report.setBountyAmount(Long.parseLong(updateMap.get("bountyAmount")));
        if (updateMap.containsKey("assignedUser"))   report.setAssignedUser(updateMap.get("assignedUser"));
        if (updateMap.containsKey("status"))         report.setStatus(updateMap.get("status"));
        if (updateMap.containsKey("comment"))        report.addComment(updateMap.get("comment"));

        return "OK";
    }

    // --------- DELETE BUG REPORT ---------

    String deleteBugReport(String title, String deletedByUser) {
        if (!users.containsKey(deletedByUser)) return "ERROR_INVALID_USER";
        if (!reports.containsKey(title)) return "ERROR_NOT_FOUND";

        User user = users.get(deletedByUser);
        if (!user.isAdmin()) return "ERROR_FORBIDDEN";

        reports.remove(title);
        return "OK";
    }

    // --------- LIST BUG REPORTS ---------

    List<String> listBugReports(String viewType, String requestedByUser) {
        if (!users.containsKey(requestedByUser)) return new ArrayList<>();

        List<String> result = new ArrayList<>();
        for (BugReport report : reports.values()) {
            boolean include = switch (viewType) {
                case "all"                      -> true;
                case "assignedToMe"             -> requestedByUser.equals(report.getAssignedUser());
                case "assignedToMe:completed"   -> requestedByUser.equals(report.getAssignedUser()) && report.isClosed();
                case "assignedToMe:incomplete"  -> requestedByUser.equals(report.getAssignedUser()) && !report.isClosed();
                default                         -> false;
            };

            if (include) {
                result.add(report.toDisplayString());
            }
        }
        return result;
    }

    // --------- HELPER ---------

    private Map<String, String> parseKeyValues(List<String> entries) {
        Map<String, String> map = new LinkedHashMap<>();
        if (entries == null) return map;
        for (String entry : entries) {
            String[] kv = entry.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }
}

