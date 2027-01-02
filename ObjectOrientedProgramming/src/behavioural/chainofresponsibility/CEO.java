package behavioural.chainofresponsibility;

public class CEO extends Approver{
    @Override
    boolean canApprove(int amount) {
        return amount <= 100000;
    }
}
