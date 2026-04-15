package com.civic.service;

import com.civic.model.Complaint;
import com.civic.model.ComplaintCategory;
import com.civic.model.ComplaintStatus;
import com.civic.model.User;
import com.civic.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ComplaintService {

    @Autowired
    private ComplaintRepository complaintRepository;

    // Citizen operations
    @Transactional
    public Complaint createComplaint(Complaint complaint, User citizen) {
        complaint.setCitizen(citizen);
        complaint.setStatus(ComplaintStatus.SUBMITTED);
        return complaintRepository.save(complaint);
    }

    @Transactional(readOnly = true)
    public List<Complaint> getCitizenComplaints(User citizen) {
        return complaintRepository.findByCitizen(citizen, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public List<Complaint> getCitizenComplaintsByStatus(User citizen, ComplaintStatus status) {
        return complaintRepository.findByCitizenAndStatus(citizen, status);
    }

    @Transactional(readOnly = true)
    public Optional<Complaint> getComplaintById(Long id) {
        return complaintRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public boolean isComplaintOwner(Long complaintId, User citizen) {
        Optional<Complaint> complaint = complaintRepository.findById(complaintId);
        return complaint.isPresent() && complaint.get().getCitizen().getId().equals(citizen.getId());
    }

    @Transactional
    public Complaint updateComplaint(Long id, Complaint updatedComplaint, User citizen) {
        Complaint existing = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (!existing.getCitizen().getId().equals(citizen.getId())) {
            throw new RuntimeException("Not authorized to update this complaint");
        }

        if (!existing.canBeEdited()) {
            throw new RuntimeException("Complaint cannot be edited in current status");
        }

        existing.setTitle(updatedComplaint.getTitle());
        existing.setDescription(updatedComplaint.getDescription());
        existing.setCategory(updatedComplaint.getCategory());
        existing.setLocation(updatedComplaint.getLocation());

        return complaintRepository.save(existing);
    }

    // Admin operations
    @Transactional(readOnly = true)
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public List<Complaint> getComplaintsByStatus(ComplaintStatus status) {
        return complaintRepository.findByStatus(status, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public List<Complaint> getComplaintsByCategory(ComplaintCategory category) {
        return complaintRepository.findByCategory(category, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public List<Complaint> getComplaintsByStatusAndCategory(ComplaintStatus status, ComplaintCategory category) {
        return complaintRepository.findByStatusAndCategory(status, category);
    }

    @Transactional
    public Complaint updateStatus(Long id, ComplaintStatus newStatus, String remarks, User admin) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        complaint.setStatus(newStatus);
        complaint.setAssignedAdmin(admin);
        if (remarks != null && !remarks.trim().isEmpty()) {
            complaint.setAdminRemarks(remarks);
        }

        return complaintRepository.save(complaint);
    }

    @Transactional
    public Complaint addRemarks(Long id, String remarks, User admin) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        complaint.setAdminRemarks(remarks);
        complaint.setAssignedAdmin(admin);

        return complaintRepository.save(complaint);
    }

    // Statistics
    @Transactional(readOnly = true)
    public long countByStatus(ComplaintStatus status) {
        return complaintRepository.countByStatus(status);
    }

    @Transactional(readOnly = true)
    public long countByCategory(ComplaintCategory category) {
        return complaintRepository.countByCategory(category);
    }

    @Transactional(readOnly = true)
    public long countByCitizen(User citizen) {
        return complaintRepository.countByCitizen(citizen);
    }
}
