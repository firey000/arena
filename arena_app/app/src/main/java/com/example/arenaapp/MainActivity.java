package com.example.arenaapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private List<Product> filteredList = new ArrayList<>();
    private List<Product> searchList = new ArrayList<>();
    private DatabaseHelper db;
    private String username;
    private String currentFilterCategory = null;
    private String currentSort = null;
    private String currentSearch = null;

    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        username = getIntent().getStringExtra("username");
        if (username == null) username = "Пользователь";

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Товары  —  " + username);
        }

        db = new DatabaseHelper(this);

        etSearch = findViewById(R.id.etSearch);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Button btnAdd = findViewById(R.id.btnAddProduct);
        Button btnAddCategory = findViewById(R.id.btnAddCategory);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AddProductActivity.class));
            }
        });

        btnAddCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AddCategoryActivity.class));
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearch = s.toString().trim().toLowerCase();
                applySearchAndFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadProducts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        List<Product> source;
        if (currentFilterCategory != null) {
            source = db.getProductsFilteredByCategory(currentFilterCategory);
        } else {
            source = db.getAllProducts();
        }

        if (currentSort != null) {
            if (currentFilterCategory == null) {
                source = db.getProductsSorted(currentSort);
            } else {
                source.sort((p1, p2) -> {
                    switch (currentSort) {
                        case "name ASC":
                            return p1.getName().compareToIgnoreCase(p2.getName());
                        case "name DESC":
                            return p2.getName().compareToIgnoreCase(p1.getName());
                        case "quantity ASC":
                            return Integer.compare(p1.getQuantity(), p2.getQuantity());
                        case "quantity DESC":
                            return Integer.compare(p2.getQuantity(), p1.getQuantity());
                        default:
                            return 0;
                    }
                });
            }
        }

        applySearchAndFilter(source);
    }

    private void applySearchAndFilter() {
        applySearchAndFilter(db.getAllProducts());
    }

    private void applySearchAndFilter(List<Product> source) {
        searchList.clear();
        for (Product p : source) {
            if (currentSearch == null || currentSearch.isEmpty()
                    || p.getName().toLowerCase().contains(currentSearch)
                    || p.getCategory().toLowerCase().contains(currentSearch)) {
                searchList.add(p);
            }
        }

        filteredList.clear();
        filteredList.addAll(searchList);

        if (adapter == null) {
            adapter = new ProductAdapter(this, filteredList);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "Товары не найдены", Toast.LENGTH_SHORT).show();
        }
    }

    public void setFilterCategory(String category) {
        currentFilterCategory = category;
        loadProducts();
    }

    public void clearFilter() {
        currentFilterCategory = null;
        loadProducts();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sort) {
            showSortMenu();
            return true;
        } else if (id == R.id.action_filter) {
            showFilterMenu();
            return true;
        } else if (id == R.id.action_logout) {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showSortMenu() {
        View anchor = findViewById(R.id.toolbar);
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_sort, popup.getMenu());
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.sort_name_asc) {
                    currentSort = "name ASC";
                } else if (id == R.id.sort_name_desc) {
                    currentSort = "name DESC";
                } else if (id == R.id.sort_qty_asc) {
                    currentSort = "quantity ASC";
                } else if (id == R.id.sort_qty_desc) {
                    currentSort = "quantity DESC";
                } else if (id == R.id.sort_none) {
                    currentSort = null;
                }
                loadProducts();
                return true;
            }
        });
        popup.show();
    }

    private void showFilterMenu() {
        View anchor = findViewById(R.id.toolbar);
        PopupMenu popup = new PopupMenu(this, anchor);
        List<String> categories = db.getCategoryNames();
        popup.getMenu().add(0, 1, 0, "Все категории");
        for (int i = 0; i < categories.size(); i++) {
            popup.getMenu().add(0, i + 10, 0, categories.get(i));
        }
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                int id = item.getItemId();
                if (id == 1) {
                    clearFilter();
                } else {
                    setFilterCategory(item.getTitle().toString());
                }
                return true;
            }
        });
        popup.show();
    }
}