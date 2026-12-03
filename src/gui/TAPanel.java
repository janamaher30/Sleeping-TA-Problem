package gui;

import javax.swing.*;
import java.util.Map;
import core.SharedState.TAStatus;

public class TAPanel extends JPanel {

    public TAPanel() {
        initializePanel();
    }

    private void initializePanel() {
        setLayout(new java.awt.BorderLayout(6, 6));
        setBorder(BorderFactory.createTitledBorder("TA Status"));
        JPanel container = new JPanel(new java.awt.GridLayout(0, 1, 6, 6));
        putClientProperty("container", container);
        putClientProperty("cards", new java.util.HashMap<Integer, JPanel>());
        putClientProperty("labels", new java.util.HashMap<Integer, JLabel>());
        add(container, java.awt.BorderLayout.CENTER);        
    }

    @SuppressWarnings("unchecked")
    public void updateTAs(Map<Integer, TAStatus> tas) {
        if (tas == null) {
            return;
        }
        JPanel container = (JPanel) getClientProperty("container");
        Map<Integer, JPanel> cards = (Map<Integer,JPanel>) getClientProperty("cards");
        Map<Integer, JLabel> labels = (Map<Integer, JLabel>) getClientProperty("labels");
        if(container == null || cards == null || labels == null) {
            return;
        }
        Map<Integer, TAStatus> sorted = new java.util.TreeMap<>(tas);
        SwingUtilities.invokeLater(() ->{
            for (Map.Entry<Integer, TAStatus> entry : sorted.entrySet()){
                int id = entry.getKey();
                TAStatus status = entry.getValue();
                JPanel card = cards.get(id);
                JLabel label = labels.get(id);
                if (card == null || label == null) {
                    card = new JPanel(new java.awt.BorderLayout(6, 4));
                    card.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(java.awt.Color.GRAY),
                            BorderFactory.createEmptyBorder(6, 8, 6, 8)
                    ));
                    JLabel nameLabel = new JLabel("TA #" + id);
                    label = new JLabel("", SwingConstants.RIGHT);
                    card.add(nameLabel, java.awt.BorderLayout.WEST);
                    card.add(label, java.awt.BorderLayout.EAST);
                    cards.put(id, card);
                    labels.put(id, label);
                    container.add(card);
                }
                String text = status != null ? status.name() : "UNKNOWN";
                label.setText(text);
                if ("SLEEPING".equalsIgnoreCase(text)){
                    card.setBackground(new java.awt.Color(255, 238, 252));
                } else if ("HELPING".equalsIgnoreCase(text)){
                    card.setBackground(new java.awt.Color(218, 245, 226));
                } else {
                    card.setBackground(new java.awt.Color(252, 244, 212));
                }
            }
            container.revalidate();
            container.repaint();
        });
    }
}
