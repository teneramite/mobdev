package ru.teneramite.contactsapp

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.database.getStringOrNull
import ru.teneramite.contactsapp.ui.theme.ContactsAppTheme
import androidx.compose.ui.res.stringResource


data class Contact(
    val name: String?,
    val phoneNumber: String?,
    val email: String?
)

class MainActivity : ComponentActivity() {

    private var hasContactsPermission by mutableStateOf(false)

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            hasContactsPermission = isGranted
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        hasContactsPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        enableEdgeToEdge()

        setContent {
            ContactsAppTheme {
                ContactsScreen(
                    hasPermission = hasContactsPermission,
                    onRequestPermissionClick = {
                        requestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    }
                )
            }
        }
    }
}

@Composable
fun ContactsScreen(
    hasPermission: Boolean,
    onRequestPermissionClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedContact by remember { mutableStateOf<Contact?>(null) }

    val contacts = remember(hasPermission) {
        if (hasPermission) {
            context.fetchAllContacts()
        } else {
            emptyList()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (!hasPermission) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(stringResource(R.string.no_contacts_permission))

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = onRequestPermissionClick) {
                        Text(stringResource(R.string.request_permission))
                    }
                }
            } else {
                Column {
                    Text(stringResource(R.string.contacts_list))

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn {
                        items(contacts) { contact ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .clickable {
                                        selectedContact = contact
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(contact.name ?: stringResource(R.string.no_name))
                                }
                            }
                        }
                    }
                }

                selectedContact?.let { contact ->
                    Card(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("Имя: ${contact.name ?: "Нет имени"}")
                            Text("${stringResource(R.string.phone_label)}: ${contact.phoneNumber ?: stringResource(R.string.no_phone)}")
                            Text("${stringResource(R.string.email_label)}: ${stringResource(R.string.no_email)}")

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(onClick = { selectedContact = null }) {
                                Text(stringResource(R.string.close))
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("Range")
fun Context.fetchAllContacts(): List<Contact> {
    contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        null,
        null,
        null,
        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
    ).use { cursor: Cursor? ->
        if (cursor == null) return emptyList()

        return buildList {
            while (cursor.moveToNext()) {
                val name = cursor.getStringOrNull(
                    cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                )

                val phoneNumber = cursor.getStringOrNull(
                    cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                )

                add(
                    Contact(
                        name = name,
                        phoneNumber = phoneNumber,
                        email = null
                    )
                )
            }
        }
    }
}