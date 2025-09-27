package com.hellobooks.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MailinatorUtil {
    // Fetch the latest OTP code sent to the given Mailinator inbox
    public static String fetchOtpCode(String emailPrefix) throws Exception {
        String inboxUrl = "https://www.mailinator.com/v4/public/inboxes.jsp?to=" + emailPrefix;
        String inboxJson = fetchUrl(inboxUrl);
        String messageId = extractLatestMessageId(inboxJson);
        if (messageId == null) throw new Exception("No OTP email found in inbox");
        String messageUrl = "https://www.mailinator.com/v4/public/message.jsp?id=" + messageId + "&to=" + emailPrefix;
        String messageJson = fetchUrl(messageUrl);
        String otp = extractOtpFromBody(messageJson);
        if (otp == null) throw new Exception("OTP not found in email body");
        return otp;
    }

    private static String fetchUrl(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }

    private static String extractLatestMessageId(String inboxJson) {
        // Look for the first message id in the JSON
        Pattern p = Pattern.compile("\\\"id\\\":\\\"([^"]+)\\\"");
        Matcher m = p.matcher(inboxJson);
        if (m.find()) return m.group(1);
        return null;
    }

    private static String extractOtpFromBody(String messageJson) {
        // Look for a 6-digit code in the email body
        Pattern p = Pattern.compile("\\b(\\d{6})\\b");
        Matcher m = p.matcher(messageJson);
        if (m.find()) return m.group(1);
        return null;
    }
}
