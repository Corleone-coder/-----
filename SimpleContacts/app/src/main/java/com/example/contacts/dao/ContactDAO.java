package com.example.contacts.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.contacts.database.DBHelper;
import com.example.contacts.model.Contact;

import java.util.ArrayList;
import java.util.List;

public class ContactDAO {
    private final DBHelper dbHelper;

    public ContactDAO(Context context) {
        dbHelper = new DBHelper(context.getApplicationContext());
    }

    public long insert(Contact contact) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COLUMN_NAME, contact.getName());
        values.put(DBHelper.COLUMN_PHONE, contact.getPhone());
        values.put(DBHelper.COLUMN_EMAIL, contact.getEmail());
        values.put(DBHelper.COLUMN_HOBBIES, contact.getHobbies());
        // 返回新记录 id，-1 表示写入失败
        return db.insert(DBHelper.TABLE_CONTACTS, null, values);
    }

    public List<Contact> queryAll() {
        List<Contact> contacts = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DBHelper.TABLE_CONTACTS, null, null, null, null, null,
                DBHelper.COLUMN_ID + " DESC");
        try (cursor) {
            int idIndex = cursor.getColumnIndexOrThrow(DBHelper.COLUMN_ID);
            int nameIndex = cursor.getColumnIndexOrThrow(DBHelper.COLUMN_NAME);
            int phoneIndex = cursor.getColumnIndexOrThrow(DBHelper.COLUMN_PHONE);
            int emailIndex = cursor.getColumnIndexOrThrow(DBHelper.COLUMN_EMAIL);
            int hobbiesIndex = cursor.getColumnIndexOrThrow(DBHelper.COLUMN_HOBBIES);
            while (cursor.moveToNext()) {
                contacts.add(new Contact(
                        cursor.getInt(idIndex),
                        cursor.getString(nameIndex),
                        cursor.getString(phoneIndex),
                        cursor.getString(emailIndex),
                        cursor.getString(hobbiesIndex)));
            }
        }
        return contacts;
    }

    public int delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
                DBHelper.TABLE_CONTACTS,
                DBHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public void close() {
        dbHelper.close();
    }
}
