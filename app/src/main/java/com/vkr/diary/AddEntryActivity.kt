package com.vkr.diary

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.vkr.diary.data.HealthRecord

class AddEntryActivity : AppCompatActivity() {
    private val viewModel: HealthViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.addentryactivity)

        val rgMood = findViewById<RadioGroup>(R.id.rgMood)
        val rgActivity = findViewById<RadioGroup>(R.id.rgActivity)
        val editSleep = findViewById<EditText>(R.id.editSleep)
        val editSymptoms = findViewById<EditText>(R.id.editSymptoms)
        val editNote = findViewById<EditText>(R.id.editNote)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val editRecord = intent.getParcelableExtra<HealthRecord>("record")

        if (editRecord != null) {
            // Настроение
            for (i in 0 until rgMood.childCount) {
                val rb = rgMood.getChildAt(i) as? RadioButton
                if (rb?.text.toString().toIntOrNull() == editRecord.mood_level) {
                    rb?.isChecked = true
                    break
                }
            }
            // Активность
            for (i in 0 until rgActivity.childCount) {
                val rb = rgActivity.getChildAt(i) as? RadioButton
                if (rb?.text.toString().toIntOrNull() == editRecord.activity_score) {
                    rb?.isChecked = true
                    break
                }
            }
            editSleep.setText(editRecord.sleep_hours.toString())
            editSymptoms.setText(editRecord.symptoms)
            editNote.setText(editRecord.note)
        }

        btnSave.setOnClickListener {
            val selectedMoodId = rgMood.checkedRadioButtonId
            val mood = if (selectedMoodId != -1)
                findViewById<RadioButton>(selectedMoodId).text.toString().toInt() else 0
            val selectedActivityId = rgActivity.checkedRadioButtonId
            val activity = if (selectedActivityId != -1)
                findViewById<RadioButton>(selectedActivityId).text.toString().toInt() else 0
            val sleep = editSleep.text.toString().toIntOrNull() ?: 0
            val symptoms = editSymptoms.text.toString()
            val note = editNote.text.toString()

            if (editRecord != null) {
                val updated = editRecord.copy(
                    mood_level = mood,
                    activity_score = activity,
                    sleep_hours = sleep,
                    symptoms = symptoms,
                    note = note
                )
                viewModel.updateRecord(updated)
            } else {
                // Новая запись
                val record = HealthRecord(
                    timestamp = System.currentTimeMillis(),
                    mood_level = mood,
                    activity_score = activity,
                    sleep_hours = sleep,
                    symptoms = symptoms,
                    note = note
                )
                viewModel.addRecord(record)
            }
            setResult(Activity.RESULT_OK, Intent())
            finish()
        }
    }
}
