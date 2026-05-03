package com.example.splitsmart

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.components.XAxis

class Expense_Prediction_Activity : AppCompatActivity() {

    private var loggedInEmail: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_expense_prediction)

        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""
        val db = UserDatabaseHelper(this)

        val tvPrediction = findViewById<TextView>(R.id.tvPrediction)
        val chart = findViewById<LineChart>(R.id.lineChart)

        // --------- Get Prediction ---------
        val predictedAmount = db.getLastFourMonthsAverage(loggedInEmail)
        tvPrediction.text = "Next Month Predicted Budget: PKR ${predictedAmount.toInt()}"

        // --------- Load Graph Data ---------
        val budgetList = db.getAllBudgets(loggedInEmail)

        val entries = ArrayList<Entry>()
        val monthLabels = ArrayList<String>()

        var index = 0f
        for (item in budgetList) {
            entries.add(Entry(index, item.second.toFloat())) // budget amount
            monthLabels.add(item.first)                     // month name
            index++
        }

        val dataSet = LineDataSet(entries, "Monthly Budget")
        val lineData = LineData(dataSet)
        chart.data = lineData

        // --------- X Axis: SHOW MONTH NAMES ---------
        val xAxis = chart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = IndexAxisValueFormatter(monthLabels)

        chart.invalidate()

        // --------- Back Button ---------
        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            goBackToDashboard()
        }

        onBackPressedDispatcher.addCallback(this) {
            goBackToDashboard()
        }
    }

    private fun goBackToDashboard() {
        val intent = Intent(this, DashBoard_Screen_Activity::class.java)
        intent.putExtra("loggedInEmail", loggedInEmail)
        startActivity(intent)
        finish()
    }
}
