package com.example.contactsapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "contacts_prefs";
    private static final String KEY_IS_GRID = "is_grid_layout";

    private ContactViewModel viewModel;
    private ContactAdapter adapter;
    private RecyclerView recyclerView;
    private Button btnToggleLayout;
    private SharedPreferences prefs;

    private final List<Contact> fullList = new ArrayList<>();
    private String currentQuery = "";
    private boolean isGridLayout = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.recyclerView);
        btnToggleLayout = findViewById(R.id.btnToggleLayout);
        EditText etSearch = findViewById(R.id.etSearch);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isGridLayout = prefs.getBoolean(KEY_IS_GRID, false);

        adapter = new ContactAdapter(contact -> {
            Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
            intent.putExtra(DetailsActivity.EXTRA_CONTACT_ID, contact.getId());
            startActivity(intent);
        });

        applyLayoutManager();
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ContactViewModel.class);
        viewModel.getAllContacts().observe(this, contacts -> {
            fullList.clear();
            fullList.addAll(contacts);
            filterContacts(currentQuery);
        });

        btnToggleLayout.setOnClickListener(v -> {
            isGridLayout = !isGridLayout;
            prefs.edit().putBoolean(KEY_IS_GRID, isGridLayout).apply();
            applyLayoutManager();
            Toast.makeText(this, isGridLayout ? "Grid view enabled" : "Linear view enabled", Toast.LENGTH_SHORT).show();
        });

        fabAdd.setOnClickListener(v -> showAddContactDialog());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s.toString().trim().toLowerCase();
                filterContacts(currentQuery);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        ItemTouchHelper touchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Contact contact = adapter.getContactAt(position);
                viewModel.delete(contact);
                Toast.makeText(MainActivity.this, "Deleted: " + contact.getName(), Toast.LENGTH_SHORT).show();
            }
        });
        touchHelper.attachToRecyclerView(recyclerView);
    }

    private void applyLayoutManager() {
        if (isGridLayout) {
            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
            btnToggleLayout.setText("List");
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            btnToggleLayout.setText("Grid");
        }
    }

    private void filterContacts(String query) {
        if (query.isEmpty()) {
            adapter.setContacts(new ArrayList<>(fullList));
            return;
        }
        List<Contact> filtered = new ArrayList<>();
        for (Contact c : fullList) {
            if (c.getName().toLowerCase().contains(query) || c.getPhone().contains(query)) {
                filtered.add(c);
            }
        }
        adapter.setContacts(filtered);
    }

    private void showAddContactDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_contact, null);
        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etNotes = dialogView.findViewById(R.id.etNotes);

        new AlertDialog.Builder(this)
                .setTitle("Add Contact")
                .setView(dialogView)
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    String notes = etNotes.getText().toString().trim();

                    if (name.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this, "Name and phone are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    viewModel.insert(new Contact(name, phone, email, notes));
                    Toast.makeText(this, "Contact added", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}