package com.badwolf.contacts;

import java.sql.SQLException;
import java.util.List;

public interface ContactRepository extends AutoCloseable {
    void initialize() throws SQLException;

    void addContact(String name, String phone) throws SQLException;

    List<Contact> findAll() throws SQLException;

    List<Contact> findByName(String query) throws SQLException;

    boolean deleteById(long id) throws SQLException;

    @Override
    void close() throws SQLException;
}
