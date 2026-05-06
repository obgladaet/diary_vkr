package com.vkr.diary
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter

class MainFragment : Fragment() {
    private val viewModel: HealthViewModel by viewModels()
    private val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            Toast.makeText(requireContext(), "Успешно добавлено", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Что-то пошло не так", Toast.LENGTH_SHORT).show()
        }
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.main_screen, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Кнопка добавления записи
        val btnAdd = view.findViewById<Button>(R.id.btnAddRecord)
        btnAdd.setOnClickListener {
            val intent = Intent(requireContext(), AddEntryActivity::class.java)
            launcher.launch(intent)
        }
        // Текущая дата
        val tvDate = view.findViewById<android.widget.TextView>(R.id.tvDate)
        val sdf = SimpleDateFormat("d MMM, EEE", Locale("ru"))
        tvDate.text = sdf.format(Date())
        // График
        val chart = view.findViewById<LineChart>(R.id.moodChart)
        setupChart(chart)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allRecords.collect { records ->
                val last7 = records.sortedBy { it.timestamp }.takeLast(7)
                val entries = last7.mapIndexed { index, record ->
                    Entry(index.toFloat(), record.mood_level.toFloat())
                }
                // метки дат для оси X
                val labels = last7.map { record ->
                    SimpleDateFormat("d MMM", Locale("ru")).format(Date(record.timestamp))
                }
                updateChart(chart, entries, labels)
            }
        }
    }
    private fun setupChart(chart: LineChart) {
        chart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(false)
            setDrawGridBackground(false)
            setBackgroundColor(Color.TRANSPARENT)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = Color.GRAY
                granularity = 1f
                yOffset = 10f
            }
            axisLeft.apply {
                axisMinimum = 0f
                axisMaximum = 7f
                setDrawGridLines(true)
                gridColor = Color.parseColor("#F0F0F0")
                textColor = Color.GRAY
                granularity = 1f
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float) = value.toInt().toString()
                }
            }
            axisRight.isEnabled = false
            setExtraBottomOffset(10f)
        }
    }
    private fun updateChart(chart: LineChart, entries: List<Entry>, labels: List<String>) {
        if (entries.isEmpty()) return
        val dataSet = LineDataSet(entries, "Настроение").apply {
            color = Color.parseColor("#6750A4")
            valueTextColor = Color.GRAY
            lineWidth = 2.5f
            circleRadius = 4f
            setCircleColor(Color.parseColor("#6750A4"))
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor = Color.parseColor("#E8DEF8")
            fillAlpha = 100
            valueTextSize = 10f
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float) = value.toInt().toString()
            }
        }
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.data = LineData(dataSet)
        chart.invalidate()
    }
}
