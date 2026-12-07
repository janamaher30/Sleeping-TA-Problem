package gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class WaitingRoomPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private JLabel waitingValueLabel;
    private JLabel availableValueLabel;

    public WaitingRoomPanel() {
        initializePanel();
    }

    private void initializePanel() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Waiting Room"));
        waitingValueLabel = createValueLabel();
        availableValueLabel = createValueLabel();
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        add(new JLabel("Students waiting on chairs:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.CENTER;
        add(waitingValueLabel, c);
        c.gridx = 0;
        c.gridy = 1;
        c.anchor = GridBagConstraints.WEST;
        add(new JLabel("Available chairs:"), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.CENTER;
        add(availableValueLabel, c);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.weighty = 1.0;
        c.fill = GridBagConstraints.BOTH;
        add(Box.createGlue(), c);
    }

    public void updateWaitingRoom(int waitingStudents, int availableChairs) {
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
        label.setPreferredSize(new Dimension(70, 28));
        return label;
    }
}