package com.campusride.service;

import com.campusride.dto.DashboardDtos.WeeklyReportDto;
import com.campusride.model.Bus;
import com.campusride.model.Driver;
import com.campusride.model.Student;
import com.campusride.repository.BusRepository;
import com.campusride.repository.DriverRepository;
import com.campusride.repository.StudentRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportExportService {

    private final AdminService adminService;
    private final StudentRepository studentRepository;
    private final DriverRepository driverRepository;
    private final BusRepository busRepository;

    public ReportExportService(
            AdminService adminService,
            StudentRepository studentRepository,
            DriverRepository driverRepository,
            BusRepository busRepository) {
        this.adminService = adminService;
        this.studentRepository = studentRepository;
        this.driverRepository = driverRepository;
        this.busRepository = busRepository;
    }

    public byte[] generateWeeklyReportPdf() {
        WeeklyReportDto stats = adminService.getWeeklyReport();
        List<Bus> buses = busRepository.findAll();
        List<Student> students = studentRepository.findAll();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(15, 98, 254));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new Color(7, 14, 32));
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            Paragraph title = new Paragraph("CAMPUS RIDE — Weekly Fleet & Ridership Report", titleFont);
            title.setSpacingAfter(4);
            doc.add(title);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            Paragraph meta = new Paragraph("Smart Campus Transportation & Live Location • Generated: " + timestamp, subFont);
            meta.setSpacingAfter(16);
            doc.add(meta);

            // Summary KPI Table
            PdfPTable kpiTable = new PdfPTable(4);
            kpiTable.setWidthPercentage(100);
            kpiTable.setSpacingAfter(18);
            addHeaderCell(kpiTable, "Weekly Trips", headerFont);
            addHeaderCell(kpiTable, "Attendance Rate", headerFont);
            addHeaderCell(kpiTable, "Avg Route Delay", headerFont);
            addHeaderCell(kpiTable, "Student Rides", headerFont);

            kpiTable.addCell(new Phrase(String.valueOf(stats.getTotalWeeklyTrips()), bodyFont));
            kpiTable.addCell(new Phrase(stats.getWeeklyAttendanceRate() + "%", bodyFont));
            kpiTable.addCell(new Phrase(stats.getAverageRouteDelayMins() + " mins", bodyFont));
            kpiTable.addCell(new Phrase(String.valueOf(stats.getTotalStudentRides()), bodyFont));
            doc.add(kpiTable);

            // Fleet Table
            Paragraph fleetTitle = new Paragraph("Active Bus Fleet Snapshot", sectionFont);
            fleetTitle.setSpacingAfter(8);
            doc.add(fleetTitle);

            PdfPTable fleetTable = new PdfPTable(5);
            fleetTable.setWidthPercentage(100);
            fleetTable.setSpacingAfter(18);
            addHeaderCell(fleetTable, "Bus", headerFont);
            addHeaderCell(fleetTable, "Route", headerFont);
            addHeaderCell(fleetTable, "Status", headerFont);
            addHeaderCell(fleetTable, "Occupancy", headerFont);
            addHeaderCell(fleetTable, "Fuel", headerFont);

            for (Bus b : buses) {
                fleetTable.addCell(new Phrase(b.getBusNumber(), bodyFont));
                fleetTable.addCell(new Phrase(b.getRoute() != null ? b.getRoute().getRouteName() : "-", bodyFont));
                fleetTable.addCell(new Phrase(b.getRunningStatus().name(), bodyFont));
                fleetTable.addCell(new Phrase(b.getCurrentOccupancy() + "/" + b.getCapacity(), bodyFont));
                fleetTable.addCell(new Phrase(b.getFuelPercentage() + "%", bodyFont));
            }
            doc.add(fleetTable);

            // Student Summary Table
            Paragraph studentTitle = new Paragraph("Enrolled Student Roster (" + students.size() + " records)", sectionFont);
            studentTitle.setSpacingAfter(8);
            doc.add(studentTitle);

            PdfPTable studentTable = new PdfPTable(5);
            studentTable.setWidthPercentage(100);
            addHeaderCell(studentTable, "PRN", headerFont);
            addHeaderCell(studentTable, "Name", headerFont);
            addHeaderCell(studentTable, "Department", headerFont);
            addHeaderCell(studentTable, "Stop", headerFont);
            addHeaderCell(studentTable, "Status", headerFont);

            for (Student s : students) {
                studentTable.addCell(new Phrase(s.getPrnNumber(), bodyFont));
                studentTable.addCell(new Phrase(s.getFullName(), bodyFont));
                studentTable.addCell(new Phrase(s.getDepartmentYear(), bodyFont));
                studentTable.addCell(new Phrase(s.getDefaultStopName() != null ? s.getDefaultStopName() : "-", bodyFont));
                studentTable.addCell(new Phrase(s.getApprovalStatus().name(), bodyFont));
            }
            doc.add(studentTable);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate PDF report", e);
        }
    }

    public byte[] generateRosterCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("Role,Code/PRN/Badge,Full Name,Email,Phone,Department/License,Assigned Bus,Assigned Route,Stop/Depot,Status\n");

        for (Student s : studentRepository.findAll()) {
            sb.append(csv("STUDENT")).append(',')
              .append(csv(s.getPrnNumber())).append(',')
              .append(csv(s.getFullName())).append(',')
              .append(csv(s.getEmail())).append(',')
              .append(csv(s.getPhone())).append(',')
              .append(csv(s.getDepartmentYear())).append(',')
              .append(csv(s.getAssignedBus() != null ? s.getAssignedBus().getBusNumber() : "")).append(',')
              .append(csv(s.getAssignedRoute() != null ? s.getAssignedRoute().getRouteName() : "")).append(',')
              .append(csv(s.getDefaultStopName())).append(',')
              .append(csv(s.getApprovalStatus().name()))
              .append('\n');
        }

        for (Driver d : driverRepository.findAll()) {
            sb.append(csv("DRIVER")).append(',')
              .append(csv(d.getBadgeId())).append(',')
              .append(csv(d.getFullName())).append(',')
              .append(csv(d.getEmail())).append(',')
              .append(csv(d.getPhone())).append(',')
              .append(csv(d.getLicenseNumber())).append(',')
              .append(csv(d.getAssignedBus() != null ? d.getAssignedBus().getBusNumber() : "")).append(',')
              .append(csv(d.getAssignedRoute() != null ? d.getAssignedRoute().getRouteName() : "")).append(',')
              .append(csv(d.getDutyDepot())).append(',')
              .append(csv(d.getStatus().name()))
              .append('\n');
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(15, 98, 254));
        cell.setPadding(6);
        table.addCell(cell);
    }

    private String csv(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
