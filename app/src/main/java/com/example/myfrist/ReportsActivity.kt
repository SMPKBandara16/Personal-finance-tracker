package com.example.myfrist

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class ReportsActivity : AppCompatActivity() {

    private lateinit var pieChart: PieChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)

        pieChart = findViewById(R.id.pieChart)
        setupPieChart()
        loadPieChartData()
    }

    private fun setupPieChart() {
        pieChart.isDrawHoleEnabled = true
        pieChart.setUsePercentValues(true)
        pieChart.setEntryLabelTextSize(12f)
        pieChart.setEntryLabelColor(Color.BLACK)
        pieChart.centerText = "Expenses by Category"
        pieChart.setCenterTextSize(20f)
        pieChart.description.isEnabled = false

        val legend = pieChart.legend
        legend.verticalAlignment = Legend.LegendVerticalAlignment.TOP
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
        legend.orientation = Legend.LegendOrientation.VERTICAL
        legend.setDrawInside(false)
        legend.isEnabled = true
    }

    private fun loadPieChartData() {
        val transactions = TransactionStorage.load(this)

        val categoryTotals = transactions
            .filter { it.type == "Expense" }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { t -> t.amount.toInt() } }

        val entries = mutableListOf<PieEntry>()
        for ((category, total) in categoryTotals) {
            entries.add(PieEntry(total.toFloat(), category))
        }

        if (entries.isEmpty()) {
            pieChart.clear()
            pieChart.setNoDataText("No expense data to display")
            pieChart.invalidate()
            return
        }

        val dataSet = PieDataSet(entries, "Expense Categories")
        dataSet.setColors(
            Color.rgb(244, 67, 54),
            Color.rgb(33, 150, 243),
            Color.rgb(76, 175, 80),
            Color.rgb(255, 193, 7),
            Color.rgb(156, 39, 176),
            Color.rgb(255, 87, 34),
            Color.rgb(63, 81, 181)
        )

        val data = PieData(dataSet)
        data.setValueTextSize(12f)
        data.setValueTextColor(Color.BLACK)

        pieChart.data = data
        pieChart.invalidate()
    }
}
