package com.civic.config;

import com.civic.model.*;
import com.civic.service.ComplaintService;
import com.civic.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Autowired
    private ComplaintService complaintService;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize if admin doesn't exist
        if (!userService.existsByUsername("admin")) {
            // Create admin user
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@civic.gov");
            admin.setPassword("admin123");
            admin.setFullName("System Administrator");
            admin.setPhoneNumber("555-0100");
            userService.registerAdmin(admin);
            System.out.println("Created admin user: admin / admin123");
        }

        // Create sample citizen
        User citizen1;
        if (!userService.existsByUsername("citizen1")) {
            citizen1 = new User();
            citizen1.setUsername("citizen1");
            citizen1.setEmail("john.doe@email.com");
            citizen1.setPassword("password123");
            citizen1.setFullName("John Doe");
            citizen1.setPhoneNumber("555-1234");
            citizen1 = userService.registerCitizen(citizen1);
            System.out.println("Created citizen user: citizen1 / password123");

            // Create sample complaints
            createSampleComplaints(citizen1);
        }

        // Create another citizen
        if (!userService.existsByUsername("citizen2")) {
            User citizen2 = new User();
            citizen2.setUsername("citizen2");
            citizen2.setEmail("jane.smith@email.com");
            citizen2.setPassword("password123");
            citizen2.setFullName("Jane Smith");
            citizen2.setPhoneNumber("555-5678");
            citizen2 = userService.registerCitizen(citizen2);
            System.out.println("Created citizen user: citizen2 / password123");

            // Create more complaints
            createMoreComplaints(citizen2);
        }
    }

    private void createSampleComplaints(User citizen) {
        Complaint c1 = new Complaint();
        c1.setTitle("Water supply interrupted");
        c1.setDescription("No water supply in the entire street for the past 3 days. This is causing severe inconvenience to residents.");
        c1.setCategory(ComplaintCategory.WATER_SUPPLY);
        c1.setLocation("123 Main Street, Downtown");
        complaintService.createComplaint(c1, citizen);

        Complaint c2 = new Complaint();
        c2.setTitle("Street lights not working");
        c2.setDescription("Street lights on Oak Avenue have been out for a week. The area is very dark and unsafe at night.");
        c2.setCategory(ComplaintCategory.STREET_LIGHTS);
        c2.setLocation("Oak Avenue between 5th and 6th Street");
        complaintService.createComplaint(c2, citizen);

        Complaint c3 = new Complaint();
        c3.setTitle("Large pothole on main road");
        c3.setDescription("There's a dangerous pothole that's causing vehicles to swerve. Several near-miss accidents have occurred.");
        c3.setCategory(ComplaintCategory.POTHOLES);
        c3.setLocation("Highway 101, mile marker 25");
        complaintService.createComplaint(c3, citizen);

        System.out.println("Created 3 sample complaints for citizen1");
    }

    private void createMoreComplaints(User citizen) {
        Complaint c4 = new Complaint();
        c4.setTitle("Garbage not collected for 2 weeks");
        c4.setDescription("Garbage pickup has been missed for two consecutive weeks. Trash is piling up and attracting pests.");
        c4.setCategory(ComplaintCategory.GARBAGE_COLLECTION);
        c4.setLocation("456 Elm Street, Westside");
        Complaint complaint = complaintService.createComplaint(c4, citizen);

        // Mark one as resolved for demo
        complaint.setStatus(ComplaintStatus.RESOLVED);
        complaint.setAdminRemarks("Garbage collection resumed. Schedule has been adjusted to ensure regular pickup.");

        Complaint c5 = new Complaint();
        c5.setTitle("Illegal sewage discharge");
        c5.setDescription("Raw sewage is being discharged into the nearby creek causing health hazards and bad smell.");
        c5.setCategory(ComplaintCategory.SEWAGE);
        c5.setLocation("Behind 789 Pine Road, Riverside");
        complaintService.createComplaint(c5, citizen);

        System.out.println("Created 2 sample complaints for citizen2");
    }
}
