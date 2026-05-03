@file:OptIn(androidx.camera.core.ExperimentalGetImage::class)

package com.example.splitsmart

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class Receipt_Scan_Activity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var imageCapture: ImageCapture
    private lateinit var cameraExecutor: ExecutorService

    private lateinit var adapter: ExtractedItemsAdapter
    private val itemsList = mutableListOf<Item>()

    private lateinit var etTotalAmount: TextInputEditText
    private lateinit var etExpenseTitle: TextInputEditText
    private lateinit var layoutSelectedFriends: LinearLayout
    private lateinit var selectFriendsCard: LinearLayout

    private lateinit var db: UserDatabaseHelper

    private val selectedFriends = mutableListOf<FriendModel>()
    private var loggedInEmail = ""

    // 🔴 TRACK IF RECEIPT IS SCANNED
    private var isReceiptScanned = false

    private val selectFriendLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {

                val id = result.data!!.getIntExtra("friend_id", -1)
                val name = result.data!!.getStringExtra("friend_name") ?: ""
                val email = result.data!!.getStringExtra("friend_email") ?: ""
                val phone = result.data!!.getStringExtra("friend_phone") ?: ""

                if (selectedFriends.any { it.id == id }) return@registerForActivityResult

                val friend = FriendModel(id, name, phone, email)
                selectedFriends.add(friend)
                addFriendToUI(friend)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_receipt_scan)

        db = UserDatabaseHelper(this)

        loggedInEmail = intent.getStringExtra("loggedInEmail") ?: ""

        previewView = findViewById(R.id.previewView)
        etTotalAmount = findViewById(R.id.etTotalAmount)
        etExpenseTitle = findViewById(R.id.etExpenseTitle)
        layoutSelectedFriends = findViewById(R.id.layoutSelectedFriends)
        selectFriendsCard = findViewById(R.id.selectFriendsCard)

        cameraExecutor = Executors.newSingleThreadExecutor()
        startCamera()

        findViewById<ImageView>(R.id.ivBack).setOnClickListener { finish() }

        val recyclerView = findViewById<RecyclerView>(R.id.rvExtractedItems)
        adapter = ExtractedItemsAdapter(itemsList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<MaterialButton>(R.id.btnScan).setOnClickListener {
            captureAndScan()
        }

        selectFriendsCard.setOnClickListener {
            val intent = Intent(this, FriendsListActivity::class.java)
            selectFriendLauncher.launch(intent)
        }

        // ✅ SAVE WITH FULL VALIDATION
        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {

            val title = etExpenseTitle.text.toString().trim()
            val totalAmount = etTotalAmount.text.toString().toDoubleOrNull() ?: 0.0

            when {
                !isReceiptScanned -> {
                    Toast.makeText(this, "Please scan the receipt first", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                title.isEmpty() -> {
                    Toast.makeText(this, "Please enter expense title", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                totalAmount <= 0 -> {
                    Toast.makeText(this, "Enter a valid total amount", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                selectedFriends.isEmpty() -> {
                    Toast.makeText(this, "Select at least one friend", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            val participants = selectedFriends.size + 1
            val splitAmount = totalAmount / participants

            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            val expenseId = db.insertExpense(
                title = title,
                category = "Receipt",
                amount = totalAmount,
                userShare = splitAmount,
                date = date,
                userEmail = loggedInEmail
            ).toInt()

            if (expenseId == -1) {
                Toast.makeText(this, "Failed to save expense", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            selectedFriends.forEach {
                db.linkFriendToExpense(expenseId, it.id)
            }

            val friendIds = ArrayList<Int>()
            val friendNames = ArrayList<String>()
            val friendEmails = ArrayList<String>()
            val friendPhones = ArrayList<String>()

            selectedFriends.forEach {
                friendIds.add(it.id)
                friendNames.add(it.name)
                friendEmails.add(it.email)
                friendPhones.add(it.phone)
            }

            val intent = Intent(this, SplitCalculation::class.java)
            intent.putExtra("expense_id", expenseId)
            intent.putExtra("expense_title", title)
            intent.putExtra("expense_amount", totalAmount)
            intent.putExtra("loggedInEmail", loggedInEmail)

            intent.putIntegerArrayListExtra("friend_ids", friendIds)
            intent.putStringArrayListExtra("friend_names", friendNames)
            intent.putStringArrayListExtra("friend_emails", friendEmails)
            intent.putStringArrayListExtra("friend_phones", friendPhones)

            startActivity(intent)
            finish()
        }
    }

    private fun addFriendToUI(friend: FriendModel) {
        val tv = TextView(this)
        tv.text = "• ${friend.name}"
        tv.textSize = 16f
        tv.setPadding(12, 12, 12, 12)
        layoutSelectedFriends.addView(tv)
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build()
            preview.setSurfaceProvider(previewView.surfaceProvider)

            imageCapture = ImageCapture.Builder().build()

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageCapture
            )
        }, ContextCompat.getMainExecutor(this))
    }

    private fun captureAndScan() {
        imageCapture.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    OcrProcessor.processImage(image) { text ->
                        val result = ReceiptParser.parse(text)

                        runOnUiThread {
                            itemsList.clear()
                            itemsList.addAll(result.items)
                            adapter.notifyDataSetChanged()
                            isReceiptScanned = true // ✅ MARK SCANNED
                        }
                    }
                }
            }
        )
    }
}
