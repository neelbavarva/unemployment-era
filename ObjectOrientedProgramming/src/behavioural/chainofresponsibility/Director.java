package behavioural.chainofresponsibility;

public class Director extends Approver {
    @Override
    boolean canApprove(int amount) {
        return amount <= 10000;
    }
}
