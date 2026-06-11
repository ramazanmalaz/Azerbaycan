package com.sites.step_def;

import com.sites.pages.BasePage;
import org.apache.poi.ss.usermodel.*;
import org.junit.Assert;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class excelUtil {


    BasePage basePage=new BasePage();
    public Workbook workBook;
    public Sheet workSheet;
    public String path;

    static int satirsayac=0;

    public excelUtil(String path, String sheetName) {
        this.path = path;

        //# Excel dosyasını okuma

        try {
            // Opening the Excel file
            FileInputStream fileInputStream = new FileInputStream(path);

            File file = new File (path);

            workBook = WorkbookFactory.create(fileInputStream);
            //getting the worksheet
            workSheet = workBook.getSheet(sheetName);
            //asserting if sheet has data or not
            Assert.assertNotNull( "Worksheet: \"" + sheetName + "\" was not found\n", workSheet);
            //-->workSheet dolu ise gecek, değilse mesajı verecek

        } catch (Exception e) {
            throw
                    new RuntimeException(e);
        }
    }


    //    Excel deki verileri List olarak almamizi saglar
    //    Exceldeki verileri Test sinifinda kullanmak icin bu metotu kullanacaz
    public List<Map<String, String>> getDataList() {
        // getting all columns
        List<String> columns = getColumnsNames();
        // method will return this
        List<Map<String, String>> data = new ArrayList<>();
        for (int i = 1; i < rowCount(); i++) {
            // get each row
            Row row = workSheet.getRow(i);
            // creating map of the row using the column and value
            // key=column, value=cell
            Map<String, String> rowMap = new HashMap<String, String>();
            for (Cell cell :row) {
                int columnIndex = cell.getColumnIndex();
                rowMap.put(columns.get(columnIndex), cell.toString());
            }
            data.add(rowMap);
        }
        return data;
    }
    //===============exceldeki toplan sutun sayisini return eder=================
    public int columnCount() {
        //getting how many numbers in row 1
        return workSheet.getRow(0).getLastCellNum();
    }
    //===============exceldeki satir sayisini return eder====================
    public int rowCount() {
        return workSheet.getLastRowNum() + 1; }//adding 1 to get the actual count


    //==============Satir ve sutun sayilari girildiginde, o hucredeki veriyi return eder==========
    public String getCellData(int rowNum, int colNum) {
        Cell cell;
        try {
            cell = workSheet.getRow(rowNum).getCell(colNum);
            String cellData = cell.toString();

            //cell.getStringCellValue()
            return cellData;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    //============Exceldeki datalari 2 boyutlu array seklinde alir===
    public String[][] getDataArray() {
        String[][] data = new String[rowCount()][columnCount()];
        for (int i = 0; i < rowCount(); i++) {
            for (int j = 0; j < columnCount(); j++) {
                String value = getCellData(i, j);
                data[i][j] = value;
            }
        }
        return data;
    }
    //==============Sutun isimlerini verir==================//
    public List<String> getColumnsNames() {
        List<String> columns = new ArrayList<>();
        for (Cell cell : workSheet.getRow(0)) {
            columns.add(cell.toString());
        }
        return columns;
    }


    //=========Deger, Satir, Sutun girindiginde, O satur ve sutuna girilen veriyi ekler===============//
    public void setCellData(String value, int rowNum, int colNum) {
        Cell cell;
        Row row;
        try {
//            row=workSheet.createRow(rowNum);  deneme
            row = workSheet.getRow(rowNum);
            cell = row.getCell(colNum);
            if (cell == null) {//if there is no value, create a cell.
                cell = row.createCell(colNum);
                cell.setCellValue(value);
            } else {
                cell.setCellValue(value);
            }
            FileOutputStream fileOutputStream = new FileOutputStream(path);
            workBook.write(fileOutputStream);
            fileOutputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void setCellData(String value, String columnName, int row) {
        int column = getColumnsNames().indexOf(columnName);
        setCellData(value, row, column);
    }

    //    Exceldeki datalari basliksiz olarak 2 boyurlu array seklinde return eder
    public String[][] getDataArrayWithoutFirstRow() {
        String[][] data = new String[rowCount() - 1][columnCount()];
        for (int i = 1; i < rowCount(); i++) {
            for (int j = 0; j < columnCount(); j++) {
                String value = getCellData(i, j);
                data[i - 1][j] = value;
            }
        }
        return data;
    }


    //belirtilen satırdaki kullanılan sütün sayısını verir
    public int columnCount(int rowNumber) {
        // Belirtilen satırdaki sütun sayısını döndürün
        return workSheet.getRow(rowNumber - 1).getLastCellNum();
    }


    public Cell getCell(Row row, int cellNum) {
        return row.getCell(cellNum, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
    }

    public Cell createCell(Row row, int cellNum) {
        return row.createCell(cellNum);
    }

    private void setCellData(String data, Cell cell) {
        cell.setCellValue(data);
    }


    public int numberOfRowsInColumn(int index){
        int totalColumns = workSheet.getRow(0).getPhysicalNumberOfCells();
        List<List<String>> nonNullCells = new ArrayList<>();

        // Initialize lists for each column
        for (int i = 0; i < totalColumns; i++) {
            nonNullCells.add(new ArrayList<>());
        }

        // Iterate through rows and cells to find non-null values
        for (Row row : workSheet) {
            for (int columnIndex = 0; columnIndex < totalColumns; columnIndex++) {
                Cell cell = row.getCell(columnIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                String cellValue = cell.toString().trim(); // Trim to remove leading/trailing spaces

                if (!cellValue.isEmpty()) {
                    nonNullCells.get(columnIndex).add(cellValue);
                }
            }
        }
        return nonNullCells.get(index-1).size()-1;
    }
    public int numberOfRowsInColumn(int first, int second){
        int totalColumns = workSheet.getRow(0).getPhysicalNumberOfCells();
        List<List<String>> nonNullCells = new ArrayList<>();
        // Initialize lists for each column
        for (int i = 0; i < totalColumns; i++) {
            nonNullCells.add(new ArrayList<>());
        }
        // Iterate through rows and cells to find non-null values
        for (Row row : workSheet) {
            for (int columnIndex = 0; columnIndex < totalColumns; columnIndex++) {
                Cell cell = row.getCell(columnIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                String cellValue = cell.toString().trim(); // Trim to remove leading/trailing spaces

                if (!cellValue.isEmpty()) {
                    nonNullCells.get(columnIndex).add(cellValue);
                }
            }
        }

        int fark=((nonNullCells.get(first-1).size())-(nonNullCells.get(second-1).size()));
        return fark;
    }
    public int getLastRow(){
        int lastFilledRow = -1;
        for (Row row :workSheet) {
            if (!isRowEmpty(row)) {
                lastFilledRow = row.getRowNum();
            }
        }


        return lastFilledRow;
    }

    private static boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }
        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
            Cell cell = row.getCell(cellNum);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }
    public InputStream convertToInputStram(Workbook workbook) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        workbook.write(byteArrayOutputStream);
        return new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
    }

}