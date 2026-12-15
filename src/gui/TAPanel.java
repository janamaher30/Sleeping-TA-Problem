package gui;
import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.HashMap;
import java.util.TreeMap;
import core.SharedState.TAStatus;

public class TAPanel extends JPanel {
    private final JPanel container;
    private final Map<Integer, JPanel> cards;
    private final Map<Integer, JLabel> labels;

    public TAPanel() {
        container = new JPanel(new GridLayout(0, 1, 6, 6));
        cards = new HashMap<>();
        labels = new HashMap<>();
        initializePanel();
    }

    private void initializePanel() {
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createTitledBorder("TA Status"));
        add(new JScrollPane(container), BorderLayout.CENTER);
    }

    public void updateTAs(Map<Integer, TAStatus> tas) {
        if (tas == null) {
            return;
        }
        Map<Integer, TAStatus> sorted = new TreeMap<>(tas);
        Runnable updateTask = () -> {
            for (Map.Entry<Integer, TAStatus> entry : sorted.entrySet()) {
                int id = entry.getKey();
                TAStatus status = entry.getValue();
                JPanel card = cards.get(id);
                JLabel label = labels.get(id);
                if (card == null) {
                    card = new JPanel(new BorderLayout(6, 4));
                    card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Color.GRAY),
                        BorderFactory.createEmptyBorder(6, 8, 6, 8)
                    ));
                    JLabel nameLabel = new JLabel("TA #" + id);
                    label = new JLabel("", SwingConstants.RIGHT);
                    card.add(nameLabel, BorderLayout.WEST);
                    card.add(label, BorderLayout.EAST);
                    cards.put(id, card);
                    labels.put(id, label);
                    container.add(card);
                }
                String text = status != null
                        ? status.name()
                        : "UNKNOWN";
                label.setText(text);
                if (status == TAStatus.SLEEPING) {
                    card.setBackground(new Color(255, 238, 252));
                } else if (status == TAStatus.WORKING) {
                    card.setBackground(new Color(218, 245, 226));
                } else {
                    card.setBackground(new Color(252, 244, 212));
                }
            }
            container.revalidate();
            container.repaint();
        };
        if (SwingUtilities.isEventDispatchThread()) {
            updateTask.run();
        } else {
            SwingUtilities.invokeLater(updateTask);
        }
    }
}

