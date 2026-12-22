package com.example.contacts;

import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.contacts.adapter.ContactAdapter;
import com.example.contacts.dao.ContactDAO;
import com.example.contacts.model.Contact;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    static final int VALID = 0;
    static final int ERR_NAME = 1;
    static final int ERR_PHONE = 2;

    private EditText etName;
    private EditText etPhone;
    private EditText etEmail;
    private EditText etHobbies;
    private Button btnSave;
    private Button btnDelete;
    private TextView tvEmpty;
    private RecyclerView rvContacts;

    private ContactDAO dao;
    private ContactAdapter adapter;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean saving = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.et_name);
        etPhone = findViewById(R.id.et_phone);
        etEmail = findViewById(R.id.et_email);
        etHobbies = findViewById(R.id.et_hobbies);
        btnSave = findViewById(R.id.btn_save);
        btnDelete = findViewById(R.id.btn_delete);
        tvEmpty = findViewById(R.id.tv_empty);
        rvContacts = findViewById(R.id.rv_contacts);

        dao = new ContactDAO(this);
        adapter = new ContactAdapter();
        rvContacts.setLayoutManager(new LinearLayoutManager(this));
        rvContacts.setAdapter(adapter);

        btnSave.setOnClickListener(v -> saveContact());
        btnDelete.setOnClickListener(v -> deleteSelectedContact());
        refreshList();
    }

    static int validateInput(String name, String phone) {
        if (name == null || name.trim().isEmpty()) {
            return ERR_NAME;
        }
        if (phone == null || phone.trim().isEmpty()) {
            return ERR_PHONE;
        }
        return VALID;
    }

    private void saveContact() {
        if (saving) {
            return;
        }
        int result = validateInput(etName.getText().toString(), etPhone.getText().toString());
        if (result == ERR_NAME) {
            toast(R.string.name_required);
            etName.requestFocus();
            return;
        }
        if (result == ERR_PHONE) {
            toast(R.string.phone_required);
            etPhone.requestFocus();
            return;
        }

        saving = true;
        btnSave.setEnabled(false);
        Contact contact = new Contact(
                etName.getText().toString().trim(),
                etPhone.getText().toString().trim(),
                etEmail.getText().toString().trim(),
                etHobbies.getText().toString().trim());
        try {
            long id = dao.insert(contact);
            if (id < 0) {
                toast(R.string.save_failed);
            } else {
                etName.setText("");
                etPhone.setText("");
                etEmail.setText("");
                etHobbies.setText("");
                refreshList();
                toast(R.string.save_success);
            }
        } catch (SQLiteException e) {
            toast(getString(R.string.db_error, e.getMessage()));
        } catch (Exception e) {
            toast(R.string.save_failed);
        } finally {
            handler.postDelayed(() -> {
                saving = false;
                btnSave.setEnabled(true);
            }, 400);
        }
    }

    private void deleteSelectedContact() {
        int selectedId = adapter.getSelectedId();
        if (selectedId < 0) {
            toast(R.string.select_first);
            return;
        }
        Contact target = findContactById(selectedId);
        if (target == null) {
            adapter.setSelectedId(-1);
            toast(R.string.delete_failed);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, target.getName()))
                .setNegativeButton(R.string.delete_cancel, null)
                .setPositiveButton(R.string.delete_confirm, (dialog, which) -> performDelete(selectedId))
                .show();
    }

    private void performDelete(int id) {
        try {
            int rows = dao.delete(id);
            if (rows <= 0) {
                toast(R.string.delete_failed);
            } else {
                adapter.setSelectedId(-1);
                refreshList();
                toast(R.string.delete_success);
            }
        } catch (SQLiteException e) {
            toast(getString(R.string.db_error, e.getMessage()));
        } catch (Exception e) {
            toast(R.string.delete_failed);
        }
    }

    private Contact findContactById(int id) {
        for (Contact c : adapter.getContacts()) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    private void refreshList() {
        try {
            List<Contact> list = dao.queryAll();
            adapter.updateData(list);
            boolean empty = list.isEmpty();
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            rvContacts.setVisibility(empty ? View.GONE : View.VISIBLE);
            if (adapter.getSelectedId() >= 0 && findContactById(adapter.getSelectedId()) == null) {
                adapter.setSelectedId(-1);
            }
        } catch (SQLiteException e) {
            toast(getString(R.string.db_error, e.getMessage()));
        }
    }

    private void toast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        dao.close();
    }
}
