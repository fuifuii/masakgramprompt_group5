package edu.utem.ftmk.masakgramprompt.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class BatchControlService {

    public enum State { IDLE, RUNNING, PAUSED, STOPPED }

    private volatile State state = State.IDLE;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition resume = lock.newCondition();
    private volatile Thread batchThread;

    public State getState() { return state; }

    public void start() {
        state = State.RUNNING;
    }

    public void pause() {
        if (state == State.RUNNING) {
            state = State.PAUSED;
        }
    }

    public void registerThread(Thread thread) {
        this.batchThread = thread;
    }

    public void stop() {
        state = State.STOPPED;
        signalResume();
        if (batchThread != null) {
            batchThread.interrupt();
        }
    }

    public void resumeBatch() {
        if (state == State.PAUSED) {
            state = State.RUNNING;
            signalResume();
        }
    }

    public void done() {
        if (state != State.STOPPED) {
            state = State.IDLE;
        }
    }

    public void checkControl() throws InterruptedException {
        if (state == State.STOPPED) {
            throw new InterruptedException("Batch stopped");
        }
        if (state == State.PAUSED) {
            lock.lock();
            try {
                while (state == State.PAUSED) {
                    resume.await();
                }
            } finally {
                lock.unlock();
            }
            if (state == State.STOPPED) {
                throw new InterruptedException("Batch stopped");
            }
        }
    }

    private void signalResume() {
        lock.lock();
        try {
            resume.signalAll();
        } finally {
            lock.unlock();
        }
    }
}
