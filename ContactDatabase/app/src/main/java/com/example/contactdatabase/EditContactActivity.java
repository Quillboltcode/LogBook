package com.example.contactdatabase;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;import android.widget.Button;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.squareup.picasso.Picasso;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.Calendar;
import java.util.Locale;
import android.app.DatePickerDialog;

public class EditContactActivity extends AppCompatActivity {

    private CircleImageView imageProfile;
    private TextInputEditText editName, editEmail, editDob;
    private Button buttonSave;
    private DatabaseHelper dbHelper;
    private String imagePath = "";
    private int contactId = -1;

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                    getContentResolver().takePersistableUriPermission(selectedImageUri, takeFlags);
                    imagePath = selectedImageUri.toString();
                    Picasso.get().load(selectedImageUri).into(imageProfile);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_contact); // Use the new layout
        // Add a null check for the ActionBar
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        initViews();
        dbHelper = new DatabaseHelper(this);
        contactId = getIntent().getIntExtra("CONTACT_ID", -1);

        if (contactId != -1) {
            loadContactData();
        }

        imageProfile.setOnClickListener(v -> selectImage());
        editDob.setOnClickListener(v -> showDatePicker());
        buttonSave.setOnClickListener(v -> updateContact());
    }

    private void initViews() {
        imageProfile = findViewById(R.id.imageProfile);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editDob = findViewById(R.id.editDob);
        buttonSave = findViewById(R.id.buttonSave);
    }

    private void loadContactData() {
        Contact contact = dbHelper.getContact(contactId);
        if (contact != null) {
            editName.setText(contact.getName());
            editEmail.setText(contact.getEmail());
            editDob.setText(contact.getDob());
            imagePath = contact.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                Picasso.get().load(Uri.parse(imagePath)).into(imageProfile);
            }
        }
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        pickImageLauncher.launch(intent);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String dob = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            editDob.setText(dob);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void updateContact() {
        String name = editName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String dob = editDob.getText().toString().trim();

        // Validation
        if (!ValidationHelper.isNameValid(name)) {
            editName.setError("Name is required");
            editName.requestFocus();
            return;
        }

        if (!ValidationHelper.isEmailValid(email)) {
            editEmail.setError("Invalid email format");
            editEmail.requestFocus();
            return;
        }
        if (!ValidationHelper.isDobValid(dob)) {
            editDob.setError("Invalid date format");
            editDob.requestFocus();
            return;
        }


        int rowsAffected = dbHelper.updateContact(contactId, name, dob, email, imagePath);
        if (rowsAffected > 0) {
            Toast.makeText(this, "Contact updated!", Toast.LENGTH_SHORT).show();
            // Set result to notify the detail view to refresh
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "Failed to update contact", Toast.LENGTH_SHORT).show();
        }
    }
}
