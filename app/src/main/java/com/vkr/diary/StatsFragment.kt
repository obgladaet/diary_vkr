package com.vkr.diary
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.app.Activity
import android.content.Intent
import kotlinx.coroutines.launch
class StatsFragment : Fragment() {
    private val viewModel: HealthViewModel by viewModels()
    private val editLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.statistics_screen, container, false)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvAverage = view.findViewById<TextView>(R.id.tvAverageMood)
        val recyclerView = view.findViewById<RecyclerView>(R.id.history_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val adapter = HistoryAdapter(mutableListOf()) { record ->
            viewModel.deleteRecord(record)
        }
        recyclerView.adapter = adapter
        // Цвета для свайпа
        val deleteBackground = ColorDrawable(Color.parseColor("#FFB4AB"))
        val editBackground = ColorDrawable(Color.parseColor("#B8F0B8"))
        val deleteIcon = ContextCompat.getDrawable(requireContext(), android.R.drawable.ic_menu_delete)
        val editIcon = ContextCompat.getDrawable(requireContext(), android.R.drawable.ic_menu_edit)
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT)
        {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder) = false
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (direction == ItemTouchHelper.LEFT) {
                    adapter.deleteItem(position)
                } else {
                    val record = adapter.getItem(position)
                    adapter.notifyItemChanged(position)
                    val intent = Intent(requireContext(), AddEntryActivity::class.java)
                    intent.putExtra("record", record)
                    editLauncher.launch(intent)
                }
            }

            override fun onChildDraw(
                c: Canvas, recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean)
            {
                val itemView = viewHolder.itemView
                val icon = if (dX > 0) editIcon else deleteIcon
                val background = if (dX > 0) editBackground else deleteBackground
                background.setBounds(itemView.left, itemView.top, itemView.right, itemView.bottom)
                background.draw(c)
                icon?.let {
                    val iconMargin = (itemView.height - it.intrinsicHeight) / 2
                    val iconTop = itemView.top + iconMargin
                    val iconBottom = iconTop + it.intrinsicHeight
                    if (dX > 0) {
                        it.setBounds(itemView.left + iconMargin, iconTop, itemView.left + iconMargin + it.intrinsicWidth, iconBottom)
                    } else {
                        it.setBounds(itemView.right - iconMargin - it.intrinsicWidth, iconTop, itemView.right - iconMargin, iconBottom)
                    }
                    it.draw(c)
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        })
        itemTouchHelper.attachToRecyclerView(recyclerView)
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allRecords.collect { records ->
                adapter.updateList(records)
                if (records.isNotEmpty()) {
                    val last7 = records.takeLast(7)
                    val avg = last7.map { it.sleep_hours }.average()
                    tvAverage.text = "Среднее время сна за неделю: ${"%.1f".format(avg)} ч."
                    tvAverage.visibility = View.VISIBLE
                }
                else {
                    tvAverage.visibility = View.GONE
                }
            }
        }
    }
}
