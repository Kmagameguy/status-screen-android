package com.kgameguy.statusscreen.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kgameguy.statusscreen.R
import com.kgameguy.statusscreen.ui.common.SquishButton
import com.kgameguy.statusscreen.ui.sync.SyncNotice
import com.kgameguy.statusscreen.ui.sync.text

@Composable
fun LoginScreen(vm: SessionViewModel, syncNotice: SyncNotice?) {
    val state by vm.state.collectAsStateWithLifecycle()

    var server by rememberSaveable { mutableStateOf(vm.savedServer()) }
    var email by rememberSaveable { mutableStateOf(vm.savedEmail()) }
    val passwordState = remember { TextFieldState() }

    val failure = state.error
    val problem = failure?.text() ?: syncNotice?.text()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.login_subtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value           = server,
                onValueChange   = { typed -> server = typed },
                modifier        = Modifier.fillMaxWidth(),
                singleLine      = true,
                label           = { Text(stringResource(R.string.login_server)) },
                placeholder     = { Text(stringResource(R.string.login_server_hint)) },
                supportingText  = { Text(stringResource(R.string.login_server_help)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value           = email,
                onValueChange   = { typed -> email = typed },
                modifier        = Modifier.fillMaxWidth(),
                singleLine      = true,
                label           = { Text(stringResource(R.string.login_email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedSecureTextField(
                state = passwordState,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.login_password)) },
                textObfuscationMode = TextObfuscationMode.Hidden,
            )

            if (problem != null) {
                Spacer(Modifier.height(12.dp))
                Text(problem, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(16.dp))
            SquishButton(
                onClick = { vm.signIn(server, email, passwordState.text.toString()) },
                enabled  = !state.signingIn,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(if (state.signingIn) R.string.login_signing_in else R.string.login_sign_in))
            }

            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.login_account_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
