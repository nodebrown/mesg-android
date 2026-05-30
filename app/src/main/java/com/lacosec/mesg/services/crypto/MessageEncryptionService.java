package com.lacosec.mesg.services.crypto;

import com.lacosec.mesg.models.crypto.EncryptedMessage;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.MGF1ParameterSpec;
import java.time.Instant;
import java.util.Base64;

public class MessageEncryptionService {

    private static final int AES_KEY_SIZE = 256;
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;

    public EncryptedMessage createEncryptedMessage(
            String plainText,
            PublicKey receiverPublicKey,
            PrivateKey senderPrivateKey
    ) throws Exception {

        // 1. Generate AES symmetric key
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(AES_KEY_SIZE);
        SecretKey aesKey = keyGenerator.generateKey();

        // 2. Explicitly Generate IV
        byte[] iv = new byte[GCM_IV_LENGTH];
        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(iv);

        // 3. Encrypt plaintext using AES-GCM
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
        byte[] encryptedPayload = aesCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // 4. Encrypt AES key using receiver RSA public key (Using OAEP SHA-256)
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        OAEPParameterSpec oaepParams = new OAEPParameterSpec(
                "SHA-256", "MGF1", MGF1ParameterSpec.SHA1, PSource.PSpecified.DEFAULT
        );
        rsaCipher.init(Cipher.ENCRYPT_MODE, receiverPublicKey, oaepParams);
        byte[] encryptedSymmetricKey = rsaCipher.doFinal(aesKey.getEncoded());

        long timestamp = Instant.now().toEpochMilli();

        // 5. Build signed payload string
        String aesCipherIVString = Base64.getEncoder().encodeToString(iv);
        String encryptedPayloadString = Base64.getEncoder().encodeToString(encryptedPayload);
        String encryptedSymmetricKeyString = Base64.getEncoder().encodeToString(encryptedSymmetricKey);

        String payloadToSign = aesCipherIVString + ":"
                + encryptedPayloadString + ":"
                + encryptedSymmetricKeyString + ":"
                + timestamp;

        // 6. Generate RSA Signature (SHA256withRSA / PKCS1 padding matching Keystore)
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(senderPrivateKey);
        signature.update(payloadToSign.getBytes(StandardCharsets.UTF_8));
        byte[] signatureBytes = signature.sign();

        return new EncryptedMessage(
                encryptedPayloadString,
                Base64.getEncoder().encodeToString(signatureBytes),
                encryptedSymmetricKeyString,
                aesCipherIVString,
                null,
                null,
                timestamp
        );
    }
}