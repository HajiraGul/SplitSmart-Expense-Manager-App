package com.example.splitsmart

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class UserDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "SplitSmart.db", null, 7) {   // VERSION 7 ⭐

    override fun onCreate(db: SQLiteDatabase?) {

        // --------------------- USERS TABLE ---------------------
        db?.execSQL(
            "CREATE TABLE users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT," +
                    "email TEXT UNIQUE," +
                    "password TEXT)"
        )

        // --------------------- FRIENDS TABLE ---------------------
        db?.execSQL(
            "CREATE TABLE friends (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT," +
                    "phone TEXT," +
                    "email TEXT UNIQUE)"
        )

        // --------------------- EXPENSE TABLE ---------------------
        db?.execSQL(
            "CREATE TABLE expenses (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT," +
                    "category TEXT," +
                    "amount REAL," +
                    "user_share REAL," +     // ⭐ NEW COLUMN
                    "date TEXT," +
                    "user_email TEXT)"
        )

        // ------------------ EXPENSE-FRIEND LINK TABLE ------------------
        db?.execSQL(
            "CREATE TABLE expense_friends (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "expense_id INTEGER," +
                    "friend_id INTEGER," +
                    "status TEXT DEFAULT 'Pending'," +
                    "FOREIGN KEY(expense_id) REFERENCES expenses(id)," +
                    "FOREIGN KEY(friend_id) REFERENCES friends(id))"
        )

        // --------------------- MONTHLY BUDGET TABLE ---------------------
        db?.execSQL(
            "CREATE TABLE monthly_budget (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_email TEXT," +
                    "month TEXT," +
                    "amount REAL," +
                    "UNIQUE(user_email, month))"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {

        if (oldVersion < 5) {
            db?.execSQL("ALTER TABLE expenses ADD COLUMN category TEXT")
        }

        if (oldVersion < 6) {
            db?.execSQL("ALTER TABLE expenses ADD COLUMN user_email TEXT")
        }

        // ⭐ ADD NEW COLUMN IN VERSION 7
        if (oldVersion < 7) {
            db?.execSQL("ALTER TABLE expenses ADD COLUMN user_share REAL DEFAULT 0")
        }
    }

    // -------------------------------------------------------
    //  CHECK IF EMAIL EXISTS
    // -------------------------------------------------------
    fun checkEmail(email: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id FROM users WHERE email = ?",
            arrayOf(email)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    // -------------------------------------------------------
    //  CHECK USER LOGIN
    // -------------------------------------------------------
    fun checkUser(email: String, password: String): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT id FROM users WHERE email = ? AND password = ?",
            arrayOf(email, password)
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        return exists
    }

    // -------------------------------------------------------
    //  ADD USER
    // -------------------------------------------------------
    fun addUser(name: String, email: String, password: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", name)
            put("email", email)
            put("password", password)
        }
        return db.insert("users", null, values) != -1L
    }

    // -------------------------------------------------------
    //  UPDATE PASSWORD
    // -------------------------------------------------------
    fun updatePassword(email: String, newPassword: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("password", newPassword)
        }
        return db.update("users", values, "email = ?", arrayOf(email)) > 0
    }

    // -------------------------------------------------------
    //  USER MODEL FETCH
    // -------------------------------------------------------
    fun getUserByEmail(email: String): UserModel? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM users WHERE email = ?",
            arrayOf(email)
        )

        if (!cursor.moveToFirst()) {
            cursor.close()
            return null
        }

        val user = UserModel(
            id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
            name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
            email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
            password = cursor.getString(cursor.getColumnIndexOrThrow("password"))
        )

        cursor.close()
        return user
    }

    fun updateUser(email: String, newName: String, newPassword: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", newName)
            put("password", newPassword)
        }
        return db.update("users", values, "email = ?", arrayOf(email)) > 0
    }

    // -------------------------------------------------------
    //  ADD FRIEND
    // -------------------------------------------------------
    fun addFriend(name: String, phone: String, email: String): Boolean {
        val db = writableDatabase

        val cursor = db.rawQuery(
            "SELECT id FROM friends WHERE email = ?",
            arrayOf(email)
        )

        if (cursor.moveToFirst()) {
            cursor.close()
            return false
        }
        cursor.close()

        val values = ContentValues().apply {
            put("name", name)
            put("phone", phone)
            put("email", email)
        }

        return db.insert("friends", null, values) != -1L
    }

    // -------------------------------------------------------
    //  GET TOTAL SPENT (ONLY USER SHARE)
    // -------------------------------------------------------
    fun getUserTotalSpent(userEmail: String): Double {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT SUM(user_share) FROM expenses WHERE user_email = ?",
            arrayOf(userEmail)
        )

        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }

        cursor.close()
        return total
    }

    fun getAllFriends(): List<FriendModel> {
        val list = mutableListOf<FriendModel>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT id, name, phone, email FROM friends", null)

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    FriendModel(
                        id = cursor.getInt(0),
                        name = cursor.getString(1),
                        phone = cursor.getString(2),
                        email = cursor.getString(3)
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    // -------------------------------------------------------
    //  ADD EXPENSE WITH USER SHARE
    // -------------------------------------------------------
    fun insertExpense(
        title: String,
        category: String,
        amount: Double,
        userShare: Double,     // ⭐ ADDED
        date: String,
        userEmail: String
    ): Long {

        val db = writableDatabase
        val cv = ContentValues()

        cv.put("title", title)
        cv.put("category", category)
        cv.put("amount", amount)
        cv.put("user_share", userShare)   // ⭐ STORE USER SHARE
        cv.put("date", date)
        cv.put("user_email", userEmail)

        return db.insert("expenses", null, cv)
    }

    // -------------------------------------------------------
    //  LINK FRIEND TO EXPENSE
    // -------------------------------------------------------
    fun linkFriendToExpenseWithStatus(expenseId: Int, friendId: Int, status: String): Long {
        val db = writableDatabase
        val cv = ContentValues()

        cv.put("expense_id", expenseId)
        cv.put("friend_id", friendId)
        cv.put("status", status)

        return db.insert("expense_friends", null, cv)
    }

    fun linkFriendToExpense(expenseId: Int, friendId: Int): Long {
        return linkFriendToExpenseWithStatus(expenseId, friendId, "Pending")
    }

    fun updateParticipantStatus(expenseId: Int, friendId: Int, status: String): Boolean {
        val db = writableDatabase

        val values = ContentValues()
        values.put("status", status)

        return db.update(
            "expense_friends",
            values,
            "expense_id = ? AND friend_id = ?",
            arrayOf(expenseId.toString(), friendId.toString())
        ) > 0
    }

    fun getFriendsForExpense(expenseId: Int): List<FriendModel> {
        val list = mutableListOf<FriendModel>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT friends.id, friends.name, friends.phone, friends.email " +
                    "FROM friends INNER JOIN expense_friends " +
                    "ON friends.id = expense_friends.friend_id " +
                    "WHERE expense_friends.expense_id = ?",
            arrayOf(expenseId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    FriendModel(
                        id = cursor.getInt(0),
                        name = cursor.getString(1),
                        phone = cursor.getString(2),
                        email = cursor.getString(3)
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }

    // -------------------------------------------------------
    //  MONTHLY BUDGET FUNCTIONS
    // -------------------------------------------------------
    fun saveMonthlyBudget(email: String, month: String, amount: Double): Boolean {
        val db = writableDatabase

        val values = ContentValues().apply {
            put("user_email", email)
            put("month", month)
            put("amount", amount)
        }

        val updated = db.update(
            "monthly_budget",
            values,
            "user_email = ? AND month = ?",
            arrayOf(email, month)
        )

        return if (updated > 0) true
        else db.insert("monthly_budget", null, values) > 0
    }

    fun getLatestMonthBudget(email: String): Double {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT amount FROM monthly_budget WHERE user_email = ? ORDER BY id DESC LIMIT 1",
            arrayOf(email)
        )

        var budget = 0.0
        if (cursor.moveToFirst())
            budget = cursor.getDouble(0)

        cursor.close()
        return budget
    }

    fun getLastFourMonthsAverage(email: String): Double {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT amount FROM monthly_budget WHERE user_email = ? ORDER BY id DESC LIMIT 4",
            arrayOf(email)
        )

        var sum = 0.0
        var count = 0

        if (cursor.moveToFirst()) {
            do {
                sum += cursor.getDouble(0)
                count++
            } while (cursor.moveToNext())
        }

        cursor.close()

        return if (count > 0) sum / count else 0.0
    }

    fun getMonthlyBudget(email: String, month: String): Double {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT amount FROM monthly_budget WHERE user_email = ? AND month = ? LIMIT 1",
            arrayOf(email, month)
        )

        var amount = 0.0
        if (cursor.moveToFirst())
            amount = cursor.getDouble(0)

        cursor.close()
        return amount
    }

    // -------------------------------------------------------
    //  GET RECENT EXPENSES
    // -------------------------------------------------------
    fun getRecentExpenses(userEmail: String, limit: Int = 5): List<ExpenseModel> {
        val list = mutableListOf<ExpenseModel>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT id, title, category, user_share, amount FROM expenses WHERE user_email = ? ORDER BY id DESC LIMIT ?",
            arrayOf(userEmail, limit.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(
                    ExpenseModel(
                        id = cursor.getInt(0),
                        title = cursor.getString(1),
                        category = cursor.getString(2),
                        amount = cursor.getDouble(4),      // total amount
                        userShare = cursor.getDouble(3)    // personal share
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }


    fun getAllBudgets(email: String): List<Pair<String, Double>> {
        val list = mutableListOf<Pair<String, Double>>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT month, amount FROM monthly_budget WHERE user_email = ? ORDER BY id ASC",
            arrayOf(email)
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(Pair(cursor.getString(0), cursor.getDouble(1)))
            } while (cursor.moveToNext())
        }

        cursor.close()
        return list
    }
}


// ------------------ DATA MODELS ------------------------

data class UserModel(
    val id: Int,
    val name: String,
    val email: String,
    val password: String
)

data class FriendModel(
    val id: Int,
    val name: String,
    val phone: String,
    val email: String
)

data class ExpenseModel(
    val id: Int,
    val title: String,
    val category: String,
    val amount: Double ,
    val userShare: Double, // now contains user_share
)
