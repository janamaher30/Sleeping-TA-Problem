package gui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;
import core.SharedState;
import simulation.SimulationController;

public class MainFrame extends JFrame {
    private JTextField studentsInput;
    private JTextField chairsInput;
    private JTextField tasInput;
    private JButton startButton;
    private JButton stopButton;
    private JButton resetButton;
    private DashboardPanel dashboardPanel;
    private StudentPanel studentPanel;
    private TAPanel taPanel;
    private WaitingRoomPanel waitingRoomPanel;
    private ActivityLogPanel activityLogPanel;
    private JPanel simulationPanel;
    private SimulationController simulationController;
    private Timer updateTimer;
    private boolean closing = false;
    public MainFrame() {
        initializeGUI();
    }

    private void initializeGUI() {
        setTitle("Sleeping TA Simulation");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        add(createInputPanel(), BorderLayout.NORTH);
        simulationPanel = new JPanel(new BorderLayout(10, 10));
        simulationPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(simulationPanel, BorderLayout.CENTER);
        updateButtonStates(false, false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeApplication();
            }
        });
        setVisible(true);
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 12)
        );
        panel.setBorder(
            BorderFactory.createTitledBorder("Simulation Controls")
        );
        studentsInput = new JTextField("10", 5);
        chairsInput = new JTextField("3", 5);
        tasInput = new JTextField("2", 5);
        startButton = new JButton("Start");
        stopButton = new JButton("Stop");
        resetButton = new JButton("Reset");
        startButton.addActionListener(e -> startSimulation());
        stopButton.addActionListener(e -> stopSimulation());
        resetButton.addActionListener(e -> resetSimulation());
        panel.add(new JLabel("Students:"));
        panel.add(studentsInput);
        panel.add(new JLabel("Chairs:"));
        panel.add(chairsInput);
        panel.add(new JLabel("TAs:"));
        panel.add(tasInput);
        panel.add(startButton);
        panel.add(stopButton);
        panel.add(resetButton);
        return panel;
    }

    private void createSimulationController() {
        int studentCount = Integer.parseInt(
            studentsInput.getText().trim()
        );
        int chairCount = Integer.parseInt(
            chairsInput.getText().trim()
        );
        int taCount = Integer.parseInt(
            tasInput.getText().trim()
        );
        if (studentCount <= 0 || taCount <= 0 || chairCount < 0) {
            throw new IllegalArgumentException(
                "Students and TAs must be greater than zero. "
                + "Chairs cannot be negative."
            );
        }
        simulationController = new SimulationController(
            studentCount,
            taCount,
            chairCount
        );
        simulationController.initializeSimulation();
        createSimulationPanels();
    }

    private void startSimulation() {
        try {
            if (simulationController == null) {
                createSimulationController();
            }
            simulationController.startSimulation();
            updateButtonStates(true, false);
            setInputsEnabled(false);
            activityLogPanel.addLogMessage(
                "Simulation started."
            );
            initializeUpdateTimer();
        } catch (NumberFormatException ex) {
            showError("Please enter valid integer values.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void stopSimulation() {
        if (simulationController == null|| !simulationController.isRunning()) {
            return;
        }
        if (updateTimer != null) {
            updateTimer.stop();
        }
        setControlsBusy();
        activityLogPanel.addLogMessage(
            "Stopping simulation..."
        );
        SimulationController controllerToStop =simulationController;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controllerToStop.stopSimulation();
                return null;
            }
            @Override
            protected void done() {
                if (closing) {
                    dispose();
                    return;
                }
                activityLogPanel.addLogMessage(
                    "Simulation stopped."
                );
                setInputsEnabled(true);
                updateButtonStates(false, true);
                refreshGUI();
            }
        }.execute();
    }

    private void resetSimulation() {
        if (simulationController != null && simulationController.isRunning()) {
            if (updateTimer != null) {
                updateTimer.stop();
            }
            setControlsBusy();
            SimulationController controllerToStop =
                simulationController;
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() {
                    controllerToStop.stopSimulation();
                    return null;
                }
                @Override
                protected void done() {
                    if (closing) {
                        dispose();
                        return;
                    }
                    prepareReset();
                }
            }.execute();
        } else {
            prepareReset();
        }
    }

    private void prepareReset() {
        try {
            simulationController = null;
            if (updateTimer != null) {
                updateTimer.stop();
            }
            createSimulationController();
            setInputsEnabled(true);
            updateButtonStates(false, false);
            activityLogPanel.addLogMessage(
                "Simulation has been reset."
            );
        } catch (NumberFormatException ex) {
            showError("Please enter valid integer values.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void createSimulationPanels() {
        dashboardPanel = new DashboardPanel();
        studentPanel = new StudentPanel(
           simulationController.getSharedState()
        );
        taPanel = new TAPanel();
        waitingRoomPanel = new WaitingRoomPanel();
        activityLogPanel = new ActivityLogPanel();
        JPanel centerPanel = new JPanel(
            new GridLayout(1, 3, 10, 10)
        );
        centerPanel.add(studentPanel);
        centerPanel.add(taPanel);
        centerPanel.add(waitingRoomPanel);
        simulationPanel.removeAll();
        simulationPanel.add(
            dashboardPanel,
            BorderLayout.NORTH
        );
        simulationPanel.add(
            centerPanel,
            BorderLayout.CENTER
        );
        simulationPanel.add(
            activityLogPanel,
            BorderLayout.SOUTH
        );
        simulationPanel.revalidate();
        simulationPanel.repaint();
    }

    private void initializeUpdateTimer() {
        if (updateTimer != null) {
            updateTimer.stop();
        }
        updateTimer = new Timer(300, e -> refreshGUI());
        updateTimer.start();
    }
    
    private void refreshGUI() {
        if (simulationController == null|| simulationController.getSharedState() == null) {
            return;
        }
        SharedState state = simulationController.getSharedState();
        Map<String, Integer> statistics = state.getStatistics();
        dashboardPanel.updateStatistics(statistics);
        studentPanel.refreshStudents();
        taPanel.updateTAs(state.getTAStatuses());
        int waitingStudents =simulationController.getWaitingRoom().getSeatedCount();
        int availableChairs =simulationController.getWaitingRoom().getAvailableChairs();
        waitingRoomPanel.updateWaitingRoom(
            waitingStudents,
            availableChairs
        );
    }

    private void updateButtonStates(
            boolean running,
            boolean stopped) {
        startButton.setEnabled(!running && !stopped);
        stopButton.setEnabled(running);
        resetButton.setEnabled(!running);
    }

    private void setControlsBusy() {
        startButton.setEnabled(false);
        stopButton.setEnabled(false);
        resetButton.setEnabled(false);
        setInputsEnabled(false);
    }

    private void setInputsEnabled(boolean enabled) {
        studentsInput.setEnabled(enabled);
        chairsInput.setEnabled(enabled);
        tasInput.setEnabled(enabled);
    }

    private void closeApplication() {
        closing = true;
        if (updateTimer != null) {
            updateTimer.stop();
        }
        if (simulationController == null|| !simulationController.isRunning()) {
            dispose();
            return;
        }
        setControlsBusy();
        SimulationController controllerToStop =simulationController;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controllerToStop.stopSimulation();
                return null;
            }
            @Override
            protected void done() {
                dispose();
            }
        }.execute();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "Simulation Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public void addActivityLog(String message) {
        if (activityLogPanel != null) {
            activityLogPanel.addLogMessage(message);
        }
    }
}
