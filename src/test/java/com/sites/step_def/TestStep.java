//package com.sites.step_def;
//import com.sites.utilities.ConfigReader;
//import org.apache.commons.net.ftp.FTPFile;
//import org.apache.commons.net.ftp.*;
//import com.jcraft.jsch.*;
//import io.cucumber.java.en.When;
//import org.apache.commons.net.ftp.FTP;
//import org.apache.commons.net.ftp.FTPClient;
//
//import java.io.*;
//import java.net.HttpURLConnection;
//import java.net.MalformedURLException;
//import java.net.ProtocolException;
//import java.net.URL;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.text.DateFormat;
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.util.Base64;
//import java.io.IOException;
//import java.util.Date;
//import java.util.TimeZone;
//
//import org.apache.commons.net.ftp.FTPClient;
//
//public class TestStep {
//
//    @When("test tep5")
//    public void test_tep5() throws Exception {
//        String  remoteFileName2= AzerbaycanStepDefs.readLastRunTime()+".xlsx";
//        System.out.println(remoteFileName2);
//        String downloadFilePath = "src"+File.separator+"test"+File.separator+"resources"+File.separator+"files"+File.separator+"GelenFaturaOld"+File.separator;
//        System.out.println(downloadFilePath);
//        TestAmacli.checkDirectory(downloadFilePath);
////        String downloadFilePath = "src/test/resources/files/GelenFaturaOld/";
//        String remoteDirectory = "/Test/GelenFaturaListe";
//        String  remoteFileName= AzerbaycanStepDefs.readLastRunTime()+".xlsx";
//        System.out.println(remoteFileName);
//       AzerbaycanStepDefs.downloadFileFromFTP( downloadFilePath, remoteFileName, remoteDirectory);
//
////        String localFilePath = "C:\\Users\\Yns\\Desktop\\Azerbaycan_Run\\Melasoft\\src\\test\\resources\\files\\GelenFaturaPDF\\EBDZ847960.pdf"; // Örnek: C:\Users\kullanici\Documents\file.txt
////        File firstLocalFile = new File(localFilePath);
////        String remoteFileName = firstLocalFile.getName();
////        String downloadFilePath = "C:\\Users\\Yns\\Desktop\\Azerbaycan_Run\\Melasoft\\src\\test\\resources\\files\\GelenFaturaPDF\\" + remoteFileName;
////        String remoteDirectory = "Test/GelenFaturalar";
////
////
////        String sourcePath = System.getProperty("user.dir") + File.separator + "src" + File.separator + "test" + File.separator +
////                "resources" + File.separator + "files" + File.separator+"GelenFaturaPdf";
////
////        String targetPath = System.getProperty("user.dir") + File.separator + "src" + File.separator + "test" + File.separator +
////                "resources" + File.separator + "files" + File.separator+"GelenFaturaSistem";
////
//////        AzerbaycanStepDefs.moveFile(sourcePath, targetPath, ".xlsx");
//////        uploadFiletoFTP(firstLocalFile, remoteFileName, remoteDirectory);
//////        downloadFileFromFTP( downloadFilePath, remoteFileName, remoteDirectory);
//////       AzerbaycanStepDefs.renameLatestPdfFile(sourcePath, "testdeneme.PDF", ".pdf");
////
////        String hatas3key=  AzerbaycanStepDefs.takeScreenShotAndUploadToFTP();
////        System.out.println( "-------------------------------------------");
////        System.out.println(hatas3key);
//    }
//
//    public static void uploadFiletoFTP(File firstLocalFile, String firstRemoteFile, String remoteDirectory) throws IOException {
//        String host = ConfigReader.get("host");
//        int port = Integer.parseInt(ConfigReader.get("port"));
//        String username = ConfigReader.get("username");
//        String password = ConfigReader.get("password");
//
//        FTPClient ftpClient = new FTPClient();
//        try {
//            ftpClient.connect(host, port);
//            ftpClient.login(username, password);
//            ftpClient.enterLocalPassiveMode();
//            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
//            InputStream inputStream = new FileInputStream(firstLocalFile);
//
//            boolean created = false;
//            if (!ftpClient.changeWorkingDirectory(remoteDirectory)) {
//                created = ftpClient.makeDirectory(remoteDirectory);
//                if (created) {
//                    System.out.println("Created the target directory: " + remoteDirectory);
//                }
//            }
//            if (created || ftpClient.changeWorkingDirectory(remoteDirectory)) {
//                System.out.println("Changed to the target directory: " + remoteDirectory);
//            } else {
//                System.out.println("Failed to change to the target directory: " + remoteDirectory);
//            }
//
//            System.out.println("Start uploading first file");
//            boolean done = ftpClient.storeFile(firstRemoteFile, inputStream);
//            if (done) {
//                System.out.println("The first file is uploaded successfully.");
//
//                // Check if the file has been uploaded correctly
//                FTPFile[] files = ftpClient.listFiles();
//                for (FTPFile file : files) {
//                    if (file.getName().equals(firstRemoteFile)) {
//                        System.out.println("Remote file size: " + file.getSize());
//                        System.out.println("Local file size: " + firstLocalFile.length());
//                        if (file.getSize() == firstLocalFile.length()) {
//                            System.out.println("File sizes match. The file is not corrupted.");
//                        } else {
//                            System.out.println("File sizes do not match. The file might be corrupted.");
//                        }
//                        break;
//                    }
//                }
//            } else {
//                System.out.println("The first file upload failed.");
//            }
//
//        } finally {
//            try {
//                if (ftpClient.isConnected()) {
//                    ftpClient.logout();
//                    ftpClient.disconnect();
//                }
//            } catch (IOException ex) {
//                ex.printStackTrace();
//            }
//        }
//    }
//
//    public static void downloadFileFromFTP(String localFile, String remoteFile, String remoteDirectory) {
//
//
//        String server = ConfigReader.get("host");
//        int port = Integer.parseInt(ConfigReader.get("port"));
//        String user = ConfigReader.get("username");
//        String pass = ConfigReader.get("password");
//
//        FTPClient ftpClient = new FTPClient();
//        try {
//            ftpClient.connect(server, port);
//            ftpClient.login(user, pass);
//            ftpClient.enterLocalPassiveMode(); // Switch to active mode for downloading
//
//            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
//
//            boolean created = false;
//            if (!ftpClient.changeWorkingDirectory(remoteDirectory)) {
//                created = ftpClient.makeDirectory(remoteDirectory);
//                if (created) {
//                    System.out.println("Created the target directory: " + remoteDirectory);
//                }
//            }
//            if (created || ftpClient.changeWorkingDirectory(remoteDirectory)) {
//                System.out.println("Changed to the target directory: " + remoteDirectory);
//            } else {
//                System.out.println("Failed to change to the target directory: " + remoteDirectory);
//            }
//
//            OutputStream outputStream = new FileOutputStream(localFile);
//
//            System.out.println("Start downloading file");
//            boolean done = ftpClient.retrieveFile(remoteFile, outputStream);
//
//            if (done) {
//                System.out.println("The file is downloaded successfully.");
//                System.out.println("Local file size: " + localFile.length());
//            } else {
//                System.out.println("The file download failed.");
//            }
//            outputStream.close();
//
//        } catch (IOException ex) {
//            System.out.println("Error: " + ex.getMessage());
//            ex.printStackTrace();
//        } finally {
//            try {
//                if (ftpClient.isConnected()) {
//                    ftpClient.logout();
//                    ftpClient.disconnect();
//                }
//            } catch (IOException ex) {
//                ex.printStackTrace();
//            }
//        }
//    }
//
//
//
//}
