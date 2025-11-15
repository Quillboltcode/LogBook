package com.example.contactdatabase;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {
    private final Context context;
    private List<Contact> contacts;
    private OnItemClickListener listener;


    public interface OnItemClickListener {
        void onItemClick(int contactId);
    }
    public ContactAdapter(Context context, List<Contact> contacts, OnItemClickListener listener) {
        this.context = context;
        this.contacts = contacts;
        this.listener = listener;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Contact contact = contacts.get(position);
        holder.textName.setText(contact.getName());
        holder.textEmail.setText(contact.getEmail());
        holder.textDob.setText(String.format("Born: %s", contact.getDob()));

        if (contact.getImagePath() != null && !contact.getImagePath().isEmpty()) {
            Picasso.get().load(Uri.parse(contact.getImagePath())).placeholder(R.drawable.ic_person).into(holder.imageProfile);
        } else {
            holder.imageProfile.setImageResource(R.drawable.ic_person);
        }
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    public void updateContacts(List<Contact> newContacts) {
        this.contacts = newContacts;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageProfile;
        TextView textName, textEmail, textDob;

        ViewHolder(View itemView) {
            super(itemView);
            imageProfile = itemView.findViewById(R.id.imageProfile);
            textName = itemView.findViewById(R.id.textName);
            textEmail = itemView.findViewById(R.id.textEmail);
            textDob = itemView.findViewById(R.id.textDob);

            itemView.setOnClickListener(v -> {
                int position = getAbsoluteAdapterPosition();
                // Check that listener is not null and position is valid
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(contacts.get(position).getId());
                }
            });
    }
}
}
