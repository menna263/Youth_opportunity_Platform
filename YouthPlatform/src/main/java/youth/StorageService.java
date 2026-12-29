package youth;

public interface StorageService {
    DataStore load();
    void save(DataStore data);
}
