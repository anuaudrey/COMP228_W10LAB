package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/*
 * Description:
 * Hashes and verifies fictional ATM PINs.
 */
public class PinUtils {

    public static String hashPin(String pin, String salt) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    (salt + pin).getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "PIN hashing failed.", e
            );
        }
    }

    public static boolean verifyPin(
            String enteredPin, String storedHash) {

        String[] parts = storedHash.split(":", 2);

        if (parts.length != 2) {
            return false;
        }

        String salt = parts[0];
        String expectedHash = parts[1];

        String enteredHash = hashPin(enteredPin, salt);

        return MessageDigest.isEqual(
                enteredHash.getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8)
        );
    }
}