package ma.youcode.affiliatelink.affiliate.exception;

public class ParticipationAlreadyExistsException extends RuntimeException {

    public ParticipationAlreadyExistsException() {
        super("Le publisher participe déjà à cette campagne.");
    }
}