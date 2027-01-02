package behavioural.chainofresponsibility;

public class Manager extends Approver {
    @Override
    boolean canApprove(int amount) {
        return amount <= 1000;
    }
}
