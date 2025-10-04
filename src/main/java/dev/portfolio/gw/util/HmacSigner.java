package dev.portfolio.gw.util;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.HmacUtils;

public class HmacSigner {
    public static String signSha256(String secret, String payload) {
        byte[] mac = new HmacUtils("HmacSHA256", secret).hmac(payload);
        return Hex.encodeHexString(mac);
    }
}
