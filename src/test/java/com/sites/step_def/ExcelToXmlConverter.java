package com.sites.step_def;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.nio.file.Path;

import static com.sites.step_def.LastStepDef.resolveDesktop;

public class ExcelToXmlConverter {

        public static void ExcelToXmlConverter(String input, String output) throws IOException {
//            Path desktop = resolveDesktop();
//
//            Path target = desktop.resolve("LatestStockList");
//            Path input = target.resolve("EnDusukFiyatlar.xlsx");
//            String excelPath = input.toString();

            String outputXmlPath = output;

            try {
                FileInputStream file = new FileInputStream(new File(input));
                Workbook workbook = new XSSFWorkbook(file);
                Sheet sheet = workbook.getSheetAt(0);

                DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
                DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

                Document doc = docBuilder.newDocument();
                Element rootElement = doc.createElement("root");
                doc.appendChild(rootElement);

                boolean isFirstRow = true;
                for (Row row : sheet) {
                    if (isFirstRow) {
                        isFirstRow = false; // Skip header
                        continue;
                    }

                    if (row == null || row.getCell(1) == null) {
                        continue;
                    }

                    String stockCode = getCellValue(row.getCell(1));
                    String label = getCellValue(row.getCell(2));
                    String buyingPrice = getCellValue(row.getCell(3));
                    String stockAmount = getCellValue(row.getCell(4));

                    Element item = doc.createElement("item");

                    Element stockCodeTag = doc.createElement("barcode");
                    stockCodeTag.appendChild(doc.createTextNode(stockCode));
                    item.appendChild(stockCodeTag);

                    Element labelTag = doc.createElement("label");
                    labelTag.appendChild(doc.createTextNode(label));
                    item.appendChild(labelTag);

                    Element buyingPriceTag = doc.createElement("buyingPrice");
                    buyingPriceTag.appendChild(doc.createTextNode(buyingPrice));
                    item.appendChild(buyingPriceTag);

                    Element stockAmountTag = doc.createElement("stockAmount");
                    stockAmountTag.appendChild(doc.createTextNode(stockAmount));
                    item.appendChild(stockAmountTag);

                    rootElement.appendChild(item);
                }

                // XML dosyasını yaz
                TransformerFactory transformerFactory = TransformerFactory.newInstance();
                Transformer transformer = transformerFactory.newTransformer();

                // Biçimlendirme (güzel görünsün)
                transformer.setOutputProperty(OutputKeys.INDENT, "yes");
                transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

                DOMSource source = new DOMSource(doc);
                StreamResult result = new StreamResult(new File(outputXmlPath));
                transformer.transform(source, result);

                System.out.println("XML oluşturuldu: " + outputXmlPath);

                workbook.close();
                file.close();

            } catch (IOException | ParserConfigurationException | TransformerException e) {
                e.printStackTrace();
            }
        }

        private static String getCellValue(Cell cell) {
            if (cell == null) return "";
            switch (cell.getCellType()) {
                case STRING: return cell.getStringCellValue().trim();
                case NUMERIC:
                    if (DateUtil.isCellDateFormatted(cell)) {
                        return cell.getDateCellValue().toString();
                    } else {
                        return String.valueOf(cell.getNumericCellValue()).replaceAll("\\.0$", "");
                    }
                case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
                case FORMULA: return cell.getCellFormula();
                default: return "";
            }
        }


}
