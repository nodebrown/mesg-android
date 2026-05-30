package com.lacosec.mesg.models.crypto;

public class EncryptedMessage {

    private final String messageId;
    private final String encryptedText;

    private final String signature;

    private final String encryptedSymmetricKey;

    private final String iv;

    private final long timestamp;

    private final String senderPublicKey;

    public EncryptedMessage(
            String encryptedText,
            String signature,
            String encryptedSymmetricKey,
            String iv,
            String senderPublicKey,
            String messageId,
            long timestamp
    ) {

        this.encryptedText = encryptedText;
        this.signature = signature;
        this.encryptedSymmetricKey = encryptedSymmetricKey;
        this.iv = iv;
        this.timestamp = timestamp;
        this.messageId = messageId;
        this.senderPublicKey = senderPublicKey;
    }

    public String getEncryptedText() {
        return encryptedText;
    }

    public String getSignature() {
        return signature;
    }

    public String getEncryptedSymmetricKey() {
        return encryptedSymmetricKey;
    }

    public String getIv() {
        return iv;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getSenderPublicKey() {
        return senderPublicKey;
    }

    public String getMessageId() {
        return messageId;
    }
}
