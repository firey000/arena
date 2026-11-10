package com.example.arenaapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProductActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private int productId;
    private Product product;

    private TextView tvId, tvName, tvCategory, tvQuantity, tvStatus, tvDescription;
    private ImageView ivPhoto;
    private Button btnEdit, btnDelete, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        productId = getIntent().getIntExtra("productId", -1);
        db = new DatabaseHelper(this);

        tvId = findViewById(R.id.tvDetailId);
        tvName = findViewById(R.id.tvDetailName);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvQuantity = findViewById(R.id.tvDetailQuantity);
        tvStatus = findViewById(R.id.tvDetailStatus);
        tvDescription = findViewById(R.id.tvDetailDescription);
        ivPhoto = findViewById(R.id.ivDetailPhoto);
        btnEdit = findViewById(R.id.btnEditProduct);
        btnDelete = findViewById(R.id.btnDeleteProduct);
        btnBack = findViewById(R.id.btnBackToList);

        loadProduct();

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProductActivity.this, AddProductActivity.class);
                intent.putExtra("productId", productId);
                startActivity(intent);
                finish();
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int rows = db.deleteProduct(productId);
                if (rows > 0) {
                    Toast.makeText(ProductActivity.this, R.string.deleted, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(ProductActivity.this, "Ошибка удаления", Toast.LENGTH_SHORT).show();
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

    private void loadProduct() {
        product = db.getProductById(productId);
        if (product != null) {
            tvId.setText(String.valueOf(product.getId()));
            tvName.setText(product.getName());
            tvCategory.setText("Категория: " + product.getCategory());
            tvQuantity.setText("Количество: " + product.getQuantity() + " шт.");
            tvStatus.setText(product.isActive() ? "Статус: Активно" : "Статус: Неактивно");

            String desc = product.getDescription();
            if (desc != null && !desc.isEmpty()) {
                tvDescription.setText("Описание: " + desc);
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            if (product.getPhotoPath() != null && !product.getPhotoPath().isEmpty()) {
                ivPhoto.setImageBitmap(android.graphics.BitmapFactory.decodeFile(product.getPhotoPath()));
            } else {
                ivPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProduct();
    }
}