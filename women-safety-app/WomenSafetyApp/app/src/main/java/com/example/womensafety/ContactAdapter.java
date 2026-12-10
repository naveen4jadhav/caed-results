package com.example.womensafety;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.womensafety.data.Contact;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * ContactAdapter — connects our list of contacts to the RecyclerView.
 *
 * Think of the RecyclerView as an empty notice board, and the adapter as the
 * person who pins one card (item_contact.xml) on it for each contact.
 *
 * It has three main jobs:
 *   1. onCreateViewHolder() — make a new empty row from item_contact.xml
 *   2. onBindViewHolder()   — fill a row with one contact's name and phone
 *   3. getItemCount()       — tell the list how many rows there are
 */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    /**
     * The adapter does not decide what happens on a tap. It tells the screen
     * (ContactsActivity) through this "listener" interface, and the screen decides.
     */
    public interface OnContactActionListener {
        void onEditContact(Contact contact);

        void onDeleteContact(Contact contact);
    }

    private final List<Contact> contacts = new ArrayList<>();
    private final OnContactActionListener listener;

    public ContactAdapter(OnContactActionListener listener) {
        this.listener = listener;
    }

    /**
     * Replaces the whole list and redraws it. Called every time the database changes.
     * (notifyDataSetChanged() redraws every row. That is fine for our short list of at
     * most 5 contacts. For long lists, Android suggests ListAdapter + DiffUtil.)
     */
    @SuppressLint("NotifyDataSetChanged")
    public void setContacts(List<Contact> newContacts) {
        contacts.clear();
        contacts.addAll(newContacts);
        notifyDataSetChanged();
    }

    // 1. Make a new row view from item_contact.xml
    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(row);
    }

    // 2. Put the data of the contact at "position" into the row
    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contacts.get(position);

        holder.tvName.setText(contact.getName());
        holder.tvPhone.setText(contact.getPhone());
        holder.tvAvatar.setText(firstLetter(contact.getName()));

        // Tap the row = edit. Tap the bin = delete.
        holder.itemView.setOnClickListener(v -> listener.onEditContact(contact));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteContact(contact));
    }

    // 3. How many rows?
    @Override
    public int getItemCount() {
        return contacts.size();
    }

    /** "archana" -> "A". Returns "?" if the name is empty. */
    private static String firstLetter(String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        return trimmed.substring(0, 1).toUpperCase(Locale.getDefault());
    }

    /**
     * ViewHolder — holds the views of ONE row, so we call findViewById() only once
     * per row instead of every time the list scrolls. This makes the list fast.
     */
    static class ContactViewHolder extends RecyclerView.ViewHolder {
        final TextView tvAvatar;
        final TextView tvName;
        final TextView tvPhone;
        final ImageButton btnDelete;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvName = itemView.findViewById(R.id.tvName);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
