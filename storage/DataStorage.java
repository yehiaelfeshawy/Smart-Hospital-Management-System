package storage;

import service.HospitalData;
import java.io.IOException;

public interface DataStorage {

    void save(HospitalData data, String fileName) throws IOException;

    HospitalData load(String fileName) throws IOException;
}