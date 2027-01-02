package behavioural.chainofresponsibility;

import java.util.Objects;

public abstract class Approver {
    private Approver next;

    Approver then(Approver approver) {
        this.next = approver;
        return approver;
    }

    void approve(int amount) {
        if (canApprove(amount)) {
            System.out.println(amount + " amount approved by your " + this.getClass());
        } else if (Objects.nonNull(next)) {
            next.approve(amount);
        } else {
            System.out.println("Amount too big");
        }
    }

    abstract boolean canApprove(int amount);
}
