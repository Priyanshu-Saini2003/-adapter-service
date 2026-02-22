package com.in2it.cats.adapter.util;

import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import com.in2it.cats.adapter.constant.Constants;

@Component
@PropertySource("classpath:application.properties")
public class EncryptDecryptUtil {

    private static final Logger LOGGER = LogManager.getLogger(EncryptDecryptUtil.class);

    @Value("${encryption.secretKey}")
    private String secretKey;

    public String decrypt(String cipherText) {
        try {
            byte[] secretKeyBytes = secretKey.getBytes();
            String iv = secretKey.substring(0, 16);
            byte[] encrypted = Base64.getDecoder().decode(cipherText);

            Cipher cipher = Cipher.getInstance(Constants.DECRYPT_CIPHER);
            SecretKeySpec keyspec = new SecretKeySpec(secretKeyBytes, "AES");
            IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());

            cipher.init(Cipher.DECRYPT_MODE, keyspec, ivspec);
            byte[] original = cipher.doFinal(encrypted);

            return new String(original);
        } catch (Exception e) {
            LOGGER.error("Error during decryption: {}", e.getMessage(), e);
            return null;
        }
    }
}

