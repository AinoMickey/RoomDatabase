package com.example.roomdatabase.main;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.roomdatabase.R;
import com.example.roomdatabase.database.AppDatabase;
import com.example.roomdatabase.model.User;

public class AddEditUserActivity extends AppCompatActivity {

    EditText etName, etEmail;
    Button btnSave;
    AppDatabase db;
    int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        btnSave = findViewById(R.id.btnSave);

        db = AppDatabase.getInstance(this);

        // Lấy dữ liệu từ Intent nếu là trường hợp Sửa (Edit)
        if (getIntent().hasExtra("user_id")) {
            userId = getIntent().getIntExtra("user_id", -1);
            etName.setText(getIntent().getStringExtra("user_name"));
            etEmail.setText(getIntent().getStringExtra("user_email"));
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userId == -1) {
                // Thêm mới
                db.userDao().insert(new User(name, email));
                Toast.makeText(this, "Đã thêm thành công", Toast.LENGTH_SHORT).show();
            } else {
                // Cập nhật
                User user = new User(name, email);
                user.setId(userId);
                db.userDao().update(user);
                Toast.makeText(this, "Đã cập nhật", Toast.LENGTH_SHORT).show();
            }
            finish(); // Đóng Activity sau khi lưu
        });
    }
}
