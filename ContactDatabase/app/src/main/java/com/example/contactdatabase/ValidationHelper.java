package com.example.contactdatabase;

import android.util.Patterns; // A built-in Android utility for common patterns
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * A helper class with static methods to validate user input.
 */
public class ValidationHelper {

    /**
     * Validates if a contact name is valid.
     * Rule: Cannot be null or empty after trimming whitespace.
     *
     * @param name The name to validate.
     * @return true if the name is valid, false otherwise.
     */
    public static boolean isNameValid(String name) {
        return name != null && !name.trim().isEmpty();
    }

    /**
     * Validates if an email address has a valid format.
     * Rule: Must match the standard email pattern. Allows for empty emails.
     *
     * @param email The email to validate.
     * @return true if the email is empty or has a valid format, false otherwise.
     */
    public static boolean isEmailValid(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true; // Email is optional
        }
        // Use Android's built-in email pattern for robust validation
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Validates if a Date of Birth (DOB) string is a valid date and not in the future.
     * Rule: Must match "yyyy-MM-dd" format and be a date in the past or today.
     *
     * @param dobString The date string to validate.
     * @return true if the DOB is empty or valid, false otherwise.
     */
    public static boolean isDobValid(String dobString) {
        if (dobString == null || dobString.trim().isEmpty()) {
            return true; // DOB is optional
        }

        // Use the same format as your DatePickerDialog
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        sdf.setLenient(false); // Disallow lenient date parsing (e.g., 2023-02-30)

        try {
            Date dob = sdf.parse(dobString);
            // Ensure the date is not in the future
            return dob != null && !dob.after(new Date());
        } catch (ParseException e) {
            // The string was not in the "yyyy-MM-dd" format
            return false;
        }
    }
}
