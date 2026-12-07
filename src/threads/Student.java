package threads;
import core.SharedState;
import core.SynchronizationManager;
import waitingroom.WaitingRoom;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

public class Student extends Thread {
    private static final int MIN_RETRY_DELAY_MS = 800;
    private static final int MAX_RETRY_DELAY_MS = 2000;
    private final int studentId;
    private final WaitingRoom waitingRoom;
    private final SynchronizationManager synchronizationManager;
    private final SharedState sharedState;
    private final Semaphore calledForHelp;
    private final Semaphore helpCompleted;
    private final AtomicBoolean hasReservedTA =new AtomicBoolean(false);
    private final AtomicBoolean permitReleased =new AtomicBoolean(false);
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
        calledForHelp = new Semaphore(0);
        helpCompleted = new Semaphore(0);
    }

    @Override
    public void run() {
        try {
            setStudentStatus(SharedState.StudentStatus.ARRIVED);
            while (!isInterrupted()) {
                boolean enteredQueue = false;
                synchronizationManager.acquireMutex();
                try {
                    if (isInterrupted()) {
                        break;
                    }
                    if (synchronizationManager.tryAcquireTA()) {
                        hasReservedTA.set(true);
                        permitReleased.set(false);
                        enteredQueue =
                                waitingRoom.addStudentWithoutChair(this);
                        if (!enteredQueue) {
                            releaseReservedTA();
                        }
                    } else if (waitingRoom.tryAddStudent(this)) {
                        enteredQueue = true;
                        setStudentStatus(
                            SharedState.StudentStatus.WAITING
                        );
                    }
                    if (enteredQueue) {
                        synchronizationManager.signalStudentWaiting();
                    }
                } finally {
                    synchronizationManager.releaseMutex();
                }
                if (enteredQueue) {
                    waitForHelp();
                    return;
                }
                setStudentStatus(
                    SharedState.StudentStatus.RETURNING_LATER
                );
                int delay = ThreadLocalRandom.current().nextInt(
                    MIN_RETRY_DELAY_MS,
                    MAX_RETRY_DELAY_MS + 1
                );
                Thread.sleep(delay);
                setStudentStatus(
                    SharedState.StudentStatus.ARRIVED
                );
            }
        } catch (InterruptedException e) {
            interrupt();
        } finally {
            boolean removed = waitingRoom.removeStudent(this);
            if (removed && hasReservedTA.get()) {
                releaseReservedTA();
            }
            setStudentStatus(
                SharedState.StudentStatus.FINISHED
            );
        }
    }

    private void waitForHelp() throws InterruptedException {
        calledForHelp.acquire();
        setStudentStatus(
            SharedState.StudentStatus.GETTING_HELP
        );
        helpCompleted.acquire();
    }

    private void releaseReservedTA() {
        if (permitReleased.compareAndSet(false, true)) {
            hasReservedTA.set(false);
            synchronizationManager.releaseTA();
        }
    }

    public void callForHelp() {
        calledForHelp.release();
    }

    public void finishHelp() {
        helpCompleted.release();
    }

    public boolean hasReservedTA() {
        return hasReservedTA.get();
    }

    public void releaseTAReservation() {
        releaseReservedTA();
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentStatus(
            SharedState.StudentStatus status) {
        sharedState.updateStudentStatus(studentId, status);
    }
}

