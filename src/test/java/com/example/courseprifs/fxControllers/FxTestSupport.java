package com.example.courseprifs.fxControllers;

import javafx.application.Platform;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** JavaFX paleidimas testams ir privačių laukų įrašymas (charakterizaciniams senojo kodo testams). */
final class FxTestSupport {

    private static boolean started;

    private FxTestSupport() {
    }

    static synchronized void startFx() throws InterruptedException {
        if (started) return;
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyRunning) {
            latch.countDown();
        }
        Platform.setImplicitExit(false);
        assertTrue(latch.await(10, TimeUnit.SECONDS));
        started = true;
    }

    /** Vykdo kodą JavaFX gijoje ir laukia pabaigos; išimtis permetama į testo giją. */
    static void onFx(ThrowingRunnable action) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(10, TimeUnit.SECONDS));
        if (error.get() instanceof Exception e) throw e;
        if (error.get() instanceof Error e) throw e;
    }

    static void setField(Object target, String name, Object value) throws ReflectiveOperationException {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static void assertTrue(boolean ok) {
        if (!ok) throw new AssertionError("JavaFX timeout");
    }

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }
}
