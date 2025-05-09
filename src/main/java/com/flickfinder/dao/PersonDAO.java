package com.flickfinder.dao;

import com.flickfinder.model.Person;
import com.flickfinder.util.Database;

import java.util.List;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;

public class PersonDAO {
    private final Connection connection; // Used to store the database connection

    public PersonDAO() {
        Database database = Database.getInstance();
        connection = database.getConnection();
    }

    public List<Person> getAllPeople() throws SQLException {
        List<Person> people = new ArrayList<>();

        Statement statement = connection.createStatement();

        String sqlQuery = "SELECT id, name, birth FROM people LIMIT 50";
        ResultSet rs = statement.executeQuery(sqlQuery);

        while (rs.next()) {
            int id = rs.getInt("id");
            String name = rs.getString("name");
            int birth = rs.getInt("birth");

            Person person = new Person(id, name, birth);
            people.add(person);
        }

        return people;
    }

    public Person getPersonById(int personId) throws SQLException { // personId used here instead of Id to obviously separate the two from before.
        String specificSQLQuery = "SELECT id, name, birth FROM people WHERE id = ?";

        Person person = null;

        PreparedStatement ps = connection.prepareStatement(specificSQLQuery);
        ps.setInt(1, personId);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            int id = rs.getInt("id");
            String name = rs.getString("name");
            int birth = rs.getInt("birth");

            person = new Person(id, name, birth);
        }

        return person;
    }
}
