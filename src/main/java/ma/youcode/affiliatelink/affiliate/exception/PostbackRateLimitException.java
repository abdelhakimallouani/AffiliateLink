package ma.youcode.affiliatelink.affiliate.exception;

import lombok.Getter;

@Getter
public class PostbackRateLimitException extends RuntimeException {

    private final long retryAfterSeconds;

    public PostbackRateLimitException(long retryAfterSeconds) {
        super("Postback rate limit exceeded. Please retry later.");
        this.retryAfterSeconds = retryAfterSeconds;
    }
}

