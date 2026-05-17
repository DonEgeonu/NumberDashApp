package com.phc.numberdashprac;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.nex3z.fingerpaintview.FingerPaintView;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int INPUT_SIZE = 28;

    private FingerPaintView fpv;
    private TextView tvPrediction, tvProbability, tvTimeCost;
    private TextView tvStreak, tvWrong, tvMilestone;
    private Button btnDetect, btnClear, btnStreak, btnWrong;

    private MNISTClassifier classifier;
    private int streakCount = 0;
    private int wrongCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Wire up and initialize all views/components defined in the XML layout
        fpv = findViewById(R.id.fpv);
        tvPrediction = findViewById(R.id.tv_prediction);
        tvProbability = findViewById(R.id.tv_probability);
        tvTimeCost = findViewById(R.id.tv_time_cost);
        tvStreak = findViewById(R.id.tv_streak);
        tvWrong = findViewById(R.id.tv_wrong);
        tvMilestone = findViewById(R.id.tv_milestone);

        btnDetect = findViewById(R.id.btn_detect);
        btnClear = findViewById(R.id.btn_clear);
        btnStreak = findViewById(R.id.btn_streak);
        btnWrong = findViewById(R.id.btn_wrong);

        // Configure the FingerPaint pen with a stroke style, defined width, and black color
        // to ensure the drawing canvas is properly set up for user input
        Paint p = new Paint();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(20);
        p.setColor(Color.BLACK);
        fpv.setPen(p);

        // Keep the milestone TextView hidden by default; it will only become
        // visible once the user reaches a defined streak milestone
        tvMilestone.setVisibility(View.GONE);

        // Initialize the MNISTClassifier; passing the application Context so
        // it is able to locate/load the mnist.tflite model from the assets folder
        classifier = new MNISTClassifier(this);
    }

    // -----------------------------------------------------------
    // Handles the Detect button press; exports the canvas as a Bitmap,
    // passes it into the MNISTClassifier, and updates the UI with the
    // predicted digit/confidence score/processing time returned
    // -----------------------------------------------------------
    public void onDetectClick(View view) {
        long startTime = System.currentTimeMillis();

        // Export the FingerPaintView canvas as a scaled 28x28 Bitmap
        Bitmap bitmap = fpv.exportToBitmap(INPUT_SIZE, INPUT_SIZE);

        // Pass the Bitmap into the classifier and retrieve the result
        MNISTClassifier.Result result = classifier.classify(bitmap);

        // Calculate total processing/inference time in milliseconds
        long timeCost = System.currentTimeMillis() - startTime;

        // Update the results display with the prediction/confidence/time cost
        tvPrediction.setText("Prediction: " + result.predictedDigit);
        tvProbability.setText("Probability: " + String.format("%.2f", result.confidence));
        tvTimeCost.setText("TimeCost: " + timeCost + "ms");
    }

    // -----------------------------------------------------------
    // Handles the Clear button press; resets the drawing canvas,
    // clears the results display, and hides the milestone banner
    // -----------------------------------------------------------
    public void onClearClick(View view) {
        fpv.clear();
        tvPrediction.setText("Prediction: -");
        tvProbability.setText("Probability: -");
        tvTimeCost.setText("TimeCost: -");
        tvMilestone.setVisibility(View.GONE);
    }

    // -----------------------------------------------------------
    // Handles the Streak button press; increments the streak counter
    // and evaluates whether the updated count hits a defined milestone,
    // triggering both a Toast notification and a TextView banner update
    // along with a color change on the streak counter to reflect progress
    // -----------------------------------------------------------
    public void onStreakClick(View view) {
        streakCount++;
        tvStreak.setText("Streak: " + streakCount);

        // Evaluate the streak count against defined milestones;
        // each threshold triggers a unique message/color combination
        if (streakCount % 5 == 0) {
            String milestoneMessage;
            int milestoneColor;

            if (streakCount >= 20) {
                milestoneMessage = "👑 LEGENDARY! " + streakCount + " Streak!";
                milestoneColor = Color.parseColor("#FF0000");
            } else if (streakCount >= 15) {
                milestoneMessage = "⚡ Unstoppable! " + streakCount + " Streak!";
                milestoneColor = Color.parseColor("#FF6600");
            } else if (streakCount >= 10) {
                milestoneMessage = "🔥 On Fire! " + streakCount + " Streak!";
                milestoneColor = Color.parseColor("#FF9900");
            } else {
                milestoneMessage = "🎉 Nice! " + streakCount + " Streak!";
                milestoneColor = Color.parseColor("#00AA00");
            }

            // Make the milestone TextView visible and update its message/color;
            // simultaneously trigger a Toast notification for immediate feedback
            tvMilestone.setVisibility(View.VISIBLE);
            tvMilestone.setText(milestoneMessage);
            tvStreak.setTextColor(milestoneColor);
            Toast.makeText(this, milestoneMessage, Toast.LENGTH_SHORT).show();
        }
    }

    // -----------------------------------------------------------
    // Handles the Wrong button press; resets the streak counter to
    // zero, increments the wrong counter, and restores the default
    // streak color/milestone banner state to reflect the reset
    // -----------------------------------------------------------
    public void onWrongClick(View view) {
        streakCount = 0;
        wrongCount++;
        tvStreak.setText("Streak: " + streakCount);
        tvWrong.setText("Wrong: " + wrongCount);
        tvStreak.setTextColor(Color.BLACK);
        tvMilestone.setVisibility(View.GONE);
    }
}
