package ma.youcode.affiliatelink.common.exception;

import ma.youcode.affiliatelink.common.enums.PostbackRejectionReason;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class PostbackRejectedException extends ResponseStatusException {

    private final PostbackRejectionReason rejectionReason;

    public PostbackRejectedException(
            HttpStatus status,
            PostbackRejectionReason rejectionReason,
            String message
    ) {
        super(status, message);
        this.rejectionReason = rejectionReason;
    }

    public PostbackRejectionReason getRejectionReason() {
        return rejectionReason;
    }
}