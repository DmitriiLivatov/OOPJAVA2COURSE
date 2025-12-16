package ua.customs.util;

import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;

public class DecimalFilter extends DocumentFilter {

    private final int maxLength;

    public DecimalFilter() {
        this.maxLength = -1;
    }

    public DecimalFilter(int maxLength) {
        this.maxLength = maxLength;
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
            throws BadLocationException {
        if (string != null && isValidInput(string, fb.getDocument(), offset, 0)) {
            super.insertString(fb, offset, string, attr);
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        if (text != null && isValidInput(text, fb.getDocument(), offset, length)) {
            super.replace(fb, offset, length, text, attrs);
        }
    }

    private boolean isValidInput(String text, Document doc, int offset, int length)
            throws BadLocationException {
        String currentText = doc.getText(0, doc.getLength());
        String newText = buildNewText(currentText, text, offset, length);

        if (maxLength > 0 && newText.length() > maxLength) return false;
        if (newText.isEmpty() || newText.equals(".") || newText.equals("-")) return true;
        return isValidNumberFormat(newText);
    }

    private String buildNewText(String currentText, String newText, int offset, int length) {
        StringBuilder builder = new StringBuilder(currentText.length() + newText.length());
        builder.append(currentText, 0, offset);
        builder.append(newText);
        builder.append(currentText, offset + length, currentText.length());
        return builder.toString();
    }

    private boolean isValidNumberFormat(String text) {
        int dotCount = 0;
        boolean hasMinus = false;
        boolean hasDigit = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '-') {
                if (i != 0 || hasMinus) return false;
                hasMinus = true;
                continue;
            }
            if (c == '.') {
                dotCount++;
                if (dotCount > 1) return false;
                if (i == 0 || (i == 1 && hasMinus)) return false;
                continue;
            }
            if (c >= '0' && c <= '9') {
                hasDigit = true;
                continue;
            }
            return false;
        }

        if (!hasDigit && text.length() > 1) return false;

        if (hasDigit) {
            int startIndex = hasMinus ? 1 : 0;
            if (text.length() > startIndex + 1 && text.charAt(startIndex) == '0' && text.charAt(startIndex + 1) != '.') {
                return false;
            }
        }

        return true;
    }
}
