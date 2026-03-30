package com.alonzo.citeval;

import org.springframework.web.bind.annotation.*;
import java.io.File;
import java.nio.file.Files;
import java.security.*;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@RestController
@RequestMapping("/api/keys")
@CrossOrigin(origins = "http://localhost:5173")
public class KeyController {

    public static PrivateKey serverPrivateKey;
    public static PublicKey serverPublicKey;

    private static final String PRIVATE_KEY_FILE = "server_private.key";
    private static final String PUBLIC_KEY_FILE = "server_public.key";

    // Standard Constructor - runs when Spring creates this Controller
    public KeyController() {
        try {
            File privFile = new File(PRIVATE_KEY_FILE);
            File pubFile = new File(PUBLIC_KEY_FILE);

            if (privFile.exists() && pubFile.exists()) {
                KeyFactory kf = KeyFactory.getInstance("EC");

                byte[] privBytes = Files.readAllBytes(privFile.toPath());
                serverPrivateKey = kf.generatePrivate(new PKCS8EncodedKeySpec(privBytes));

                byte[] pubBytes = Files.readAllBytes(pubFile.toPath());
                serverPublicKey = kf.generatePublic(new X509EncodedKeySpec(pubBytes));

                System.out.println(">>> KEYS LOADED FROM DISK SUCCESS");
            } else {
                generateNewKeys();
                System.out.println(">>> NEW KEYS GENERATED SUCCESS");
            }
        } catch (Exception e) {
            System.err.println("Key Init Error: " + e.getMessage());
        }
    }

    private void generateNewKeys() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC");
        kpg.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair kp = kpg.generateKeyPair();

        serverPrivateKey = kp.getPrivate();
        serverPublicKey = kp.getPublic();

        Files.write(new File(PRIVATE_KEY_FILE).toPath(), serverPrivateKey.getEncoded());
        Files.write(new File(PUBLIC_KEY_FILE).toPath(), serverPublicKey.getEncoded());
    }

    @GetMapping("/handshake")
    public String handshake() {
        return Base64.getEncoder().encodeToString(serverPublicKey.getEncoded());
    }
}