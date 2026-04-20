package com.master.saas.uitl;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class PdfFetcher {

    public static byte[] fetchPdfFromUrl(String urlString) {
        byte[] pdfData = null;

        HttpURLConnection connection = null;
        InputStream inputStream = null;
        ByteArrayOutputStream byteArrayOutputStream = null;

        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);  // 10 seconds
            connection.setReadTimeout(10000);     // 10 seconds

            // If response is OK, fetch the PDF content
            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                inputStream = connection.getInputStream();
                byteArrayOutputStream = new ByteArrayOutputStream();

                byte[] buffer = new byte[1024];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    byteArrayOutputStream.write(buffer, 0, bytesRead);
                }

                pdfData = byteArrayOutputStream.toByteArray();
            } else {
                System.err.println("Failed to fetch PDF. Response code: " + connection.getResponseCode());
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                if (inputStream != null) inputStream.close();
                if (byteArrayOutputStream != null) byteArrayOutputStream.close();
                if (connection != null) connection.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return pdfData;
    }
}
