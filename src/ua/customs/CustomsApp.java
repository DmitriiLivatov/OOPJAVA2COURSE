package ua.customs;

import java.awt.*;
import java.io.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import ua.customs.model.*;
import ua.customs.service.CustomsManager;
import ua.customs.util.*;

public class CustomsApp extends JFrame {
    private final CustomsManager manager = new CustomsManager();
    private final JTextArea output = new JTextArea(15, 40);
    private JTable currentTable;
    private DefaultTableModel currentModel;

    public CustomsApp() {
        setTitle("Митна система - Варіант 11");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        createMainMenu();
    }

    private void createMainMenu() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("МИТНА СИСТЕМА", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        String[] buttonData = {" Інспектори", " Клієнти", " Товари", " Запити", " Файли", " Вихід"};

        for (String text : buttonData) {
            JButton button = createMenuButton(text);
            switch (text) {
                case " Інспектори" -> button.addActionListener(e -> showInspectorsTable());
                case " Клієнти" -> button.addActionListener(e -> showClientsTable());
                case " Товари" -> button.addActionListener(e -> showItemsTable());
                case " Запити" -> button.addActionListener(e -> showQueriesDialog());
                case " Файли" -> button.addActionListener(e -> showFilesDialog());
                case " Вихід" -> button.addActionListener(e -> System.exit(0));
            }
            buttonPanel.add(button);
        }

        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setPreferredSize(new Dimension(150, 100));
        return button;
    }

    private void showInspectorsTable() {
        createTableWindow("Інспектори", createInspectorsTable(), this::showAddInspectorDialog, this::editInspector, this::deleteInspector);
    }

    private void showClientsTable() {
        createTableWindow("Клієнти", createClientsTable(), this::showAddClientDialog, this::editClient, this::deleteClient);
    }

    private void showItemsTable() {
        createTableWindow("Товари", createItemsTable(), this::showAddItemDialog, this::editItem, this::deleteItem);
    }

    private void createTableWindow(String title, JTable table, Runnable addAction, Runnable editAction, Runnable deleteAction) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(900, 600);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new BorderLayout());
        JPanel controlPanel = new JPanel();
        String[] buttonNames = {"Додати", "Редагувати", "Видалити", "Закрити"};

        for (String name : buttonNames) {
            JButton button = new JButton(name);
            switch (name) {
                case "Додати" -> button.addActionListener(e -> { addAction.run(); updateCurrentTable(); });
                case "Редагувати" -> button.addActionListener(e -> {
                    if (table.getSelectedRow() != -1) { editAction.run(); updateCurrentTable(); } 
                    else { JOptionPane.showMessageDialog(dialog, "Виберіть запис для редагування"); }
                });
                case "Видалити" -> button.addActionListener(e -> {
                    if (table.getSelectedRow() != -1) { deleteAction.run(); updateCurrentTable(); } 
                    else { JOptionPane.showMessageDialog(dialog, "Виберіть запис для видалення"); }
                });
                case "Закрити" -> button.addActionListener(e -> dialog.dispose());
            }
            controlPanel.add(button);
        }

        panel.add(controlPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private JTable createInspectorsTable() {
        String[] columns = {"ПІБ", "Телефон", "Звання", "Митниця"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        manager.getInspectors().forEach(inspector ->
            model.addRow(new Object[]{inspector.getFullName(), inspector.getPhoneNumber(), inspector.getRank(), inspector.getCustomsName()})
        );
        currentTable = new JTable(model);
        currentModel = model;
        return currentTable;
    }

    private JTable createClientsTable() {
        String[] columns = {"ПІБ", "Телефон", "Кількість товарів"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        manager.getClients().forEach(client ->
            model.addRow(new Object[]{client.getFullName(), client.getPhoneNumber(), client.getDeclaredItems().size()})
        );
        currentTable = new JTable(model);
        currentModel = model;
        return currentTable;
    }

    private JTable createItemsTable() {
        String[] columns = {"ID", "Назва", "Тип", "Кількість", "Вартість", "Напрям", "Митний збір", "Митний податок"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        manager.getItems().forEach(item ->
            model.addRow(new Object[]{item.getItemId(), item.getName(), item.getType(), item.getQuantity(), item.getCost(), item.getDirection(), item.getCustomsDuty(), item.getCustomsTax()})
        );
        currentTable = new JTable(model);
        currentModel = model;
        return currentTable;
    }

    private void updateCurrentTable() {
        if (currentModel != null) {
            currentModel.setRowCount(0);
            int colCount = currentTable.getColumnCount();
            switch (colCount) {
                case 4 -> manager.getInspectors().forEach(i -> currentModel.addRow(new Object[]{i.getFullName(), i.getPhoneNumber(), i.getRank(), i.getCustomsName()}));
                case 3 -> manager.getClients().forEach(c -> currentModel.addRow(new Object[]{c.getFullName(), c.getPhoneNumber(), c.getDeclaredItems().size()}));
                default -> manager.getItems().forEach(item -> currentModel.addRow(new Object[]{item.getItemId(), item.getName(), item.getType(), item.getQuantity(), item.getCost(), item.getDirection(), item.getCustomsDuty(), item.getCustomsTax()}));
            }
        }
    }

    private void showAddInspectorDialog() { showInspectorDialog("Додати інспектора", null); }
    private void editInspector() { int r = currentTable.getSelectedRow(); if (r != -1) showInspectorDialog("Редагувати інспектора", manager.getInspectors().get(r)); }

    private void showInspectorDialog(String title, Inspector inspector) {
        JTextField nameField = new JTextField(inspector != null ? inspector.getFullName() : "", 20);
        JTextField phoneField = new JTextField(inspector != null ? inspector.getPhoneNumber().replace("+38", "") : "", 20);
        JTextField rankField = new JTextField(inspector != null ? inspector.getRank() : "", 20);
        JTextField customsField = new JTextField(inspector != null ? inspector.getCustomsName() : "", 20);
        ((AbstractDocument) phoneField.getDocument()).setDocumentFilter(new PhoneFilter(10));
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.add(new JLabel("ПІБ:")); panel.add(nameField);
        panel.add(new JLabel("Телефон (10 цифр):")); panel.add(phoneField);
        panel.add(new JLabel("Звання:")); panel.add(rankField);
        panel.add(new JLabel("Митниця:")); panel.add(customsField);

        int result = JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String rank = rankField.getText().trim();
            String customs = customsField.getText().trim();
            if (name.isEmpty() || phone.isEmpty() || !Person.isValidPhoneNumber(phone)) return;
            String formattedPhone = Person.formatPhoneNumber(phone);
            if (inspector == null) {
                if (!manager.isPhoneUnique(phone)) return;
                manager.addInspector(new Inspector(name, formattedPhone, rank, customs));
            } else {
                if (!formattedPhone.equals(inspector.getPhoneNumber()) && !manager.isPhoneUnique(phone)) return;
                inspector.setFullName(name); inspector.setPhoneNumber(formattedPhone); inspector.setRank(rank); inspector.setCustomsName(customs);
            }
        }
    }

    private void deleteInspector() { deleteItem("інспектора", () -> manager.removeInspector(currentTable.getSelectedRow())); }

    private void showAddClientDialog() { showClientDialog("Додати клієнта", null); }
    private void editClient() { int r = currentTable.getSelectedRow(); if (r != -1) showClientDialog("Редагувати клієнта", manager.getClients().get(r)); }

    private void showClientDialog(String title, Client client) {
        JTextField nameField = new JTextField(client != null ? client.getFullName() : "", 20);
        JTextField phoneField = new JTextField(client != null ? client.getPhoneNumber().replace("+38", "") : "", 20);
        ((AbstractDocument) phoneField.getDocument()).setDocumentFilter(new PhoneFilter(10));
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.add(new JLabel("ПІБ:")); panel.add(nameField);
        panel.add(new JLabel("Телефон (10 цифр):")); panel.add(phoneField);

        int result = JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            if (name.isEmpty() || phone.isEmpty() || !Person.isValidPhoneNumber(phone)) return;
            String formattedPhone = Person.formatPhoneNumber(phone);
            if (client == null) {
                if (!manager.isPhoneUnique(phone)) return;
                manager.addClient(new Client(name, formattedPhone));
            } else {
                if (!formattedPhone.equals(client.getPhoneNumber()) && !manager.isPhoneUnique(phone)) return;
                client.setFullName(name); client.setPhoneNumber(formattedPhone);
            }
        }
    }

    private void deleteClient() { deleteItem("клієнта", () -> manager.removeClient(currentTable.getSelectedRow())); }

    private void showAddItemDialog() { showItemDialog("Додати товар", null); }
    private void editItem() { int r = currentTable.getSelectedRow(); if (r != -1) showItemDialog("Редагувати товар", manager.getItems().get(r)); }

    private void showItemDialog(String title, DeclaredItem item) {
        JTextField idField = new JTextField(item != null ? item.getItemId() : generateItemId(), 20);
        JTextField typeField = new JTextField(item != null ? item.getType() : "", 20);
        JTextField nameField = new JTextField(item != null ? item.getName() : "", 20);
        JTextField quantityField = new JTextField(item != null ? String.valueOf(item.getQuantity()) : "", 20);
        JTextField costField = new JTextField(item != null ? String.valueOf(item.getCost()) : "", 20);
        JComboBox<String> directionCombo = new JComboBox<>(new String[]{"імпорт", "експорт"});
        if (item != null) directionCombo.setSelectedItem(item.getDirection());
        JTextField dutyField = new JTextField(item != null ? String.valueOf(item.getCustomsDuty()) : "", 20);
        JTextField taxField = new JTextField(item != null ? String.valueOf(item.getCustomsTax()) : "", 20);

        ((AbstractDocument) quantityField.getDocument()).setDocumentFilter(new DigitFilter());
        ((AbstractDocument) costField.getDocument()).setDocumentFilter(new DecimalFilter());
        ((AbstractDocument) dutyField.getDocument()).setDocumentFilter(new DecimalFilter());
        ((AbstractDocument) taxField.getDocument()).setDocumentFilter(new DecimalFilter());

        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.add(new JLabel("ID товару:")); panel.add(idField);
        panel.add(new JLabel("Тип:")); panel.add(typeField);
        panel.add(new JLabel("Назва:")); panel.add(nameField);
        panel.add(new JLabel("Кількість:")); panel.add(quantityField);
        panel.add(new JLabel("Вартість:")); panel.add(costField);
        panel.add(new JLabel("Напрям:")); panel.add(directionCombo);
        panel.add(new JLabel("Митний збір:")); panel.add(dutyField);
        panel.add(new JLabel("Митний податок:")); panel.add(taxField);

        int result = JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String itemId = idField.getText().trim();
                String type = typeField.getText().trim();
                String name = nameField.getText().trim();
                int quantity = Integer.parseInt(quantityField.getText().trim());
                double cost = Double.parseDouble(costField.getText().trim());
                String direction = (String) directionCombo.getSelectedItem();
                double duty = Double.parseDouble(dutyField.getText().trim());
                double tax = Double.parseDouble(taxField.getText().trim());
                if (itemId.isEmpty() || type.isEmpty() || name.isEmpty()) return;
                if (item == null && !manager.isItemIdUnique(itemId)) return;
                if (item == null) manager.addItem(new DeclaredItem(type, name, quantity, cost, direction, duty, tax, itemId));
                else { item.setType(type); item.setName(name); item.setQuantity(quantity); item.setCost(cost); item.setDirection(direction); item.setCustomsDuty(duty); item.setCustomsTax(tax); }
            } catch (NumberFormatException ignored) {}
        }
    }

    private String generateItemId() { return String.format("ITEM%03d", manager.getItems().size() + 1); }
    private void deleteItem() { deleteItem("товару", () -> manager.removeItem(currentTable.getSelectedRow())); }
    private void deleteItem(String entityName, Runnable removeAction) {
        int confirm = JOptionPane.showConfirmDialog(this, String.format("Ви впевнені, що хочете видалити вибраний %s?", entityName), "Підтвердження", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) { removeAction.run(); JOptionPane.showMessageDialog(this, String.format("%s успішно видалено.", entityName)); }
    }

    private void showQueriesDialog() {
        JDialog dialog = new JDialog(this, "Запити до системи", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new BorderLayout());
        JPanel buttonsPanel = new JPanel(new GridLayout(6, 1, 5, 5));
        output.setEditable(false);

        String[] queryNames = {"1. Товари вивезені з країни","2. Кількість імпортного товару","3. Список інспекторів","4. Сумарний митний податок","5. Середній митний збір","6. Найбільший митний збір"};
        for (int i = 0; i < queryNames.length; i++) { int index = i; JButton button = new JButton(queryNames[i]); button.addActionListener(e -> executeQuery(index)); buttonsPanel.add(button); }
        JButton closeBtn = new JButton("Закрити"); closeBtn.addActionListener(e -> dialog.dispose());
        panel.add(buttonsPanel, BorderLayout.WEST); panel.add(new JScrollPane(output), BorderLayout.CENTER); panel.add(closeBtn, BorderLayout.SOUTH);
        dialog.add(panel); dialog.setVisible(true);
    }

    private void executeQuery(int queryIndex) {
        switch (queryIndex) {
            case 0 -> { StringBuilder sb = new StringBuilder("Товари вивезені з країни:\n"); manager.getExportedItems().forEach(i -> sb.append(i.getInfo()).append("\n")); output.setText(sb.toString()); }
            case 1 -> { String itemName = JOptionPane.showInputDialog("Введіть назву товару:"); if (itemName != null && !itemName.trim().isEmpty()) { int q = manager.getImportedItemQuantity(itemName.trim()); output.setText(String.format("Кількість товару '%s' увезеного в країну: %d", itemName, q)); } }
            case 2 -> { StringBuilder sb = new StringBuilder("Список інспекторів:\n"); manager.getInspectors().forEach(i -> sb.append(i.getInfo()).append("\n")); output.setText(sb.toString()); }
            case 3 -> { String itemName = JOptionPane.showInputDialog("Введіть назву товару:"); if (itemName != null && !itemName.trim().isEmpty()) { double totalTax = manager.getTotalCustomsTaxForItem(itemName.trim()); output.setText(String.format("Сумарний митний податок для товару '%s': %.2f", itemName, totalTax)); } }
            case 4 -> { double average = manager.getAverageCustomsDuty(); output.setText(String.format("Середній митний збір: %.2f", average)); }
            case 5 -> { double max = manager.getMaxCustomsDuty(); output.setText(String.format("Найбільший митний збір окремого товару: %.2f", max)); }
        }
    }

    private void showFilesDialog() {
        JDialog dialog = new JDialog(this, "Робота з файлами", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        String[] buttonData = {"Зберегти (TXT)", "Завантажити (TXT)"};
        for (String text : buttonData) {
            JButton button = new JButton(text);
            switch (text) {
                case "Зберегти (TXT)" -> button.addActionListener(e -> saveTxt());
                case "Завантажити (TXT)" -> button.addActionListener(e -> loadTxt());
            }
            panel.add(button);
        }
        dialog.add(panel); dialog.setVisible(true);
    }

    private void saveTxt() {
        JFileChooser fc = new JFileChooser(); fc.setDialogTitle("Зберегти дані у TXT");
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { String filename = fc.getSelectedFile().getPath(); if (!filename.toLowerCase().endsWith(".txt")) filename += ".txt"; manager.saveToTxtFile(filename); } catch (IOException ex) { JOptionPane.showMessageDialog(this, "Помилка збереження: " + ex.getMessage()); }
        }
    }

    private void loadTxt() {
        JFileChooser fc = new JFileChooser(); fc.setDialogTitle("Завантажити дані з TXT");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try { manager.loadFromTxtFile(fc.getSelectedFile().getPath()); updateCurrentTable(); } catch (IOException ex) { JOptionPane.showMessageDialog(this, "Помилка завантаження: " + ex.getMessage()); }
        }
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new CustomsApp().setVisible(true)); }
}
