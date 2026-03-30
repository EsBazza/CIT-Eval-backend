package com.alonzo.citeval;

import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets; // ✅ FIXED: Added this import
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Arrays; // ✅ Added for key truncation

@Service
public class EvaluationService {

    private static final String ALGO = "EC";

    public String decryptFeedback(String ciphertext, String studentPubKeyBase64, String ivBase64) throws Exception {

        // 1. Get Server Private Key from KeyController
        PrivateKey serverPrivKey = KeyController.serverPrivateKey;
        if (serverPrivKey == null) {
            byte[] privKeyBytes = Files.readAllBytes(Paths.get("server_private.key"));
            KeyFactory kf = KeyFactory.getInstance(ALGO);
            serverPrivKey = kf.generatePrivate(new PKCS8EncodedKeySpec(privKeyBytes));
        }

        // 2. Load Student Public Key from DB
        byte[] pubKeyBytes = Base64.getDecoder().decode(studentPubKeyBase64);
        KeyFactory kf = KeyFactory.getInstance(ALGO);
        PublicKey studentPubKey = kf.generatePublic(new X509EncodedKeySpec(pubKeyBytes));

        // 3. Diffie-Hellman Handshake
        KeyAgreement ka = KeyAgreement.getInstance("ECDH");
        ka.init(serverPrivKey);
        ka.doPhase(studentPubKey, true);
        byte[] sharedSecret = ka.generateSecret();

        // 4. Derive AES-128 Key (Take first 16 bytes)
        // This matches the 'length: 128' in your React deriveKey call
        byte[] aesKeyBytes = Arrays.copyOf(sharedSecret, 16);
        SecretKeySpec aesKey = new SecretKeySpec(aesKeyBytes, "AES");

        // 5. AES-GCM Decryption
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        byte[] iv = Base64.getDecoder().decode(ivBase64);

        // 128-bit Auth Tag is standard for WebCrypto AES-GCM
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);

        cipher.init(Cipher.DECRYPT_MODE, aesKey, spec);

        byte[] decodedCiphertext = Base64.getDecoder().decode(ciphertext);
        byte[] plaintext = cipher.doFinal(decodedCiphertext);

        // ✅ Now using the correctly imported StandardCharsets
        return new String(plaintext, StandardCharsets.UTF_8);
    }
}