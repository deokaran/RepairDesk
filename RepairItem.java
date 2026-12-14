public class RepairItem {
    int id;
    String customerName;
    String itemName;
    String issue;
    String status;
    double billAmount;

    public RepairItem(int id, String customerName, String itemName, String issue, String status, double billAmount) {
        this.id = id;
        this.customerName = customerName;
        this.itemName = itemName;
        this.issue = issue;
        this.status = status;
        this.billAmount = billAmount;
    }
}
