package com.example.roomdatabase.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.roomdatabase.R;
import com.example.roomdatabase.adapter.UserAdapter;
import com.example.roomdatabase.database.AppDatabase;
import com.example.roomdatabase.model.User;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton btnAdd;

    UserAdapter adapter;
    AppDatabase db;

    List<User> userList;

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.btnAdd);

        db = AppDatabase.getInstance(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadUsers();

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, AddEditUserActivity.class));
        });

        swipeDelete();
    }

    private void loadUsers(){
        userList = db.userDao().getAllUsers();

        // Sửa lỗi Constructor của UserAdapter (UserAdapter cần List và Listener)
        adapter = new UserAdapter(userList, user -> {
            Intent intent = new Intent(MainActivity.this, AddEditUserActivity.class);
            intent.putExtra("user_id", user.getId());
            intent.putExtra("user_name", user.getName());
            intent.putExtra("user_email", user.getEmail());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);
    }

    private void swipeDelete(){
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0,
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

                    @Override
                    public boolean onMove(RecyclerView recyclerView,
                                          RecyclerView.ViewHolder viewHolder,
                                          RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                        int position = viewHolder.getAdapterPosition();
                        User user = userList.get(position);

                        db.userDao().delete(user);
                        loadUsers();
                    }
                };

        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }
}
