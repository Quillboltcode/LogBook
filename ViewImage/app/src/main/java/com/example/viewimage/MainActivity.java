package com.example.viewimage;

import android.app.Activity;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log; // Import Log
import android.widget.Button;
import android.widget.ImageView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Add a TAG for logging
    private static final String TAG = "MainActivity";

    private ImageView imageView;
    private Button buttonPrev;
    private Button buttonNext;
    private Button buttonLoadFromGallery;

    // This list will now hold all image URIs (both default and gallery)
    private final List<Uri> imageUris = new ArrayList<>();
    private final int[] currentPosition = {0};

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    // It's good practice to clear old gallery images if you want to re-select
                    // Or, just keep adding to the list. For this example, we'll keep adding.

                    if (result.getData().getClipData() != null) {
                        ClipData clipData = result.getData().getClipData();
                        for (int i = 0; i < clipData.getItemCount(); i++) {
                            imageUris.add(clipData.getItemAt(i).getUri());
                        }
                    } else if (result.getData().getData() != null) {
                        imageUris.add(result.getData().getData());
                    }

                    if (!imageUris.isEmpty()) {
                        // Go to the first of the newly added images
                        currentPosition[0] = imageUris.size() - (result.getData().getClipData() != null ? result.getData().getClipData().getItemCount() : 1);
                        updateImage();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imageView = findViewById(R.id.imageView);
        buttonPrev = findViewById(R.id.buttonPrev);
        buttonNext = findViewById(R.id.buttonNext);
        buttonLoadFromGallery = findViewById(R.id.buttonLoadFromGallery);

        // --- Step 1: Pre-populate the list with default drawable images ---
        addDefaultImages();

        // --- Step 2: Set the initial image ---
        updateImage();

        buttonLoadFromGallery.setOnClickListener(v -> openGallery());

        buttonNext.setOnClickListener(v -> {
            // Check if the list is empty and do nothing if it is.
            if (imageUris.isEmpty()) {
                Log.d(TAG, "Next Button: Image list is empty, doing nothing.");
                return;
            }
            // Move to the next position, looping back to the start
            currentPosition[0] = (currentPosition[0] + 1) % imageUris.size();
            Log.d(TAG, "Next Button: New position is " + currentPosition[0]);
            updateImage();
        });

        buttonPrev.setOnClickListener(v -> {
            if (imageUris.isEmpty()) {
                Log.d(TAG, "Previous Button: Image list is empty, doing nothing.");
                return;
            }
            // Move to the previous position, looping back to the end
            currentPosition[0] = (currentPosition[0] - 1 + imageUris.size()) % imageUris.size();
            Log.d(TAG, "Previous Button: New position is " + currentPosition[0]);
            updateImage();
        });
    }

    /**
     * Converts drawable resource IDs into URIs and adds them to our main list.
     */
    private void addDefaultImages() {
        Log.d(TAG, "Adding default images to the list.");
        imageUris.add(getResourceUri(R.drawable.image1));
        imageUris.add(getResourceUri(R.drawable.image3));
        imageUris.add(getResourceUri(R.drawable.image2));
    }

    /**
     * A helper method to get a URI for a drawable resource.
     * @param resourceId The ID of the drawable (e.g., R.drawable.image1)
     * @return A URI that can be used by the ImageView.
     */
    private Uri getResourceUri(int resourceId) {
        Resources resources = getResources();
        return new Uri.Builder()
                .scheme(ContentResolver.SCHEME_ANDROID_RESOURCE)
                .authority(resources.getResourcePackageName(resourceId))
                .appendPath(resources.getResourceTypeName(resourceId))
                .appendPath(resources.getResourceEntryName(resourceId))
                .build();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        galleryLauncher.launch(Intent.createChooser(intent, "Select Pictures"));
    }

    /**
     * Centralized method to update the ImageView from the imageUris list.
     */
    private void updateImage() {
        if (!imageUris.isEmpty() && currentPosition[0] < imageUris.size()) {
            Uri imageUri = imageUris.get(currentPosition[0]);
            Log.d(TAG, "Updating image view with URI: " + imageUri.toString());
            imageView.setImageURI(imageUri);
        } else {
            Log.w(TAG, "Update failed: Image list is empty or position is out of bounds.");
            // Optionally set a "no image" placeholder
            // imageView.setImageResource(R.drawable.no_image_placeholder);
        }
    }
}
