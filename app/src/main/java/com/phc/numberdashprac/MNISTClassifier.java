package com.phc.numberdashprac;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.util.Log;
import org.tensorflow.lite.Interpreter;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class MNISTClassifier {

    private static final String TAG = "MNISTClassifier";
    private static final String MODEL_FILE = "mnist.tflite";
    private static final int INPUT_SIZE = 28;

    private Interpreter interpreter;
    private Context context;

    // -----------------------------------------------------------
    // Constructor; accepts the application Context so the classifier
    // is able to locate/access the assets folder and load the
    // mnist.tflite model into the Interpreter upon initialization
    // -----------------------------------------------------------
    public MNISTClassifier(Context context) {
        this.context = context;
        try {
            interpreter = new Interpreter(getByteBuffer(MODEL_FILE));
            Log.d(TAG, "Model loaded successfully");
        } catch (IOException e) {
            Log.e(TAG, "Error loading model: " + e.getMessage());
        }
    }

    // -----------------------------------------------------------
    // Locates and loads the mnist.tflite model file from the assets
    // folder using AssetFileDescriptor/FileChannel, mapping it into
    // memory as a MappedByteBuffer for efficient use by the Interpreter
    // -----------------------------------------------------------
    private MappedByteBuffer getByteBuffer(String fileName) throws IOException {
        AssetFileDescriptor fd = context.getAssets().openFd(fileName);
        long startOffset = fd.getStartOffset();
        long declaredLength = fd.getDeclaredLength();
        FileInputStream inputStream = new FileInputStream(fd.getFileDescriptor());
        FileChannel fc = inputStream.getChannel();
        MappedByteBuffer mbb = fc.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        return mbb;
    }

    // -----------------------------------------------------------
    // Exports the FingerPaintView canvas as a Bitmap, extracts its
    // ARGB pixel data, converts each pixel to grayscale, and inverts
    // the brightness so the handwritten digit appears as white on
    // a black background before normalizing each value from 0-1 and
    // writing it into a ByteBuffer for the Interpreter
    // -----------------------------------------------------------
    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * INPUT_SIZE * INPUT_SIZE);
        byteBuffer.order(ByteOrder.nativeOrder());

        int[] pixels = new int[INPUT_SIZE * INPUT_SIZE];
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE);

        for (int pixel : pixels) {
            // Isolate the individual Red, Green, and Blue channels
            int r = (pixel >> 16) & 0xFF;
            int g = (pixel >> 8) & 0xFF;
            int b = pixel & 0xFF;

            // Convert the RGB pixel into a single grayscale value
            float gray = (r + g + b) / 3.0f / 255.0f;

            // Invert: white background -> 0, black -> 1
            float inverted = 1.0f - gray;
            // Write the normalized inverted pixel value into the ByteBuffer
            byteBuffer.putFloat(inverted);
        }
        // Return the completed ByteBuffer
        return byteBuffer;
    }

    // -----------------------------------------------------------
    // Public method called by MainActivity; accepts a Bitmap of the
    // user's drawing, processes it through the pipeline, and returns
    // both the predicted digit and its confidence score as a Result object
    // -----------------------------------------------------------
    public Result classify(Bitmap bitmap) {
        ByteBuffer byteBuffer = convertBitmapToByteBuffer(bitmap);

        // Output array holds 10 probabilities; one per digit class (0-9)
        float[][] output = new float[1][10];
        interpreter.run(byteBuffer, output);

        // Iterate through the output probabilities to identify
        // the digit class with the highest confidence score
        int predictedDigit = 0;
        float maxProbability = 0;
        for (int i = 0; i < 10; i++) {
            if (output[0][i] > maxProbability) {
                maxProbability = output[0][i];
                predictedDigit = i;
            }
        }
        return new Result(predictedDigit, maxProbability);
    }

    // -----------------------------------------------------------
    // Simple Result class used to bundle/return the predicted digit
    // and its associated confidence score back to MainActivity
    // together in a single clean object
    // -----------------------------------------------------------
    public static class Result {
        public final int predictedDigit;
        public final float confidence;

        public Result(int predictedDigit, float confidence) {
            this.predictedDigit = predictedDigit;
            this.confidence = confidence;
        }
    }
}
