package com.example.womensafety;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.womensafety.data.AppDatabase;
import com.example.womensafety.data.Contact;
import com.example.womensafety.data.ContactDao;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * ContactsActivity — shows the list of saved emergency contacts.
 *
 * From here the user can:
 *   - tap "Add contact"  -> opens AddContactActivity (empty form)
 *   - tap a contact      -> opens AddContactActivity (form filled in, to edit)
 *   - tap the bin icon   -> deletes the contact (after asking "Are you sure?")
 */
public class ContactsActivity extends AppCompatActivity
        implements ContactAdapter.OnContactActionListener {

    /** The most contacts a user can save. SMS to more people would be slow and costly. */
    public static final int MAX_CONTACTS = 5;

    private ContactDao contactDao;
    private ContactAdapter adapter;

    private TextView tvContactCount;
    private RecyclerView recyclerContacts;
    private LinearLayout layoutEmpty;

    /** A copy of the latest list from the database (used to check the limit of 5). */
    private List<Contact> currentContacts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contacts);
        InsetsUtil.applySystemBarPadding(findViewById(R.id.main));

        setupToolbar();

        tvContactCount = findViewById(R.id.tvContactCount);
        recyclerContacts = findViewById(R.id.recyclerContacts);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        ExtendedFloatingActionButton fabAddContact = findViewById(R.id.fabAddContact);

        // Get the DAO: our "remote control" for the contacts table.
        contactDao = AppDatabase.getInstance(this).contactDao();

        setupList();
        fabAddContact.setOnClickListener(v -> openAddContact());

        // Watch the database. This code runs now, AND again every time a contact
        // is added, changed or deleted. The screen always shows the latest list.
        contactDao.getAllContacts().observe(this, this::showContacts);
    }

    /** Shows the toolbar with a back arrow (<-) that closes this screen. */
    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    /** Called when the back arrow in the toolbar is tapped. */
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // close this screen and go back to the Home screen
        return true;
    }

    private void setupList() {
        adapter = new ContactAdapter(this); // "this" = this screen listens for edit/delete taps
        recyclerContacts.setLayoutManager(new LinearLayoutManager(this)); // a vertical list
        recyclerContacts.setAdapter(adapter);
    }

    /** Puts the list on the screen, or shows the "empty" message if there are no contacts. */
    private void showContacts(List<Contact> contacts) {
        currentContacts = contacts;
        adapter.setContacts(contacts);

        tvContactCount.setText(getString(R.string.contact_count, contacts.size(), MAX_CONTACTS));

        if (contacts.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            recyclerContacts.setVisibility(View.GONE);
        } else {
            layoutEmpty.setVisibility(View.GONE);
            recyclerContacts.setVisibility(View.VISIBLE);
        }
    }

    /** Opens the Add Contact screen, unless the limit is already reached. */
    private void openAddContact() {
        if (currentContacts.size() >= MAX_CONTACTS) {
            Toast.makeText(this, getString(R.string.max_contacts_reached, MAX_CONTACTS),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        startActivity(new Intent(this, AddContactActivity.class));
    }

    // ---- These two methods are called by the adapter when a row is tapped ----

    @Override
    public void onEditContact(Contact contact) {
        // Send the contact's id to the next screen, so it knows WHICH contact to edit.
        Intent intent = new Intent(this, AddContactActivity.class);
        intent.putExtra(AddContactActivity.EXTRA_CONTACT_ID, contact.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteContact(Contact contact) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_dialog_title)
                .setMessage(getString(R.string.delete_dialog_message, contact.getName()))
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteContact(contact))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteContact(Contact contact) {
        // Database work must run in the background, not on the screen (main) thread.
        AppDatabase.databaseExecutor.execute(() -> contactDao.delete(contact));
        // We don't need to refresh the list ourselves: LiveData does it automatically.
        Toast.makeText(this, R.string.contact_deleted, Toast.LENGTH_SHORT).show();
    }
}
