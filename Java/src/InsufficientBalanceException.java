public class InsufficientBalanceException extends Exception {
    int paymentId;
    String cause;

    InsufficientBalanceException(int paymentId, String cause) {
        super("Payment ID - " + paymentId + " : " + cause);
        this.paymentId = paymentId;
        this.cause = cause;
    }
}
