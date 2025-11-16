package com.example.notasapp

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.notasapp.ui.theme.NotasAppTheme // (Asegúrate de que este 'import' sea correcto)
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val WEB_CLIENT_ID = "746565707932-totilt5atvols36ujdhh8kic7vtr5cqr.apps.googleusercontent.com"

    private lateinit var googleSignInClient: GoogleSignInClient
    private val auth: FirebaseAuth by lazy { Firebase.auth }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 2. Configura las opciones de Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(WEB_CLIENT_ID) // Pasa el ID que copiaste
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        setContent {
            NotasAppTheme {
                // 3. El estado 'currentUser' decide qué pantalla mostrar
                var currentUser by remember { mutableStateOf(auth.currentUser) }

                if (currentUser == null) {
                    // Si NO hay usuario, muestra la pantalla de Login
                    LoginScreen(
                        onGoogleSignInClicked = {
                            // Lanza el pop-up de Google
                            googleSignInLauncher.launch(googleSignInClient.signInIntent)
                        }
                    )
                } else {
                    // Si SÍ hay usuario, muestra la app principal
                    NotesApp(
                        currentUser = currentUser!!,
                        onSignOut = {
                            auth.signOut() // Cierra sesión en Firebase
                            googleSignInClient.signOut() // Cierra sesión en Google
                            currentUser = null // Actualiza el estado para volver al Login
                        }
                    )
                }
            }
        }
    }

    // 4. Este "Launcher" espera el resultado del pop-up de Google
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            Log.d("MainActivity", "Google Sign-In exitoso. ID: ${account.id}")
            // 5. Envía el token de Google a Firebase para autenticar
            firebaseAuthWithGoogle(account.idToken!!)
        } catch (e: ApiException) {
            Log.w("MainActivity", "Google Sign-In falló", e)
        }
    }

    // 6. Esta función autentica al usuario en FIREBASE
    private fun firebaseAuthWithGoogle(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d("MainActivity", "Firebase Auth exitoso.")
                    // ¡Éxito! El setContent de arriba se re-ejecutará
                    // y mostrará la app principal.
                    Toast.makeText(this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()
                } else {
                    Log.w("MainActivity", "Firebase Auth falló", task.exception)
                    Toast.makeText(this, "Error al iniciar sesión", Toast.LENGTH_SHORT).show()
                }
            }
    }
}


// --- PANTALLA DE LOGIN (COMPOSABLE) ---

@Composable
fun LoginScreen(onGoogleSignInClicked: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("¡Bienvenido a NotasApp!", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onGoogleSignInClicked) {
                Text("Iniciar sesión con Google")
            }
        }
    }
}



@Composable
fun NotesApp(currentUser: FirebaseUser, onSignOut: () -> Unit) {
    // Aquí es donde iría tu ViewModel y tu UI de notas

    // (Consigue el ViewModel)
    // val viewModel: NoteViewModel = viewModel(
    //     factory = NoteViewModelFactory((LocalContext.current.applicationContext as NoteApplication).repository)
    // )
    // val notes by viewModel.filteredNotes.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("¡Bienvenido, ${currentUser.displayName}!")
            Text("Email: ${currentUser.email}")
            Spacer(modifier = Modifier.height(32.dp))

            // Aquí iría tu lista de notas (LazyColumn, etc.)
            Text("...aquí va tu lista de notas...")

            Spacer(modifier = Modifier.weight(1f)) // Empuja el botón al fondo
            Button(onClick = onSignOut) {
                Text("Cerrar Sesión")
            }
        }
    }
}