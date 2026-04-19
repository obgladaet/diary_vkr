package com.vkr.diary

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
        // Находим все элементы
        val rgMood = findViewById<RadioGroup>(R.id.rgMood)
        val rgActivity = findViewById<RadioGroup>(R.id.rgActivity)
        val editSleep = findViewById<EditText>(R.id.editSleep)
        val editSymptoms = findViewById<EditText>(R.id.editSymptoms)
        val editNote = findViewById<EditText>(R.id.editNote)
        val btnSave = findViewById<Button>(R.id.btnSave)
        // Логика на кнопку "Сохранить"
        btnSave.setOnClickListener {
            // Получаем настроение
            val selectedMoodId = rgMood.checkedRadioButtonId
            val mood = if (selectedMoodId != -1) {
                findViewById<RadioButton>(selectedMoodId).text.toString().toInt()
            } else 0
            // Получаем активность
            val selectedActivityId = rgActivity.checkedRadioButtonId
            val activity = if (selectedActivityId != -1) {
                findViewById<RadioButton>(selectedActivityId).text.toString().toInt()
            } else 0
            // Получаем сон
            val sleep = editSleep.text.toString().toIntOrNull() ?: 0
            val symptoms = editSymptoms.text.toString()
            val note = editNote.text.toString()
            // Формируем объект
            val record = HealthRecord(
                timestamp = System.currentTimeMillis(),
                mood_level = mood,
                activity_score = activity,
                sleep_hours = sleep,
                symptoms = symptoms,
                note = note
            )
            viewModel.addRecord(record)
            finish()
        }
    }
}