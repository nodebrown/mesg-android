package com.lacosec.mesg.utils;

import android.util.Base64;

import com.lacosec.mesg.models.dtos.AESResult;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class AESUtil {

    private static final String TRANSFORMATION =
            "AES/GCM/NoPadding";

    private static final int IV_SIZE = 12;

    private static final int TAG_SIZE = 128;

    public static String generateIV() {

        try {

            byte[] iv =
                    new byte[IV_SIZE];

            SecureRandom secureRandom =
                    new SecureRandom();

            secureRandom.nextBytes(iv);

            return Base64.encodeToString(
                    iv,
                    Base64.NO_WRAP
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }

    public static AESResult encrypt(
            String plainText,
            SecretKey secretKey
    ) {

        try {

            Cipher cipher =
                    Cipher.getInstance(
                            TRANSFORMATION
                    );

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    secretKey
            );

            byte[] encrypted =
                    cipher.doFinal(
                            plainText.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            byte[] iv = cipher.getIV();

            return new AESResult(
                    Base64.encodeToString(
                            encrypted,
                            Base64.NO_WRAP
                    ),
                    Base64.encodeToString(
                            iv,
                            Base64.NO_WRAP
                    )
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }

    public static String decrypt(
            String encryptedBase64,
            SecretKey secretKey,
            String ivBase64
    ) {

        try {

            Cipher cipher =
                    Cipher.getInstance(
                            TRANSFORMATION
                    );

            byte[] iv =
                    Base64.decode(
                            ivBase64,
                            Base64.NO_WRAP
                    );

            GCMParameterSpec spec =
                    new GCMParameterSpec(
                            TAG_SIZE,
                            iv
                    );

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    secretKey,
                    spec
            );

            byte[] decrypted =
                    cipher.doFinal(
                            Base64.decode(
                                    encryptedBase64,
                                    Base64.NO_WRAP
                            )
                    );

            return new String(
                    decrypted,
                    StandardCharsets.UTF_8
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }
}