package com.example.arenaapp;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class AddProductActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1001;

    private EditText etName, etQuantity;
    private Spinner spinnerCategory;
    private CheckBox cbActive;
    private Button btnSave, btnLoadPhoto, btnBack;

    private DatabaseHelper db;
    private int editingProductId = -1;
    private String selectedPhotoPath = null;

    private EditText etDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        editingProductId = getIntent().getIntExtra("productId", -1);
        db = new DatabaseHelper(this);

        etName = findViewById(R.id.etProductName);
        etQuantity = findViewById(R.id.etProductQuantity);
        etDescription = findViewById(R.id.etProductDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        cbActive = findViewById(R.id.cbActive);
        btnSave = findViewById(R.id.btnSaveProduct);
        btnLoadPhoto = findViewById(R.id.btnLoadPhoto);
        btnBack = findViewById(R.id.btnBackAdd);

        // Заполняем spinner категориями
        java.util.List<String> categories = db.getCategoryNames();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        // Режим редактирования
        if (editingProductId != -1) {
            Product product = db.getProductById(editingProductId);
            if (product != null) {
                etName.setText(product.getName());
                etQuantity.setText(String.valueOf(product.getQuantity()));
                etDescription.setText(product.getDescription());
                cbActive.setChecked(product.isActive());
                selectedPhotoPath = product.getPhotoPath();
                // Выбираем категорию в spinner
                for (int i = 0; i < categories.size(); i++) {
                    if (categories.get(i).equals(product.getCategory())) {
                        spinnerCategory.setSelection(i);
                        break;
                    }
                }
            }
        }

        btnLoadPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProduct();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void saveProduct() {
        String name = etName.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem() != null
                ? spinnerCategory.getSelectedItem().toString() : "";
        boolean isActive = cbActive.isChecked();
        String description = etDescription.getText().toString().trim();

        if (name.isEmpty() || quantityStr.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = Integer.parseInt(quantityStr);

        Product product = new Product();
        if (editingProductId != -1) {
            product.setId(editingProductId);
        }
        product.setName(name);
        product.setCategory(category);
        product.setQuantity(quantity);
        product.setActive(isActive);
        product.setPhotoPath(selectedPhotoPath);
        product.setDescription(description);

        if (editingProductId != -1) {
            int rows = db.updateProduct(product);
            if (rows > 0) {
                Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Ошибка сохранения", Toast.LENGTH_SHORT).show();
            }
        } else {
            long id = db.addProduct(product);
            if (id != -1) {
                Toast.makeText(this, R.string.saved, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Ошибка добавления", Toast.LENGTH_SHORT).show();
            }
        }

        setResult(RESULT_OK);
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                selectedPhotoPath = saveImageToInternalStorage(imageUri);
                if (selectedPhotoPath != null) {
                    Toast.makeText(this, "Фото загружено", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Ошибка загрузки фото", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File dir = getExternalFilesDir(null);
            File file = new File(dir, "product_" + System.currentTimeMillis() + ".jpg");
            OutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.close();
            inputStream.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
