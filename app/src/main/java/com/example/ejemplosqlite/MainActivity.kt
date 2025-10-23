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
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import android.content.Context

class MainActivity : AppCompatActivity() {

    lateinit var edt1: EditText
    lateinit var edt2: EditText
    lateinit var btn1: Button
    lateinit var btn2: Button
    lateinit var btn3: Button
    lateinit var btn4: Button
    lateinit var btn5: Button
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
        btn2 = findViewById(R.id.buton2)
        btn3 = findViewById(R.id.buton3)
        btn4 = findViewById(R.id.buton4)
        btn5 = findViewById(R.id.buton5)

        // Botón INSERTAR
        btn1.setOnClickListener {
            if (edt1.text.toString().isEmpty() || edt2.text.toString().isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            adminSQLite = AdminSQLite(this@MainActivity, "Escuela", 1)
            conector = adminSQLite?.writableDatabase

            datos = ContentValues()
            datos?.put("matricula", edt1.text.toString())
            datos?.put("nombre", edt2.text.toString())

            val resultado = conector?.insert("alumnos", null, datos)
            conector?.close()

            if (resultado != -1L) {
                Toast.makeText(this, "Alumno insertado correctamente", Toast.LENGTH_SHORT).show()
                edt1.setText("")
                edt2.setText("")
            } else {
                Toast.makeText(this, "Error al insertar", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón LISTAR
        btn2.setOnClickListener {
            listarAlumnos()
        }

        // Botón CONSULTAR
        btn5.setOnClickListener {
            if (edt1.text.toString().isEmpty()) {
                Toast.makeText(this, "Ingresa la matrícula a consultar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = consultarDatos(
                this@MainActivity,
                "Escuela",
                1,
                "SELECT * FROM alumnos WHERE matricula = '${edt1.text.toString()}'"
            )

            if (data != null && data.moveToFirst()) {
                edt2.setText(data.getString(1))
                Toast.makeText(this, "Alumno encontrado", Toast.LENGTH_SHORT).show()
                data.close()
            } else {
                edt2.setText("")
                Toast.makeText(this, "No se encontró la matrícula", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón ELIMINAR
        btn3.setOnClickListener {
            if (edt1.text.toString().isEmpty()) {
                Toast.makeText(this, "Ingresa la matrícula a eliminar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            adminSQLite = AdminSQLite(this@MainActivity, "Escuela", 1)
            conector = adminSQLite?.writableDatabase

            val cantidad = conector?.delete("alumnos", "matricula=?", arrayOf(edt1.text.toString()))
            conector?.close()

            if (cantidad != null && cantidad > 0) {
                Toast.makeText(this, "Alumno eliminado correctamente", Toast.LENGTH_SHORT).show()
                edt1.setText("")
                edt2.setText("")
            } else {
                Toast.makeText(this, "No se encontró la matrícula", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón ACTUALIZAR
        btn4.setOnClickListener {
            if (edt1.text.toString().isEmpty() || edt2.text.toString().isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            adminSQLite = AdminSQLite(this@MainActivity, "Escuela", 1)
            conector = adminSQLite?.writableDatabase

            datos = ContentValues()
            datos?.put("nombre", edt2.text.toString())

            val cantidad = conector?.update("alumnos", datos, "matricula=?", arrayOf(edt1.text.toString()))
            conector?.close()

            if (cantidad != null && cantidad > 0) {
                Toast.makeText(this, "Alumno actualizado correctamente", Toast.LENGTH_SHORT).show()
                edt1.setText("")
                edt2.setText("")
            } else {
                Toast.makeText(this, "No se encontró la matrícula", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun listarAlumnos() {
        adminSQLite = AdminSQLite(this@MainActivity, "Escuela", 1)
        conector = adminSQLite?.readableDatabase

        fila = conector?.rawQuery("SELECT * FROM alumnos", null)

        if (fila != null && fila!!.moveToFirst()) {
            var lista = ""
            var contador = 1
            do {
                val matricula = fila!!.getString(0)
                val nombre = fila!!.getString(1)
                lista += "$contador. Matrícula: $matricula\n    Nombre: $nombre\n\n"
                contador++
            } while (fila!!.moveToNext())

            // Crear y mostrar el AlertDialog
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Lista de Alumnos")
            builder.setMessage(lista)
            builder.setPositiveButton("Cerrar") { dialog, _ ->
                dialog.dismiss()
            }
            val dialog = builder.create()
            dialog.show()
        } else {
            // Mostrar AlertDialog cuando no hay registros
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Lista de Alumnos")
            builder.setMessage("No hay alumnos registrados aún.\n\nAgrega el primer alumno usando el botón INSERTAR.")
            builder.setPositiveButton("Cerrar") { dialog, _ ->
                dialog.dismiss()
            }
            val dialog = builder.create()
            dialog.show()
        }

        fila?.close()
        conector?.close()
    }

    private fun consultarDatos(contexto: Context, bd: String, version: Int, query: String): Cursor? {
        adminSQLite = AdminSQLite(contexto, bd, version)
        conector = adminSQLite?.readableDatabase
        fila = conector?.rawQuery(query, null)
        return fila
    }
}