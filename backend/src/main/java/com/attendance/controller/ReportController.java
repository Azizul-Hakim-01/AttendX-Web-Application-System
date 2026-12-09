
package com.attendance.controller;

import com.attendance.entity.Attendance;
import com.attendance.enums.AttendanceStatus;
import com.attendance.service.AttendanceService;
import com.attendance.service.AccessControlService;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "https://attendance-management-system-pink.vercel.app"
})
public class ReportController {

    private final AttendanceService attendanceService;
    private final AccessControlService accessControlService;

    public ReportController(
            AttendanceService attendanceService,
            AccessControlService accessControlService) {

        this.attendanceService = attendanceService;
        this.accessControlService = accessControlService;
    }

    // GET ATTENDANCE RECORDS AUTHORIZED FOR CURRENT ROLE

    private List<Attendance> getAuthorizedAttendance() {

        if (accessControlService.isAdmin()) {
            return attendanceService.getAllAttendance();
        }

        if (accessControlService.isFaculty()) {
            return attendanceService.getFacultyAssignedAttendance(
                    accessControlService.getCurrentEmail()
            );
        }

        throw new org.springframework.security.access.AccessDeniedException(
                "You are not authorized to export attendance reports."
        );
    }

    // APPLY OPTIONAL FILTERS TO AUTHORIZED RECORDS

    private List<Attendance> getFilteredAttendance(
            String search,
            String status,
            Long subjectId) {

        List<Attendance> attendanceList = getAuthorizedAttendance();

        if (status != null
                && !status.isBlank()
                && !status.equalsIgnoreCase("ALL")
                && !status.equalsIgnoreCase("PRESENT")
                && !status.equalsIgnoreCase("ABSENT")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid attendance status."
            );
        }

        String searchValue = search == null
                ? ""
                : search.trim().toLowerCase();

        return attendanceList.stream()
                .filter(attendance ->
                        searchValue.isEmpty()
                        || attendance.getStudent().getName()
                                .toLowerCase()
                                .contains(searchValue)
                )
                .filter(attendance ->
                        status == null
                        || status.isBlank()
                        || status.equalsIgnoreCase("ALL")
                        || attendance.getStatus().name()
                                .equalsIgnoreCase(status.trim())
                )
                .filter(attendance ->
                        subjectId == null
                        || attendance.getSubject().getId()
                                .equals(subjectId)
                )
                .collect(Collectors.toList());
    }

    // PDF PAGE NUMBER EVENT

    private static class PageNumberEvent
            extends PdfPageEventHelper {

        private final Font footerFont = new Font(
                Font.FontFamily.HELVETICA,
                9,
                Font.NORMAL,
                new BaseColor(100, 116, 139)
        );

        @Override
        public void onEndPage(PdfWriter writer, Document document) {

            Phrase footer = new Phrase(
                    "AttendX Attendance Report     |     Page "
                            + writer.getPageNumber(),
                    footerFont
            );

            ColumnText.showTextAligned(
                    writer.getDirectContent(),
                    Element.ALIGN_CENTER,
                    footer,
                    (document.left() + document.right()) / 2,
                    document.bottom() - 20,
                    0
            );
        }
    }

    // PDF REPORT

    @GetMapping("/attendance/pdf")
    public ResponseEntity<byte[]> exportAttendancePdf(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long subjectId) {

        try {

            List<Attendance> attendanceList =
                    getFilteredAttendance(search, status, subjectId);

            ByteArrayOutputStream out =
                    new ByteArrayOutputStream();

            Document document = new Document(
                    PageSize.A4.rotate(),
                    36,
                    36,
                    45,
                    45
            );

            PdfWriter writer = PdfWriter.getInstance(
                    document,
                    out
            );

            writer.setPageEvent(new PageNumberEvent());

            document.open();

            // FONTS

            Font titleFont = new Font(
                    Font.FontFamily.HELVETICA,
                    20,
                    Font.BOLD,
                    new BaseColor(30, 41, 59)
            );

            Font subtitleFont = new Font(
                    Font.FontFamily.HELVETICA,
                    11,
                    Font.NORMAL,
                    new BaseColor(100, 116, 139)
            );

            Font sectionFont = new Font(
                    Font.FontFamily.HELVETICA,
                    12,
                    Font.BOLD,
                    new BaseColor(30, 41, 59)
            );

            Font headerFont = new Font(
                    Font.FontFamily.HELVETICA,
                    10,
                    Font.BOLD,
                    BaseColor.WHITE
            );

            Font cellFont = new Font(
                    Font.FontFamily.HELVETICA,
                    9,
                    Font.NORMAL,
                    new BaseColor(51, 65, 85)
            );

            Font presentFont = new Font(
                    Font.FontFamily.HELVETICA,
                    9,
                    Font.BOLD,
                    new BaseColor(22, 101, 52)
            );

            Font absentFont = new Font(
                    Font.FontFamily.HELVETICA,
                    9,
                    Font.BOLD,
                    new BaseColor(185, 28, 28)
            );

            // REPORT TITLE

            Paragraph title = new Paragraph(
                    "AttendX Web Application System",
                    titleFont
            );

            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(5);

            document.add(title);

            Paragraph subtitle = new Paragraph(
                    "Attendance Report",
                    subtitleFont
            );

            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(8);

            document.add(subtitle);

            // REPORT INFORMATION

            String role = accessControlService.isAdmin()
                    ? "Admin"
                    : "Faculty";

            String generatedAt = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
            );

            Paragraph reportInfo = new Paragraph(
                    "Generated by: " + role
                            + "                         Generated on: "
                            + generatedAt,
                    cellFont
            );

            reportInfo.setAlignment(Element.ALIGN_CENTER);
            reportInfo.setSpacingAfter(18);

            document.add(reportInfo);

            // SUMMARY

            long totalRecords = attendanceList.size();

            long presentCount = attendanceList.stream()
                    .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                    .count();

            long absentCount = attendanceList.stream()
                    .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                    .count();

            double attendanceRate = totalRecords == 0
                    ? 0.0
                    : (presentCount * 100.0 / totalRecords);

            Paragraph summaryHeading = new Paragraph(
                    "Attendance Summary",
                    sectionFont
            );

            summaryHeading.setSpacingAfter(8);

            document.add(summaryHeading);

            PdfPTable summaryTable = new PdfPTable(4);

            summaryTable.setWidthPercentage(100);
            summaryTable.setWidths(new float[]{1, 1, 1, 1});
            summaryTable.setSpacingAfter(20);

            addSummaryCell(
                    summaryTable,
                    "Total Records",
                    String.valueOf(totalRecords)
            );

            addSummaryCell(
                    summaryTable,
                    "Present",
                    String.valueOf(presentCount)
            );

            addSummaryCell(
                    summaryTable,
                    "Absent",
                    String.valueOf(absentCount)
            );

            addSummaryCell(
                    summaryTable,
                    "Attendance Rate",
                    String.format("%.2f%%", attendanceRate)
            );

            document.add(summaryTable);

            // ATTENDANCE DETAILS TABLE

            Paragraph detailsHeading = new Paragraph(
                    "Attendance Details",
                    sectionFont
            );

            detailsHeading.setSpacingAfter(8);

            document.add(detailsHeading);

            PdfPTable table = new PdfPTable(5);

            table.setWidthPercentage(100);

            table.setWidths(new float[]{
                    0.7f,
                    2.5f,
                    2.5f,
                    1.5f,
                    1.2f
            });

            table.setHeaderRows(1);

            String[] headers = {
                    "ID",
                    "Student",
                    "Subject",
                    "Date",
                    "Status"
            };

            for (String header : headers) {

                PdfPCell cell = new PdfPCell(
                        new Phrase(header, headerFont)
                );

                cell.setBackgroundColor(
                        new BaseColor(51, 65, 85)
                );

                cell.setHorizontalAlignment(
                        Element.ALIGN_CENTER
                );

                cell.setVerticalAlignment(
                        Element.ALIGN_MIDDLE
                );

                cell.setPadding(9);

                table.addCell(cell);
            }

            for (Attendance attendance : attendanceList) {

                addTableCell(
                        table,
                        String.valueOf(attendance.getId()),
                        cellFont,
                        Element.ALIGN_CENTER
                );

                addTableCell(
                        table,
                        attendance.getStudent().getName(),
                        cellFont,
                        Element.ALIGN_LEFT
                );

                addTableCell(
                        table,
                        attendance.getSubject().getSubjectName(),
                        cellFont,
                        Element.ALIGN_LEFT
                );

                addTableCell(
                        table,
                        attendance.getAttendanceDate().toString(),
                        cellFont,
                        Element.ALIGN_CENTER
                );

                boolean present =
                        attendance.getStatus() == AttendanceStatus.PRESENT;

                PdfPCell statusCell = new PdfPCell(
                        new Phrase(
                                attendance.getStatus().toString(),
                                present ? presentFont : absentFont
                        )
                );

                statusCell.setBackgroundColor(
                        present
                                ? new BaseColor(220, 252, 231)
                                : new BaseColor(254, 226, 226)
                );

                statusCell.setHorizontalAlignment(
                        Element.ALIGN_CENTER
                );

                statusCell.setVerticalAlignment(
                        Element.ALIGN_MIDDLE
                );

                statusCell.setPadding(7);

                table.addCell(statusCell);
            }

            if (attendanceList.isEmpty()) {

                PdfPCell emptyCell = new PdfPCell(
                        new Phrase(
                                "No attendance records found for the selected filters.",
                                cellFont
                        )
                );

                emptyCell.setColspan(5);
                emptyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                emptyCell.setPadding(15);

                table.addCell(emptyCell);
            }

            document.add(table);

            document.close();

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=attendance-report.pdf"
                    )
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(out.toByteArray());

        } catch (ResponseStatusException e) {

            throw e;

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }

    // SUMMARY TABLE CELL

    private void addSummaryCell(
            PdfPTable table,
            String label,
            String value) {

        Font labelFont = new Font(
                Font.FontFamily.HELVETICA,
                9,
                Font.BOLD,
                new BaseColor(71, 85, 105)
        );

        Font valueFont = new Font(
                Font.FontFamily.HELVETICA,
                14,
                Font.BOLD,
                new BaseColor(30, 41, 59)
        );

        Paragraph content = new Paragraph();

        content.add(new Phrase(label + "\n", labelFont));
        content.add(new Phrase(value, valueFont));

        PdfPCell cell = new PdfPCell(content);

        cell.setBackgroundColor(
                new BaseColor(241, 245, 249)
        );

        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(12);

        table.addCell(cell);
    }

    // ATTENDANCE TABLE CELL

    private void addTableCell(
            PdfPTable table,
            String value,
            Font font,
            int alignment) {

        PdfPCell cell = new PdfPCell(
                new Phrase(value == null ? "" : value, font)
        );

        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(7);
        cell.setBorderColor(new BaseColor(226, 232, 240));

        table.addCell(cell);
    }

    // EXCEL REPORT
    // EXISTING FIVE-COLUMN FORMAT PRESERVED

    @GetMapping("/attendance/excel")
    public ResponseEntity<byte[]> exportAttendanceExcel(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long subjectId) {

        try {

            List<Attendance> attendanceList =
                    getFilteredAttendance(search, status, subjectId);

            Workbook workbook = new XSSFWorkbook();

            Sheet sheet = workbook.createSheet("Attendance");

            Row header = sheet.createRow(0);

            header.createCell(0).setCellValue("ID");
            header.createCell(1).setCellValue("Student");
            header.createCell(2).setCellValue("Subject");
            header.createCell(3).setCellValue("Date");
            header.createCell(4).setCellValue("Status");

            int rowNum = 1;

            for (Attendance attendance : attendanceList) {

                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(
                        attendance.getId()
                );

                row.createCell(1).setCellValue(
                        attendance.getStudent().getName()
                );

                row.createCell(2).setCellValue(
                        attendance.getSubject().getSubjectName()
                );

                row.createCell(3).setCellValue(
                        attendance.getAttendanceDate().toString()
                );

                row.createCell(4).setCellValue(
                        attendance.getStatus().toString()
                );
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            workbook.write(out);
            workbook.close();

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=attendance-report.xlsx"
                    )
                    .contentType(
                            MediaType.APPLICATION_OCTET_STREAM
                    )
                    .body(out.toByteArray());

        } catch (ResponseStatusException e) {

            throw e;

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .internalServerError()
                    .build();
        }
    }
}
