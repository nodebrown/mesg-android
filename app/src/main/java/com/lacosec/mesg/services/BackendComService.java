package com.lacosec.mesg.services;

import android.util.Base64;

import androidx.annotation.NonNull;

import com.google.android.gms.common.util.HttpUtils;
import com.lacosec.mesg.models.AuthRequest;
import com.lacosec.mesg.models.crypto.EncryptedMessage;
import com.lacosec.mesg.services.crypto.KeyManager;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.Signature;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BackendComService {
    private static final String apiUrl = "https://mesg-service-607211037938.asia-south1.run.app";
//    private static final String apiUrl = "http://localhost:8080";
    private static final String authPath = "/auth";

    private static final String messagesPath = "/messages";

    private static final String send = "/send";

    private static final String poll = "/poll";

    private static final String devicesPath = "/device";

    private static volatile String sessionToken;

    private static volatile Instant lastSessionSetTime;

    public static AuthRequest createAuthRequest()
            throws Exception {

        /*
         * Random message
         */
        String message =
                UUID.randomUUID().toString();

        /*
         * Timestamp
         */
        String timestamp =
                Instant.now().toString();

        /*
         * Payload to sign
         */
        String payload =
                message + "::::" + timestamp;

        /*
         * Create RSA signature
         */
        Signature signature =
                Signature.getInstance("SHA256withRSA");

        signature.initSign(
                KeyManager.INSTANCE.getPrivateKey()
        );

        signature.update(
                payload.getBytes(StandardCharsets.UTF_8)
        );

        byte[] signedBytes =
                signature.sign();

        String signatureBase64 =
                Base64.encodeToString(
                        signedBytes,
                        Base64.NO_WRAP
                );

        /*
         * Public key
         */
        String publicKey =
                KeyManager.INSTANCE.getPublicKeyBase64();

        /*
         * Build request
         */
        return new AuthRequest(
                signatureBase64,
                message,
                publicKey,
                timestamp
        );
    }

    private static AuthRequest authRequest;

    public boolean generateSessionToken() throws Exception {
        authRequest = createAuthRequest();
//        synchronized ()
        HttpURLConnection connection = null;
        try {

            URL url =
                    new URL(
                            apiUrl + authPath
                    );

            connection =
                    (HttpURLConnection)
                            url.openConnection();

            connection.setConnectTimeout(10000);
            connection.setReadTimeout(20000);

            connection.setRequestMethod("POST");

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setDoOutput(true);

            /*
             * Build JSON
             */
            JSONObject json =
                    new JSONObject();

            json.put(
                    "signature",
                    authRequest.getSignature()
            );

            json.put(
                    "message",
                    authRequest.getMessage()
            );

            json.put(
                    "publicKey",
                    authRequest.getPublicKey()
            );

            json.put(
                    "timeStamp",
                    authRequest.getTimeStamp()
            );

            /*
             * Send request
             */
            OutputStreamWriter writer =
                    new OutputStreamWriter(
                            connection.getOutputStream()
                    );

            writer.write(json.toString());

            writer.flush();
            writer.close();

            /*
             * Read response code
             */
            int responseCode =
                    connection.getResponseCode();
            if(responseCode != 200)
                return false;
            JSONObject jsonResponse = getJsonResponse(connection);

            sessionToken =
                    jsonResponse.getString("token");
            lastSessionSetTime = Instant.now();

            System.out.println(
                    "AUTH RESPONSE: "
                            + responseCode
            );

            connection.disconnect();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if(connection != null)
                connection.disconnect();

        }
        return false;
    }

    public boolean saveNewKeyForDevice(String key) throws Exception {
        if(sessionToken == null ||
                lastSessionSetTime == null  ||
                lastSessionSetTime
                        .plus(29, ChronoUnit.MINUTES).isBefore(Instant.now())) {
            boolean authSuccess = generateSessionToken();
            if(!authSuccess)
                return false;
        }
        HttpURLConnection connection = null;
        try {

            URL url =
                    new URL(
                            apiUrl + devicesPath + "/register"
                    );

            connection =
                    (HttpURLConnection)
                            url.openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(20000);

            connection.setRequestMethod("POST");

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setRequestProperty(
                    "token",
                    sessionToken
            );

            connection.setDoOutput(true);

            /*
             * Build JSON
             */
            JSONObject json =
                    new JSONObject();

            json.put(
                    "deviceToken",
                    key
            );

            /*
             * Send request
             */
            OutputStreamWriter writer =
                    new OutputStreamWriter(
                            connection.getOutputStream()
                    );

            writer.write(json.toString());

            writer.flush();
            writer.close();


            JSONObject jsonResponse = getJsonResponse(connection);

            boolean success =
                    jsonResponse.getBoolean("success");



            return success;

        } catch (Exception e) {

            e.printStackTrace();
        } finally {
            if(connection != null)
                connection.disconnect();
        }
        return false;
    }

    public String sendMessage(EncryptedMessage encryptedMessage, String recieverPubKey) throws Exception {
        if(sessionToken == null ||
                lastSessionSetTime == null  ||
                lastSessionSetTime
                        .plus(29, ChronoUnit.MINUTES).isBefore(Instant.now())) {
            boolean authSuccess = generateSessionToken();
            if(!authSuccess)
                return null;
        }
        HttpURLConnection connection = null;
        try {

            URL url =
                    new URL(
                            apiUrl + messagesPath + send
                    );

            connection =
                    (HttpURLConnection)
                            url.openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(20000);

            connection.setRequestMethod("POST");

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            connection.setRequestProperty(
                    "token",
                    sessionToken
            );

            connection.setDoOutput(true);

//            public record SendMessageRequest(String content, String signature, String recipient, String encryptedSymmetricKey,
//            long timeStamp, String iv) {
//            }


            /*
             * Build JSON
             */
            JSONObject json =
                    new JSONObject();

            json.put(
                    "content",
                    encryptedMessage.getEncryptedText()
            );

            json.put(
                    "signature",
                    encryptedMessage.getSignature()
            );


            json.put("recipient",
                    recieverPubKey);

            json.put("encryptedSymmetricKey",
                    encryptedMessage.getEncryptedSymmetricKey());

            json.put("timeStamp",
                    encryptedMessage.getTimestamp());

            json.put("iv", encryptedMessage.getIv());

            /*
             * Send request
             */
            OutputStreamWriter writer =
                    new OutputStreamWriter(
                            connection.getOutputStream()
                    );

            writer.write(json.toString());

            writer.flush();
            writer.close();


            JSONObject jsonResponse = getJsonResponse(connection);

            boolean success =
                    jsonResponse.getBoolean("success");


            return jsonResponse.getString("messageId");

        } catch (Exception e) {

            e.printStackTrace();
        } finally {
            if(connection != null)
                connection.disconnect();
        }
        return null;

    }

    public List<EncryptedMessage> getNewMessages() throws Exception {
        if(sessionToken == null ||
                lastSessionSetTime == null  ||
                lastSessionSetTime
                        .plus(29, ChronoUnit.MINUTES).isBefore(Instant.now())) {
            boolean authSuccess = generateSessionToken();
            if(!authSuccess)
                return null;
        }
        HttpURLConnection connection = null;
        try {

            URL url =
                    new URL(
                            apiUrl + messagesPath + poll
                    );

            connection =
                    (HttpURLConnection)
                            url.openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(20000);

            connection.setRequestMethod("GET");


            connection.setRequestProperty(
                    "token",
                    sessionToken
            );



            JSONObject jsonResponse = getJsonResponse(connection);


            List<EncryptedMessage> encryptedMessages = new ArrayList<>();

            boolean success =
                    jsonResponse.getBoolean("available");

            if(success) {
                JSONArray messagesArray = jsonResponse.getJSONArray("messages");
                for (int i=0; i<messagesArray.length(); i++) {
                    JSONObject messageObject = messagesArray.getJSONObject(i);
                    String id = messageObject.getString("messageId");
                    String senderKey = messageObject.getString("senderKey");
                    String content = messageObject.getString("content");
                    String signature = messageObject.getString("signature");
                    long timeStamp = messageObject.getLong("timestamp");
                    String encryptedSymmetricKey = messageObject.getString("encryptedSymmetricKey");
                    String iv = messageObject.getString("iv");
                    EncryptedMessage encryptedMessage = new EncryptedMessage(content, signature,
                            encryptedSymmetricKey, iv, senderKey, id, timeStamp);
                    encryptedMessages.add(encryptedMessage);
                }
            }

            return encryptedMessages;

        } catch (Exception e) {

            e.printStackTrace();
        } finally {
            if(connection != null)
                connection.disconnect();
        }
        return null;

    }

    @NonNull
    private static JSONObject getJsonResponse(HttpURLConnection connection) throws IOException, JSONException {
        InputStream inputStream;

        if(connection.getResponseCode() >= 400) {
            inputStream = connection.getErrorStream();
        } else {
            inputStream = connection.getInputStream();
        }

        if(inputStream == null)
            throw new RuntimeException("No response");

        BufferedReader reader =
                new BufferedReader(
                        new InputStreamReader(inputStream)
                );

        StringBuilder responseBuilder =
                new StringBuilder();

        String line;

        while ((line = reader.readLine()) != null) {

            responseBuilder.append(line);
        }

        reader.close();

        String responseBody =
                responseBuilder.toString();

        System.out.println("Response: " + responseBody);



        return new JSONObject(responseBody);
    }
}
