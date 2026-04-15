package com.civic.controller;

import com.civic.model.Complaint;
import com.civic.model.ComplaintCategory;
import com.civic.model.ComplaintStatus;
import com.civic.model.User;
import com.civic.service.ComplaintService;
import com.civic.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    @Autowired
    private UserService userService;

    @GetMapping("/my-complaints")
    public String myComplaints(Authentication authentication, Model model) {
        User citizen = getCurrentUser(authentication);
        List<Complaint> complaints = complaintService.getCitizenComplaints(citizen);

        model.addAttribute("complaints", complaints);
        model.addAttribute("citizen", citizen);
        model.addAttribute("statusFilter", "ALL");

        // Statistics
        model.addAttribute("totalComplaints", complaints.size());
        model.addAttribute("submittedCount",
                complaints.stream().filter(c -> c.getStatus() == ComplaintStatus.SUBMITTED).count());
        model.addAttribute("inProgressCount",
                complaints.stream().filter(c -> c.getStatus() == ComplaintStatus.IN_PROGRESS).count());
        model.addAttribute("delayedCount",
                complaints.stream().filter(c -> c.getStatus() == ComplaintStatus.DELAYED).count());
        model.addAttribute("resolvedCount",
                complaints.stream().filter(c -> c.getStatus() == ComplaintStatus.RESOLVED).count());

        return "citizen/complaint-list";
    }

    @GetMapping("/new")
    public String showNewComplaintForm(Model model) {
        model.addAttribute("complaint", new Complaint());
        model.addAttribute("categories", Arrays.asList(ComplaintCategory.values()));
        return "citizen/complaint-form";
    }

    @PostMapping("/new")
    public String createComplaint(@Valid @ModelAttribute("complaint") Complaint complaint,
                                  BindingResult result,
                                  Authentication authentication,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", Arrays.asList(ComplaintCategory.values()));
            return "citizen/complaint-form";
        }

        try {
            User citizen = getCurrentUser(authentication);
            complaintService.createComplaint(complaint, citizen);
            redirectAttributes.addFlashAttribute("success", "Complaint submitted successfully!");
            return "redirect:/complaints/my-complaints";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to submit complaint: " + e.getMessage());
            model.addAttribute("categories", Arrays.asList(ComplaintCategory.values()));
            return "citizen/complaint-form";
        }
    }

    @GetMapping("/{id}")
    public String viewComplaint(@PathVariable Long id,
                                Authentication authentication,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            Complaint complaint = complaintService.getComplaintById(id)
                    .orElseThrow(() -> new RuntimeException("Complaint not found"));

            User citizen = getCurrentUser(authentication);

            // Check if user owns this complaint
            if (!complaint.getCitizen().getId().equals(citizen.getId())) {
                redirectAttributes.addFlashAttribute("error", "You are not authorized to view this complaint");
                return "redirect:/complaints/my-complaints";
            }

            model.addAttribute("complaint", complaint);
            model.addAttribute("canEdit", complaint.canBeEdited());

            return "citizen/complaint-detail";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/complaints/my-complaints";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id,
                               Authentication authentication,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            Complaint complaint = complaintService.getComplaintById(id)
                    .orElseThrow(() -> new RuntimeException("Complaint not found"));

            User citizen = getCurrentUser(authentication);

            if (!complaint.getCitizen().getId().equals(citizen.getId())) {
                redirectAttributes.addFlashAttribute("error", "You are not authorized to edit this complaint");
                return "redirect:/complaints/my-complaints";
            }

            if (!complaint.canBeEdited()) {
                redirectAttributes.addFlashAttribute("error", "This complaint cannot be edited anymore");
                return "redirect:/complaints/" + id;
            }

            model.addAttribute("complaint", complaint);
            model.addAttribute("categories", Arrays.asList(ComplaintCategory.values()));

            return "citizen/complaint-edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/complaints/my-complaints";
        }
    }

    @PostMapping("/{id}/edit")
    public String updateComplaint(@PathVariable Long id,
                                  @Valid @ModelAttribute("complaint") Complaint complaint,
                                  BindingResult result,
                                  Authentication authentication,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("categories", Arrays.asList(ComplaintCategory.values()));
            return "citizen/complaint-edit";
        }

        try {
            User citizen = getCurrentUser(authentication);
            complaintService.updateComplaint(id, complaint, citizen);
            redirectAttributes.addFlashAttribute("success", "Complaint updated successfully!");
            return "redirect:/complaints/" + id;
        } catch (Exception e) {
            model.addAttribute("error", "Failed to update complaint: " + e.getMessage());
            model.addAttribute("categories", Arrays.asList(ComplaintCategory.values()));
            return "citizen/complaint-edit";
        }
    }

    @GetMapping("/filter")
    public String filterByStatus(@RequestParam("status") String status,
                                 Authentication authentication,
                                 Model model) {
        User citizen = getCurrentUser(authentication);
        List<Complaint> complaints;

        if ("ALL".equals(status)) {
            return "redirect:/complaints/my-complaints";
        }

        try {
            ComplaintStatus filterStatus = ComplaintStatus.valueOf(status);
            complaints = complaintService.getCitizenComplaintsByStatus(citizen, filterStatus);
        } catch (IllegalArgumentException e) {
            complaints = complaintService.getCitizenComplaints(citizen);
        }

        model.addAttribute("complaints", complaints);
        model.addAttribute("citizen", citizen);
        model.addAttribute("statusFilter", status);

        // Statistics
        List<Complaint> allComplaints = complaintService.getCitizenComplaints(citizen);
        model.addAttribute("totalComplaints", allComplaints.size());
        model.addAttribute("submittedCount",
                allComplaints.stream().filter(c -> c.getStatus() == ComplaintStatus.SUBMITTED).count());
        model.addAttribute("inProgressCount",
                allComplaints.stream().filter(c -> c.getStatus() == ComplaintStatus.IN_PROGRESS).count());
        model.addAttribute("delayedCount",
                allComplaints.stream().filter(c -> c.getStatus() == ComplaintStatus.DELAYED).count());
        model.addAttribute("resolvedCount",
                allComplaints.stream().filter(c -> c.getStatus() == ComplaintStatus.RESOLVED).count());

        return "citizen/complaint-list";
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
