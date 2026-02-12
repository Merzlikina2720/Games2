import java.io.*;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class GameSaver {
    private static final String SAVE_DIR = "C:/Games/savegames";
    public static void main(String[] args) {
        GameProgress save1 = new GameProgress(100, 5, 3, 1500.5);
        GameProgress save2 = new GameProgress(85, 3, 5, 2300.0);
        GameProgress save3 = new GameProgress(70, 4, 7, 3100.2);

        saveGame(SAVE_DIR + "/save1.dat", save1);
        saveGame(SAVE_DIR + "/save2.dat", save2);
        saveGame(SAVE_DIR + "/save3.dat", save3);

        List<String> filesToZip = List.of(
                SAVE_DIR + "/save1.dat",
                SAVE_DIR + "/save2.dat",
                SAVE_DIR + "/save3.dat"
        );
        zipFiles(SAVE_DIR + "/zip.zip", filesToZip);

        for (String filePath : filesToZip) {
            File file = new File(filePath);
            if (file.delete()) {
                System.out.println("Удален файл: " + filePath);
            } else {
                System.err.println("Не удалось удалить файл: " + filePath);
            }
        }
    }

    public static void saveGame(String filePath, GameProgress gameProgress) {
        try (FileOutputStream fos = new FileOutputStream(filePath);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(gameProgress);
            System.out.println("Сохранение записано: " + filePath);
        } catch (IOException e) {
            System.err.println("Ошибка при сохранении игры: " + e.getMessage());
        }
    }

    public static void zipFiles(String zipPath, List<String> filePaths) {
        try (FileOutputStream fos = new FileOutputStream(zipPath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            for (String filePath : filePaths) {
                File file = new File(filePath);
                try (FileInputStream fis = new FileInputStream(file)) {
                    ZipEntry entry = new ZipEntry(file.getName());
                    zos.putNextEntry(entry);

                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                    zos.closeEntry();
                } catch (IOException e) {
                    System.err.println("Ошибка при чтении файла " + filePath + ": " + e.getMessage());
                }
            }
            System.out.println("Архив создан: " + zipPath);
        } catch (IOException e) {
            System.err.println("Ошибка при создании архива: " + e.getMessage());
        }
    }
}