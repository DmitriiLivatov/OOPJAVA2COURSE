package ua.customs.model;

public class Inspector extends Person {
    private String rank;
    private String customsName;
    private static final String COMMON_CUSTOMS_OFFICE = "Головна митниця";

    public Inspector(String fullName, String phoneNumber, String rank, String customsName) {
        super(fullName, phoneNumber);
        this.rank = rank;
        this.customsName = customsName;
    }

    @Override
    public String getInfo() {
        return String.format("Інспектор: %s | Звання: %s | Митниця: %s | Телефон: %s", 
                             fullName, rank, customsName, phoneNumber);
    }

    public String getRank() { return rank; }
    public String getCustomsName() { return customsName; }
    public void setRank(String rank) { this.rank = rank; }
    public void setCustomsName(String customsName) { this.customsName = customsName; }
    public static String getCommonCustomsOffice() { return COMMON_CUSTOMS_OFFICE; }

    public String toTxtFormat() {
        return String.format("%s|%s|%s|%s", fullName, phoneNumber, rank, customsName);
    }

    public static Inspector fromTxtFormat(String line) {
        String[] parts = line.split("\\|");
        return parts.length == 4 ? new Inspector(parts[0], parts[1], parts[2], parts[3]) : null;
    }
}
