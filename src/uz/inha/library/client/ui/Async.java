package uz.inha.library.client.ui;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Tarmoq so'rovlarini fon thread'ida bajaradi, natijani EDT'da qaytaradi.
 * Shunda so'rov ketayotganda oyna "qotib" qolmaydi.
 */
public final class Async {

    private Async() { }

    public static <T> void run(Component parent, Callable<T> task, Consumer<T> onSuccess) {
        run(parent, task, onSuccess, () -> { });
    }

    /** onFinally — har doim (xato bo'lsa ham) oxirida EDT'da chaqiriladi. */
    public static <T> void run(Component parent, Callable<T> task, Consumer<T> onSuccess, Runnable onFinally) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    showError(parent, cause.getMessage() != null ? cause.getMessage() : cause.toString());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    onFinally.run();
                }
            }
        }.execute();
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Xatolik", JOptionPane.ERROR_MESSAGE);
    }
}
