package ma.youcode.affiliatelink.affiliate.exception;

public class PublisherNotActiveException extends RuntimeException {

    public PublisherNotActiveException() {
        super("Le publisher n'est pas actif.");
    }
}
