package com.example.contactdatabase;

import android.content.Intent;import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.squareup.picasso.Picasso;
import java.util.Calendar;
import java.util.Locale;
import de.hdodenhof.circleimageview.CircleImageView;
import android.app.DatePickerDialog;

public class AddContactActivity extends AppCompatActivity {

    private CircleImageView imageProfile;
    private TextInputEditText editName, editEmail, editDob;
    private Button buttonSave;
    private DatabaseHelper dbHelper;
    private String imagePath = ""; // Will store the URI as a string

    // 1. Initialize the ActivityResultLauncher for the Photo Picker
    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    Uri selectedImageUri = result.getData().getData();

                    // For permanent access, take a persistent permission grant
                    // This is crucial for accessing the image later from the database
                    final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                    getContentResolver().takePersistableUriPermission(selectedImageUri, takeFlags);

                    imagePath = selectedImageUri.toString(); // Store the URI as a string
                    Picasso.get().load(selectedImageUri).into(imageProfile);
                } else {
                    Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);
        // Add a null check for the ActionBar
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        initViews();
        dbHelper = new DatabaseHelper(this);

        imageProfile.setOnClickListener(v -> selectImage());
        editDob.setOnClickListener(v -> showDatePicker());
        buttonSave.setOnClickListener(v -> saveContact());
    }

    private void initViews() {
        imageProfile = findViewById(R.id.imageProfile);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editDob = findViewById(R.id.editDob);
        buttonSave = findViewById(R.id.buttonSave);
    }

    private void selectImage() {
        // 2. Use the modern and permission-less way to pick an image
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");

        // Launch the photo picker
        pickImageLauncher.launch(intent);
    }

    // No longer need onRequestPermissionsResult or onActivityResult!

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String dob = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            editDob.setText(dob);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private void saveContact() {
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

        // The imagePath (URI string) is saved to the database
        long id = dbHelper.insertContact(name, dob, email, imagePath);
        if (id != -1) {
            Toast.makeText(this, "Contact saved!", Toast.LENGTH_SHORT).show();
            finish(); // Go back to the previous activity
        } else {
            Toast.makeText(this, "Failed to save contact", Toast.LENGTH_SHORT).show();
        }
    }
}
