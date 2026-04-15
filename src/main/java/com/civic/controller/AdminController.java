package com.civic.controller;

import com.civic.model.Complaint;
import com.civic.model.ComplaintCategory;
import com.civic.model.ComplaintStatus;
import com.civic.model.User;
import com.civic.service.ComplaintService;
import com.civic.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Statistics
        model.addAttribute("totalComplaints", complaintService.countByStatus(ComplaintStatus.SUBMITTED)
                + complaintService.countByStatus(ComplaintStatus.IN_PROGRESS)
                + complaintService.countByStatus(ComplaintStatus.DELAYED)
                + complaintService.countByStatus(ComplaintStatus.RESOLVED));
        model.addAttribute("submittedCount", complaintService.countByStatus(ComplaintStatus.SUBMITTED));
        model.addAttribute("inProgressCount", complaintService.countByStatus(ComplaintStatus.IN_PROGRESS));
        model.addAttribute("delayedCount", complaintService.countByStatus(ComplaintStatus.DELAYED));
        model.addAttribute("resolvedCount", complaintService.countByStatus(ComplaintStatus.RESOLVED));

        return "admin/dashboard";
    }

    @GetMapping("/complaints")
    public String allComplaints(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder,
            Model model) {

        List<Complaint> complaints;

        if (status != null && !status.isEmpty() && !"ALL".equals(status)) {
            if (category != null && !category.isEmpty() && !"ALL".equals(category)) {
                try {
                    ComplaintStatus s = ComplaintStatus.valueOf(status);
                    ComplaintCategory c = ComplaintCategory.valueOf(category);
                    complaints = complaintService.getComplaintsByStatusAndCategory(s, c);
                } catch (IllegalArgumentException e) {
                    complaints = complaintService.getAllComplaints();
                }
            } else {
                try {
                    ComplaintStatus s = ComplaintStatus.valueOf(status);
                    complaints = complaintService.getComplaintsByStatus(s);
                } catch (IllegalArgumentException e) {
                    complaints = complaintService.getAllComplaints();
                }
            }
        } else if (category != null && !category.isEmpty() && !"ALL".equals(category)) {
            try {
                ComplaintCategory c = ComplaintCategory.valueOf(category);
                complaints = complaintService.getComplaintsByCategory(c);
            } catch (IllegalArgumentException e) {
                complaints = complaintService.getAllComplaints();
            }
        } else {
            complaints = complaintService.getAllComplaints();
        }

        model.addAttribute("complaints", complaints);
        model.addAttribute("statuses", Arrays.asList(ComplaintStatus.values()));
        model.addAttribute("categories", Arrays.asList(ComplaintCategory.values()));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCategory", category);

        // Statistics for sidebar
        addStatistics(model);

        return "admin/complaint-list";
    }

    @GetMapping("/complaints/{id}")
    public String viewComplaint(@PathVariable Long id, Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            Complaint complaint = complaintService.getComplaintById(id)
                    .orElseThrow(() -> new RuntimeException("Complaint not found"));

            model.addAttribute("complaint", complaint);
            model.addAttribute("statuses", Arrays.asList(ComplaintStatus.values()));

            // Statistics for sidebar
            addStatistics(model);

            return "admin/complaint-detail";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/complaints";
        }
    }

    @PostMapping("/complaints/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam("status") String statusStr,
                               @RequestParam(value = "remarks", required = false) String remarks,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            User admin = getCurrentUser(authentication);
            ComplaintStatus newStatus = ComplaintStatus.valueOf(statusStr);

            complaintService.updateStatus(id, newStatus, remarks, admin);
            redirectAttributes.addFlashAttribute("success", "Status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update status: " + e.getMessage());
        }

        return "redirect:/admin/complaints/" + id;
    }

    @PostMapping("/complaints/{id}/remarks")
    public String addRemarks(@PathVariable Long id,
                             @RequestParam("remarks") String remarks,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        try {
            User admin = getCurrentUser(authentication);
            complaintService.addRemarks(id, remarks, admin);
            redirectAttributes.addFlashAttribute("success", "Remarks added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add remarks: " + e.getMessage());
        }

        return "redirect:/admin/complaints/" + id;
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void addStatistics(Model model) {
        model.addAttribute("totalComplaints", complaintService.countByStatus(ComplaintStatus.SUBMITTED)
                + complaintService.countByStatus(ComplaintStatus.IN_PROGRESS)
                + complaintService.countByStatus(ComplaintStatus.DELAYED)
                + complaintService.countByStatus(ComplaintStatus.RESOLVED));
        model.addAttribute("submittedCount", complaintService.countByStatus(ComplaintStatus.SUBMITTED));
        model.addAttribute("inProgressCount", complaintService.countByStatus(ComplaintStatus.IN_PROGRESS));
        model.addAttribute("delayedCount", complaintService.countByStatus(ComplaintStatus.DELAYED));
        model.addAttribute("resolvedCount", complaintService.countByStatus(ComplaintStatus.RESOLVED));
    }
}
