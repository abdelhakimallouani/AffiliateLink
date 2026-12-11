package ma.youcode.affiliatelink.affiliate.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

@Component
public class IpHashUtil {

    private final String secret;

    public IpHashUtil(@Value("${affiliate.tracking.ip-hash-secret}") String secret) {
        this.secret = secret;
    }

    public String hash(String ipAddress) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

            mac.init(key);  

            byte[] hash = mac.doFinal(ipAddress.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash visitor IP address", ex);
        }
    }
}
