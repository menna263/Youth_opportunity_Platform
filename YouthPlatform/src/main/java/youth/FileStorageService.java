package youth;
import com.google.gson.*;
import java.io.IOException;
import java.nio.file.*;

public class FileStorageService implements StorageService {
    private final Path path;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public FileStorageService(String file) { path = Path.of(file); }

    public DataStore load() {
        if (!Files.exists(path)) return new DataStore();
        try {
            DataStore d = gson.fromJson(Files.readString(path), DataStore.class);
            return d == null ? new DataStore() : d;
        } catch (IOException | JsonParseException e) {
            try { Files.move(path, Path.of(path + ".bak"), StandardCopyOption.REPLACE_EXISTING); }
            catch (IOException ex) { throw new IllegalStateException("Cannot back up damaged data file", ex); }
            return new DataStore();
        }
    }
    public void save(DataStore data) {
        try { Files.writeString(path, gson.toJson(data)); }
        catch (IOException e) { throw new IllegalStateException("Could not save data: " + e.getMessage()); }
    }
}
