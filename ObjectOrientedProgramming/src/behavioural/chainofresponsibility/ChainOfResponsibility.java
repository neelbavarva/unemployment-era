package behavioural.chainofresponsibility;

public class ChainOfResponsibility {
    public void main(String[] args) {
        Approver approver = new Manager();
        approver.then(new Director());
        approver.approve(500);
        approver.approve(5000);
        approver.approve(50000);
    }
}
