package ua.customs.model;

import java.util.ArrayList;
import java.util.List;

public class Client extends Person {
    private final List<DeclaredItem> declaredItems = new ArrayList<>();

    public Client(String fullName, String phoneNumber) {
        super(fullName, phoneNumber);
    }

    public void addDeclaredItem(DeclaredItem item) { 
        declaredItems.add(item); 
    }

    public List<DeclaredItem> getDeclaredItems() { 
        return declaredItems; 
    }

    @Override
    public String getInfo() {
        return String.format("Клієнт: %s | Телефон: %s | Товарів: %d", 
                             fullName, phoneNumber, declaredItems.size());
    }

    public String toTxtFormat() {
        return String.format("%s|%s", fullName, phoneNumber);
    }

    public static Client fromTxtFormat(String line) {
        String[] parts = line.split("\\|");
        return parts.length == 2 ? new Client(parts[0], parts[1]) : null;
    }
}
