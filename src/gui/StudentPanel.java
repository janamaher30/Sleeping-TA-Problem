package gui;

import core.SharedState;
import java.awt.BorderLayout;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class StudentPanel extends JPanel {

    private final SharedState sharedState;
    private final DefaultTableModel tableModel;
    private final JTable studentTable;

    public StudentPanel(SharedState sharedState) {
        this.sharedState = sharedState;
        this.tableModel = new DefaultTableModel(new Object[]{"Student ID", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.studentTable = new JTable(tableModel);
        initializePanel();
        refreshStudents();
    }

    private void initializePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Students"));
        studentTable.setFillsViewportHeight(true);
        studentTable.setRowHeight(24);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);
    }

    public void refreshStudents() {
        if (sharedState == null) {
            return;
        }
        Map<Integer, SharedState.StudentStatus> sortedStatuses = new TreeMap<>(sharedState.getStudentStatuses());

        Runnable updateTask = () -> {
            tableModel.setRowCount(0);
            for (Map.Entry<Integer, SharedState.StudentStatus> entry : sortedStatuses.entrySet()) {
                String statusLabel = entry.getValue() != null ? entry.getValue().name() : "UNKNOWN";
                tableModel.addRow(new Object[]{"Student #" + entry.getKey(), statusLabel});
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            updateTask.run();
        } else {
            SwingUtilities.invokeLater(updateTask);
        }
    }
}