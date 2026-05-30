package com.lacosec.mesg.models;

public class AuthRequest{


    public AuthRequest(String signature, String message, String publicKey, String timeStamp ) {
        this.signature = signature;
        this.message = message;
        this.publicKey = publicKey;
        this.timeStamp = timeStamp;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public String signature;
    public String message;

    public String timeStamp;

    public String publicKey;
}