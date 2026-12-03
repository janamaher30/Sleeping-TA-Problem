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

        this.taId = taId;
        this.waitingRoom = waitingRoom;
        this.synchronizationManager = synchronizationManager;
        this.sharedState = sharedState;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()){   
                Student nextStudent = null;

                synchronizationManager.acquireMutex();
                try {
                    if (waitingRoom.getWaitingCount() > 0) {
                        nextStudent = waitingRoom.takeNextStudent();
                    }
                } finally {
                    synchronizationManager.releaseMutex();
                }
                if (nextStudent != null) {
                    serveStudent(nextStudent);
                } else {
                    setTAStatus(SharedState.TAStatus.SLEEPING);
                    Thread.sleep(200L);
                }
            }
        } catch (InterruptedException e) {
            interrupt();
        } finally {
            setTAStatus(SharedState.TAStatus.SLEEPING);
        }
    }

    public void serveStudent(Student student) {
        setTAStatus(SharedState.TAStatus.WORKING);
        try {
            Thread.sleep(HELP_DURATION_MS);
        } catch (InterruptedException e){
            interrupt();
        }
        finally {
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

