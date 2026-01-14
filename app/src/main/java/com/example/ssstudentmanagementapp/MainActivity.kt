package com.example.ssstudentmanagementapp


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: StudentAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etCourse: EditText
    private lateinit var etAge: EditText
    private lateinit var btnAdd: Button

    private var editingStudent: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etCourse = findViewById(R.id.etCourse)
        etAge = findViewById(R.id.etAge)
        btnAdd = findViewById(R.id.btnAdd)
        recyclerView = findViewById(R.id.recyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = StudentAdapter(
            students = emptyList(),
            onEdit = { student -> editStudent(student) },
            onDelete = { student -> deleteStudent(student) }
        )
        recyclerView.adapter = adapter

        btnAdd.setOnClickListener { addOrUpdateStudent() }

        loadStudents()
    }

    private fun addOrUpdateStudent() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val course = etCourse.text.toString().trim()
        val ageStr = etAge.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || course.isEmpty() || ageStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val age = ageStr.toIntOrNull()
        if (age == null || age <= 0) {
            Toast.makeText(this, "Please enter a valid age", Toast.LENGTH_SHORT).show()
            return
        }

        if (editingStudent != null) {
            val student = Student(editingStudent!!.id, name, email, course, age)
            val result = dbHelper.updateStudent(student)
            if (result > 0) {
                Toast.makeText(this, "Student updated successfully", Toast.LENGTH_SHORT).show()
                editingStudent = null
                btnAdd.text = "Add Student"
            } else {
                Toast.makeText(this, "Failed to update student", Toast.LENGTH_SHORT).show()
            }
        } else {
            val student = Student(name = name, email = email, course = course, age = age)
            val result = dbHelper.addStudent(student)
            if (result > 0) {
                Toast.makeText(this, "Student added successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Failed to add student", Toast.LENGTH_SHORT).show()
            }
        }

        clearFields()
        loadStudents()
    }

    private fun editStudent(student: Student) {
        editingStudent = student
        etName.setText(student.name)
        etEmail.setText(student.email)
        etCourse.setText(student.course)
        etAge.setText(student.age.toString())
        btnAdd.text = "Update Student"
    }

    private fun deleteStudent(student: Student) {
        AlertDialog.Builder(this)
            .setTitle("Delete Student")
            .setMessage("Are you sure you want to delete ${student.name}?")
            .setPositiveButton("Yes") { _, _ ->
                val result = dbHelper.deleteStudent(student.id)
                if (result > 0) {
                    Toast.makeText(this, "Student deleted successfully", Toast.LENGTH_SHORT).show()
                    loadStudents()
                } else {
                    Toast.makeText(this, "Failed to delete student", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun loadStudents() {
        val students = dbHelper.getAllStudents()
        adapter.updateData(students)
    }

    private fun clearFields() {
        etName.setText("")
        etEmail.setText("")
        etCourse.setText("")
        etAge.setText("")
        etName.requestFocus()
    }
}