package com.lacosec.mesg.services.crypto

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.annotation.RequiresApi
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

object KeyManager {

    private const val KEY_ALIAS = "MESG_RSA_KEY"
    private const val AES_ALIAS = "MESG_LOCAL_AES_KEY"
    private const val PROVIDER_ANDROID = "AndroidKeyStore"

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun initializeKeys() {
        val keyStore = KeyStore.getInstance(PROVIDER_ANDROID).apply { load(null) }

        if (keyStore.containsAlias(KEY_ALIAS)) return

        val keyPairGenerator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_RSA,
            PROVIDER_ANDROID
        )

        val parameterSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT or
                    KeyProperties.PURPOSE_SIGN or
                    KeyProperties.PURPOSE_VERIFY
        )
            .setKeySize(2048)
            .setDigests(KeyProperties.DIGEST_SHA256)
            // Hardened Padding Policies
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_OAEP)
            .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
            .setMgf1Digests(KeyProperties.DIGEST_SHA1)
            .build()

        keyPairGenerator.initialize(parameterSpec)
        keyPairGenerator.generateKeyPair()
    }

    fun getPublicKeyBase64(): String {
        return Base64.encodeToString(getPublicKey().encoded, Base64.NO_WRAP)
    }

    fun getPublicKey(): PublicKey {
        val keyStore = KeyStore.getInstance(PROVIDER_ANDROID).apply { load(null) }
        return keyStore.getCertificate(KEY_ALIAS).publicKey
    }

    fun getPrivateKey(): PrivateKey {
        val keyStore = KeyStore.getInstance(PROVIDER_ANDROID).apply { load(null) }
        val entry = keyStore.getEntry(KEY_ALIAS, null) as KeyStore.PrivateKeyEntry
        return entry.privateKey
    }

    fun publicKeyFromBase64(base64: String): PublicKey {
        val decoded = Base64.decode(base64, Base64.NO_WRAP)
        return KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(decoded))
    }

    fun getLocalMasterKey(): SecretKey {
        val keyStore = KeyStore.getInstance(PROVIDER_ANDROID).apply { load(null) }
        val existingKey = keyStore.getKey(AES_ALIAS, null)
        if (existingKey != null) {
            return existingKey as SecretKey
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER_ANDROID)
        val parameterSpec = KeyGenParameterSpec.Builder(
            AES_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(parameterSpec)
        return keyGenerator.generateKey()
    }
}