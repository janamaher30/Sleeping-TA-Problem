package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.*;

public class WaitingRoomPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JLabel waitingValueLabel;
    private JLabel availableValueLabel;

    public WaitingRoomPanel() {
        initializePanel();
    }

    private void initializePanel() {
        setLayout(new GridLayout(2, 2, 8, 8));
        setBorder(BorderFactory.createTitledBorder("Waiting Room"));

        waitingValueLabel = createValueLabel();
        availableValueLabel = createValueLabel();

        add(new JLabel("Students waiting on chairs:"));
        add(waitingValueLabel);
        add(new JLabel("Available chairs:"));
        add(availableValueLabel);
    }

    public void updateWaitingRoom(
            int waitingStudents,
            int availableChairs) {

        final int waiting = Math.max(0, waitingStudents);
        final int available = Math.max(0, availableChairs);

        if (SwingUtilities.isEventDispatchThread()) {
            showValues(waiting, available);
        } else {
            SwingUtilities.invokeLater(() -> showValues(waiting, available));
        }
    }

    private void showValues(int waiting, int available) {
        waitingValueLabel.setText(String.valueOf(waiting));
        availableValueLabel.setText(String.valueOf(available));
        availableValueLabel.setForeground(available == 0 ? Color.RED : Color.BLACK);
    }

    private JLabel createValueLabel() {
        JLabel label = new JLabel("0", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        return label;
    }
}
