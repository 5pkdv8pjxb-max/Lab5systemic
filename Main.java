import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

class CopyFile implements Runnable {
    private final String from;
    private final String to;

    public CopyFile(String from, String to) {
        this.from = from;
        this.to = to;
    }

    @Override
    public void run() {
        try (FileInputStream input = new FileInputStream(from);
             FileOutputStream output = new FileOutputStream(to)) {
            byte[] buffer = new byte[8192];
            int count;

            while ((count = input.read(buffer)) != -1) {
                // Последняя порция данных может быть меньше буфера
                output.write(buffer, 0, count);
            }
        } catch (IOException e) {
            System.out.println("Ошибка копирования " + from + ": " + e.getMessage());
        }
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        String file1 = "file1.txt";
        String file2 = "file2.txt";

        long start = System.currentTimeMillis();
        new CopyFile(file1, "copy1.txt").run();
        new CopyFile(file2, "copy2.txt").run();
        long time = System.currentTimeMillis() - start;
        System.out.println("Последовательное копирование: " + time + " мс");

        Thread t1 = new Thread(new CopyFile(file1, "parallel1.txt"));
        Thread t2 = new Thread(new CopyFile(file2, "parallel2.txt"));

        start = System.currentTimeMillis();
        t1.start();
        t2.start();

        // Ждём обе копии, прежде чем считать время
        t1.join();
        t2.join();
        time = System.currentTimeMillis() - start;
        System.out.println("Параллельное копирование: " + time + " мс");
    }
}
