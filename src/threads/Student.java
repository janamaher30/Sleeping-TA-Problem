package threads;

import core.SharedState;
import core.SynchronizationManager;
import waitingroom.WaitingRoom;

public class Student extends Thread {

    private final int studentId;
    private final WaitingRoom waitingRoom;
    private final SynchronizationManager synchronizationManager;
    private final SharedState sharedState;

    public class Student extends Thread {

    private static final int MIN_RETRY_DELAY_MS = 800;
    private static final int MAX_RETRY_DELAY_MS = 2000;

    private final int studentId;
    private final WaitingRoom waitingRoom;
    private final SynchronizationManager synchronizationManager;
    private final SharedState sharedState;

    public Student(
            int studentId,
            WaitingRoom waitingRoom,
            SynchronizationManager synchronizationManager,
            SharedState sharedState) {

        super("Student-" + studentId);
        this.studentId = studentId;
        this.waitingRoom = waitingRoom;
        this.synchronizationManager = synchronizationManager;
        this.sharedState = sharedState;
    }
    
    @Override
    public void run() {
        try {
            setStudentStatus(SharedState.StudentStatus.ARRIVED);

            while (!isInterrupted()) {
                synchronizationManager.acquireMutex();
                boolean joinedWaitingRoom = false;

                try {
                    if (synchronizationManager.tryAcquireTA()) {
                        setStudentStatus(SharedState.StudentStatus.GETTING_HELP);
                        return;
                    }

                    if (synchronizationManager.tryAcquireChair()) {
                        joinedWaitingRoom = waitingRoom.tryAddStudent(this);
                        if (joinedWaitingRoom) {
                            setStudentStatus(SharedState.StudentStatus.WAITING);
                        } else {
                            synchronizationManager.releaseChair();
                        }
                    }
                } finally {
                    synchronizationManager.releaseMutex();
                }

                if (joinedWaitingRoom) {
                    return;
                }

                setStudentStatus(SharedState.StudentStatus.RETURNING_LATER);
                int delay = ThreadLocalRandom.current().nextInt(MIN_RETRY_DELAY_MS, MAX_RETRY_DELAY_DELAY_MS + 1);
                Thread.sleep(delay);
                setStudentStatus(SharedState.StudentStatus.ARRIVED);
            }
        } catch (InterruptedException e) {
            interrupt();
            waitingRoom.removeStudent(this);
            setStudentStatus(SharedState.StudentStatus.FINISHED);
        }
    }
    public int getStudentId() {
        return studentId;
    }

    public void setStudentStatus(SharedState.StudentStatus status) {
        sharedState.updateStudentStatus(studentId, status);
    }
}
