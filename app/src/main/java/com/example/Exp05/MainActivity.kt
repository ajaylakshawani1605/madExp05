package com.example.Exp05   // ← change to your actual package name

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // ─── SharedPreferences setup ───────────────────────────────────────────
    private lateinit var sharedPrefs: SharedPreferences
    private val PREFS_NAME = "MyAppPrefs"   // name of the XML file on device

    // Key constants — avoids typos across all tasks
    companion object {
        const val KEY_USERNAME   = "username"
        const val KEY_AGE        = "age"
        const val KEY_IS_LOGGED  = "isLoggedIn"
        const val KEY_NAME       = "name"
    }

    // ─── UI references ──────────────────────────────────────────────────────
    private lateinit var etUsername:      EditText
    private lateinit var etAge:           EditText
    private lateinit var switchLoggedIn:  Switch
    private lateinit var tvOutput:        TextView

    // ─── onCreate ───────────────────────────────────────────────────────────
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialise SharedPreferences — MODE_PRIVATE means only this app can read it
        sharedPrefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Bind views
        etUsername     = findViewById(R.id.etUsername)
        etAge          = findViewById(R.id.etAge)
        switchLoggedIn = findViewById(R.id.switchLoggedIn)
        tvOutput       = findViewById(R.id.tvOutput)

        // Wire up each button to its task
        findViewById<Button>(R.id.btnStore)      .setOnClickListener { task1_storeUsername() }
        findViewById<Button>(R.id.btnRetrieve)   .setOnClickListener { task2_retrieveData() }
        findViewById<Button>(R.id.btnUpdate)     .setOnClickListener { task3_updateData() }
        findViewById<Button>(R.id.btnDelete)     .setOnClickListener { task4_deleteKey() }
        findViewById<Button>(R.id.btnClearAll)   .setOnClickListener { task5_clearAll() }
        findViewById<Button>(R.id.btnMultiType)  .setOnClickListener { task6_storeMultipleTypes() }
        findViewById<Button>(R.id.btnCheckExists).setOnClickListener { task7_checkKeyExists() }
        findViewById<Button>(R.id.btnDefaultVal) .setOnClickListener { task8_defaultValue() }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TASK 1 — Store simple data (save a username)
    // ═══════════════════════════════════════════════════════════════════════
    private fun task1_storeUsername() {
        val username = etUsername.text.toString().trim()

        if (username.isEmpty()) {
            showOutput("Task 1 ❌\nPlease enter a username first.")
            return
        }

        // Get the Editor, put the String, and apply (async write)
        val editor: SharedPreferences.Editor = sharedPrefs.edit()
        editor.putString(KEY_USERNAME, username)
        editor.apply()   // apply() is async (preferred); commit() is synchronous

        showOutput("Task 1 ✅ — Store Username\n" +
                "──────────────────────\n" +
                "Key    : \"$KEY_USERNAME\"\n" +
                "Value  : \"$username\"\n" +
                "Method : editor.putString() → apply()\n" +
                "Status : Saved successfully!")
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TASK 2 — Retrieve stored data and display on screen
    // ═══════════════════════════════════════════════════════════════════════
    private fun task2_retrieveData() {
        // getString(key, defaultValue) — returns default if key not found
        val username = sharedPrefs.getString(KEY_USERNAME, null)

        if (username == null) {
            showOutput("Task 2 ❌ — Retrieve\n" +
                    "No username found. Run Task 1 first.")
        } else {
            showOutput("Task 2 ✅ — Retrieve & Display\n" +
                    "──────────────────────\n" +
                    "Key retrieved  : \"$KEY_USERNAME\"\n" +
                    "Value on screen: \"$username\"\n" +
                    "Method         : sharedPrefs.getString()")
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TASK 3 — Update existing data (overwrite the username)
    // ═══════════════════════════════════════════════════════════════════════
    private fun task3_updateData() {
        val oldValue  = sharedPrefs.getString(KEY_USERNAME, "N/A")
        val newValue  = etUsername.text.toString().trim()

        if (newValue.isEmpty()) {
            showOutput("Task 3 ❌\nEnter a new username to update.")
            return
        }

        // putString on the same key OVERWRITES the old value
        sharedPrefs.edit()
            .putString(KEY_USERNAME, newValue)
            .apply()

        showOutput("Task 3 ✅ — Update Data\n" +
                "──────────────────────\n" +
                "Old Value : \"$oldValue\"\n" +
                "New Value : \"$newValue\"\n" +
                "Note      : putString() on same key overwrites it")
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TASK 4 — Delete specific data (remove one key)
    // ═══════════════════════════════════════════════════════════════════════
    private fun task4_deleteKey() {
        val beforeDelete = sharedPrefs.getString(KEY_USERNAME, null)

        sharedPrefs.edit()
            .remove(KEY_USERNAME)   // removes only this key
            .apply()

        val afterDelete = sharedPrefs.getString(KEY_USERNAME, null)

        showOutput("Task 4 ✅ — Delete Key\n" +
                "──────────────────────\n" +
                "Key deleted    : \"$KEY_USERNAME\"\n" +
                "Value before   : \"$beforeDelete\"\n" +
                "Value after    : $afterDelete (null = deleted)\n" +
                "Method         : editor.remove(key) → apply()")
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TASK 5 — Clear all data
    // ═══════════════════════════════════════════════════════════════════════
    private fun task5_clearAll() {
        val allDataBefore = sharedPrefs.all  // snapshot of everything before clear

        sharedPrefs.edit()
            .clear()   // removes EVERY key-value pair
            .apply()

        val allDataAfter = sharedPrefs.all

        showOutput("Task 5 ✅ — Clear All Data\n" +
                "──────────────────────\n" +
                "Data before clear : $allDataBefore\n" +
                "Data after clear  : $allDataAfter\n" +
                "Method            : editor.clear() → apply()\n" +
                "Status            : All keys wiped!")
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TASK 6 — Store multiple data types (String, Int, Boolean)
    // ═══════════════════════════════════════════════════════════════════════
    private fun task6_storeMultipleTypes() {
        val name      = etUsername.text.toString().trim().ifEmpty { "Alice" }
        val age       = etAge.text.toString().trim().toIntOrNull() ?: 21
        val isLogged  = switchLoggedIn.isChecked

        sharedPrefs.edit()
            .putString (KEY_NAME,      name)      // String
            .putInt    (KEY_AGE,       age)        // Integer
            .putBoolean(KEY_IS_LOGGED, isLogged)   // Boolean
            .apply()

        showOutput("Task 6 ✅ — Store Multiple Types\n" +
                "──────────────────────\n" +
                "putString  → name      : \"$name\"\n" +
                "putInt     → age       : $age\n" +
                "putBoolean → isLoggedIn: $isLogged\n" +
                "Status     : All 3 types saved!")
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TASK 7 — Check if a key exists
    // ═══════════════════════════════════════════════════════════════════════
    private fun task7_checkKeyExists() {
        val usernameExists  = sharedPrefs.contains(KEY_USERNAME)
        val nameExists      = sharedPrefs.contains(KEY_NAME)
        val ageExists       = sharedPrefs.contains(KEY_AGE)
        val loggedInExists  = sharedPrefs.contains(KEY_IS_LOGGED)

        showOutput("Task 7 ✅ — Check If Key Exists\n" +
                "──────────────────────\n" +
                "contains(\"$KEY_USERNAME\")   → $usernameExists\n" +
                "contains(\"$KEY_NAME\")       → $nameExists\n" +
                "contains(\"$KEY_AGE\")        → $ageExists\n" +
                "contains(\"$KEY_IS_LOGGED\") → $loggedInExists\n" +
                "Method : sharedPrefs.contains(key)")
    }

    // ═══════════════════════════════════════════════════════════════════════
    // TASK 8 — Use default values (retrieve with fallback)
    // ═══════════════════════════════════════════════════════════════════════
    private fun task8_defaultValue() {
        // If the key doesn't exist, the second argument is returned as default
        val username    = sharedPrefs.getString (KEY_USERNAME,   "Guest_User")
        val age         = sharedPrefs.getInt    (KEY_AGE,        0)
        val isLoggedIn  = sharedPrefs.getBoolean(KEY_IS_LOGGED,  false)
        val name        = sharedPrefs.getString (KEY_NAME,       "Unknown")

        showOutput("Task 8 ✅ — Default Values\n" +
                "──────────────────────\n" +
                "getString (\"$KEY_USERNAME\",  \"Guest_User\") → \"$username\"\n" +
                "getString (\"$KEY_NAME\",      \"Unknown\"   ) → \"$name\"\n" +
                "getInt    (\"$KEY_AGE\",       0           ) → $age\n" +
                "getBoolean(\"$KEY_IS_LOGGED\", false       ) → $isLoggedIn\n\n" +
                "Note: If key is missing, the default (2nd arg) is returned.")
    }

    // ─── Helper: display text in the output TextView ────────────────────────
    private fun showOutput(message: String) {
        tvOutput.text = message
    }
}