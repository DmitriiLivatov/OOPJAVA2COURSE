package ua.customs.util;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class PhoneFilter extends DocumentFilter {
    private static final String ALLOWED_CHARS = "+-0123456789 ";
    private final int maxLength;

    public PhoneFilter() { 
        this.maxLength = 13; 
    }

    public PhoneFilter(int maxLength) { 
        this.maxLength = maxLength; 
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        if (string != null && containsOnlyAllowedChars(string) && withinLengthLimit(fb.getDocument(), offset, string)) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        if (text != null && containsOnlyAllowedChars(text) && withinLengthLimit(fb.getDocument(), offset, text)) {
            super.replace(fb, offset, length, text, attrs);
        }
    }

    private boolean containsOnlyAllowedChars(String text) {
        return text.chars().allMatch(ch -> ALLOWED_CHARS.indexOf(ch) != -1);
    }

    private boolean withinLengthLimit(javax.swing.text.Document doc, int offset, String text) throws BadLocationException {
        return maxLength <= 0 || (doc.getLength() + text.length() - (offset + text.length()) + offset) <= maxLength;
    }
}
