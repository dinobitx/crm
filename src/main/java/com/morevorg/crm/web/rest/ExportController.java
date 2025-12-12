package com.morevorg.crm.web.rest;

import com.morevorg.crm.domain.Task;
import com.morevorg.crm.service.TaskService;
import com.morevorg.crm.domain.TaskStatus;
import com.morevorg.crm.service.dto.TaskDto;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final TaskService taskService;

    public ExportController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/tasks/excel")
    public void exportTasksExcel(@RequestParam(required = false) String status,
                                 HttpServletResponse response) throws IOException {
        List<TaskDto> tasks = resolveTasks(status);

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Tasks");
        int rowIndex = 0;

        Row header = sheet.createRow(rowIndex++);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Description");
        header.createCell(2).setCellValue("Status");
        header.createCell(3).setCellValue("Due date");
        header.createCell(4).setCellValue("Client");
        header.createCell(5).setCellValue("Contact");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (TaskDto task : tasks) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(task.getId());
            row.createCell(1).setCellValue(task.getDescription() != null ? task.getDescription() : "");
            row.createCell(2).setCellValue(task.getStatus() != null ? task.getStatus().name() : "");
            row.createCell(3).setCellValue(task.getDueDate() != null ? task.getDueDate().format(formatter) : "");
            String clientName = task.getClientName() != null ? task.getClientName() : "";
            String contactName = task.getContactName() != null ? task.getContactName() : "";
            row.createCell(4).setCellValue(clientName);
            row.createCell(5).setCellValue(contactName);
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"tasks.xlsx\"");
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    @GetMapping("/tasks/pdf")
    public void exportTasksPdf(@RequestParam(required = false) String status,
                               HttpServletResponse response) throws Exception {
        List<TaskDto> tasks = resolveTasks(status);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=\"tasks.pdf\"");

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        document.add(new Paragraph("Tasks report"));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);
        table.addCell("ID");
        table.addCell("Description");
        table.addCell("Status");
        table.addCell("Due date");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (TaskDto task : tasks) {
            table.addCell(task.getId() != null ? task.getId().toString() : "");
            table.addCell(task.getDescription() != null ? task.getDescription() : "");
            table.addCell(task.getStatus() != null ? task.getStatus().name() : "");
            table.addCell(task.getDueDate() != null ? task.getDueDate().format(formatter) : "");
        }

        document.add(table);
        document.close();
    }

    private List<TaskDto> resolveTasks(String status) {
        if (status != null) {
            return taskService.findByStatus(TaskStatus.valueOf(status));
        }
        return taskService.findAll();
    }
}
