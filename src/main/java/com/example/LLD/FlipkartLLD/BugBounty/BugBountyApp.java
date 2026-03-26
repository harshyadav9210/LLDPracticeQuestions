package com.example.LLD.FlipkartLLD.BugBounty;

import java.util.List;

public class BugBountyApp {
    public static void main(String[] args) {
        BugBountyProgram program = new BugBountyProgram(List.of(
                "name=user1,email=user1@fk.com,role=admin",
                "name=user2,email=user2@fk.com,role=agent"
        ));

        // === Example 1: Create BugReports ===
        System.out.println("=== Create ===");
        System.out.println(program.createBugReport("Bug Title 1", "user1",
                List.of("description=Bug Description 1", "severity=P0", "reporterEmail=reporter.b1@email.com")));  // OK
        System.out.println(program.createBugReport("Bug Title 2", "user1",
                List.of("description=Bug Description 2", "severity=P0", "reporterEmail=reporter.b2@email.com")));  // OK

        // === Example 2: Assign, status transitions, bounty, comment ===
        System.out.println("\n=== Update ===");
        System.out.println(program.updateBugReport("Bug Title 1", "user1", List.of("assignedUser=user1")));  // OK
        System.out.println(program.updateBugReport("Bug Title 2", "user1", List.of("assignedUser=user2")));  // OK
        System.out.println(program.updateBugReport("Bug Title 1", "user1", List.of("status=ReportReview"))); // OK
        System.out.println(program.updateBugReport("Bug Title 1", "user1", List.of("status=Acknowledged"))); // OK
        System.out.println(program.updateBugReport("Bug Title 1", "user1",
                List.of("status=BountyReview", "bountyAmount=1000", "comment=comment text 1")));              // OK

        // === Example 3: Admin delete + list views ===
        System.out.println("\n=== Delete + List ===");
        System.out.println(program.deleteBugReport("Bug Title 2", "user1"));  // OK (admin)

        System.out.println("\nall:");
        program.listBugReports("all", "user1").forEach(System.out::println);

        System.out.println("\nassignedToMe:");
        program.listBugReports("assignedToMe", "user1").forEach(System.out::println);

        System.out.println("\nassignedToMe:incomplete:");
        program.listBugReports("assignedToMe:incomplete", "user1").forEach(System.out::println);

        System.out.println("\nassignedToMe:completed:");
        program.listBugReports("assignedToMe:completed", "user1").forEach(System.out::println);

        // === Edge cases ===
        System.out.println("\n=== Edge Cases ===");
        System.out.println("Invalid user create:    " + program.createBugReport("X", "ghost", List.of("description=d", "severity=P0", "reporterEmail=e@e.com")));
        System.out.println("Duplicate title:        " + program.createBugReport("Bug Title 1", "user1", List.of("description=d", "severity=P0", "reporterEmail=e@e.com")));
        System.out.println("Missing fields:         " + program.createBugReport("New", "user1", List.of("description=d")));
        System.out.println("Non-admin delete:       " + program.deleteBugReport("Bug Title 1", "user2"));
        System.out.println("Invalid transition:     " + program.updateBugReport("Bug Title 1", "user1", List.of("status=Open")));
        System.out.println("Non-assigned status:    " + program.updateBugReport("Bug Title 1", "user2", List.of("status=BountyPaid")));
        System.out.println("Invalid assignee:       " + program.updateBugReport("Bug Title 1", "user1", List.of("assignedUser=ghost")));
    }
}

