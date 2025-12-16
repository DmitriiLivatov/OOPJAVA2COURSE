package ua.customs.service;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import ua.customs.model.*;

public class CustomsManager implements Serializable {
    private static final long serialVersionUID = 1L; 
    private final List<Inspector> inspectors = new ArrayList<>();
    private final List<Client> clients = new ArrayList<>();
    private final List<DeclaredItem> items = new ArrayList<>();

    public CustomsManager() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        inspectors.add(new Inspector("Іван Іванов", "+380501234567", "Старший інспектор", "Київська митниця"));
        inspectors.add(new Inspector("Петро Петренко", "+380671234568", "Інспектор", "Одеська митниця"));
        inspectors.add(new Inspector("Марія Сидорова", "+380631234569", "Молодший інспектор", "Львівська митниця"));

        Client client1 = new Client("Олександр Коваленко", "+380501234570");
        Client client2 = new Client("Тарас Шевченко", "+380671234571");
        Client client3 = new Client("Іван Франко", "+380631234572");

        DeclaredItem item1 = new DeclaredItem("Електроніка", "Ноутбук", 5, 25000, "експорт", 1250, 500, "ITEM001");
        DeclaredItem item2 = new DeclaredItem("Одяг", "Куртки", 50, 15000, "імпорт", 750, 300, "ITEM002");
        DeclaredItem item3 = new DeclaredItem("Продукти", "Кава", 100, 8000, "експорт", 400, 160, "ITEM003");
        DeclaredItem item4 = new DeclaredItem("Меблі", "Столи", 10, 30000, "імпорт", 1500, 600, "ITEM004");

        client1.addDeclaredItem(item1);
        client1.addDeclaredItem(item2);
        client2.addDeclaredItem(item3);
        client3.addDeclaredItem(item4);

        clients.add(client1);
        clients.add(client2);
        clients.add(client3);

        items.add(item1);
        items.add(item2);
        items.add(item3);
        items.add(item4);
    }

    public List<Inspector> getInspectors() { return new ArrayList<>(inspectors); }
    public List<Client> getClients() { return new ArrayList<>(clients); }
    public List<DeclaredItem> getItems() { return new ArrayList<>(items); }

    public void addInspector(Inspector inspector) { inspectors.add(inspector); }
    public void addClient(Client client) { clients.add(client); }
    public void addItem(DeclaredItem item) { items.add(item); }

    public void removeInspector(int index) { if (index >= 0 && index < inspectors.size()) inspectors.remove(index); }
    public void removeClient(int index) { if (index >= 0 && index < clients.size()) clients.remove(index); }
    public void removeItem(int index) { if (index >= 0 && index < items.size()) items.remove(index); }

    public boolean isItemIdUnique(String itemId) {
        return items.stream().noneMatch(item -> item.getItemId().equals(itemId));
    }

    public boolean isPhoneUnique(String phone) {
        String formattedPhone = Person.formatPhoneNumber(phone);
        boolean inspectorExists = inspectors.stream().anyMatch(i -> i.getPhoneNumber().equals(formattedPhone));
        boolean clientExists = clients.stream().anyMatch(c -> c.getPhoneNumber().equals(formattedPhone));
        return !inspectorExists && !clientExists;
    }

    public List<DeclaredItem> getExportedItems() {
        return items.stream().filter(item -> "експорт".equalsIgnoreCase(item.getDirection())).collect(Collectors.toList());
    }

    public int getImportedItemQuantity(String itemName) {
        return items.stream()
                .filter(item -> "імпорт".equalsIgnoreCase(item.getDirection()) && itemName.equals(item.getName()))
                .mapToInt(DeclaredItem::getQuantity)
                .sum();
    }

    public double getTotalCustomsTaxForItem(String itemName) {
        return items.stream()
                .filter(item -> itemName.equals(item.getName()))
                .mapToDouble(DeclaredItem::getCustomsTax)
                .sum();
    }

    public double getAverageCustomsDuty() {
        return items.isEmpty() ? 0 : items.stream().mapToDouble(DeclaredItem::getCustomsDuty).average().orElse(0);
    }

    public double getMaxCustomsDuty() {
        return items.stream().mapToDouble(DeclaredItem::getCustomsDuty).max().orElse(0);
    }

    public DeclaredItem getItemWithMaxDuty() {
        return items.stream().max(Comparator.comparingDouble(DeclaredItem::getCustomsDuty)).orElse(null);
    }

    public void saveToTxtFile(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("[INSPECTORS]");
            for (Inspector inspector : inspectors) writer.println(inspector.toTxtFormat());

            writer.println("[CLIENTS]");
            for (Client client : clients) writer.println(client.toTxtFormat());

            writer.println("[ITEMS]");
            for (DeclaredItem item : items) writer.println(item.toTxtFormat());

            writer.println("[CLIENT_ITEMS]");
            for (Client client : clients) {
                StringBuilder sb = new StringBuilder();
                sb.append(client.getFullName()).append("|");
                for (DeclaredItem item : client.getDeclaredItems()) {
                    if (sb.charAt(sb.length()-1) != '|') sb.append(",");
                    sb.append(item.getItemId());
                }
                writer.println(sb.toString());
            }
        }
    }

    public void loadFromTxtFile(String filename) throws IOException {
        List<Inspector> loadedInspectors = new ArrayList<>();
        List<Client> loadedClients = new ArrayList<>();
        List<DeclaredItem> loadedItems = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            String currentSection = "";

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("[") && line.endsWith("]")) {
                    currentSection = line;
                    continue;
                }

                switch (currentSection) {
                    case "[INSPECTORS]" -> {
                        Inspector inspector = Inspector.fromTxtFormat(line);
                        if (inspector != null) loadedInspectors.add(inspector);
                    }
                    case "[CLIENTS]" -> {
                        Client client = Client.fromTxtFormat(line);
                        if (client != null) loadedClients.add(client);
                    }
                    case "[ITEMS]" -> {
                        DeclaredItem item = DeclaredItem.fromTxtFormat(line);
                        if (item != null) loadedItems.add(item);
                    }
                    case "[CLIENT_ITEMS]" -> {
                        String[] parts = line.split("\\|");
                        if (parts.length == 2) {
                            String clientName = parts[0];
                            String[] itemIds = parts[1].split(",");
                            loadedClients.stream()
                                    .filter(c -> c.getFullName().equals(clientName))
                                    .findFirst()
                                    .ifPresent(targetClient -> {
                                        for (String itemId : itemIds) {
                                            if (!itemId.isEmpty()) {
                                                loadedItems.stream()
                                                        .filter(it -> it.getItemId().equals(itemId))
                                                        .findFirst()
                                                        .ifPresent(targetClient::addDeclaredItem);
                                            }
                                        }
                                    });
                        }
                    }
                }
            }
        }

        this.inspectors.clear();
        this.inspectors.addAll(loadedInspectors);
        this.clients.clear();
        this.clients.addAll(loadedClients);
        this.items.clear();
        this.items.addAll(loadedItems);
    }
}
