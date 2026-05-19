package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AuthActivity extends AppCompatActivity {

    private EditText editTextName;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private Button buttonLoginTab;
    private Button buttonRegisterTab;
    private Button buttonSubmit;
    private TextView textModeTitle;
    private TextView textModeDescription;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;
    private boolean isRegisterMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            openMainActivity();
            return;
        }

        setContentView(R.layout.activity_auth);

        databaseHelper = new DatabaseHelper(this);

        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLoginTab = findViewById(R.id.buttonLoginTab);
        buttonRegisterTab = findViewById(R.id.buttonRegisterTab);
        buttonSubmit = findViewById(R.id.buttonSubmit);
        textModeTitle = findViewById(R.id.textModeTitle);
        textModeDescription = findViewById(R.id.textModeDescription);

        buttonLoginTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setRegisterMode(false);
            }
        });

        buttonRegisterTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setRegisterMode(true);
            }
        });

        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isRegisterMode) {
                    registerUser();
                } else {
                    loginUser();
                }
            }
        });

        setRegisterMode(false);
    }

    private void setRegisterMode(boolean registerMode) {
        isRegisterMode = registerMode;

        if (isRegisterMode) {
            editTextName.setVisibility(View.VISIBLE);
            textModeTitle.setText("Kayıt Ol");
            textModeDescription.setText("Yeni hesap oluştur ve favori filmlerini kaydet.");
            buttonSubmit.setText("Kayıt Ol");
            buttonRegisterTab.setAlpha(1f);
            buttonLoginTab.setAlpha(0.55f);
        } else {
            editTextName.setVisibility(View.GONE);
            textModeTitle.setText("Giriş Yap");
            textModeDescription.setText("Hesabına giriş yap ve film aramaya devam et.");
            buttonSubmit.setText("Giriş Yap");
            buttonLoginTab.setAlpha(1f);
            buttonRegisterTab.setAlpha(0.55f);
        }
    }

    private void registerUser() {
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Tüm alanları doldurun", Toast.LENGTH_SHORT).show();
            return;
        }

        if (databaseHelper.isEmailExists(email)) {
            Toast.makeText(this, "Bu e-posta zaten kayıtlı", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isSaved = databaseHelper.registerUser(name, email, password);
        if (isSaved) {
            Toast.makeText(this, "Kayıt başarılı, giriş yapabilirsiniz", Toast.LENGTH_SHORT).show();
            setRegisterMode(false);
            editTextPassword.setText("");
        } else {
            Toast.makeText(this, "Kayıt yapılamadı", Toast.LENGTH_SHORT).show();
        }
    }

    private void loginUser() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "E-posta ve şifre girin", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = databaseHelper.loginUser(email, password);
        if (userId != -1) {
            sessionManager.saveUserId(userId);
            openMainActivity();
        } else {
            Toast.makeText(this, "E-posta veya şifre hatalı", Toast.LENGTH_SHORT).show();
        }
    }

    private void openMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
