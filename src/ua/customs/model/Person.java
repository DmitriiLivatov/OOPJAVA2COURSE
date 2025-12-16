package ua.customs.model;

import java.io.Serializable;

public abstract class Person implements Serializable {
    protected String fullName;
    protected String phoneNumber;

    public Person(String fullName, String phoneNumber) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
    }

    public String getFullName() { return fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public abstract String getInfo();

    public static boolean isValidPhoneNumber(String phone) {
        return phone != null && !phone.trim().isEmpty() && phone.replaceAll("[^0-9]", "").length() == 10;
    }

    public static String formatPhoneNumber(String phone) {
        return isValidPhoneNumber(phone) ? "+38" + phone.replaceAll("[^0-9]", "") : phone;
    }
}
