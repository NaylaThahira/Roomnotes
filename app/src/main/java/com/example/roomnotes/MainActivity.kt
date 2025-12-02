package com.example.roomnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.roomnotes.data.AppDatabase
import com.example.roomnotes.data.Note
import com.example.roomnotes.di.NoteViewModelFactory
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.example.roomnotes.data.repository.NoteRepository
import com.example.roomnotes.di.NoteViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.roomnotes.ui.theme.RoomnotesTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = NoteRepository(db.noteDao())
        val factory = NoteViewModelFactory(repo)

        setContent {
            RoomnotesTheme {
                val vm: NoteViewModel = viewModel(factory = factory)
                Surface(modifier = Modifier.fillMaxSize()) {
                    NoteScreen(vm)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------

@Composable
fun NoteScreen(vm: NoteViewModel) {
    val notes by vm.notes.collectAsState()
    var title by rememberSaveable { mutableStateOf("") }
    var desc by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = if (editingId == null) "Tambah Note" else "Edit Note",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = desc,
            onValueChange = { desc = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth().height(100.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )

        Spacer(modifier = Modifier.height(8.dp))


        Row(modifier = Modifier.fillMaxWidth()) {

            Button(
                onClick = {
                    if (editingId == null) {
                        vm.insert(title, desc)
                    } else {
                        vm.update(editingId!!, title, desc)
                        editingId = null // Reset mode edit
                    }
                    title = ""
                    desc = ""
                }
            ) {
                Text(if (editingId == null) "Save" else "Update")
            }


            if (editingId != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        editingId = null
                        title = ""
                        desc = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                ) {
                    Text("Cancel", color = Color.Black)
                }
            }
        }


        Divider(modifier = Modifier.padding(vertical = 12.dp))

        Text(
            text = "List Notes",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (notes.isEmpty()) {
            Text(text = "Belum ada data")
        } else {
            LazyColumn {
                items(notes) { note ->
                    NoteItem(
                        note = note,
                        onClick = {
                            // Masuk mode edit
                            editingId = note.id
                            title = note.title
                            desc = note.description
                        },
                        onDelete = { vm.delete(note) }
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------

@Composable
fun NoteItem(
    note: Note,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = note.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Tombol Delete
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red
                )
            }
        }
    }
}