import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class TableStyler {

    public static void styleTable(JTable table) {
        // 1. Row Styling
        table.setRowHeight(40); 
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(230, 230, 230)); 
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(new Color(232, 242, 252)); 
        table.setSelectionForeground(Color.BLACK);

        // --- CENTER DATA VALUES ---
        // This centers the text inside the rows (the data itself)
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);
        // --------------------------

        // 2. Header Styling
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new SimpleHeaderRenderer());
        header.setPreferredSize(new Dimension(0, 45)); 
        header.setReorderingAllowed(false);
    }

    // Custom Header Renderer
    private static class SimpleHeaderRenderer extends DefaultTableCellRenderer {
        public SimpleHeaderRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            setBackground(new Color(45, 52, 71)); // Dark Blue Background
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            // --- FIX: CENTER ALIGNMENT ---
            setHorizontalAlignment(JLabel.CENTER); 
            // -----------------------------
            
            // Removed the left padding so it centers perfectly
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0)); 
            
            return this;
        }
    }
}