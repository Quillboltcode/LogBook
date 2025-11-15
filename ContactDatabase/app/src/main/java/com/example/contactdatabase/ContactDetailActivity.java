package com.example.contactdatabase;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.squareup.picasso.Picasso;
import de.hdodenhof.circleimageview.CircleImageView;

public class ContactDetailActivity extends AppCompatActivity {

    private CircleImageView detailImageProfile;
    private TextView detailTextName, detailTextEmail, detailTextDob;
    private Button buttonEdit, buttonDelete;
    private DatabaseHelper dbHelper;
    private int contactId = -1;

    private final ActivityResultLauncher<Intent> editContactLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // Refresh the contact details after editing
                    loadContactDetails(contactId);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_detail);
        // Add a null check for the ActionBar
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        dbHelper = new DatabaseHelper(this);
        contactId = getIntent().getIntExtra("CONTACT_ID", -1);

        if (contactId != -1) {
            loadContactDetails(contactId);

        }
        buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditContactActivity.class);
            intent.putExtra("CONTACT_ID", contactId);
            editContactLauncher.launch(intent);
        });

        buttonDelete.setOnClickListener(v -> showDeleteConfirmationDialog());

        }


    private void initViews() {
        detailImageProfile = findViewById(R.id.detailImageProfile);
        detailTextName = findViewById(R.id.detailTextName);
        detailTextEmail = findViewById(R.id.detailTextEmail);
        detailTextDob = findViewById(R.id.detailTextDob);

        buttonEdit = findViewById(R.id.buttonEdit);
        buttonDelete = findViewById(R.id.buttonDelete);
    }

    private void loadContactDetails(int contactId) {
        Contact contact = dbHelper.getContact(contactId);
        if (contact != null) {
            detailTextName.setText(contact.getName());
            detailTextEmail.setText(contact.getEmail());
            detailTextDob.setText(String.format("Born: %s", contact.getDob()));

            if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
                Picasso.get().load(Uri.parse(contact.getImagePath())).placeholder(R.drawable.ic_person).into(detailImageProfile);
            } else {
                detailImageProfile.setImageResource(R.drawable.ic_person);
            }
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete this contact?")
                .setPositiveButton("Delete", (dialog, which) -> deleteContact())
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteContact() {
        dbHelper.deleteContact(contactId);
        Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show();
        finish(); // Close detail view and return to the main list
    }
}
