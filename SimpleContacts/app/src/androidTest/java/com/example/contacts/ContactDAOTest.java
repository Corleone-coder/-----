package com.example.contacts;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.contacts.dao.ContactDAO;
import com.example.contacts.model.Contact;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class ContactDAOTest {
    private ContactDAO dao;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        dao = new ContactDAO(context);
        for (Contact c : dao.queryAll()) {
            dao.delete(c.getId());
        }
    }

    @After
    public void tearDown() {
        dao.close();
    }

    @Test
    public void insertAndQueryAll() {
        long id = dao.insert(new Contact("张三", "13800138000", "a@b.com", "篮球、阅读"));
        assertTrue(id > 0);
        List<Contact> list = dao.queryAll();
        assertEquals(1, list.size());
        assertEquals("张三", list.get(0).getName());
        assertEquals("篮球、阅读", list.get(0).getHobbies());
    }

    @Test
    public void queryOrderedByIdDesc() {
        dao.insert(new Contact("张三", "13800000001", "", ""));
        dao.insert(new Contact("李四", "13800000002", "", "音乐"));
        List<Contact> list = dao.queryAll();
        assertEquals(2, list.size());
        assertTrue(list.get(0).getId() > list.get(1).getId());
        assertEquals("李四", list.get(0).getName());
    }

    @Test
    public void deleteOnlyTargetRecord() {
        long id1 = dao.insert(new Contact("张三", "13800000001", "", ""));
        long id2 = dao.insert(new Contact("张三", "13800000002", "", ""));
        assertEquals(1, dao.delete((int) id1));
        List<Contact> list = dao.queryAll();
        assertEquals(1, list.size());
        assertEquals(id2, list.get(0).getId());
    }

    @Test
    public void deleteMissingIdReturnsZero() {
        assertEquals(0, dao.delete(99999));
    }

    @Test
    public void dataPersistsAfterReopen() {
        Context context = ApplicationProvider.getApplicationContext();
        dao.insert(new Contact("王五", "13900139000", "w@test.com", "摄影"));
        dao.close();
        dao = new ContactDAO(context);
        List<Contact> list = dao.queryAll();
        assertEquals(1, list.size());
        assertEquals("王五", list.get(0).getName());
    }
}
