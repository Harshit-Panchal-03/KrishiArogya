package com.example.krishiarogya;

import android.content.Context;
import android.graphics.Bitmap;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class ImageClassifier {

    private Interpreter interpreter;
    private Context context;

    public ImageClassifier(Context context) throws IOException {
        this.context = context;
        interpreter = new Interpreter(loadModel());
    }

    private MappedByteBuffer loadModel() throws IOException {
        FileInputStream inputStream = new FileInputStream(
                context.getAssets().openFd("model.tflite").getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();

        long startOffset = context.getAssets().openFd("model.tflite").getStartOffset();
        long declaredLength = context.getAssets().openFd("model.tflite").getDeclaredLength();

        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    public String classify(Bitmap bitmap) {

        bitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true);

        TensorImage tensorImage = new TensorImage(DataType.FLOAT32);
        tensorImage.load(bitmap);

        TensorBuffer outputBuffer = TensorBuffer.createFixedSize(new int[]{1, 4}, DataType.FLOAT32);

        interpreter.run(tensorImage.getBuffer(), outputBuffer.getBuffer());

        float[] output = outputBuffer.getFloatArray();

        String[] labels = {"Healthy", "Rust", "Mosaic", "Yellow_Mosaic"};

        int maxIndex = 0;
        for (int i = 1; i < output.length; i++) {
            if (output[i] > output[maxIndex]) {
                maxIndex = i;
            }
        }

        float confidence = output[maxIndex] * 100;


        return labels[maxIndex] + "|" + String.format("%.2f", confidence);
    }
}
