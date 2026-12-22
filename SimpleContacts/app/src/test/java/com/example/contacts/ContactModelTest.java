package com.example.contacts;

import com.example.contacts.database.DBHelper;
import com.example.contacts.model.Contact;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ContactModelTest {

    @Test
    public void constructorsAndAccessors() {
        Contact c = new Contact("张三", "13800138000", "a@b.com", "篮球、阅读");
        assertEquals("张三", c.getName());
        assertEquals("13800138000", c.getPhone());
        assertEquals("a@b.com", c.getEmail());
        assertEquals("篮球、阅读", c.getHobbies());

        c.setId(7);
        c.setEmail(null);
        assertEquals(7, c.getId());
        assertNull(c.getEmail());
    }

    @Test
    public void createTableSqlMatchesDesign() {
        String sql = DBHelper.CREATE_TABLE_SQL;
        assertTrue(sql.contains("id INTEGER PRIMARY KEY AUTOINCREMENT"));
        assertTrue(sql.contains("name TEXT NOT NULL"));
        assertTrue(sql.contains("phone TEXT NOT NULL"));
        assertTrue(sql.contains("email TEXT"));
        assertTrue(sql.contains("hobbies TEXT"));
    }
}
