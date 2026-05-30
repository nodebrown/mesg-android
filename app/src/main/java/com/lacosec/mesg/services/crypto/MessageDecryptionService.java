package com.lacosec.mesg.services.crypto;

import com.lacosec.mesg.models.crypto.EncryptedMessage;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.MGF1ParameterSpec;
import java.time.Instant;
import java.util.Base64;

public class MessageDecryptionService {

    private static final int GCM_TAG_LENGTH = 128;
    private static final long ALLOWED_CLOCK_SKEW_MS = 30_000; // 30 Seconds

    public String decryptMessage(
            EncryptedMessage encryptedMessage,
            PrivateKey receiverPrivateKey,
            PublicKey senderPublicKey
    ) throws Exception {

        // 1. Verify timestamp freshness (Defends against Replay Attacks)
        long now = Instant.now().toEpochMilli();
        long difference = Math.abs(now - encryptedMessage.getTimestamp());
        if (difference > ALLOWED_CLOCK_SKEW_MS) {
            throw new RuntimeException("Message timestamp expired. Replay attack suspected.");
        }

        // 2. Rebuild signed payload
        String payloadToVerify = encryptedMessage.getIv()
                + ":" + encryptedMessage.getEncryptedText()
                + ":" + encryptedMessage.getEncryptedSymmetricKey()
                + ":" + encryptedMessage.getTimestamp();

        // 3. Verify signature
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(senderPublicKey);
        signature.update(payloadToVerify.getBytes(StandardCharsets.UTF_8));

        byte[] signatureBytes = Base64.getDecoder().decode(encryptedMessage.getSignature());
        if (!signature.verify(signatureBytes)) {
            throw new RuntimeException("Invalid signature: payload has been altered or forged.");
        }

        // 4. Decrypt AES symmetric key using RSA OAEP SHA-256
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                "SHA-256", "MGF1", MGF1ParameterSpec.SHA1, PSource.PSpecified.DEFAULT
        );
        rsaCipher.init(Cipher.DECRYPT_MODE, receiverPrivateKey, oaepParams);

        byte[] aesKeyBytes = rsaCipher.doFinal(
                Base64.getDecoder().decode(encryptedMessage.getEncryptedSymmetricKey())
        );
        SecretKey aesKey = new SecretKeySpec(aesKeyBytes, "AES");

        // 5. Decrypt ciphertext using AES-GCM
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] iv = Base64.getDecoder().decode(encryptedMessage.getIv());
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, gcmSpec);
        byte[] decryptedBytes = aesCipher.doFinal(
                Base64.getDecoder().decode(encryptedMessage.getEncryptedText())
        );

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}