package com.example.womensafety;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.womensafety.data.AppDatabase;
import com.example.womensafety.data.Contact;
import com.example.womensafety.data.ContactDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * AddContactActivity — a form to ADD a new contact or EDIT an old one.
 *
 * How does it know which one?
 *   - Opened with no extra             -> ADD mode   (empty form)
 *   - Opened with EXTRA_CONTACT_ID = 3 -> EDIT mode  (loads contact 3 into the form)
 */
public class AddContactActivity extends AppCompatActivity {

    /** The "key" used to send a contact's id to this screen inside an Intent. */
    public static final String EXTRA_CONTACT_ID = "contact_id";
    private static final int NO_ID = -1;

    private ContactDao contactDao;

    private TextInputLayout inputLayoutName;
    private TextInputLayout inputLayoutPhone;
    private TextInputEditText etName;
    private TextInputEditText etPhone;

    /** The contact being edited. Stays null in ADD mode. */
    private Contact contactBeingEdited;

    /**
     * Opens the phone's Contacts app and waits for the user to choose a number.
     * When the user comes back, onContactPicked() is called with the result.
     * (This must be created here, before the screen starts.)
     */
    private final ActivityResultLauncher<Intent> pickContactLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    onContactPicked(result.getData().getData());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_contact);
        InsetsUtil.applySystemBarPadding(findViewById(R.id.main));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        inputLayoutName = findViewById(R.id.inputLayoutName);
        inputLayoutPhone = findViewById(R.id.inputLayoutPhone);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        MaterialButton btnPickContact = findViewById(R.id.btnPickContact);
        MaterialButton btnSave = findViewById(R.id.btnSave);

        contactDao = AppDatabase.getInstance(this).contactDao();

        btnPickContact.setOnClickListener(v -> openPhoneBook());
        btnSave.setOnClickListener(v -> saveContact());

        // Were we given a contact id? If yes, this is EDIT mode.
        int contactId = getIntent().getIntExtra(EXTRA_CONTACT_ID, NO_ID);
        if (contactId != NO_ID) {
            toolbar.setTitle(R.string.title_edit_contact);
            loadContact(contactId);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    /** EDIT mode: read the contact from the database and fill in the form. */
    private void loadContact(int contactId) {
        contactDao.getContactById(contactId).observe(this, contact -> {
            // Fill the form only the first time, so we don't overwrite what the user types.
            if (contact != null && contactBeingEdited == null) {
                contactBeingEdited = contact;
                etName.setText(contact.getName());
                etPhone.setText(contact.getPhone());
            }
        });
    }

    // =====================================================================
    // PICK FROM PHONE BOOK
    // =====================================================================

    /**
     * Opens the Contacts app showing PHONE NUMBERS to choose from.
     * We do NOT need the READ_CONTACTS permission: the Contacts app gives us
     * permission to read only the ONE number the user chooses. This protects privacy.
     */
    private void openPhoneBook() {
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
        try {
            pickContactLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_contacts_app, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Reads the name and number of the chosen contact.
     * A Cursor is like a pointer to rows in a table. We move it to the first
     * (and only) row and read the two columns we asked for.
     */
    private void onContactPicked(Uri contactUri) {
        if (contactUri == null) {
            return;
        }
        String[] columns = {
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
        };
        // "try ( ... )" closes the cursor automatically when we are done.
        try (Cursor cursor = getContentResolver().query(contactUri, columns, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                etName.setText(cursor.getString(0));   // column 0 = DISPLAY_NAME
                etPhone.setText(cursor.getString(1));  // column 1 = NUMBER
            }
        }
    }

    // =====================================================================
    // SAVE
    // =====================================================================

    private void saveContact() {
        String name = textOf(etName).trim();
        String phone = cleanPhoneNumber(textOf(etPhone));

        // ---- 1. Check the input (validation) ----
        boolean isValid = true;

        if (name.isEmpty()) {
            inputLayoutName.setError(getString(R.string.error_name_empty));
            isValid = false;
        } else {
            inputLayoutName.setError(null); // remove the old error
        }

        if (!isValidPhoneNumber(phone)) {
            inputLayoutPhone.setError(getString(R.string.error_phone_invalid));
            isValid = false;
        } else {
            inputLayoutPhone.setError(null);
        }

        if (!isValid) {
            return; // stop here; the user must fix the errors first
        }

        // ---- 2. Save to the database (in the background) ----
        if (contactBeingEdited == null) {
            Contact newContact = new Contact(name, phone);
            AppDatabase.databaseExecutor.execute(() -> contactDao.insert(newContact));
        } else {
            contactBeingEdited.setName(name);
            contactBeingEdited.setPhone(phone);
            Contact changedContact = contactBeingEdited;
            AppDatabase.databaseExecutor.execute(() -> contactDao.update(changedContact));
        }

        // ---- 3. Go back to the list. It will update itself (LiveData). ----
        Toast.makeText(this, R.string.contact_saved, Toast.LENGTH_SHORT).show();
        finish();
    }

    /** Safely gets the text from an input box ("" if it is empty). */
    private static String textOf(TextInputEditText editText) {
        Editable text = editText.getText();
        return text == null ? "" : text.toString();
    }

    /**
     * Removes spaces, dashes and brackets, which phone books often add.
     * Example: "+91 98765-43210" becomes "+919876543210".
     */
    static String cleanPhoneNumber(String phone) {
        return phone.replaceAll("[\\s\\-()]", "");
    }

    /**
     * A valid number has 10 to 13 digits, and may start with "+".
     * This accepts "9876543210" and "+919876543210".
     * The pattern ^\+?[0-9]{10,13}$ means:
     *   ^ start, \+? an optional "+", [0-9]{10,13} 10 to 13 digits, $ end.
     */
    static boolean isValidPhoneNumber(String phone) {
        return phone.matches("^\\+?[0-9]{10,13}$");
    }
}
