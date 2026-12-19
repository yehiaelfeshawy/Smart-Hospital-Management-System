package storage;

import service.HospitalData;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class FileStorage implements DataStorage {

    @Override
    public void save(HospitalData data, String fileName) throws IOException {
        if (data == null) {
            throw new IllegalArgumentException("Hospital data cannot be null.");
        }

        Path target = getFilePath(fileName);
        Path temp = Files.createTempFile(target.getParent(), "hospital-", ".tmp");

        try {
            try (FileOutputStream fileOut = new FileOutputStream(temp.toFile());
                 ObjectOutputStream out = new ObjectOutputStream(
                         new BufferedOutputStream(fileOut))) {

                out.writeObject(data);
                out.flush();
                fileOut.getFD().sync();
            }

            Files.move(temp, target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);

        } catch (IOException | RuntimeException e) {
            IOException error = new IOException("Could not save " + fileName, e);
            deleteTemporaryFile(temp, error);
            throw error;
        }
    }

    @Override
    public HospitalData load(String fileName) throws IOException {
        Path file = getFilePath(fileName);

        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {

            Object obj;

            try {
                obj = in.readObject();
            } catch (RuntimeException e) {
                InvalidObjectException error =
                        new InvalidObjectException("Invalid saved hospital data.");
                error.initCause(e);
                throw error;
            }

            if (!(obj instanceof HospitalData)) {
                throw new InvalidObjectException("Invalid hospital data.");
            }

            return (HospitalData) obj;

        } catch (ObjectStreamException | EOFException |
                 UTFDataFormatException | ClassNotFoundException e) {
            IOException error = new IOException("Invalid or damaged file: " + fileName, e);
            backupCorruptFile(file, error);
            throw error;
        }
    }

    private Path getFilePath(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Invalid file name.");
        }

        Path file = Path.of(fileName).toAbsolutePath().normalize();

        if (file.getFileName() == null) {
            throw new IllegalArgumentException("A file name is required.");
        }

        return file;
    }

    private void backupCorruptFile(Path file, IOException error) {
        Path backup = null;

        try {
            backup = Files.createTempFile(file.getParent(),
                    file.getFileName().toString() + "-", ".corrupt");

            Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException backupError) {
            error.addSuppressed(backupError);

            if (backup != null) {
                deleteTemporaryFile(backup, error);
            }
        }
    }

    private void deleteTemporaryFile(Path temp, IOException error) {
        try {
            Files.deleteIfExists(temp);
        } catch (IOException cleanupError) {
            error.addSuppressed(cleanupError);
        }
    }
}