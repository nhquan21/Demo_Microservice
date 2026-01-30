package org.example.demoday1.booking.application;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.demoday1.account.repository.JpaCustomerRepository;
import org.example.demoday1.order.application.dto.BillOrderEvent;
import org.example.demoday1.order.persentation.JpaOrderRepository;
import org.example.demoday1.orderItem.application.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ExportOrderXLSX {
    @Autowired
    private JpaOrderRepository jpaOrderRepository;
    @Autowired
    private JpaCustomerRepository jpaCustomerRepository;
    @Autowired
    private OrderItemService orderItemService;
    private static final String CSV_PATH = "output/";

    public synchronized void export(BillOrderEvent billOrderEvent) {
        try {
            File directory = new File(CSV_PATH);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            XSSFWorkbook workbook = new XSSFWorkbook();
            XSSFSheet sheet = workbook.createSheet("Orders");

            XSSFFont headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontName("Arial");

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            String[] columns = {"customerId","transactionDate","totalAmount","productId","quantity","price"};
            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (var item : billOrderEvent.getOrderItems()) {
                Row rows = sheet.createRow(rowNum++);
                rows.createCell(0).setCellValue(billOrderEvent.getCustomerId());
                rows.createCell(1).setCellValue(billOrderEvent.getTransactionDate().toString());
                rows.createCell(2).setCellValue(billOrderEvent.getTotalAmount().doubleValue());
                rows.createCell(3).setCellValue(String.valueOf(item.productId()));
                rows.createCell(4).setCellValue(item.quantity());
                rows.createCell(5).setCellValue(item.priceAtPurchase().doubleValue());
            }

            for (int i = 0;i< columns.length;i++) {
                sheet.autoSizeColumn(i);
            }

            String fileName = "bill_order_" +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";

            File file = new File(CSV_PATH + fileName);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
            workbook.close();

            System.out.println("File Excel đã lưu: " + file.getAbsolutePath());
        }catch (Exception e){
            throw new RuntimeException("XLSX write error: " + e.getMessage(), e);
        }
    }
}
