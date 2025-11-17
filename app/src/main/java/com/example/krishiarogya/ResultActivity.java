package com.example.krishiarogya;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

public class ResultActivity extends AppCompatActivity {

    ImageView resultImage;
    TextView diseaseName, confidenceValue, diseaseSolution;
    Button scanAgainBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // UI IDs
        resultImage = findViewById(R.id.resultImage);
        diseaseName = findViewById(R.id.diseaseName);
        confidenceValue = findViewById(R.id.confidenceValue);
        diseaseSolution = findViewById(R.id.diseaseSolution);
        scanAgainBtn = findViewById(R.id.scanAgainBtn);

        Intent intent = getIntent();
        Bitmap bitmap = null;

        // Camera Image
        if (intent.hasExtra("imageBitmap")) {
            bitmap = intent.getParcelableExtra("imageBitmap");
            resultImage.setImageBitmap(bitmap);
        }

        // Gallery Image
        if (intent.hasExtra("imageUri")) {
            Uri uri = Uri.parse(intent.getStringExtra("imageUri"));
            resultImage.setImageURI(uri);

            try {
                bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // ⭐ MODEL PREDICTION ⭐
        try {
            ImageClassifier classifier = new ImageClassifier(this);

            Bitmap finalBitmap = ((BitmapDrawable) resultImage.getDrawable()).getBitmap();
            String output = classifier.classify(finalBitmap);

            String[] parts = output.split("\\|");

            String disease = parts[0];
            String conf = parts[1];
            float confValue = Float.parseFloat(conf);

            // 🔥 FIXED — Non-leaf image check (40% threshold)
            if (confValue < 40.0f) {
                diseaseName.setText("Not a leaf image");
                confidenceValue.setText("Confidence: " + confValue + "%");
                diseaseSolution.setText("Please upload a clear leaf photo.");
                return;
            }

            // ✔ Correct output
            diseaseName.setText("Disease: " + disease);
            confidenceValue.setText("Confidence: " + confValue + "%");

            // ✔ Solutions
            if (disease.equalsIgnoreCase("Healthy")) {
                diseaseSolution.setText("Your plant is healthy.");
            } else if (disease.equalsIgnoreCase("Rust")) {
                diseaseSolution.setText("Use sulfur-based fungicide.");
            } else if (disease.equalsIgnoreCase("Mosaic")) {
                diseaseSolution.setText("Apply organic fungicide.");
            } else if (disease.equalsIgnoreCase("Yellow_Mosaic")) {
                diseaseSolution.setText("Use neem oil spray.");
            }

        } catch (Exception e) {
            diseaseName.setText("Model Error");
            diseaseSolution.setText(e.getMessage());
        }

        // Back Button
        scanAgainBtn.setOnClickListener(v -> {
            startActivity(new Intent(ResultActivity.this, MainActivity.class));
            finish();
        });
    }
}
