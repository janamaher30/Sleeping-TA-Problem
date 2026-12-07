package simulation;
import core.SharedState;
import core.SynchronizationManager;
import threads.Student;
import threads.TA;
import waitingroom.WaitingRoom;
import java.util.ArrayList;
import java.util.List;

public class SimulationController {
    private final int studentCount;
    private final int taCount;
    private final int waitingChairs;
    private WaitingRoom waitingRoom;
    private SynchronizationManager synchronizationManager;
    private SharedState sharedState;
    private final List<Student> students;
    private final List<TA> tas;
    private boolean initialized;
    private boolean started;
    private volatile boolean running;

    public SimulationController(
            int studentCount,
            int taCount,
            int waitingChairs) {
        if (studentCount <= 0) {
            throw new IllegalArgumentException(
                "Student count must be greater than zero."
            );
        }
        if (taCount <= 0) {
            throw new IllegalArgumentException(
                "TA count must be greater than zero."
            );
        }
        if (waitingChairs < 0) {
            throw new IllegalArgumentException(
                "Waiting chairs cannot be negative."
            );
        }
        this.studentCount = studentCount;
        this.taCount = taCount;
        this.waitingChairs = waitingChairs;
        students = new ArrayList<>();
        tas = new ArrayList<>();
        initialized = false;
        started = false;
        running = false;
    }

    public synchronized void initializeSimulation() {
        if (running) {
            throw new IllegalStateException(
                "Stop the simulation before initializing it."
            );
        }
        sharedState = new SharedState();
        synchronizationManager =new SynchronizationManager(taCount, waitingChairs);
        waitingRoom = new WaitingRoom(waitingChairs);
        students.clear();
        tas.clear();
        for (int i = 1; i <= studentCount; i++) {
            Student student = new Student(
                i,
                waitingRoom,
                synchronizationManager,
                sharedState
            );
            students.add(student);
            sharedState.updateStudentStatus(
                i,
                SharedState.StudentStatus.ARRIVED
            );
        }
        for (int i = 1; i <= taCount; i++) {
            TA ta = new TA(
                i,
                waitingRoom,
                synchronizationManager,
                sharedState
            );
            tas.add(ta);
            sharedState.updateTAStatus(
                i,
                SharedState.TAStatus.SLEEPING
            );
        }
        initialized = true;
        started = false;
    }

    public synchronized void startSimulation() {
        if (!initialized) {
            throw new IllegalStateException(
                "Initialize the simulation first."
            );
        }
        if (started) {
            throw new IllegalStateException(
                "This simulation has already been started. "
                + "Initialize it again before restarting."
            );
        }
        started = true;
        running = true;
        for (TA ta : tas) {
            ta.start();
        }
        for (Student student : students) {
            student.start();
        }
    }

    public synchronized void stopSimulation() {
        if (!started || !running) {
            return;
        }
        for (Student student : students) {
            student.interrupt();
        }
        for (TA ta : tas) {
            ta.interrupt();
        }
        joinThreads(students);
        joinThreads(tas);
        running = false;
    }

    private void joinThreads(List<? extends Thread> threads) {
        boolean interrupted = false;
        for (Thread thread : threads) {
            while (thread.isAlive()) {
                try {
                    thread.join();
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void resetSimulation() {
        if (running) {
            throw new IllegalStateException(
                "Stop the simulation before resetting it."
            );
        }
        initializeSimulation();
    }

    public SharedState getSharedState() {
        return sharedState;
    }

    public WaitingRoom getWaitingRoom() {
        return waitingRoom;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public boolean isRunning() {
        return running;
    }
}
