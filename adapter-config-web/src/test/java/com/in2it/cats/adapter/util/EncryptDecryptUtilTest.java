package com.in2it.cats.adapter.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Base64;

import javax.crypto.Cipher;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.test.util.ReflectionTestUtils;

class EncryptDecryptUtilTest {

    private EncryptDecryptUtil encryptDecryptUtil;

    private static final String SECRET_KEY = "0123456789abcdef0123456789abcdef"; // 32 chars for AES-256
    private static final String ORIGINAL_TEXT = "HelloWorld";

    @BeforeEach
    void setup() {
        encryptDecryptUtil = new EncryptDecryptUtil();
        // Inject the secretKey via reflection
        ReflectionTestUtils.setField(encryptDecryptUtil, "secretKey", SECRET_KEY);
    }

    @Test
    void testDecrypt_success() throws Exception {
        // Encrypt the original text first to get a valid cipherText
        byte[] secretKeyBytes = SECRET_KEY.getBytes();
        String iv = SECRET_KEY.substring(0, 16);

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        javax.crypto.spec.SecretKeySpec keyspec = new javax.crypto.spec.SecretKeySpec(secretKeyBytes, "AES");
        javax.crypto.spec.IvParameterSpec ivspec = new javax.crypto.spec.IvParameterSpec(iv.getBytes());

        cipher.init(Cipher.ENCRYPT_MODE, keyspec, ivspec);
        byte[] encrypted = cipher.doFinal(ORIGINAL_TEXT.getBytes());
        String cipherText = Base64.getEncoder().encodeToString(encrypted);

        // Decrypt using the utility
        String decrypted = encryptDecryptUtil.decrypt(cipherText);
        assertEquals(ORIGINAL_TEXT, decrypted);
    }

    @Test
    void testDecrypt_invalidCipherText_returnsNull() {
        // Pass an invalid Base64 string to trigger exception
        String invalidCipherText = "invalid_base64";

        String result = encryptDecryptUtil.decrypt(invalidCipherText);
        assertNull(result);
    }

    @Test
    void testDecrypt_invalidKeyLength_returnsNull() throws Exception {
        // Inject a too-short secret key
        ReflectionTestUtils.setField(encryptDecryptUtil, "secretKey", "shortkey");

        // Encrypt any string
        String cipherText = Base64.getEncoder().encodeToString("abc".getBytes());

        // Should catch exception and return null
        String result = encryptDecryptUtil.decrypt(cipherText);
        assertNull(result);
    }
}
