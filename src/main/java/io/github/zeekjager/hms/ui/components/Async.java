package io.github.zeekjager.hms.ui.components;

import io.github.zeekjager.hms.data.DataException;

import javax.swing.SwingWorker;
import java.awt.Component;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Runs database work off the event thread and reports failures as a toast. */
public final class Async {

    private Async() {
    }

    public static <T> void run(Component owner, Callable<T> work, Consumer<T> done) {
        run(owner, work, done, null);
    }

    public static <T> void run(Component owner, Callable<T> work, Consumer<T> done, Runnable always) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                try {
                    done.accept(get());
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (!(cause instanceof DataException)) {
                        cause.printStackTrace();
                    }
                    Toast.show(owner, message(cause), Toast.Kind.ERROR);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    if (always != null) {
                        always.run();
                    }
                }
            }
        }.execute();
    }

    public static String message(Throwable t) {
        if (t instanceof DataException) {
            return t.getMessage();
        }
        return "Something went wrong: " + (t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage());
    }
}
