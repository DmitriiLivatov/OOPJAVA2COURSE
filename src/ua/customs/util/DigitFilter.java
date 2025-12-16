package ua.customs.util;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class DigitFilter extends DocumentFilter {
    private final int maxLength;

    public DigitFilter() { 
        this.maxLength = -1; 
    }

    public DigitFilter(int maxLength) { 
        this.maxLength = maxLength; 
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
        if (string != null && containsOnlyDigits(string) && withinLengthLimit(fb.getDocument(), offset, string)) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
        if (text != null && containsOnlyDigits(text) && withinLengthLimit(fb.getDocument(), offset, text)) {
            super.replace(fb, offset, length, text, attrs);
        }
    }

    private boolean containsOnlyDigits(String text) {
        return text.chars().allMatch(Character::isDigit);
    }

    private boolean withinLengthLimit(javax.swing.text.Document doc, int offset, String text) throws BadLocationException {
        return maxLength <= 0 || (doc.getLength() + text.length() - (offset + text.length()) + offset) <= maxLength;
    }
}
