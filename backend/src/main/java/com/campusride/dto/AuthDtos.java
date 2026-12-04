package com.campusride.dto;

import com.campusride.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public static class LoginRequest {
        @NotBlank(message = "Email or ID is required")
        private String identifier;

        @NotBlank(message = "Password is required")
        private String password;

        @NotNull(message = "Role is required")
        private Role role;

        public String getIdentifier() { return identifier; }
        public void setIdentifier(String identifier) { this.identifier = identifier; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }
    }

    public static class RegisterRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email address is required")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;

        @NotNull(message = "Role is required")
        private Role role;

        private String phone;

        // Student fields
        private String prnNumber;
        private String departmentYear;
        private String defaultStop;

        // Driver fields
        private String badgeId;
        private String licenseNumber;
        private String assignedRoute;

        // Admin fields
        private String staffCode;
        private String adminSecurityKey;

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getPrnNumber() { return prnNumber; }
        public void setPrnNumber(String prnNumber) { this.prnNumber = prnNumber; }
        public String getDepartmentYear() { return departmentYear; }
        public void setDepartmentYear(String departmentYear) { this.departmentYear = departmentYear; }
        public String getDefaultStop() { return defaultStop; }
        public void setDefaultStop(String defaultStop) { this.defaultStop = defaultStop; }
        public String getBadgeId() { return badgeId; }
        public void setBadgeId(String badgeId) { this.badgeId = badgeId; }
        public String getLicenseNumber() { return licenseNumber; }
        public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
        public String getAssignedRoute() { return assignedRoute; }
        public void setAssignedRoute(String assignedRoute) { this.assignedRoute = assignedRoute; }
        public String getStaffCode() { return staffCode; }
        public void setStaffCode(String staffCode) { this.staffCode = staffCode; }
        public String getAdminSecurityKey() { return adminSecurityKey; }
        public void setAdminSecurityKey(String adminSecurityKey) { this.adminSecurityKey = adminSecurityKey; }
    }

    public static class ForgotPasswordRequest {
        @NotBlank(message = "Email is required")
        private String email;

        @NotNull(message = "Role is required")
        private Role role;

        @NotBlank(message = "Verification code (PRN / Badge ID / Staff Code) is required")
        private String verificationCode;

        @NotBlank(message = "New password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String newPassword;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public Role getRole() { return role; }
        public void setRole(Role role) { this.role = role; }
        public String getVerificationCode() { return verificationCode; }
        public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }

    public static class AuthResponse {
        private String token;
        private Long userId;
        private String fullName;
        private String email;
        private Role role;
        private String message;

        public AuthResponse(String token, Long userId, String fullName, String email, Role role, String message) {
            this.token = token;
            this.userId = userId;
            this.fullName = fullName;
            this.email = email;
            this.role = role;
            this.message = message;
        }

        public String getToken() { return token; }
        public Long getUserId() { return userId; }
        public String getFullName() { return fullName; }
        public String getEmail() { return email; }
        public Role getRole() { return role; }
        public String getMessage() { return message; }
    }

    public static class PublicConfigResponse {
        private boolean googleSignInEnabled;
        private String googleClientId;
        private boolean googleMapsEnabled;
        private String googleMapsApiKey;

        public PublicConfigResponse(boolean googleSignInEnabled, String googleClientId, boolean googleMapsEnabled, String googleMapsApiKey) {
            this.googleSignInEnabled = googleSignInEnabled;
            this.googleClientId = googleClientId;
            this.googleMapsEnabled = googleMapsEnabled;
            this.googleMapsApiKey = googleMapsApiKey;
        }

        public boolean isGoogleSignInEnabled() { return googleSignInEnabled; }
        public String getGoogleClientId() { return googleClientId; }
        public boolean isGoogleMapsEnabled() { return googleMapsEnabled; }
        public String getGoogleMapsApiKey() { return googleMapsApiKey; }
    }
}
