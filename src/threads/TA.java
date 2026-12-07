package threads;
import core.SharedState;
import core.SynchronizationManager;
import waitingroom.WaitingRoom;

public class TA extends Thread {
    private final int taId;
    private final WaitingRoom waitingRoom;
    private final SynchronizationManager synchronizationManager;
    private final SharedState sharedState;
    private static final long HELP_DURATION_MS = 2000L;

    public TA(
            int taId,
            WaitingRoom waitingRoom,
            SynchronizationManager synchronizationManager,
            SharedState sharedState) {
        super("TA-" + taId);
        this.taId = taId;
        this.waitingRoom = waitingRoom;
        this.synchronizationManager = synchronizationManager;
        this.sharedState = sharedState;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                setTAStatus(SharedState.TAStatus.SLEEPING);
                synchronizationManager.waitForStudent();
                Student student = null;
                synchronizationManager.acquireMutex();
                try {
                    student = waitingRoom.takeNextStudent();
                    if (student != null&& !student.hasReservedTA()) {
                        synchronizationManager.acquireTA();
                    }
                } finally {
                    synchronizationManager.releaseMutex();
                }
                if (student != null) {
                    serveStudent(student);
                }
            }
        } catch (InterruptedException e) {
            interrupt();
        } finally {
            setTAStatus(SharedState.TAStatus.SLEEPING);
        }
    }
    
    private void serveStudent(Student student)
            throws InterruptedException {
        setTAStatus(SharedState.TAStatus.WORKING);
        student.callForHelp();
        try {
            Thread.sleep(HELP_DURATION_MS);
        } finally {
            student.finishHelp();
            if (student.hasReservedTA()) {
                student.releaseTAReservation();
            } else {
                synchronizationManager.releaseTA();
            }
            setTAStatus(SharedState.TAStatus.SLEEPING);
        }
    }

    public int getTaId() {
        return taId;
    }

    public void setTAStatus(SharedState.TAStatus status) {
        sharedState.updateTAStatus(taId, status);
    }
}
