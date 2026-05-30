package com.lacosec.mesg.models.dtos;

public class AESResult {

    public final String encryptedData;
    public final String iv;

    public AESResult(
            String encryptedData,
            String iv
    ) {
        this.encryptedData = encryptedData;
        this.iv = iv;
    }
}