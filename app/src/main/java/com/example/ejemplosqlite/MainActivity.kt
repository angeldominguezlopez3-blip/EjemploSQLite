package com.example.ejemplosqlite

import android.content.ContentValues
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.EditText
import android.database.sqlite.SQLiteDatabase
import android.database.Cursor

class MainActivity : AppCompatActivity() {

    lateinit var edt1: EditText
    lateinit var edt2: EditText
    lateinit var btn1: Button
    var adminSQLite: AdminSQLite? = null
    var conector: SQLiteDatabase? = null
    var datos: ContentValues? = null
    var fila: Cursor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        edt1 = findViewById(R.id.editText1)
        edt2 = findViewById(R.id.editText2)
        btn1 = findViewById(R.id.buton1)

        btn1.setOnClickListener {
            adminSQLite = AdminSQLite(this@MainActivity, "Escuela",  1)
            conector = adminSQLite?.writableDatabase

            datos = ContentValues()
            datos?.put("matricula", edt1.text.toString())
            datos?.put("nombre", edt2.text.toString())

            conector?.insert("alumnos", null, datos)
            conector?.close()
        }
    }
}