package com.mhy.crash.http;

import androidx.annotation.WorkerThread;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

public class HttpDownload {

    @WorkerThread
    public static String get(String url, Map<String, String> headers) {
        return request(url, null, headers);
    }

    /**
     * @param url
     * @param queryParams post 参数 a=a&b=b&c=c格式
     * @param headers
     * @return
     */
    @WorkerThread
    public static String post(String url, String queryParams, Map<String, String> headers) {
        return request(url, queryParams, headers);
    }

    /**
     * @param url
     * @param queryParams post 参数 a=a&b=b&c=c格式
     * @param headers
     * @return
     */
    @WorkerThread
    private static String request(String url, String queryParams, Map<String, String> headers) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestProperty("Accept", "application/json");
            //connection.setRequestProperty("Connection", "Keep-Alive");
            //connection.setRequestProperty("Accept-Language", "zh-cn");
            connection.setRequestProperty("Charset", "UTF-8");
            if (queryParams == null) {
                connection.setRequestMethod("GET");
                if (headers != null) {
                    for (Map.Entry<String, String> entry : headers.entrySet()) {
                        connection.setRequestProperty(entry.getKey(), entry.getValue());
                    }
                }
                connection.connect();
            } else {
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setInstanceFollowRedirects(false);
                connection.setUseCaches(false);
                if (headers != null) {
                    for (Map.Entry<String, String> entry : headers.entrySet()) {
                        connection.setRequestProperty(entry.getKey(), entry.getValue());
                    }
                }
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                connection.setRequestProperty("Content-Length", String.valueOf(queryParams.getBytes().length));
                connection.getOutputStream().write(queryParams.getBytes());
            }
            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                String result = convert2String(connection.getInputStream());
                connection.disconnect();
                return result;
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
        return "";
    }

    private static String convert2String(InputStream inputStream) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        int length = 0;
        byte[] buffer = new byte[1024];
        while ((length = inputStream.read(buffer)) != -1) {
            result.write(buffer, 0, length);
        }
        String str = result.toString("UTF-8");
        result.close();
        inputStream.close();
        return str;
    }

    private static void convert2File(InputStream inputStream, File outFile) {
        try {
            FileOutputStream outputStream = new FileOutputStream(outFile);
            int length = 0;
            byte[] buffer = new byte[4096];
            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
        } catch (Exception e) {
        } finally {
            try {
                inputStream.close();
            } catch (IOException e) {

            }
        }
    }
}
