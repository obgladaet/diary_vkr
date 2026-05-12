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
        val editPressureSys = findViewById<EditText>(R.id.editPressureSys)
        val editPressureDia = findViewById<EditText>(R.id.editPressureDia)
        val editSymptoms = findViewById<EditText>(R.id.editSymptoms)
        val editNote = findViewById<EditText>(R.id.editNote)
        val btnSave = findViewById<Button>(R.id.btnSave)

        val editRecord = intent.getParcelableExtra<HealthRecord>("record")

        if (editRecord != null) {
            for (i in 0 until rgMood.childCount) {
                val rb = rgMood.getChildAt(i) as? RadioButton
                if (rb?.text.toString().toIntOrNull() == editRecord.mood_level) { rb?.isChecked = true; break }
            }
            for (i in 0 until rgActivity.childCount) {
                val rb = rgActivity.getChildAt(i) as? RadioButton
                if (rb?.text.toString().toIntOrNull() == editRecord.activity_score) { rb?.isChecked = true; break }
            }
            editSleep.setText(editRecord.sleep_hours.toString())
            // разбиваем "120/80" обратно на два поля
            val parts = editRecord.blood_pressure.split("/")
            if (parts.size == 2) {
                editPressureSys.setText(parts[0].trim())
                editPressureDia.setText(parts[1].trim())
            }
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
            val sys = editPressureSys.text.toString().trim()
            val dia = editPressureDia.text.toString().trim()
            val bloodPressure = if (sys.isNotEmpty() && dia.isNotEmpty()) "$sys/$dia" else ""
            val symptoms = editSymptoms.text.toString()
            val note = editNote.text.toString()

            if (editRecord != null) {
                val updated = editRecord.copy(
                    mood_level = mood,
                    activity_score = activity,
                    sleep_hours = sleep,
                    blood_pressure = bloodPressure,
                    symptoms = symptoms,
                    note = note
                )
                viewModel.updateRecord(updated)
            } else {
                val record = HealthRecord(
                    timestamp = System.currentTimeMillis(),
                    mood_level = mood,
                    activity_score = activity,
                    sleep_hours = sleep,
                    blood_pressure = bloodPressure,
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
