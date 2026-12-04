package com.campusride.controller;

import com.campusride.dto.ActionDtos.*;
import com.campusride.model.BusPass;
import com.campusride.model.Role;
import com.campusride.model.Student;
import com.campusride.repository.StudentRepository;
import com.campusride.security.CampusUserPrincipal;
import com.campusride.service.BusPassService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/passes")
public class BusPassController {

    private final BusPassService busPassService;
    private final StudentRepository studentRepository;

    public BusPassController(BusPassService busPassService, StudentRepository studentRepository) {
        this.busPassService = busPassService;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/my-pass")
    public ResponseEntity<Map<String, Object>> getMyPass(@AuthenticationPrincipal CampusUserPrincipal principal) {
        if (principal.getRole() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(Map.of("error", "Digital bus pass is issued for student accounts."));
        }
        Student s = studentRepository.findByEmailIgnoreCase(principal.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Student not found."));
        BusPass pass = busPassService.getOrCreatePassForStudent(s.getId());
        return ResponseEntity.ok(Map.of(
                "passId", pass.getId(),
                "passCode", pass.getPassCode(),
                "qrToken", pass.getQrToken(),
                "status", pass.getStatus().name(),
                "validUntil", pass.getValidUntil().toString(),
                "studentName", s.getFullName(),
                "prnNumber", s.getPrnNumber(),
                "departmentYear", s.getDepartmentYear()
        ));
    }

    @GetMapping(value = "/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getQrImage(
            @RequestParam String code,
            @RequestParam(defaultValue = "200") int size) {
        int clampedSize = Math.max(80, Math.min(size, 400));
        return ResponseEntity.ok(busPassService.generateQrImagePng(code, clampedSize));
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('DRIVER', 'ADMIN')")
    public ResponseEntity<QrVerifyResponse> verifyPass(
            @AuthenticationPrincipal CampusUserPrincipal principal,
            @Valid @RequestBody QrVerifyRequest request) {
        return ResponseEntity.ok(busPassService.verifyPass(request.getTokenOrCode(), principal.getEmail()));
    }
}
