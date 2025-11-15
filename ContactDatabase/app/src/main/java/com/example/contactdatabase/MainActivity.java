package com.example.contactdatabase;

import android.content.Intent;
import android.os.Bundle;
// No longer need android.view.View

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;


public class MainActivity extends AppCompatActivity implements ContactAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private ContactAdapter adapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        setupRecyclerView();
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddContactActivity.class)));
    }

    private void setupRecyclerView() {
        // FIX 1 & 3: Simplified setup process
        adapter = new ContactAdapter(this, dbHelper.getAllContacts(), this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh list when returning from another activity (like AddContactActivity)
        List<Contact> updatedContacts = dbHelper.getAllContacts();
        adapter.updateContacts(updatedContacts);
    }

    @Override
    public void onItemClick(int contactId){
        Intent intent = new Intent(MainActivity.this, ContactDetailActivity.class);
        intent.putExtra("CONTACT_ID", contactId);
        startActivity(intent);
    }
}
