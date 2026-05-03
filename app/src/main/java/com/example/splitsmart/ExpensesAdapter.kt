package com.example.splitsmart

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class ExpensesAdapter(
    private val expenses: List<ExpenseModel>,
    private val loggedInEmail: String
) : RecyclerView.Adapter<ExpensesAdapter.ExpenseViewHolder>() {

    class ExpenseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvExpenseTitle)
        val tvTotalAmount: TextView = itemView.findViewById(R.id.tvTotalAmount)
        val iconMoney: ImageView = itemView.findViewById(R.id.iconMoney)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_expense, parent, false)
        return ExpenseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenses[position]

        // 🔹 Title
        holder.tvTitle.text = expense.title

        // 🔹 User Share (2 decimal formatting)
        val userShareFormatted =
            String.format(Locale.getDefault(), "%.2f", expense.userShare)

        // 🔹 Total Amount (2 decimal formatting)
        val totalFormatted =
            String.format(Locale.getDefault(), "%.2f", expense.amount)

        // LEFT SIDE → USER SHARE
        holder.iconMoney.contentDescription = "Your Share"
        holder.tvTotalAmount.text = "You: PKR $userShareFormatted"

        // RIGHT SIDE → TOTAL AMOUNT (subtitle style)
        holder.tvTitle.append("\nTotal: PKR $totalFormatted")

        // 🔥 OPEN EXPENSE DETAILS SCREEN
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, ExpenseDetailsActivity::class.java)
            intent.putExtra("expense_id", expense.id)
            intent.putExtra("loggedInEmail", loggedInEmail)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = expenses.size
}
