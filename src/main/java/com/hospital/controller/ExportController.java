package com.hospital.controller;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.sql.ResultSetMetaData;
import java.sql.Timestamp;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    // He tables Excel madhe yeu naye (login/password tables asatil tar tyanche nav ithe taak)
    private static final Set<String> SKIP =
            Set.of("flyway_schema_history", "users", "user_roles", "roles", "app_users");

    private final JdbcTemplate jdbc;

    public ExportController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/all-data")
    public ResponseEntity<byte[]> exportAll() throws Exception {
        List<String> tables = jdbc.queryForList(
                "SELECT table_name FROM information_schema.tables " +
                "WHERE table_schema = current_schema() AND table_type = 'BASE TABLE' " +
                "ORDER BY table_name", String.class);

        try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = wb.createCellStyle();
            Font bold = wb.createFont();
            bold.setBold(true);
            headerStyle.setFont(bold);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (String table : tables) {
                if (SKIP.contains(table.toLowerCase())) continue;
                Sheet sheet = wb.createSheet(WorkbookUtil.createSafeSheetName(table));

                jdbc.query("SELECT * FROM \"" + table + "\"", (ResultSetExtractor<Void>) rs -> {
                    ResultSetMetaData md = rs.getMetaData();
                    int cols = md.getColumnCount();
                    int[] widths = new int[cols];

                    Row header = sheet.createRow(0);
                    for (int c = 0; c < cols; c++) {
                        String name = md.getColumnLabel(c + 1);
                        Cell cell = header.createCell(c);
                        cell.setCellValue(name);
                        cell.setCellStyle(headerStyle);
                        widths[c] = name.length();
                    }

                    int r = 1;
                    while (rs.next()) {
                        Row row = sheet.createRow(r++);
                        for (int c = 0; c < cols; c++) {
                            Object v = rs.getObject(c + 1);
                            if (v == null) continue;
                            Cell cell = row.createCell(c);
                            String text;
                            if (v instanceof Number n) {
                                cell.setCellValue(n.doubleValue());
                                text = v.toString();
                            } else if (v instanceof Boolean b) {
                                cell.setCellValue(b);
                                text = v.toString();
                            } else {
                                text = (v instanceof Timestamp ts)
                                        ? ts.toLocalDateTime().withNano(0).toString().replace('T', ' ')
                                        : v.toString();
                                cell.setCellValue(text);
                            }
                            widths[c] = Math.max(widths[c], text.length());
                        }
                    }

                    for (int c = 0; c < cols; c++) {
                        sheet.setColumnWidth(c, Math.min(widths[c] + 3, 60) * 256);
                    }
                    sheet.createFreezePane(0, 1);
                    if (cols > 0) sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, cols - 1));
                    return null;
                });
            }

            wb.write(out);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"MediPulse_All_Data.xlsx\"")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(out.toByteArray());
        }
    }
}
