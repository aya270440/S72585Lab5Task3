package com.umt.actionsendtolab;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    // Constant for the permission request code
    private static final int REQ_SEND_SMS = 201;
    EditText edtPhone, edtMessage;
    Button btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Binding views (Fixed: Missing 'View' in find ViewById)
        edtPhone = findViewById(R.id.edtPhone);
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);

        btnSend.setOnClickListener(v -> checkAndSendSms());
    }

    // Helper method to handle validation and permission check
    private void checkAndSendSms() {
        String phone = edtPhone.getText().toString().trim();
        String message = edtMessage.getText().toString().trim();

        // Fixed: Corrected logical flow and syntax for validation
        if (phone.isEmpty()) {
            Toast.makeText(this, "Please enter a phone number.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (message.isEmpty()) {
            Toast.makeText(this, "Please enter a message.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check SEND_SMS permission (Fixed: Corrected permission constant name)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            sendSms(phone, message);
        } else {
            // Request permission
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.SEND_SMS},
                    REQ_SEND_SMS
            );
        }
    }

    // Method to actually send the SMS
    private void sendSms(String phone, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            // sendTextMessage requires the permission to be granted
            smsManager.sendTextMessage(phone, null, message, null, null);
            Toast.makeText(this, "SMS sent (request issued).", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            // Fixed: Corrected syntax
            Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // Method to handle the permission result callback
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults); // Always call super

        // Fixed: Corrected syntax and logical flow
        if (requestCode == REQ_SEND_SMS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, re-run the sending logic
                String phone = edtPhone.getText().toString().trim();
                String message = edtMessage.getText().toString().trim();

                // Only send if input fields are still valid
                if (!phone.isEmpty() && !message.isEmpty()) {
                    sendSms(phone, message);
                } else {
                    Toast.makeText(this, "Permission granted, but message/number is missing.", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Permission denied
                Toast.makeText(this, "SEND_SMS permission denied. Cannot send message.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}