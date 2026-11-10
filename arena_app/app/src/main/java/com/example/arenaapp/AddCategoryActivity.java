package com.example.arenaapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddCategoryActivity extends AppCompatActivity {

    private EditText etCategoryName;
    private Button btnCreate, btnBack;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_category);

        db = new DatabaseHelper(this);

        etCategoryName = findViewById(R.id.etCategoryName);
        btnCreate = findViewById(R.id.btnCreateCategory);
        btnBack = findViewById(R.id.btnBackCategory);

        btnCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etCategoryName.getText().toString().trim();
                if (name.isEmpty()) {
                    Toast.makeText(AddCategoryActivity.this, "Введите название категории", Toast.LENGTH_SHORT).show();
                    return;
                }
                long id = db.addCategory(name);
                if (id != -1) {
                    Toast.makeText(AddCategoryActivity.this, "Категория создана", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(AddCategoryActivity.this, "Ошибка создания категории", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
