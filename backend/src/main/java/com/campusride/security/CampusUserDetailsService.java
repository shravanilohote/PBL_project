package com.campusride.security;

import com.campusride.model.Administrator;
import com.campusride.model.Driver;
import com.campusride.model.Role;
import com.campusride.model.Student;
import com.campusride.repository.AdministratorRepository;
import com.campusride.repository.DriverRepository;
import com.campusride.repository.StudentRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CampusUserDetailsService implements UserDetailsService {

    private final StudentRepository studentRepository;
    private final DriverRepository driverRepository;
    private final AdministratorRepository administratorRepository;

    public CampusUserDetailsService(
            StudentRepository studentRepository,
            DriverRepository driverRepository,
            AdministratorRepository administratorRepository) {
        this.studentRepository = studentRepository;
        this.driverRepository = driverRepository;
        this.administratorRepository = administratorRepository;
    }

    public CampusUserPrincipal loadByEmailAndRole(String email, Role role) {
        if (role == Role.STUDENT) {
            Student s = studentRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Student not found: " + email));
            boolean approved = s.getApprovalStatus() == Student.ApprovalStatus.APPROVED;
            return new CampusUserPrincipal(s.getId(), s.getEmail(), s.getPasswordHash(), Role.STUDENT, approved);
        } else if (role == Role.DRIVER) {
            Driver d = driverRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Driver not found: " + email));
            boolean active = d.getStatus() == Driver.Status.ACTIVE;
            return new CampusUserPrincipal(d.getId(), d.getEmail(), d.getPasswordHash(), Role.DRIVER, active);
        } else {
            Administrator a = administratorRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Administrator not found: " + email));
            return new CampusUserPrincipal(a.getId(), a.getEmail(), a.getPasswordHash(), Role.ADMIN, true);
        }
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return studentRepository.findByEmailIgnoreCase(email)
                .map(s -> new CampusUserPrincipal(s.getId(), s.getEmail(), s.getPasswordHash(), Role.STUDENT,
                        s.getApprovalStatus() == Student.ApprovalStatus.APPROVED))
                .or(() -> driverRepository.findByEmailIgnoreCase(email)
                        .map(d -> new CampusUserPrincipal(d.getId(), d.getEmail(), d.getPasswordHash(), Role.DRIVER,
                                d.getStatus() == Driver.Status.ACTIVE)))
                .or(() -> administratorRepository.findByEmailIgnoreCase(email)
                        .map(a -> new CampusUserPrincipal(a.getId(), a.getEmail(), a.getPasswordHash(), Role.ADMIN, true)))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}
