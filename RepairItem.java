public class RepairItem {
    int id;
    String itemName;
    String issue;
    String status;
    double billAmount;

    public RepairItem(int id, String itemName, String issue) {
        this.id = id;
        this.itemName = itemName;
        this.issue = issue;
        this.status = "Pending";
        this.billAmount = 0.0;
    }
}
