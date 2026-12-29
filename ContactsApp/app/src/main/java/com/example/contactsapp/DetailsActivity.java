package com.example.contactsapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_CONTACT_ID = "extra_contact_id";

    private ContactViewModel viewModel;
    private Contact currentContact;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailsRoot), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvName = findViewById(R.id.tvDetailName);
        TextView tvPhone = findViewById(R.id.tvDetailPhone);
        TextView tvEmail = findViewById(R.id.tvDetailEmail);
        TextView tvNotes = findViewById(R.id.tvDetailNotes);

        Button btnCall = findViewById(R.id.btnCall);
        Button btnEmail = findViewById(R.id.btnEmail);
        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);

        int contactId = getIntent().getIntExtra(EXTRA_CONTACT_ID, -1);
        if (contactId == -1) {
            Toast.makeText(this, "Contact not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ContactViewModel.class);
        viewModel.getContactById(contactId).observe(this, contact -> {
            if (contact != null) {
                currentContact = contact;
                tvName.setText(contact.getName());
                tvPhone.setText("Phone: " + contact.getPhone());
                tvEmail.setText("Email: " + (contact.getEmail().isEmpty() ? "N/A" : contact.getEmail()));
                tvNotes.setText("Notes: " + (contact.getNotes().isEmpty() ? "N/A" : contact.getNotes()));
            }
        });

        btnCall.setOnClickListener(v -> {
            if (currentContact == null) return;
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + currentContact.getPhone()));
            startActivity(intent);
        });

        btnEmail.setOnClickListener(v -> {
            if (currentContact == null || currentContact.getEmail().isEmpty()) {
                Toast.makeText(this, "No email address available", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + currentContact.getEmail()));
            startActivity(Intent.createChooser(intent, "Send Email"));
        });

        btnEdit.setOnClickListener(v -> showEditDialog());

        btnDelete.setOnClickListener(v -> {
            if (currentContact == null) return;
            new AlertDialog.Builder(this)
                    .setTitle("Delete Contact")
                    .setMessage("Delete " + currentContact.getName() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        viewModel.delete(currentContact);
                        Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void showEditDialog() {
        if (currentContact == null) return;
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_contact, null);
        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etNotes = dialogView.findViewById(R.id.etNotes);

        etName.setText(currentContact.getName());
        etPhone.setText(currentContact.getPhone());
        etEmail.setText(currentContact.getEmail());
        etNotes.setText(currentContact.getNotes());

        new AlertDialog.Builder(this)
                .setTitle("Edit Contact")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    String notes = etNotes.getText().toString().trim();

                    if (name.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this, "Name and phone are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    currentContact.setName(name);
                    currentContact.setPhone(phone);
                    currentContact.setEmail(email);
                    currentContact.setNotes(notes);
                    viewModel.update(currentContact);
                    Toast.makeText(this, "Contact updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}