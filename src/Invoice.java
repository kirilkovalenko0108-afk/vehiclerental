public class Invoice {
    private String invoiceId;
    private double amount;
    private String issuedAt;

    public Invoice(String invoiceId, double amount) {
        if (invoiceId == null || invoiceId.trim().isEmpty()) {
            String message = "Помилка: Ідентифікатор рахунку не може бути порожнім.";
            System.out.println(message);
            throw new IllegalArgumentException(message);
        }
        if (amount < 0) {
            String message = "Помилка: Сума рахунку не може бути від'ємною.";
            System.out.println(message);
            throw new IllegalArgumentException(message);
        }
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.issuedAt = "2026-12-14T12:00:00Z";
        System.out.println("Рахунок " + invoiceId + " сформовано. Сума: " + amount + " грн. Дата: " + issuedAt + ".");
    }

    public double getAmount() {
        return amount;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getIssuedAt() {
        return issuedAt;
    }
}
