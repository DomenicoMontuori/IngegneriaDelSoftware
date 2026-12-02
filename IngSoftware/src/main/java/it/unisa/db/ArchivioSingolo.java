package it.unisa.db;

import java.sql.Connection;
import java.util.ArrayList;

public class ArchivioSingolo<T> {
    private final Connection conn;
    private final String tableName;
    ArchivioSingolo(Connection conn, String tableName) {
        this.conn = conn;
        this.tableName = tableName;
    }

    public boolean insert(T obj) {
        return false;
    }
    public boolean edit(T obj) {
        return false;
    }
    public boolean remove(T obj) {
        return false;
    }
    public static <T> Iterable<T> getAll() {
        return new ArrayList<T>();
    }
}
