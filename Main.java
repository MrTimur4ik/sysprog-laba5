import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ссылка на разрешённый MP3-файл: ");
        String url = scanner.nextLine().trim();
        System.out.print("Путь сохранения: ");
        String name = scanner.nextLine().trim();

        Thread loader = new Thread(() -> {
            try {
                download(url, name);
                System.out.println("Файл скачан: " + name);
            } catch (IOException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        });

        loader.start();
        while (loader.isAlive()) {
            loader.join(500);
            if (loader.isAlive()) System.out.println("Идёт скачивание...");
        }
    }

    static void download(String address, String name) throws IOException {
        URL url = new URL(address);
        if (!url.getProtocol().equals("http") && !url.getProtocol().equals("https")) {
            throw new IOException("Нужна HTTP или HTTPS ссылка");
        }
        URLConnection connection = url.openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);

        File file = new File(name);
        File folder = file.getAbsoluteFile().getParentFile();
        folder.mkdirs();
        try (InputStream input = connection.getInputStream();
             FileOutputStream output = new FileOutputStream(file)) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
        }
        System.out.println("Размер: " + file.length() + " байт");
    }
}
